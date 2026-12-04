import org.jbake.app.Asset;
import org.jbake.app.ContentStore;
import org.jbake.app.Crawler;
import org.jbake.app.FileUtil;
import org.jbake.app.Oven;
import org.jbake.app.Renderer;
import org.jbake.app.Utensils;
import org.jbake.app.configuration.JBakeConfiguration;
import org.jbake.app.configuration.JBakeConfigurationFactory;
import org.jbake.model.DocumentModel;
import org.jbake.template.DelegatingTemplateEngine;
import org.jbake.template.model.TemplateModel;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;

/** CI adapter for JBake 2.7.0; the caller must validate the source/recipe manifest. */
public class JBakeCiRunner {
    static final Set<String> AGGREGATES = Set.of("newsindex", "search", "llms");

    // JBake 2.7 uses an unsorted File.listFiles() traversal for template SHA-1.
    // The Python caller already compares EVERY template and the build recipe by
    // SHA-256. Only a verified incremental plan may bypass this redundant check.
    static final class VerifiedStore extends ContentStore {
        final boolean incremental;
        VerifiedStore(JBakeConfiguration config, boolean incremental) {
            super(config.getDatabaseStore(), config.getDatabasePath());
            this.incremental = incremental;
        }
        @Override public void updateAndClearCacheIfNeeded(boolean clear, File templates) {
            if (!incremental || clear) super.updateAndClearCacheIfNeeded(clear, templates);
            else System.out.println("CI template signature: verified by SHA-256 manifest; retain documents");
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
            if (AGGREGATES.contains(doc.getType())) return "aggregate:" + doc.getType();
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
            System.out.println("CI rendered tag: " + (index ? "[index]" : tag));
        }
        void verify() {
            if (incremental && !actual.equals(expected)) {
                Set<String> missing = new TreeSet<>(expected); missing.removeAll(actual);
                throw new IllegalStateException("Missing expected document renders: " + missing);
            }
            System.out.printf("CI_RENDER_COUNTS articles=%d other=%d tags=%d tag_index=%d%n",
                    articles, otherDocuments, tagPages, tagIndex);
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 4 || !(args[2].equals("full") || args[2].equals("incremental")))
            throw new IllegalArgumentException("source output full|incremental expected-file");
        boolean incremental = args[2].equals("incremental");
        Set<String> expected = new TreeSet<>(Files.readAllLines(Path.of(args[3]), StandardCharsets.UTF_8));
        var config = new JBakeConfigurationFactory().createDefaultJbakeConfiguration(
                new File(args[0]), new File(args[1]), false);
        config.setDatabaseStore("plocal");
        config.setDatabasePath("cache");
        var store = new VerifiedStore(config, incremental);
        var engine = new DelegatingTemplateEngine(store, config);
        var renderer = new SelectiveRenderer(store, config, incremental, expected, engine);
        Utensils utensils = new Utensils();
        utensils.setConfiguration(config);
        utensils.setContentStore(store);
        utensils.setCrawler(new Crawler(store, config));
        utensils.setRenderer(renderer);
        utensils.setAsset(new Asset(config));
        Oven oven = new Oven(utensils);
        oven.bake();
        if (!oven.getErrors().isEmpty()) throw new IllegalStateException("JBake errors: " + oven.getErrors());
        renderer.verify();
    }
}
