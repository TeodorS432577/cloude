#!/usr/bin/env python3
"""Generuje swiat serwerem dedykowanym: mkworld.py <ver> <katalog_docelowy_swiata>"""
import json, os, subprocess, sys, time, urllib.request, shutil
ROOT = "/tmp/claude-0/s/505476917136/scratchpad/mc"
v, dest = sys.argv[1], sys.argv[2]
vj = json.load(open(f"{ROOT}/{v}/version.json"))
srv = f"{ROOT}/{v}/server.jar"
if not os.path.exists(srv):
    urllib.request.urlretrieve(vj["downloads"]["server"]["url"], srv)
wd = f"{ROOT}/{v}/srv"
shutil.rmtree(wd, ignore_errors=True)
os.makedirs(wd)
open(f"{wd}/eula.txt", "w").write("eula=true\n")
open(f"{wd}/server.properties", "w").write("online-mode=false\nlevel-seed=12345\nspawn-protection=0\ngamemode=creative\ndifficulty=easy\nsimulation-distance=6\nview-distance=6\n")
p = subprocess.Popen(["java", "-Xmx2G", "-jar", srv, "--nogui"], cwd=wd, stdin=subprocess.PIPE,
                     stdout=open(f"{wd}/out.log", "w"), stderr=subprocess.STDOUT, text=True)
t = time.time()
while time.time() - t < 400:
    time.sleep(3)
    if "Done (" in open(f"{wd}/out.log").read():
        break
p.stdin.write("time set night\nsummon zombie ~5 ~ ~5\nsummon zombie ~-60 ~ ~-60\nstop\n"); p.stdin.flush()
p.wait(120)
shutil.rmtree(dest, ignore_errors=True)
shutil.copytree(f"{wd}/world", dest)
print("swiat gotowy", time.time() - t)
