#!/usr/bin/env python3
"""Buduje NonClient.Mod.<ver>.jar dla wersji spoza oryginalu (np. 1.20.x) w calosci ze zrodel.
uzycie: build_port.py <port_dir> <fabric_api_jar> <java_release> <grupy_compat_po_przecinku> <wersje...>"""
import os, sys, shutil, subprocess, zipfile, json, glob

S = "/tmp/claude-0/s/505476917136/scratchpad"
MODULES = ["fabric-api-base", "fabric-key-binding-api-v1", "fabric-lifecycle-events-v1", "fabric-rendering-v1",
           "fabric-resource-loader-v0", "fabric-transitive-access-wideners-v1"]


def build(v, port, fapi, release, groups, only_compile=False):
    b = f"{S}/build/{v}"
    shutil.rmtree(b, ignore_errors=True)
    jar_dir, cls, nested = f"{b}/jar", f"{b}/classes", f"{b}/nested"
    for d in (jar_dir, cls, nested):
        os.makedirs(d)
    with zipfile.ZipFile(f"{S}/exe/res/NonClient.Mod.1.21.jar") as z:
        for n in z.namelist():
            if n.startswith("pl/") or n.startswith("META-INF/jars/"):
                continue
            z.extract(n, jar_dir)
    # Fabric API dla tej wersji: wyciagnij potrzebne moduly
    jars = []
    with zipfile.ZipFile(fapi) as z:
        for n in z.namelist():
            base = os.path.basename(n)
            if n.startswith("META-INF/jars/") and any(base.startswith(m + "-") and base[len(m) + 1].isdigit() for m in MODULES):
                os.makedirs(f"{jar_dir}/META-INF/jars", exist_ok=True)
                open(f"{jar_dir}/META-INF/jars/{base}", "wb").write(z.read(n))
                open(f"{nested}/{base}", "wb").write(z.read(n))
                jars.append(base)
    srcs = glob.glob(f"{S}/nc/src/**/*.java", recursive=True) + glob.glob(f"{port}/**/*.java", recursive=True)
    for g in groups:
        srcs += glob.glob(f"{S}/nc/compat/{g}/**/*.java", recursive=True)
    cp = subprocess.run(["python3", "-I", f"{S}/tools/cp.py", v], capture_output=True, text=True).stdout.strip()
    # cp.py dokleja nested z oryginalnego jara 1.21 - podmien na moduly tej wersji
    cp = ":".join(p for p in cp.split(":") if "/nested/" not in p or "mixinextras" in p) + ":" + ":".join(f"{nested}/{j}" for j in jars)
    r = subprocess.run(["javac", "-nowarn", "-encoding", "UTF-8", "--release", str(release), "-proc:none", "-cp", cp,
                        "-d", cls] + srcs, capture_output=True, text=True)
    err = "\n".join(l for l in (r.stdout + r.stderr).splitlines() if not l.startswith(("Picked up", "Note:")))
    if r.returncode != 0:
        print(f"[{v}] BLAD KOMPILACJI\n{err}")
        return False
    if only_compile:
        print(f"[{v}] kompilacja ok")
        return True
    shutil.copytree(cls, jar_dir, dirs_exist_ok=True)
    shutil.copytree(f"{S}/nc/res", jar_dir, dirs_exist_ok=True)
    mixins = sorted(os.path.basename(p)[:-5] for p in glob.glob(f"{port}/pl/pvphud/compat/mixin/*.java"))
    for g in groups:
        mixins += sorted(os.path.basename(p)[:-5] for p in glob.glob(f"{S}/nc/compat/{g}/pl/pvphud/compat/mixin/*.java"))
    json.dump({"required": True, "package": "pl.pvphud.compat.mixin", "compatibilityLevel": f"JAVA_{release}",
               "client": mixins, "injectors": {"defaultRequire": 1}}, open(f"{jar_dir}/pvphud.mixins.json", "w"), indent=2)
    fm = json.load(open(f"{jar_dir}/fabric.mod.json"))
    fm["version"] = "2.1.0"
    fm["depends"] = {"fabricloader": ">=0.15.0", "minecraft": v, "java": f">={release}"}
    fm["jars"] = [{"file": f"META-INF/jars/{j}"} for j in sorted(jars)]
    json.dump(fm, open(f"{jar_dir}/fabric.mod.json", "w"), indent=4, ensure_ascii=False)
    out = f"{S}/out/NonClient.Mod.{v}.jar"
    if os.path.exists(out):
        os.remove(out)
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        z.write(f"{jar_dir}/META-INF/MANIFEST.MF", "META-INF/MANIFEST.MF")
        for root, _, files in os.walk(jar_dir):
            for f in sorted(files):
                full = os.path.join(root, f)
                rel = os.path.relpath(full, jar_dir)
                if rel != "META-INF/MANIFEST.MF":
                    z.write(full, rel)
    print(f"[{v}] ok {os.path.getsize(out)//1024} KB, mixiny: {len(mixins)}, fabric-api: {len(jars)}")
    return True


if __name__ == "__main__":
    port, fapi, release, groups = sys.argv[1], sys.argv[2], int(sys.argv[3]), [g for g in sys.argv[4].split(",") if g]
    only = os.environ.get("ONLY_COMPILE") == "1"
    ok = all([build(v, port, fapi, release, groups, only) for v in sys.argv[5:]])
    sys.exit(0 if ok else 1)
