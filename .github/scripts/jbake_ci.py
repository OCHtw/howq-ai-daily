#!/usr/bin/env python3
"""JBake 2.7 incremental CI build. Never modify the tracked JBake source."""
from __future__ import annotations

import hashlib
import json
import os
from pathlib import Path, PurePosixPath
import re
import shutil
import subprocess
import time
from urllib.parse import unquote, urlsplit
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT / "src/main/jbake"
TARGET = ROOT / "target"
STAGE = TARGET / "jbake-ci-source"
STATE = TARGET / "jbake-ci-state"
DB = STATE / "cache"
MANIFEST = STATE / "manifest.json"
SITE = TARGET / "website"
VERSION = 2
RUNNER_POM = ROOT / ".github/scripts/jbake-runner-pom.xml"
EXPECTED = STATE / "expected-renders.txt"
AGGREGATES = ("content/news/index.md", "content/search.md", "content/llms.md")
REQUIRED = ("index.html", "news/index.html", "tags/index.html", "search.json", "sitemap.xml", "llms.txt")
# Metadata changes outside this list may affect URL, status, scheduling,
# tag deletion or other rendering semantics; treat them as full builds.
SAFE_METADATA = set("title summary preview dateModified source_date source_name source_url image cover category".split())
SAFE_METADATA.update(f"tldr{i}" for i in range(1, 21))
SAFE_METADATA.update(f"faq{i}{kind}" for i in range(1, 21) for kind in ("Question", "Answer"))
ARTICLE = re.compile(r"content/(posts|news)/[^/]+\.md$")


