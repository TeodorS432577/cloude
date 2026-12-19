#!/usr/bin/env python3
"""Ciemna panorama menu (6 scian kostki, bez szwow): granat/czern, mgławica fiolet+cyjan, gwiazdy.
Mapowanie scian zgodne z MC (sprawdzone na oryginalnej panoramie)."""
import sys
import numpy as np
from PIL import Image

N = int(sys.argv[1]) if len(sys.argv) > 1 else 1024
OUT = sys.argv[2] if len(sys.argv) > 2 else "/tmp/claude-0/s/505476917136/scratchpad/nc/res/assets/minecraft/textures/gui/title/background/"
rng = np.random.default_rng(1337)
DITHER = False

# --- szum Perlina 3D
perm = rng.permutation(256)
perm = np.concatenate([perm, perm])
grads = np.array([[1, 1, 0], [-1, 1, 0], [1, -1, 0], [-1, -1, 0], [1, 0, 1], [-1, 0, 1], [1, 0, -1], [-1, 0, -1],
                  [0, 1, 1], [0, -1, 1], [0, 1, -1], [0, -1, -1]], dtype=float)


def fade(t):
    return t * t * t * (t * (t * 6 - 15) + 10)


def perlin(x, y, z):
    xi, yi, zi = np.floor(x).astype(int) & 255, np.floor(y).astype(int) & 255, np.floor(z).astype(int) & 255
    xf, yf, zf = x - np.floor(x), y - np.floor(y), z - np.floor(z)
    u, v, w = fade(xf), fade(yf), fade(zf)

    def g(ix, iy, iz, dx, dy, dz):
        h = perm[perm[perm[ix] + iy] + iz] % 12
        gr = grads[h]
        return gr[..., 0] * dx + gr[..., 1] * dy + gr[..., 2] * dz

    x1, y1, z1 = (xi + 1) & 255, (yi + 1) & 255, (zi + 1) & 255
    n000 = g(xi, yi, zi, xf, yf, zf)
    n100 = g(x1, yi, zi, xf - 1, yf, zf)
    n010 = g(xi, y1, zi, xf, yf - 1, zf)
    n110 = g(x1, y1, zi, xf - 1, yf - 1, zf)
    n001 = g(xi, yi, z1, xf, yf, zf - 1)
    n101 = g(x1, yi, z1, xf - 1, yf, zf - 1)
    n011 = g(xi, y1, z1, xf, yf - 1, zf - 1)
    n111 = g(x1, y1, z1, xf - 1, yf - 1, zf - 1)
    a = n000 + u * (n100 - n000)
    b = n010 + u * (n110 - n010)
    c = n001 + u * (n101 - n001)
    d = n011 + u * (n111 - n011)
    return (a + v * (b - a)) + w * ((c + v * (d - c)) - (a + v * (b - a)))


def fbm(d, freq, octaves, offset):
    s, amp, norm = 0.0, 1.0, 0.0
    for o in range(octaves):
        f = freq * (2.0 ** o)
        s = s + amp * perlin(d[..., 0] * f + offset[0], d[..., 1] * f + offset[1], d[..., 2] * f + offset[2])
        norm += amp
        amp *= 0.5
    return s / norm


# --- kierunki dla scian (u w prawo, v w dol, zakres -1..1)
c = (np.arange(N) + 0.5) / N * 2 - 1
U, V = np.meshgrid(c, c)
one = np.ones_like(U)
FACES = [
    np.stack([U, -V, -one], -1),   # 0
    np.stack([one, -V, U], -1),    # 1
    np.stack([-U, -V, one], -1),   # 2
    np.stack([-one, -V, -U], -1),  # 3
    np.stack([U, one, -V], -1),    # 4 gora
    np.stack([U, -one, V], -1),    # 5 dol
]

