#!/usr/bin/env python3
"""Uruchamia kazda wersje z nowym jarem: audyt mixinow + zrzuty menu. Wynik w runs/all/<v>/"""
import os, subprocess, sys, json, concurrent.futures as cf, shutil, re
S = "/tmp/claude-0/s/505476917136/scratchpad"
VERS = sys.argv[1:] or ["1.21", "1.21.1", "1.21.2", "1.21.3", "1.21.4", "1.21.5", "1.21.6", "1.21.7", "1.21.8", "1.21.9", "1.21.10", "1.21.11"]
SEQ = "60:audit,30:shot,1:mods,30:shot,1:settings=optimization,30:shot,5:quit"


def run(v):
    g = f"{S}/runs/all/{v}"
    shutil.rmtree(f"{g}/screenshots", ignore_errors=True)
    os.makedirs(g, exist_ok=True)
    shutil.copy(f"{S}/runs/base11/options.txt", f"{g}/options.txt")
    env = dict(os.environ, MC_JVM=f"-Dnctest={SEQ}")
    subprocess.run(["python3", "-I", f"{S}/tools/run_mc.py", v, g, "300", "0",
                    f"{S}/out/NonClient.Mod.{v}.jar", f"{S}/testmod/nctest.jar"], env=env,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    log = open(f"{g}/run.log", errors="replace").read()
    audit = "NCTEST audit ok" in log
    shots = len(os.listdir(f"{g}/screenshots")) if os.path.isdir(f"{g}/screenshots") else 0
    errs = [l for l in log.splitlines() if re.search(r"InvalidInjection|MixinApplyError|InjectionError|Mixin.*failed|NCTEST ERROR|Crash|Exception in|pvphud.*ERROR", l)]
    return v, audit, shots, errs[:5]


with cf.ThreadPoolExecutor(2) as ex:
    for v, audit, shots, errs in ex.map(run, VERS):
        print(f"{v}: audyt={'OK' if audit else 'BRAK'} zrzuty={shots}", *errs, sep="\n   " if errs else "", flush=True)
