#!/usr/bin/env python3
"""Uruchamia MC <wersja> z Fabric i podanymi modami pod Xvfb, robi zrzuty ekranu.
uzycie: run_mc.py <ver> <gamedir> <czas_s> <zrzut_co_s> <mod.jar> [mod2.jar ...]"""
import json, os, shutil, subprocess, sys, time, urllib.request

ROOT = "/tmp/claude-0/s/505476917136/scratchpad/mc"
ver, gamedir, total, every = sys.argv[1], sys.argv[2], int(sys.argv[3]), int(sys.argv[4])
mods = sys.argv[5:]
vdir = os.path.join(ROOT, ver)
cp = json.load(open(os.path.join(vdir, "cp.json")))
assets = os.path.join(ROOT, "assets")
idx = cp["assetIndex"]
idx_path = os.path.join(assets, "indexes", idx["id"] + ".json")
if not os.path.exists(idx_path):
    os.makedirs(os.path.dirname(idx_path), exist_ok=True)
    urllib.request.urlretrieve(idx["url"], idx_path)
objects = json.load(open(idx_path))["objects"]
for key in ("minecraft/lang/pl_pl.json",):
    h = objects[key]["hash"]
    dest = os.path.join(assets, "objects", h[:2], h)
    if not os.path.exists(dest):
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        urllib.request.urlretrieve(f"https://resources.download.minecraft.net/{h[:2]}/{h}", dest)

os.makedirs(os.path.join(gamedir, "mods"), exist_ok=True)
for f in os.listdir(os.path.join(gamedir, "mods")):
    os.remove(os.path.join(gamedir, "mods", f))
for m in mods:
    shutil.copy(m, os.path.join(gamedir, "mods"))
opts = os.path.join(gamedir, "options.txt")
if not os.path.exists(opts):
    open(opts, "w").write("lang:pl_pl\nguiScale:0\nonboardAccessibility:false\ntutorialStep:none\n"
                          "skipMultiplayerWarning:true\njoinedFirstServer:true\nsoundCategory_master:0.0\n"
                          "fullscreen:false\nmaxFps:30\n")
shots = os.path.join(gamedir, "shots")
os.makedirs(shots, exist_ok=True)

def art(p):
    parts = p.split("/libraries/")[1].split("/")
    return "/".join(parts[:-2])  # grupa/artefakt bez wersji
fab_arts = {art(p) for p in cp["fabric"]}
libs = [p for p in cp["libs"] if art(p) not in fab_arts]
classpath = ":".join(cp["fabric"] + libs + [os.path.join(vdir, "client.jar")])
display = ":%d" % (90 + (abs(hash(gamedir)) % 50))
xvfb = subprocess.Popen(["Xvfb", display, "-screen", "0", "1920x1080x24", "-nolisten", "tcp"],
                        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
time.sleep(1.5)
env = dict(os.environ, DISPLAY=display, LIBGL_ALWAYS_SOFTWARE="1", MESA_GL_VERSION_OVERRIDE="4.5",
           GALLIUM_DRIVER="llvmpipe")
extra = os.environ.get("MC_JVM", "").split()
log = open(os.path.join(gamedir, "run.log"), "w")
game = subprocess.Popen(["java", "-Xmx3G", "-Dfabric.development=false"] + extra + ["-cp", classpath,
                         cp["mainClass"], "--username", "Teodor", "--version", ver,
                         "--gameDir", gamedir, "--assetsDir", assets, "--assetIndex", idx["id"],
                         "--accessToken", "0", "--userType", "legacy", "--versionType", "release",
                         "--width", "1920", "--height", "1017"] + os.environ.get("MC_ARGS", "").split(),
                        cwd=gamedir, env=env, stdout=log, stderr=subprocess.STDOUT)
start = time.time()
n = 0
try:
    last = start
    while time.time() - start < total:
        time.sleep(1)
        if game.poll() is not None:
            print("gra zakonczona, kod", game.returncode)
            break
        if every <= 0 or time.time() - last < every:
            continue
        last = time.time()
        n += 1
        subprocess.run(["import", "-display", display, "-window", "root",
                        os.path.join(shots, "s%02d.png" % n)], env=env)
finally:
    if game.poll() is None:
        game.terminate()
        try:
            game.wait(15)
        except Exception:
            game.kill()
    xvfb.terminate()
print("zrzuty:", n)
