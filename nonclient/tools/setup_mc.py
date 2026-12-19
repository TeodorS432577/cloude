#!/usr/bin/env python3
"""Pobiera klienta MC, biblioteki, intermediary i yarn dla podanych wersji,
remapuje klienta do intermediary (tiny-remapper)."""
import json, os, subprocess, sys, urllib.request, zipfile, concurrent.futures as cf

ROOT = "/tmp/claude-0/s/505476917136/scratchpad/mc"
LIB = os.path.join(ROOT, "libraries")
TOOLS = "/tmp/claude-0/s/505476917136/scratchpad/tools"
YARN = {"1.21": "1.21+build.9", "1.21.1": "1.21.1+build.3", "1.21.2": "1.21.2+build.1",
        "1.21.3": "1.21.3+build.2", "1.21.4": "1.21.4+build.8", "1.21.5": "1.21.5+build.1",
        "1.21.6": "1.21.6+build.1", "1.21.7": "1.21.7+build.8", "1.21.8": "1.21.8+build.1",
        "1.21.9": "1.21.9+build.1", "1.21.10": "1.21.10+build.3", "1.21.11": "1.21.11+build.6"}
LOADER = "0.18.4"


def get(url, dest):
    if os.path.exists(dest) and os.path.getsize(dest) > 0:
        return dest
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    tmp = dest + ".part"
    for attempt in range(4):
        try:
            with urllib.request.urlopen(url, timeout=120) as r, open(tmp, "wb") as f:
                while True:
                    b = r.read(1 << 20)
                    if not b:
                        break
                    f.write(b)
            os.replace(tmp, dest)
            return dest
        except Exception as e:
            if attempt == 3:
                raise RuntimeError(f"{url}: {e}")
    return dest


def maven_path(name):
    parts = name.split(":")
    g, a, v = parts[0], parts[1], parts[2]
    cls = "-" + parts[3] if len(parts) > 3 else ""
    return f"{g.replace('.', '/')}/{a}/{v}/{a}-{v}{cls}.jar"


def allowed(lib):
    rules = lib.get("rules")
    if not rules:
        return True
    ok = False
    for r in rules:
        os_ = r.get("os")
        if os_ is None or os_.get("name") == "linux":
            ok = r["action"] == "allow"
    return ok


def setup(ver, manifest):
    vdir = os.path.join(ROOT, ver)
    os.makedirs(vdir, exist_ok=True)
    entry = next(v for v in manifest["versions"] if v["id"] == ver)
    vjson = json.load(open(get(entry["url"], os.path.join(vdir, "version.json"))))
    client = get(vjson["downloads"]["client"]["url"], os.path.join(vdir, "client.jar"))
    libs = []
    jobs = []
    with cf.ThreadPoolExecutor(8) as ex:
        for lib in vjson["libraries"]:
            if not allowed(lib):
                continue
            art = lib.get("downloads", {}).get("artifact")
            if not art:
                continue
            dest = os.path.join(LIB, art["path"])
            libs.append(dest)
            jobs.append(ex.submit(get, art["url"], dest))
        # fabric loader profile (runtime libs: loader, intermediary, mixin, asm...)
        prof = json.loads(urllib.request.urlopen(
            f"https://meta.fabricmc.net/v2/versions/loader/{ver}/{LOADER}/profile/json", timeout=60).read())
        json.dump(prof, open(os.path.join(vdir, "fabric-profile.json"), "w"), indent=1)
        fab = []
        for lib in prof["libraries"]:
            p = maven_path(lib["name"])
            dest = os.path.join(LIB, p)
            fab.append(dest)
            jobs.append(ex.submit(get, lib["url"].rstrip("/") + "/" + p, dest))
        y = YARN[ver]
        jobs.append(ex.submit(get, f"https://maven.fabricmc.net/net/fabricmc/yarn/{y}/yarn-{y}-v2.jar",
                              os.path.join(vdir, "yarn.jar")))
        for j in jobs:
            j.result()
    inter_jar = next(p for p in fab if "/intermediary/" in p)
    with zipfile.ZipFile(inter_jar) as z:
        open(os.path.join(vdir, "intermediary.tiny"), "wb").write(z.read("mappings/mappings.tiny"))
    with zipfile.ZipFile(os.path.join(vdir, "yarn.jar")) as z:
        open(os.path.join(vdir, "yarn.tiny"), "wb").write(z.read("mappings/mappings.tiny"))
    out = os.path.join(vdir, "client-intermediary.jar")
    if not os.path.exists(out):
        subprocess.run(["java", "-jar", os.path.join(TOOLS, "tiny-remapper.jar"), client, out,
                        os.path.join(vdir, "intermediary.tiny"), "official", "intermediary"] + libs,
                       check=True, stdout=subprocess.DEVNULL)
    json.dump({"libs": libs, "fabric": fab, "assetIndex": vjson["assetIndex"],
               "mainClass": prof["mainClass"]}, open(os.path.join(vdir, "cp.json"), "w"), indent=1)
    return ver


if __name__ == "__main__":
    manifest = json.loads(urllib.request.urlopen(
        "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json", timeout=60).read())
    get("https://maven.fabricmc.net/net/fabricmc/tiny-remapper/0.11.2/tiny-remapper-0.11.2-fat.jar",
        os.path.join(TOOLS, "tiny-remapper.jar"))
    vers = sys.argv[1:] or list(YARN)
    with cf.ThreadPoolExecutor(3) as ex:
        for v in ex.map(lambda v: setup(v, manifest), vers):
            print("ok", v, flush=True)
