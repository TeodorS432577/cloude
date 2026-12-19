#!/usr/bin/env python3
"""Buduje NonClient.Mod.<ver>.jar: kod wspolny z nc/src + compat z oryginalu + nowe compat z nc/compat/<grupa>.
uzycie: build.py [wersje...]"""
import os, sys, shutil, subprocess, zipfile, json, glob

S = "/tmp/claude-0/s/505476917136/scratchpad"
VERS = ["1.21", "1.21.1", "1.21.2", "1.21.3", "1.21.4", "1.21.5", "1.21.6", "1.21.7", "1.21.8",
        "1.21.9", "1.21.10", "1.21.11"]


def groups(v):
    """grupy kodu compat dla wersji (nc/compat/<grupa>/...)"""
    i = VERS.index(v)
    g = ["all"]
    g.append("fps_old" if i <= 1 else "fps_new")
    g.append("text_int" if i <= 5 else "text_void")
    return g


def build(v):
    b = f"{S}/build/{v}"
    shutil.rmtree(b, ignore_errors=True)
    jar_dir, compat_cp, cls = f"{b}/jar", f"{b}/compat-cp", f"{b}/classes"
    for d in (jar_dir, compat_cp, cls):
        os.makedirs(d)
    with zipfile.ZipFile(f"{S}/exe/res/NonClient.Mod.{v}.jar") as z:
        z.extractall(jar_dir)
    # oryginalne compat -> classpath; usun stary kod wspolny z jara
    for p in glob.glob(f"{jar_dir}/pl/**/*.class", recursive=True):
        rel = os.path.relpath(p, jar_dir)
        if rel.startswith("pl/pvphud/compat/") or rel.startswith("pl/pvphud/modules/MinimapModule"):
            os.makedirs(os.path.dirname(f"{compat_cp}/{rel}"), exist_ok=True)
            shutil.copy(p, f"{compat_cp}/{rel}")
        else:
            os.remove(p)
    srcs = glob.glob(f"{S}/nc/src/**/*.java", recursive=True)
    for g in groups(v):
        srcs += glob.glob(f"{S}/nc/compat/{g}/**/*.java", recursive=True)
    cp = subprocess.run(["python3", "-I", f"{S}/tools/cp.py", v, compat_cp], capture_output=True, text=True).stdout.strip()
    r = subprocess.run(["javac", "-nowarn", "-encoding", "UTF-8", "--release", "21", "-proc:none", "-cp", cp,
                        "-d", cls] + srcs, capture_output=True, text=True)
    err = "\n".join(l for l in (r.stdout + r.stderr).splitlines() if not l.startswith(("Picked up", "Note:")))
    if r.returncode != 0:
        print(f"[{v}] BLAD KOMPILACJI\n{err}")
        return False
    shutil.copytree(cls, jar_dir, dirs_exist_ok=True)
    # zasoby: nc/res nadpisuje
    if os.path.isdir(f"{S}/nc/res"):
        shutil.copytree(f"{S}/nc/res", jar_dir, dirs_exist_ok=True)
    # mixiny: dopisz nowe klasy mixin z grup
    mj = json.load(open(f"{jar_dir}/pvphud.mixins.json"))
    for g in groups(v):
        for p in glob.glob(f"{S}/nc/compat/{g}/pl/pvphud/compat/mixin/*.java"):
            n = os.path.basename(p)[:-5]
            if n not in mj["client"]:
                mj["client"].append(n)
    json.dump(mj, open(f"{jar_dir}/pvphud.mixins.json", "w"), indent=2)
    fm = json.load(open(f"{jar_dir}/fabric.mod.json"))
    fm["version"] = "2.1.0"
    json.dump(fm, open(f"{jar_dir}/fabric.mod.json", "w"), indent=4, ensure_ascii=False)
    out = f"{S}/out/NonClient.Mod.{v}.jar"
    os.makedirs(os.path.dirname(out), exist_ok=True)
    if os.path.exists(out):
        os.remove(out)
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        # MANIFEST najpierw
        z.write(f"{jar_dir}/META-INF/MANIFEST.MF", "META-INF/MANIFEST.MF")
        for root, _, files in os.walk(jar_dir):
            for f in sorted(files):
                full = os.path.join(root, f)
                rel = os.path.relpath(full, jar_dir)
                if rel == "META-INF/MANIFEST.MF":
                    continue
                z.write(full, rel)
    print(f"[{v}] ok {os.path.getsize(out)//1024} KB" + (f"\n{err}" if err.strip() else ""))
    return True


if __name__ == "__main__":
    vs = sys.argv[1:] or VERS
    ok = all([build(v) for v in vs])
    sys.exit(0 if ok else 1)