def sha(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def is_article(name: str) -> bool:
    return bool(ARTICLE.fullmatch(name)) and name not in AGGREGATES


def metadata(path: Path) -> dict | None:
    text = path.read_text(encoding="utf-8-sig")
    parts = re.split(r"(?m)^~{6,}\s*$", text, maxsplit=1)
    if len(parts) != 2:
        return None
    result = {}
    for line in parts[0].splitlines():
        if not line.strip():
            continue
        if "=" not in line:
            return None
        key, value = line.split("=", 1)
        key = key.strip()
        if key in result:
            return None
        result[key] = value.strip()
    return result


def snapshot() -> dict:
    files = {}
    for path in sorted(SOURCE.rglob("*")):
        if path.is_file():
            name = path.relative_to(SOURCE).as_posix()
            entry = {"sha": sha(path)}
            if is_article(name):
                entry["metadata"] = metadata(path)
            files[name] = entry
    # A changed build recipe may invalidate the content store or output.
    recipe = {p: sha(ROOT / p) for p in (
        "pom.xml", ".github/workflows/pages.yml", ".github/scripts/jbake_ci.py",
        ".github/scripts/JBakeCiRunner.java", ".github/scripts/jbake-runner-pom.xml"
    )}
    return {"version": VERSION, "recipe": recipe, "files": files}


def ordinary_article(name: str, entry: dict) -> bool:
    m = entry.get("metadata")
    expected_type = "post" if name.startswith("content/posts/") else "news"
    return (isinstance(m, dict) and m.get("type") == expected_type
            and m.get("status") == "published" and bool(m.get("date"))
            and not any(key.lower() in {"uri", "sourceuri", "noextensionuri", "extension", "output", "slug"} for key in m))


def decide(old: dict | None, new: dict, force: bool = False) -> tuple[str, str]:
    if force:
        return "full", "scheduled or manually forced full build"
    if not old or old.get("version") != VERSION:
        return "full", "no compatible successful build cache"
    if old.get("recipe") != new["recipe"]:
        return "full", "build configuration or script changed"
    before, after = old["files"], new["files"]
    if set(before) - set(after):
        return "full", "source file removed or renamed"
    changes = [name for name in after if before.get(name) != after[name]]
    for name in changes:
        if name.startswith("assets/"):
            continue  # JBake copies all current assets.
        if not is_article(name) or not ordinary_article(name, after[name]):
            return "full", f"structural or unsupported change: {name}"
        if name in before:
            if not ordinary_article(name, before[name]):
                return "full", f"previous article was not ordinary: {name}"
            a, b = before[name]["metadata"], after[name]["metadata"]
            changed_fields = {k for k in a.keys() | b.keys() if a.get(k) != b.get(k)}
            if changed_fields - SAFE_METADATA:
                return "full", f"structural article metadata changed: {name}"
    return "incremental", f"{len(changes)} changed/added source file(s)"


def inventory(root: Path) -> dict:
    return {p.relative_to(root).as_posix(): sha(p) for p in sorted(root.rglob("*")) if p.is_file()}


def output_inventory() -> dict:
    return inventory(SITE)


def load_cache() -> dict | None:
    try:
        old = json.loads(MANIFEST.read_text(encoding="utf-8"))
        if not DB.is_dir() or not any(p.is_file() for p in DB.rglob("*")):
            return None
        if not isinstance(old["files"], dict) or not old["files"]:
            return None
        # The output tree and DB must belong to the same build.
        if old["outputs"] != output_inventory() or old["database"] != inventory(DB):
            return None
        if any(not (SITE / p).is_file() for p in REQUIRED):
            return None
        return old
    except (OSError, ValueError, KeyError, TypeError):
        return None


def clear_cache() -> None:
    for path in (SITE, STATE):
        if path.exists():
            shutil.rmtree(path)
    STATE.mkdir(parents=True, exist_ok=True)


def stage_source(new: dict, persistent: bool) -> None:
    if STAGE.exists():
        shutil.rmtree(STAGE)
    shutil.copytree(SOURCE, STAGE)
    config = STAGE / "jbake.properties"
    # Set the database only in the CI copy. Maven clean/local serve stays unchanged.
    text = config.read_text(encoding="utf-8")
    text = re.sub(r"(?m)^\s*db\.(?:store|path)\s*[:=].*$", "", text)
    text += f"\n# CI database\ndb.store={'plocal' if persistent else 'memory'}\ndb.path=cache\n"
    config.write_text(text, encoding="utf-8")
    # JBake only rerenders documents whose SHA changes. The three custom
    # aggregate documents depend on every article; inject an invisible metadata
    # field into the staging copy to invalidate them when content changes.
    relevant = {k: v["sha"] for k, v in new["files"].items() if k.startswith("content/")}
    revision = hashlib.sha256(json.dumps(relevant, sort_keys=True).encode()).hexdigest()
    for name in AGGREGATES:
        path = STAGE / name
        data = path.read_text(encoding="utf-8-sig")
        match = re.search(r"(?m)^~{6,}[ \t]*$", data)
        if not match:
            raise RuntimeError(f"Missing JBake metadata delimiter: {name}")
        data = data[:match.start()] + f"ciContentRevision={revision}\n" + data[match.start():]
        path.write_text(data, encoding="utf-8")


def verify(new: dict) -> None:
    for name in REQUIRED:
        path = SITE / name
        if not path.is_file() or not path.stat().st_size:
            raise RuntimeError(f"Missing/empty required page: {name}")
    rows = json.loads((SITE / "search.json").read_text(encoding="utf-8"))
    if not isinstance(rows, list):
        raise RuntimeError("search.json is not an array")
    by_uri = {str(row["uri"]).lstrip("/"): row for row in rows}
    if len(rows) != len(by_uri):
        raise RuntimeError("Duplicate search index URI")
    sitemap = ET.parse(SITE / "sitemap.xml")
    locs = {unquote(urlsplit(loc.text or "").path).lstrip("/") for loc in sitemap.findall(".//{*}loc")}
    for loc in locs:
        if loc.startswith("tags/"):
            tag_file = SITE / (loc + "index.html" if loc.endswith("/") else loc)
            if not tag_file.is_file() or not tag_file.stat().st_size:
                raise RuntimeError(f"Tag sitemap points to missing page: {loc}")
    for uri in by_uri:
        relative = PurePosixPath(uri)
        if relative.is_absolute() or ".." in relative.parts or not (SITE / relative).is_file():
            raise RuntimeError(f"Search points to missing page: {uri}")
    for name, entry in new["files"].items():
        if not is_article(name) or not ordinary_article(name, entry):
            continue
        uri = name.removeprefix("content/").removesuffix(".md") + ".html"
        if uri not in by_uri or uri not in locs:
            raise RuntimeError(f"Article missing from search or sitemap: {uri}")
        if by_uri[uri].get("type") != entry["metadata"]["type"]:
            raise RuntimeError(f"Wrong article type in search index: {uri}")


def expected_renders(old: dict, new: dict) -> set[str]:
    """Only changed articles plus three custom aggregates when content changes."""
    before, after = old["files"], new["files"]
    changed = {name for name, entry in after.items() if before.get(name) != entry}
    result = {"article:" + name.removeprefix("content/").removesuffix(".md") + ".html"
              for name in changed if is_article(name)}
    if any(name.startswith("content/") for name in changed):
        result.update({"aggregate:newsindex", "aggregate:search", "aggregate:llms"})
    return result


def bake(new: dict, old: dict | None, persistent: bool, *, clean: bool) -> dict | None:
    if clean:
        clear_cache()
    stage_source(new, persistent)
    if persistent:
        mode = "full" if clean else "incremental"
        if not clean and old is None:
            raise RuntimeError("Incremental build requires a validated previous manifest")
        expected = expected_renders(old, new) if not clean else set()
        EXPECTED.write_text("".join(key + "\n" for key in sorted(expected)), encoding="utf-8")
        # Standalone Java process: the dependency classloader lives until JVM exit.
        # No modification of the project pom, source or local-preview profile.
        cmd = ["mvn", "-B", "-f", str(RUNNER_POM),
               f"-Dci.state={STATE}", f"-Dci.source={STAGE}", f"-Dci.output={SITE}",
               f"-Dci.mode={mode}", f"-Dci.expected={EXPECTED}", "exec:exec"]
    else:
        # Last-resort clean legacy build. Never save it as an incremental cache.
        cmd = ["mvn", "-B", "-f", str(ROOT / "pom.xml"),
               f"-Djbake.source={STAGE}", "generate-resources"]
    started = time.monotonic()
    counts = None
    background_error = False
    # Stream output to Actions while extracting explicit renderer counters.
    with subprocess.Popen(cmd, cwd=STATE, stdout=subprocess.PIPE,
                          stderr=subprocess.STDOUT, text=True, encoding="utf-8",
                          errors="replace", bufsize=1) as process:
        assert process.stdout is not None
        for line in process.stdout:
            print(line, end="", flush=True)
            if "Exception in thread" in line or "NoClassDefFoundError:" in line:
                background_error = True
            match = re.search(r"CI_RENDER_COUNTS articles=(\d+) other=(\d+) tags=(\d+) tag_index=(\d+)", line)
            if match:
                counts = dict(zip(("articles", "other", "tags", "tag_index"), map(int, match.groups())))
        if (code := process.wait()) != 0:
            raise subprocess.CalledProcessError(code, cmd)
    if persistent and background_error:
        raise RuntimeError("Java background/shutdown exception; refusing to save database cache")
    if persistent and counts is None:
        raise RuntimeError("Missing renderer counters; refusing to claim incremental success")
    if persistent and not clean:
        if counts["articles"] != sum(key.startswith("article:") for key in expected):
            raise RuntimeError("Article render count differs from the expected changes")
        if counts["other"] != sum(key.startswith("aggregate:") for key in expected):
            raise RuntimeError("Aggregate render count differs from expected changes")
        if counts["tag_index"] != 1:
            raise RuntimeError("Tag index was not refreshed")
    verify(new)
    print(f"Verified complete website in {time.monotonic() - started:.1f}s", flush=True)
    return counts


def report(mode: str, reason: str, cacheable: bool, counts: dict | None) -> None:
    print(f"JBake result: {mode}; {reason}; cacheable={cacheable}", flush=True)
    if output := os.getenv("GITHUB_OUTPUT"):
        with open(output, "a", encoding="utf-8") as f:
            f.write(f"mode={mode}\ncacheable={'true' if cacheable else 'false'}\n")
    if summary := os.getenv("GITHUB_STEP_SUMMARY"):
        with open(summary, "a", encoding="utf-8") as f:
            f.write(f"### JBake build: {mode}\n\n{reason}\n\nCache saved: {'eligible' if cacheable else 'no'}\n")
            if counts is not None:
                f.write("\n| Actual renders | Count |\n|---|---:|\n")
                for key, count in counts.items():
                    f.write(f"| {key} | {count} |\n")


def main() -> None:
    new = snapshot()
    old = load_cache()
    mode, reason = decide(old, new, os.getenv("FORCE_FULL", "false").lower() == "true")
    print(f"JBake plan: {mode}; {reason}", flush=True)
    # Try persistent incremental, then clean persistent, then clean memory.
    attempts = [(mode, True, mode == "full")]
    if mode == "incremental":
        attempts.append(("full-fallback", True, True))
    attempts.append(("full-memory-fallback", False, True))
    for chosen, persistent, clean in attempts:
        try:
            counts = bake(new, old, persistent, clean=clean)
            cacheable = persistent and DB.is_dir() and any(p.is_file() for p in DB.rglob("*"))
            if cacheable:
                new["outputs"] = output_inventory()
                new["database"] = inventory(DB)
                tmp = MANIFEST.with_suffix(".tmp")
                tmp.write_text(json.dumps(new, ensure_ascii=False, sort_keys=True), encoding="utf-8")
                tmp.replace(MANIFEST)
            elif MANIFEST.exists():
                MANIFEST.unlink()
            report(chosen, reason, cacheable, counts)
            return
        except (OSError, ValueError, KeyError, RuntimeError, subprocess.CalledProcessError, ET.ParseError) as error:
            print(f"::warning::JBake {chosen} failed: {error}", flush=True)
    raise SystemExit("All JBake build attempts failed. Existing deployed site is not replaced.")


if __name__ == "__main__":
    main()
