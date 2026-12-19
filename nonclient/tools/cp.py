#!/usr/bin/env python3
"""Wypisuje classpath kompilacji dla wersji: cp.py <ver> [dodatkowe...]"""
import json, os, sys, zipfile, glob
ROOT = "/tmp/claude-0/s/505476917136/scratchpad/mc"
v = sys.argv[1]
cp = json.load(open(f"{ROOT}/{v}/cp.json"))
nested = f"{ROOT}/{v}/nested"
if not os.path.isdir(nested):
    os.makedirs(nested)
    jar = f"/tmp/claude-0/s/505476917136/scratchpad/exe/res/NonClient.Mod.{v}.jar"
    if os.path.exists(jar):
        with zipfile.ZipFile(jar) as z:
            for n in z.namelist():
                if n.startswith("META-INF/jars/") and n.endswith(".jar"):
                    open(os.path.join(nested, os.path.basename(n)), "wb").write(z.read(n))
    loader = next(p for p in cp["fabric"] if "fabric-loader" in p)
    with zipfile.ZipFile(loader) as z:
        for n in z.namelist():
            if n.startswith("META-INF/jars/") and n.endswith(".jar"):
                open(os.path.join(nested, os.path.basename(n)), "wb").write(z.read(n))
parts = [f"{ROOT}/{v}/client-intermediary.jar"] + cp["libs"] + cp["fabric"] + sorted(glob.glob(nested + "/*.jar")) + sys.argv[2:]
print(":".join(p for p in parts if "/intermediary/" not in p or p.endswith(".jar")))
