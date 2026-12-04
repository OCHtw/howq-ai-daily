import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.jbake.app.Oven;
import org.jbake.app.Asset;
import org.jbake.app.ContentStore;
import org.jbake.app.Crawler;
import org.jbake.app.FileUtil;
import org.jbake.app.Renderer;
import org.jbake.app.Utensils;
import org.jbake.app.configuration.JBakeConfiguration;
import org.jbake.model.DocumentModel;
import org.jbake.template.DelegatingTemplateEngine;
import org.jbake.template.model.TemplateModel;
import java.io.File;
import java.nio.charset.Charset;
import org.jbake.app.configuration.JBakeConfigurationFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Local-only watcher. The existing GitHub Actions workflow is unchanged. */
public class LocalPreview {
    private static final List<String> AGGREGATES = List.of("content/news/index.md", "content/search.md", "content/llms.md");
    private static final Set<String> AGGREGATE_TYPES = Set.of("newsindex", "search", "llms");
    private static final List<String> REQUIRED = List.of("index.html", "news/index.html", "tags/index.html", "search.json", "sitemap.xml", "llms.txt");
    private static final Pattern DELIMITER = Pattern.compile("(?m)^~{6,}[ \\t]*\\r?$");
    private static final Pattern ARTICLE = Pattern.compile("content/(posts|news)/[^/]+\\.md");
    private static final Set<String> SAFE = Set.of("title", "summary", "preview", "dateModified", "source_date", "source_name", "source_url", "image", "cover", "category");
    private final Path source, workspace, stage, site, db, launcher;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private volatile boolean ready;
    private boolean persistent = true;
    private Map<String, Entry> previous;

    record Entry(String hash, Map<String, String> metadata) {}
    record Stamp(long size, java.nio.file.attribute.FileTime time) {}
    enum Mode { NONE, ASSETS, INCREMENTAL, FULL }