# --- gwiazdy (wspolne dla wszystkich scian)
NS = 2600
sd = rng.normal(size=(NS, 3))
sd /= np.linalg.norm(sd, axis=1, keepdims=True)
sb = rng.pareto(2.2, NS) * 0.35 + 0.25          # jasnosc
sb = np.minimum(sb, 3.0)
tint = rng.choice([0, 1, 2], NS, p=[0.7, 0.2, 0.1])
star_rgb = np.array([[1.0, 1.0, 1.0], [0.75, 0.85, 1.0], [1.0, 0.85, 0.75]])[tint]


def stars_on_face(fi, img):
    for k in range(NS):
        dvec = sd[k]
        # wspolrzedne (u, v) na scianie fi: rozwiaz dir = t * face(u, v)
        x, y, z = dvec
        if fi == 0 and z < 0: t = -z; u, v = x / t, -y / t
        elif fi == 1 and x > 0: t = x; u, v = z / t, -y / t
        elif fi == 2 and z > 0: t = z; u, v = -x / t, -y / t
        elif fi == 3 and x < 0: t = -x; u, v = -z / t, -y / t
        elif fi == 4 and y > 0: t = y; u, v = x / t, -z / t
        elif fi == 5 and y < 0: t = -y; u, v = x / t, z / t
        else: continue
        if abs(u) > 1.02 or abs(v) > 1.02:
            continue
        cx, cy = (u + 1) / 2 * N - 0.5, (v + 1) / 2 * N - 0.5
        b = sb[k]
        sig = 0.55 + 0.35 * min(b, 2.0)
        r = int(np.ceil(sig * 3 + (6 if b > 1.6 else 0)))
        x0, x1 = max(0, int(cx) - r), min(N, int(cx) + r + 2)
        y0, y1 = max(0, int(cy) - r), min(N, int(cy) + r + 2)
        if x0 >= x1 or y0 >= y1:
            continue
        yy, xx = np.mgrid[y0:y1, x0:x1]
        d2 = (xx - cx) ** 2 + (yy - cy) ** 2
        val = b * np.exp(-d2 / (2 * sig * sig))
        if b > 1.6:  # poswiata najjasniejszych
            val = val + 0.10 * b * np.exp(-np.sqrt(d2) / 3.0)
        img[y0:y1, x0:x1] += val[..., None] * star_rgb[k] * 255


for fi, D in enumerate(FACES):
    d = D / np.linalg.norm(D, axis=-1, keepdims=True)
    h = d[..., 1]  # wysokosc: 1 = zenit, -1 = nadir
    # tlo: granat przy horyzoncie, czern u gory i na dole
    base_top = np.array([5, 6, 14.0])
    base_hor = np.array([12, 14, 30.0])
    base_bot = np.array([3, 4, 9.0])
    t_up = np.clip(h, 0, 1)[..., None]
    t_dn = np.clip(-h, 0, 1)[..., None]
    col = base_hor * (1 - t_up) + base_top * t_up
    col = col * (1 - t_dn) + base_bot * t_dn
    # mgławice
    n1 = fbm(d, 1.6, 6, (11.3, 4.1, 7.7))
    n2 = fbm(d, 2.1, 6, (2.9, 13.7, 5.3))
    band = np.exp(-(h - 0.18) ** 2 / 0.35)  # najwiecej nad horyzontem
    m1 = np.clip((n1 + 0.05) * 2.4, 0, 1) ** 2.2 * band
    m2 = np.clip((n2 - 0.02) * 2.6, 0, 1) ** 2.4 * band
    purple = np.array([124, 58, 237.0])
    cyan = np.array([6, 182, 212.0])
    col = col + purple * (0.32 * m1)[..., None] + cyan * (0.21 * m2)[..., None]
    # delikatny pył
    dust = fbm(d, 7.0, 3, (5.5, 1.5, 9.5))
    col = col * (1 + 0.12 * dust[..., None])
    stars_on_face(fi, col)
    # lekki dithering zapobiega pasmom
    col = col + (rng.uniform(-0.6, 0.6, col.shape) if DITHER else 0)
    Image.fromarray(col.round().clip(0, 255).astype(np.uint8), "RGB").save(f"{OUT}panorama_{fi}.png", optimize=True)
    print("sciana", fi)
