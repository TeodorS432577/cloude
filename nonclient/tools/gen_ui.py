#!/usr/bin/env python3
"""Generuje: ikone optymalizacji (blyskawica) i przyciski menu z mniejszym zaokragleniem."""
import numpy as np
from PIL import Image, ImageDraw
R = "/tmp/claude-0/s/505476917136/scratchpad/nc/res/assets/"

# --- ikona: blyskawica 64x64, biala, wygladzona
S = 8
im = Image.new("L", (64 * S, 64 * S), 0)
d = ImageDraw.Draw(im)
pts = [(39, 4), (15, 36), (30, 36), (24, 60), (49, 27), (34, 27), (42, 4)]
d.polygon([(x * S, y * S) for x, y in pts], fill=255)
a = im.resize((64, 64), Image.LANCZOS)
icon = Image.merge("RGBA", (Image.new("L", (64, 64), 255),) * 3 + (a,))
icon.save(R + "pvphud/textures/gui/sprites/icon/optimization.png")

# --- przyciski 200x20, promien 3 (zamiast ~7)
W, H, RAD = 200, 20, 3.0
SS = 8
ys, xs = np.mgrid[0:H * SS, 0:W * SS]
px = (xs + 0.5) / SS
py = (ys + 0.5) / SS


def rr_mask(x0, y0, x1, y1, r):
    cx = np.clip(px, x0 + r, x1 - r)
    cy = np.clip(py, y0 + r, y1 - r)
    inside_box = (px >= x0) & (px <= x1) & (py >= y0) & (py <= y1)
    dist = np.hypot(px - cx, py - cy)
    return (inside_box & (dist <= r)).astype(float)


outer = rr_mask(1.0, 1.0, 199.0, 20.0, RAD)
inner = rr_mask(2.0, 2.0, 198.0, 19.0, RAD - 1.0)


def down(m):
    return m.reshape(H, SS, W, SS).mean(axis=(1, 3))


outer_c, inner_c = down(outer), down(inner)
border_c = np.clip(outer_c - inner_c, 0, 1)


def make(fill_rows, border_rgb, glow=None):
    img = np.zeros((H, W, 4))
    fill = np.zeros((H, W, 3))
    for y in range(H):
        fill[y, :] = fill_rows[min(max(y, 2), 18)]
    if glow:  # wewnetrzna poswiata (podswietlony przycisk)
        gx = np.minimum(np.arange(W) - 2, W - 3 - np.arange(W)).clip(0, None)
        gy = np.minimum(np.arange(H) - 2, H - 2 - np.arange(H)).clip(0, None)
        dmin = np.minimum(gy[:, None], gx[None, :])
        k = np.where(dmin == 0, 0.35, np.where(dmin == 1, 0.15, 0.0))[..., None]
        fill = fill * (1 - k) + np.array(glow) * k
    rgb = fill * inner_c[..., None] + np.array(border_rgb) * border_c[..., None]
    alpha = np.clip(inner_c + border_c, 0, 1)
    with np.errstate(invalid="ignore", divide="ignore"):
        rgb = np.where(alpha[..., None] > 0, rgb / alpha[..., None], 0)
    img[..., :3] = rgb
    img[..., 3] = alpha * 255
    return Image.fromarray(img.round().clip(0, 255).astype(np.uint8), "RGBA")


def rows(base, bottom):
    r = {y: base for y in range(2, 16)}
    r.update({16: bottom[0], 17: bottom[1], 18: bottom[2]})
    return r


widget = R + "minecraft/textures/gui/sprites/widget/"
make(rows((15, 23, 42), [(14, 21, 39), (11, 17, 30), (14, 21, 39)]), (59, 74, 104)).save(widget + "button.png")
make(rows((27, 36, 64), [(25, 33, 59), (22, 30, 54), (25, 33, 59)]), (139, 92, 246), glow=(34, 150, 200)).save(widget + "button_highlighted.png")
make(rows((11, 18, 32), [(10, 17, 30), (8, 13, 23), (10, 17, 30)]), (30, 41, 59)).save(widget + "button_disabled.png")
print("ok")