    LocalPreview(Path project, Path workingDir) {
        source = project.resolve("src/main/jbake");
        launcher = project.resolve("tools/local-preview/LocalPreview.java");
        workspace = workingDir.resolve("howq-local-preview");
        stage = workspace.resolve("source");
        site = workspace.resolve("website");
        // JBake 2.7 uses the DB name as a relative path as well as a name.
        db = workingDir.resolve("howq-local-preview-db");
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--bake-worker")) {
            try { worker(args); } catch (Throwable e) { e.printStackTrace(); System.err.println("[worker] ERROR " + diagnostic(e)); System.exit(1); }
            return;
        }
        if (args.length == 1 && args[0].equals("--self-test")) { selfTest(); return; }
        if (args.length != 1) throw new IllegalArgumentException("Expected project base directory");
        Path project = Path.of(args[0]).toAbsolutePath().normalize();
        Path work = Path.of("").toAbsolutePath().normalize();
        if (!work.equals(project.resolve("target"))) throw new IllegalStateException("Run with working directory project/target");
        new LocalPreview(project, work).run();
    }

    void run() throws Exception {
        if (!Files.isRegularFile(source.resolve("jbake.properties"))) throw new IOException("Missing JBake source: " + source);
        Files.createDirectories(workspace);
        // Never let two local preview processes share a database or website.
        try (var channel = java.nio.channels.FileChannel.open(workspace.resolve("preview.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var processLock = channel.tryLock()) {
            if (processLock == null) throw new IllegalStateException("Local preview is already running");
            runServer();
        }
    }

    void runServer() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8820), 0);
        server.createContext("/", this::serve);
        var executor = Executors.newFixedThreadPool(4);
        server.setExecutor(executor);
        server.start();
        System.out.println("[preview] Local Preview v4 | http://localhost:8820/ (stop with STS Terminate)");
        try {
            // First run is always full: avoid a stale on-disk preview after restart.
            Map<String, Stamp> observed = stamps();
            rebuild(snapshot());
            long lastChange = System.nanoTime();
            boolean pending = false;
            for (;;) {
                Thread.sleep(500);
                Map<String, Stamp> current = stamps();
                if (!current.equals(observed)) {
                    observed = current;
                    lastChange = System.nanoTime();
                    pending = true;
                }
                if (pending && System.nanoTime() - lastChange >= 2_000_000_000L) {
                    // If a save occurs during snapshot/build, the next poll sees it.
                    try {
                        rebuild(snapshot());
                    } catch (IOException e) {
                        System.err.println("[preview] Snapshot failed; retrying after quiet period: " + e);
                        lastChange = System.nanoTime();
                        continue;
                    }
                    pending = false;
                }
            }
        } finally {
            server.stop(0);
            executor.shutdownNow();
        }
    }

    // These are local working folders, not publishable JBake input. Match the
    // two draft directories in the project's .gitignore, including descendants.
    static boolean draftDirectory(Path relative) {
        return relative.startsWith(Path.of("content", "news", "draft"))
            || relative.startsWith(Path.of("content", "posts", "draft"));
    }

    // Use the same filtered inventory for polling and snapshot/staging. Prune
    // draft subtrees completely so even a rename or a large draft has no cost.
    private List<Path> trackedFiles() throws IOException {
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
            @Override public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                return draftDirectory(source.relativize(dir))
                    ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (Files.isRegularFile(file) && !ignored(file)
                    && !draftDirectory(source.relativize(file))) files.add(file);
                return FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFileFailed(Path file, IOException error) throws IOException {
                if (error instanceof NoSuchFileException) return FileVisitResult.CONTINUE;
                throw error;
            }
        });
        return files;
    }

    private Map<String, Stamp> stamps() throws IOException {
        Map<String, Stamp> result = new TreeMap<>();
        for (Path p : trackedFiles()) {
            try {
                BasicFileAttributes a = Files.readAttributes(p, BasicFileAttributes.class);
                result.put(relative(source, p), new Stamp(a.size(), a.lastModifiedTime()));
            } catch (NoSuchFileException ignored) { /* atomic editor save */ }
        }
        return result;
    }

    private Map<String, Entry> snapshot() throws IOException {
        Map<String, Entry> result = new TreeMap<>();
        for (Path p : trackedFiles()) {
            String name = relative(source, p);
            byte[] bytes = Files.readAllBytes(p);
            result.put(name, new Entry(hash(bytes), article(name) ? metadata(new String(bytes, StandardCharsets.UTF_8)) : null));
        }
        return result;
    }

    static boolean ignored(Path p) {
        return Set.of(".DS_Store", "Thumbs.db", "desktop.ini").contains(p.getFileName().toString());
    }
    static String relative(Path base, Path p) { return base.relativize(p).toString().replace('\\', '/'); }
    static String hash(byte[] data) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)); }
        catch (Exception e) { throw new IllegalStateException(e); }
    }
    static boolean article(String name) { return ARTICLE.matcher(name).matches() && !AGGREGATES.contains(name); }
    static Map<String, String> metadata(String text) {
        if (text.startsWith("\uFEFF")) text = text.substring(1);
        var match = DELIMITER.matcher(text);
        if (!match.find()) return null;
        Map<String, String> result = new TreeMap<>();
        for (String line : text.substring(0, match.start()).split("\\R")) {
            if (line.isBlank()) continue;
            int i = line.indexOf('=');
            if (i < 1 || result.put(line.substring(0, i).strip(), line.substring(i + 1).strip()) != null) return null;
        }
        return result;
    }
    static boolean ordinary(String name, Entry entry) {
        if (entry == null || entry.metadata == null) return false;
        var m = entry.metadata;
        return (name.startsWith("content/posts/") ? "post" : "news").equals(m.get("type"))
            && "published".equals(m.get("status")) && m.getOrDefault("date", "").matches("\\d{4}-\\d{2}-\\d{2}")
            && m.keySet().stream().noneMatch(k -> Set.of("uri", "sourceuri", "noextensionuri", "extension", "output", "slug").contains(k.toLowerCase(Locale.ROOT)));
    }
    static boolean safeMetadata(String key) {
        return SAFE.contains(key) || key.matches("tldr(?:[1-9]|1[0-9]|20)") || key.matches("faq(?:[1-9]|1[0-9]|20)(?:Question|Answer)");
    }
    static boolean simpleAsset(String name) {
        return name.startsWith("assets/") && Arrays.stream(name.split("/")).noneMatch(x -> x.startsWith("."))
            && name.toLowerCase(Locale.ROOT).matches(".*\\.(css|js|mjs|png|jpe?g|gif|webp|avif|svg|ico|woff2?|ttf|otf)$");
    }
    static Set<String> changes(Map<String, Entry> old, Map<String, Entry> now) {
        Set<String> result = new TreeSet<>(now.keySet());
        result.removeIf(k -> Objects.equals(old.get(k), now.get(k)));
        return result;
    }
    record Plan(Mode mode, String reason) {}
    static Mode decide(Map<String, Entry> old, Map<String, Entry> now) { return plan(old, now).mode(); }
    static Plan plan(Map<String, Entry> old, Map<String, Entry> now) {
        if (old == null) return new Plan(Mode.FULL, "first build or no valid previous snapshot");
        Set<String> removed = new TreeSet<>(old.keySet()); removed.removeAll(now.keySet());
        if (!removed.isEmpty()) return new Plan(Mode.FULL, "removed/renamed: " + removed);
        Set<String> changed = changes(old, now);
        if (changed.isEmpty()) return new Plan(Mode.NONE, "file contents unchanged");
        boolean assetsOnly = true;
        for (String name : changed) {
            if (simpleAsset(name)) continue;
            assetsOnly = false;
            if (!article(name)) return new Plan(Mode.FULL, "structural file: " + name);
            if (!ordinary(name, now.get(name))) return new Plan(Mode.FULL, "unsupported article metadata: " + name);
            if (old.containsKey(name)) {
                if (!ordinary(name, old.get(name))) return new Plan(Mode.FULL, "previous article metadata unsupported: " + name);
                var a = old.get(name).metadata; var b = now.get(name).metadata;
                Set<String> keys = new TreeSet<>(a.keySet()); keys.addAll(b.keySet());
                for (String k : keys) if (!Objects.equals(a.get(k), b.get(k)) && !safeMetadata(k))
                    return new Plan(Mode.FULL, "structural metadata changed: " + name + " [" + k + "]");
            }
        }
        return new Plan(assetsOnly ? Mode.ASSETS : Mode.INCREMENTAL, assetsOnly ? "only static assets changed" : "ordinary article content changed");
    }

    static Set<String> expectedRenders(Map<String, Entry> old, Map<String, Entry> now) {
        Set<String> result = new TreeSet<>();
        for (String name : changes(old, now)) {
            if (article(name)) {
                // The current project uses ordinary ASCII filenames. Match the
                // same URL encoding used by JBake for any other filename.
                String uri = name.substring("content/".length(), name.length() - 3);
                int slash = uri.lastIndexOf('/');
                result.add("article:" + uri.substring(0, slash + 1)
                    + java.net.URLEncoder.encode(uri.substring(slash + 1), StandardCharsets.UTF_8) + ".html");
            }
            if (name.startsWith("content/")) {
                for (String type : AGGREGATE_TYPES) result.add("aggregate:" + type);
            }
        }
        return result;
    }

    private void rebuild(Map<String, Entry> now) {
        Plan plan = plan(previous, now);
        Mode mode = plan.mode();
        String reason = plan.reason();
        if (mode != Mode.NONE && (!ready || !Files.isDirectory(site))) {
            mode = Mode.FULL; reason += "; preview not ready or output missing";
        }
        if (mode == Mode.INCREMENTAL && (!persistent || !Files.isDirectory(db) || !Files.isDirectory(stage))) {
            mode = Mode.FULL; reason += "; persistent cache or staged source unavailable (retry disk)";
        }
        var changed = previous == null ? Set.<String>of() : changes(previous, now);
        var removed = previous == null ? new TreeSet<String>() : new TreeSet<>(previous.keySet()); removed.removeAll(now.keySet());
        long start = System.nanoTime();
        lock.writeLock().lock();
        Mode actualMode = mode;
        String counts = "articles=0 other=0 tags=0 tag_index=0";
        List<String> attempts = new ArrayList<>();
        boolean success = false;
        try {
            if (mode == Mode.NONE) { success = true; return; }
            System.out.println("[preview] Building " + mode + " ...");
            if (mode == Mode.ASSETS) {
                for (String name : changed) {
                    Path out = site.resolve(name.substring("assets/".length()));
                    Files.createDirectories(out.getParent());
                    byte[] bytes = Files.readAllBytes(source.resolve(name));
                    if (!hash(bytes).equals(now.get(name).hash)) throw new IOException("Asset changed during build: " + name);
                    Files.write(out, bytes);
                    Path staged = stage.resolve(name);
                    Files.createDirectories(staged.getParent()); Files.write(staged, bytes);
                }
                verify(now);
            } else {
                // Each bake uses a fresh JVM, exactly as the successful GitHub CI v2 does.
                // Never permanently stay in memory mode after one disk failure.
                var candidates = mode == Mode.INCREMENTAL ? List.of("incremental-disk", "full-disk", "full-memory") : List.of("full-disk", "full-memory");
                Exception last = null;
                for (String candidate : candidates) {
                    boolean full = !candidate.startsWith("incremental"), disk = candidate.endsWith("disk");
                    try {
                        counts = bake(now, full, disk, candidate);
                        persistent = disk; actualMode = full ? Mode.FULL : Mode.INCREMENTAL;
                        attempts.add(candidate + ": OK"); last = null; break;
                    } catch (Exception error) {
                        last = error; attempts.add(candidate + ": FAILED - " + diagnostic(error));
                        System.out.println("[preview] " + candidate + " failed; see final summary");
                    }
                }
                if (last != null) throw last;
            }
            previous = now; ready = true; success = true;
        } catch (Exception error) {
            ready = false; previous = null;
            attempts.add("build failed: " + diagnostic(error));
        } finally {
            StringBuilder summary = new StringBuilder();
            summary.append("\n[preview] ===== BUILD SUMMARY =====\n");
            summary.append("[preview] Planned: ").append(plan.mode()).append(" | ").append(plan.reason()).append('\n');
            summary.append("[preview] Selected: ").append(mode).append(" | ").append(reason).append('\n');
            summary.append("[preview] Changed: ").append(changed.size()).append(" | ").append(changed.stream().limit(10).toList()).append('\n');
            if (!removed.isEmpty()) summary.append("[preview] Removed: ").append(removed).append('\n');
            for (String attempt : attempts) summary.append("[preview] Attempt: ").append(attempt).append('\n');
            summary.append("[preview] Database: ").append(persistent ? "disk" : "memory (disk will be retried)").append('\n');
            summary.append("[preview] RENDER_COUNTS ").append(success ? counts : "unavailable (build failed)").append('\n');
            summary.append("[preview] Logs: ").append(workspace.resolve("logs")).append('\n');
            summary.append(String.format(Locale.ROOT, "[preview] %s mode=%s (%.2fs)%n", success ? "Ready" : "FAILED", actualMode, (System.nanoTime() - start)/1e9));
            try { Files.writeString(workspace.resolve("last-build-summary.txt"), summary.toString()); }
            catch (IOException error) { summary.append("[preview] Unable to save summary: ").append(error).append('\n'); }
            System.out.print(summary); System.out.flush();
            lock.writeLock().unlock();
        }
    }

    static String diagnostic(Throwable e) {
        StringJoiner text = new StringJoiner(" <- ");
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        while (e != null && seen.add(e)) { text.add(e.toString().replaceAll("[\\r\\n]+", " ")); e = e.getCause(); }
        return text.toString();
    }

    private String bake(Map<String, Entry> now, boolean full, boolean useDisk, String attempt) throws Exception {
        if (full) { deleteTree(site); deleteTree(db); deleteTree(stage); }
        Files.createDirectories(stage);
        if (!full && (!useDisk || previous == null)) throw new IOException("No verified persistent snapshot");
        Set<String> expected = full ? Set.of() : expectedRenders(previous, now);
        // Copy only source files. Check content against the snapshot to avoid marking
        // a change that occurred mid-build as already rendered.
        for (var item : now.entrySet()) {
            Path dest = stage.resolve(item.getKey());
            // Retain staged files on incremental saves. Aggregates are regenerated
            // below from the original source, never from their prior injected metadata.
            if (!full && !AGGREGATES.contains(item.getKey())
                && Objects.equals(previous.get(item.getKey()), item.getValue())
                && Files.isRegularFile(dest)) {
                // Validate the staged template bytes before bypassing JBake's
                // order-dependent template SHA-1. All other unchanged files
                // are private to this process and checked by the render guard.
                if (!item.getKey().startsWith("templates/")
                    || hash(Files.readAllBytes(dest)).equals(item.getValue().hash)) continue;
            }
            byte[] bytes = Files.readAllBytes(source.resolve(item.getKey()));
            if (!hash(bytes).equals(item.getValue().hash)) throw new IOException("Source changed while staging: " + item.getKey());
            Files.createDirectories(dest.getParent());
            Files.write(dest, bytes);
        }
        StringBuilder revisionInput = new StringBuilder();
        now.forEach((name, entry) -> { if (name.startsWith("content/")) revisionInput.append(name).append(':').append(entry.hash).append('\n'); });
        String revision = hash(revisionInput.toString().getBytes(StandardCharsets.UTF_8));
        for (String name : AGGREGATES) {
            Path p = stage.resolve(name);
            String data = Files.readString(p);
            var m = DELIMITER.matcher(data);
            if (!m.find()) throw new IOException("Missing metadata delimiter: " + name);
            Files.writeString(p, data.substring(0, m.start()) + "localContentRevision=" + revision + "\n" + data.substring(m.start()));
        }
        Path expectedFile = workspace.resolve("expected-renders.txt");
        Files.write(expectedFile, expected, StandardCharsets.UTF_8);
        Path logs = workspace.resolve("logs"); Files.createDirectories(logs);
        Path log = logs.resolve(attempt + ".log");
        String java = Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString();
        var cmd = List.of(java, "--add-modules", "jdk.httpserver", "--class-path", System.getProperty("java.class.path"), launcher.toString(),
                "--bake-worker", stage.toString(), site.toString(), db.getFileName().toString(), full ? "full" : "incremental", useDisk ? "disk" : "memory", expectedFile.toString());
        Process process = new ProcessBuilder(cmd).directory(db.getParent().toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        // Stop a running worker if the preview JVM exits normally or is terminated.
        Thread hook = new Thread(() -> { if (process.isAlive()) process.destroyForcibly(); });
        Runtime.getRuntime().addShutdownHook(hook);
        int exit;
        try { exit = process.waitFor(); }
        finally { if (process.isAlive()) process.destroyForcibly(); try { Runtime.getRuntime().removeShutdownHook(hook); } catch (IllegalStateException ignored) {} }
        String counts = null, error = null;
        Deque<String> tail = new ArrayDeque<>();
        try (var lines = Files.lines(log, StandardCharsets.UTF_8)) {
            for (var it = lines.iterator(); it.hasNext();) {
                String line = it.next();
                if (line.startsWith("[preview] RENDER_COUNTS ")) counts = line.substring("[preview] RENDER_COUNTS ".length());
                if (line.startsWith("[worker] ERROR ")) error = line.substring("[worker] ERROR ".length());
                tail.addLast(line); if (tail.size() > 8) tail.removeFirst();
            }
        }
        if (exit != 0 || counts == null) throw new IOException("worker exit=" + exit + "; " + (error != null ? error : String.join(" | ", tail)) + "; log=" + log);
        if (useDisk && !Files.isDirectory(db.resolve(db.getFileName()))) throw new IOException("Persistent database not found at " + db.resolve(db.getFileName()));
        verify(now);
        return counts;
    }

    private static void worker(String[] args) throws Exception {
        if (args.length != 7) throw new IllegalArgumentException("worker: source site db-name full|incremental disk|memory expected-file");
        boolean incremental = args[4].equals("incremental");
        var config = new JBakeConfigurationFactory().createDefaultJbakeConfiguration(new File(args[1]), new File(args[2]), false);
        config.setDatabaseStore(args[5].equals("disk") ? "plocal" : "memory");
        config.setDatabasePath(args[3]);
        Set<String> expected = new TreeSet<>(Files.readAllLines(Path.of(args[6]), StandardCharsets.UTF_8));
        var store = new VerifiedStore(config, incremental);
        var engine = new DelegatingTemplateEngine(store, config);
        var renderer = new SelectiveRenderer(store, config, incremental, expected, engine);
        Utensils utensils = new Utensils();
        utensils.setConfiguration(config); utensils.setContentStore(store);
        utensils.setCrawler(new Crawler(store, config)); utensils.setRenderer(renderer); utensils.setAsset(new Asset(config));
        Oven oven = new Oven(utensils);
        oven.bake();
        if (!oven.getErrors().isEmpty()) {
            for (Throwable error : oven.getErrors()) error.printStackTrace();
            throw new IOException("JBake reported " + oven.getErrors().size() + " error(s)", oven.getErrors().get(0));
        }
        renderer.verify();
    }

    static final class VerifiedStore extends ContentStore {
        final boolean incremental;
        VerifiedStore(JBakeConfiguration config, boolean incremental) {
            super(config.getDatabaseStore(), config.getDatabasePath());
            this.incremental = incremental;
        }
        @Override public void updateAndClearCacheIfNeeded(boolean clear, File templates) {
            if (!incremental || clear) super.updateAndClearCacheIfNeeded(clear, templates);
            else System.out.println("[preview] Template SHA-256 verified; retain documents");
        }
    }

    static final class SelectiveRenderer extends Renderer {
        final ContentStore store;
        final JBakeConfiguration config;
        final DelegatingTemplateEngine engine;
        final boolean incremental;
        final Set<String> expected;
        final Set<String> actual = new TreeSet<>();
        final Set<String> affectedTags = new TreeSet<>();
        int articles, otherDocuments, tagPages, tagIndex;

        SelectiveRenderer(ContentStore store, JBakeConfiguration config, boolean incremental,
                          Set<String> expected, DelegatingTemplateEngine engine) {
            super(store, config, engine);
            this.store = store; this.config = config; this.incremental = incremental;
            this.expected = expected; this.engine = engine;
        }
        static boolean article(DocumentModel doc) {
            return "post".equals(doc.getType()) || "news".equals(doc.getType());
        }
        static String key(DocumentModel doc) {
            if (article(doc)) return "article:" + doc.getSourceuri();
            if (AGGREGATE_TYPES.contains(doc.getType())) return "aggregate:" + doc.getType();
            return "other:" + doc.getSourceuri();
        }
        @Override public void render(DocumentModel doc) throws Exception {
            String key = key(doc);
            if (incremental && !expected.contains(key))
                throw new IllegalStateException("Unexpected document render (invalid content cache): " + key);
            super.render(doc);
            if (!actual.add(key)) throw new IllegalStateException("Duplicate render: " + key);
            if (article(doc)) {
                articles++;
                affectedTags.addAll(Arrays.asList(doc.getTags()));
            } else otherDocuments++;
        }
        @Override public int renderTags(String tagPath) throws Exception {
            Set<String> all = new TreeSet<>(store.getAllTags());
            if (!incremental) {
                int count = super.renderTags(tagPath);
                tagIndex = config.getRenderTagsIndex() ? 1 : 0;
                tagPages = count - tagIndex;
                return count;
            }
            // The real database tag names are already normalized by JBake.
            // The template model still sees ALL tags, not a filtered ContentStore.
            if (!all.containsAll(affectedTags))
                throw new IllegalStateException("Affected tag missing from published tag inventory");
            for (String tag : affectedTags) {
                renderTag(tagPath, tag, false);
                tagPages++;
            }
            if (config.getRenderTagsIndex()) {
                renderTag(tagPath, "index", true);
                tagIndex = 1;
            }
            // Check the retained tag pages as well as newly rendered ones.
            for (String tag : all) {
                Path file = tagFile(tagPath, tag);
                if (!Files.isRegularFile(file) || Files.size(file) == 0)
                    throw new IllegalStateException("Missing tag page: " + tag);
            }
            return tagPages + tagIndex;
        }
        Path tagFile(String tagPath, String name) {
            Path root = config.getDestinationFolder().toPath().toAbsolutePath().normalize();
            Path path = root.resolve(tagPath).resolve(name + config.getOutputExtension()).normalize();
            if (!path.startsWith(root.resolve(tagPath).normalize()))
                throw new IllegalStateException("Invalid tag path: " + name);
            return path;
        }
        void renderTag(String tagPath, String tag, boolean index) throws Exception {
            // Equivalent to Renderer.renderTags() in JBake 2.7.0, except for
            // selecting which tag pages to write. Always use the same templates.
            Path path = tagFile(tagPath, tag);
            DocumentModel content = new DocumentModel();
            content.setType(index ? "tags" : "tag");
            content.setRootPath(FileUtil.getUriPathToDestinationRoot(config, path.toFile()));
            TemplateModel model = new TemplateModel();
            model.setRenderer(engine);
            model.setContent(content);
            if (!index) model.setTag(tag);
            Files.createDirectories(path.getParent());
            try (var writer = Files.newBufferedWriter(path, Charset.forName(config.getRenderEncoding()))) {
                engine.renderDocument(model, config.getTemplateByDocType(index ? "tagsindex" : "tag"), writer);
            }
            System.out.println("[preview] Rendered tag: " + (index ? "[index]" : tag));
        }
        void verify() {
            if (incremental && !actual.equals(expected)) {
                Set<String> missing = new TreeSet<>(expected); missing.removeAll(actual);
                throw new IllegalStateException("Missing expected document renders: " + missing);
            }
            System.out.printf("[preview] RENDER_COUNTS articles=%d other=%d tags=%d tag_index=%d%n",
                    articles, otherDocuments, tagPages, tagIndex);
        }
    }

    private void verify(Map<String, Entry> now) throws IOException {
        for (String name : REQUIRED) {
            Path p = site.resolve(name);
            if (!Files.isRegularFile(p) || Files.size(p) == 0) throw new IOException("Missing preview page: " + name);
        }
        String search = Files.readString(site.resolve("search.json"));
        for (var item : now.entrySet()) {
            String name = item.getKey();
            if (!article(name) || !ordinary(name, item.getValue())) continue;
            String raw = name.substring("content/".length(), name.length() - 3);
            int slash = raw.lastIndexOf('/');
            String uri = raw.substring(0, slash + 1) + java.net.URLEncoder.encode(raw.substring(slash + 1), StandardCharsets.UTF_8) + ".html";
            if (!Files.isRegularFile(site.resolve(uri)) || !(search.contains("\"" + uri + "\"") || search.contains("\"/" + uri + "\""))) throw new IOException("Missing article in site/search: " + uri);
        }
    }

    static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) return;
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
        }
    }

    private void serve(HttpExchange exchange) throws IOException {
        lock.readLock().lock();
        try (exchange) {
            String method = exchange.getRequestMethod();
            if (!method.equals("GET") && !method.equals("HEAD")) { exchange.sendResponseHeaders(405, -1); return; }
            if (!ready) { sendText(exchange, 503, "Preview build not ready. Check STS Console."); return; }
            String path = exchange.getRequestURI().getPath();
            Path file = site.resolve(path.replaceFirst("^/+", "")).normalize();
            if (!file.startsWith(site)) { exchange.sendResponseHeaders(403, -1); return; }
            if (Files.isDirectory(file)) {
                if (!path.endsWith("/")) {
                    String query = exchange.getRequestURI().getRawQuery();
                    exchange.getResponseHeaders().set("Location", exchange.getRequestURI().getRawPath() + "/" + (query == null ? "" : "?" + query));
                    exchange.sendResponseHeaders(301, -1); return;
                }
                file = file.resolve("index.html");
            }
            if (!Files.isRegularFile(file)) { sendText(exchange, 404, "Not found"); return; }
            String contentType = switch (file.getFileName().toString().replaceFirst("^.*\\.", "").toLowerCase(Locale.ROOT)) {
                case "html" -> "text/html; charset=UTF-8"; case "css" -> "text/css; charset=UTF-8";
                case "js", "mjs" -> "text/javascript; charset=UTF-8"; case "json" -> "application/json; charset=UTF-8";
                case "xml" -> "application/xml; charset=UTF-8"; case "txt" -> "text/plain; charset=UTF-8";
                case "svg" -> "image/svg+xml"; case "webp" -> "image/webp"; case "avif" -> "image/avif";
                case "woff2" -> "font/woff2"; case "woff" -> "font/woff";
                default -> Objects.requireNonNullElse(Files.probeContentType(file), "application/octet-stream");
            };
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            long length = Files.size(file);
            if (method.equals("HEAD")) { exchange.getResponseHeaders().set("Content-Length", Long.toString(length)); exchange.sendResponseHeaders(200, -1); }
            else { exchange.sendResponseHeaders(200, length == 0 ? -1 : length); if (length > 0) Files.copy(file, exchange.getResponseBody()); }
        } finally { lock.readLock().unlock(); }
    }
    static void sendText(HttpExchange e, int status, String message) throws IOException {
        byte[] body = message.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        e.getResponseHeaders().set("Cache-Control", "no-store");
        boolean head = e.getRequestMethod().equals("HEAD");
        e.sendResponseHeaders(status, head ? -1 : body.length);
        if (!head) e.getResponseBody().write(body);
    }
    static void check(boolean value) { if (!value) throw new AssertionError("Decision test failed"); }
    static void selfTest() throws IOException {
        String name = "content/news/test.md";
        var m = metadata("type=news\nstatus=published\ndate=2026-12-05\ntags=AI\n~~~~~~\nbody");
        var a = new Entry("1", m);
        var old = Map.of(name, a);
        check(decide(null, old) == Mode.FULL);
        check(decide(old, old) == Mode.NONE);
        check(decide(old, Map.of(name, new Entry("2", m))) == Mode.INCREMENTAL);
        check(decide(old, Map.of(name, a, "assets/css/site.css", new Entry("3", null))) == Mode.ASSETS);
        var changed = new TreeMap<>(m); changed.put("tags", "Java");
        check(decide(old, Map.of(name, new Entry("2", changed))) == Mode.FULL);
        check(decide(old, Map.of()) == Mode.FULL);
        check(decide(old, Map.of(name, a, "templates/post.ftl", new Entry("4", null))) == Mode.FULL);
        check(decide(old, Map.of(name, a, "content/news/new.md", new Entry("5", m))) == Mode.INCREMENTAL);
        var expected = Set.of("article:news/test.html", "aggregate:newsindex", "aggregate:search", "aggregate:llms");
        check(expectedRenders(old, Map.of(name, new Entry("2", m))).equals(expected));
        check(expectedRenders(old, old).isEmpty());
        check(expectedRenders(old, Map.of(name, a, "assets/css/site.css", new Entry("3", null))).isEmpty());
        check(expectedRenders(old, Map.of(name, a, "content/news/new.md", new Entry("5", m))).contains("article:news/new.html"));
        check(expectedRenders(old, Map.of(name, a, "content/news/中文.md", new Entry("6", m))).contains("article:news/%E4%B8%AD%E6%96%87.html"));
        check(plan(old, Map.of(name, new Entry("2", changed))).reason().contains("[tags]"));
        check(plan(old, Map.of()).reason().contains("removed/renamed"));
        check(plan(old, old).reason().contains("unchanged"));
        check(ignored(Path.of("foo/.DS_Store")) && !ignored(Path.of("foo/article.md")));
        // Real temporary file-system test: watcher inventory and build snapshot
        // must remain unchanged through draft edits, renames and deletions.
        Path project = Files.createTempDirectory("howq-draft-test-");
        try {
            var preview = new LocalPreview(project, project.resolve("target"));
            Path news = preview.source.resolve("content/news");
            Path posts = preview.source.resolve("content/posts");
            Path nd = news.resolve("draft"), pd = posts.resolve("draft");
            Files.createDirectories(nd.resolve("nested"));
            Files.createDirectories(pd);
            String body = "type=news\nstatus=published\ndate=2026-12-05\ntags=AI\n~~~~~~\nbody";
            Files.writeString(news.resolve("live.md"), body);
            var originalStamps = preview.stamps();
            var original = preview.snapshot();
            Path draft = nd.resolve("old.md");
            Files.writeString(draft, body);
            Files.writeString(pd.resolve("post.md"), body);
            Files.writeString(nd.resolve("nested/hidden.md"), body);
            check(preview.stamps().equals(originalStamps) && preview.snapshot().equals(original));
            Files.writeString(draft, body + " edit");
            check(preview.stamps().equals(originalStamps) && preview.snapshot().equals(original));
            Path renamed = Files.move(draft, nd.resolve("new.md"));
            check(preview.stamps().equals(originalStamps) && preview.snapshot().equals(original));
            Files.delete(pd.resolve("post.md"));
            check(preview.stamps().equals(originalStamps) && preview.snapshot().equals(original));
            check(decide(original, preview.snapshot()) == Mode.NONE);
            Path published = Files.move(renamed, news.resolve("published.md"));
            var publishedSnapshot = preview.snapshot();
            check(decide(original, publishedSnapshot) == Mode.INCREMENTAL);
            check(expectedRenders(original, publishedSnapshot).contains("article:news/published.html"));
            Files.move(published, nd.resolve("again.md"));
            check(decide(publishedSnapshot, preview.snapshot()) == Mode.FULL);
            check(!draftDirectory(Path.of("content/news/draft-guide.md")) && !draftDirectory(Path.of("assets/draft")));
        } finally { deleteTree(project); }
        System.out.println("LocalPreview tests passed (17 existing + 9 draft filesystem checks)");
    }
}
