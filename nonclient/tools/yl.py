#!/usr/bin/env python3
"""Szukanie w yarn (intermediary -> named). uzycie: yl.py <wersja|all> <regex> [c|m|f]"""
import re, sys, pickle, os

ROOT = "/tmp/claude-0/s/505476917136/scratchpad/mc"
VERS = ["1.21", "1.21.1", "1.21.2", "1.21.3", "1.21.4", "1.21.5", "1.21.6", "1.21.7", "1.21.8",
        "1.21.9", "1.21.10", "1.21.11"]


def load(ver):
    cache = os.path.join(ROOT, ver, "yarn.pkl")
    if os.path.exists(cache):
        return pickle.load(open(cache, "rb"))
    entries = []  # (kind, owner_inter, owner_named, inter, named, desc)
    cls = None
    for line in open(os.path.join(ROOT, ver, "yarn.tiny"), encoding="utf-8"):
        parts = line.rstrip("\n").split("\t")
        if parts[0] == "c":
            cls = (parts[1], parts[2])
            entries.append(("c", "", "", parts[1], parts[2], ""))
        elif len(parts) >= 5 and parts[0] == "" and parts[1] in ("m", "f"):
            entries.append((parts[1], cls[0], cls[1], parts[3], parts[4], parts[2]))
    pickle.dump(entries, open(cache, "wb"))
    return entries


def main():
    ver, pat = sys.argv[1], re.compile(sys.argv[2])
    kinds = sys.argv[3] if len(sys.argv) > 3 else "cmf"
    vers = VERS if ver == "all" else [ver]
    for v in vers:
        for k, oi, on, i, n, d in load(v):
            if k in kinds and (pat.search(n if k == "c" else on.split("/")[-1] + "." + n)):
                if k == "c":
                    print(f"{v}\tc {i} = {n}")
                else:
                    print(f"{v}\t{k} {oi.split('/')[-1]}.{i}{d if k == 'm' else ' ' + d} = {on.split('/')[-1]}.{n}")


main()
