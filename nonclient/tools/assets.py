#!/usr/bin/env python3
"""Pobiera wszystkie obiekty assetow oprocz dzwiekow (.ogg) dla podanych indeksow."""
import json, os, sys, glob, urllib.request, concurrent.futures as cf
A = "/tmp/claude-0/s/505476917136/scratchpad/mc/assets"
todo = {}
for idx in glob.glob(A + "/indexes/*.json"):
    for k, o in json.load(open(idx))["objects"].items():
        if not k.endswith(".ogg"):
            todo[o["hash"]] = (k, o["size"])
print(len(todo), "obiektow,", sum(s for _, s in todo.values()) // 1024 // 1024, "MB")
def get(h):
    d = f"{A}/objects/{h[:2]}/{h}"
    if os.path.exists(d): return
    os.makedirs(os.path.dirname(d), exist_ok=True)
    urllib.request.urlretrieve(f"https://resources.download.minecraft.net/{h[:2]}/{h}", d)
with cf.ThreadPoolExecutor(16) as ex:
    list(ex.map(get, todo))
print("ok")
