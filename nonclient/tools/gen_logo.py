#!/usr/bin/env python3
"""Logo NonClient i podtytul w 4x rozdzielczosci (ostre, czytelne)."""
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
S = "/tmp/claude-0/s/505476917136/scratchpad"
FONT = f"{S}/exe/j11/assets/pvphud/font/poppins.ttf"  # Poppins SemiBold (OFL, juz w modzie)
OUT = f"{S}/nc/res/assets/minecraft/textures/gui/title/"


def text_mask(txt, size, spacing=0):
    f = ImageFont.truetype(FONT, size)
    w = sum(f.getbbox(c)[2] for c in txt) + spacing * len(txt) + size
    im = Image.new("L", (int(w), int(size * 1.6)), 0)
    d = ImageDraw.Draw(im)
    x = size // 4
    for c in txt:
        d.text((x, 0), c, font=f, fill=255)
        x += f.getlength(c) + spacing
    return im.crop(im.getbbox())


def gradient(w, h, stops):
    xs = np.linspace(0, 1, w)
    out = np.zeros((h, w, 3))
    for i in range(len(stops) - 1):
        (p0, c0), (p1, c1) = stops[i], stops[i + 1]
        m = (xs >= p0) & (xs <= p1)
        t = ((xs[m] - p0) / (p1 - p0))[:, None]
        out[:, m] = np.array(c0) * (1 - t) + np.array(c1) * t
    return out


def compose(size, mask, pos, colors, glow=0.55):
    W, H = size
    canvas = Image.new("RGBA", size, (0, 0, 0, 0))
    full = Image.new("L", size, 0)
    full.paste(mask, pos)
    # ciemna poswiata pod spodem = kontrast na jasnym tle
    sh = full.filter(ImageFilter.GaussianBlur(W / 110))
    sh = sh.point(lambda v: int(min(255, v * glow)))
    canvas.paste(Image.new("RGBA", size, (5, 6, 14, 255)), (0, 0), sh)
    col = Image.fromarray(colors.round().clip(0, 255).astype(np.uint8), "RGB").convert("RGBA")
    layer = Image.new("RGBA", size, (0, 0, 0, 0))
    layer.paste(col, (0, 0), full)
    canvas.alpha_composite(layer)
    return canvas


# --- logo: 1024x256 (rysowane jako 256x44 z 256x64) -> tresc w y < 176
W, H = 1024, 256
m = text_mask("NonClient", 200)
tw, th = 812, 128
m = m.resize((tw, int(m.height * tw / m.width)), Image.LANCZOS)
if m.height > th:
    m = m.resize((int(m.width * th / m.height), th), Image.LANCZOS)
x0 = (W - m.width) // 2
y0 = 6
cols = gradient(W, H, [(0.0, (205, 192, 255)), (0.12, (215, 205, 254)), (0.5, (248, 248, 255)), (0.88, (150, 236, 252)), (1.0, (130, 230, 250))])
logo = compose((W, H), m, (x0, y0), cols)
# podkreslenie z gradientem fiolet -> cyjan
d = ImageDraw.Draw(logo)
uy = y0 + m.height + 10
ux0, ux1 = 300, 724
ug = gradient(ux1 - ux0, 1, [(0, (139, 92, 246)), (1, (34, 211, 238))])[0]
for i, c in enumerate(ug):
    d.line([(ux0 + i, uy), (ux0 + i, uy + 7)], fill=tuple(int(v) for v in c) + (255,))
logo.save(OUT + "minecraft.png", optimize=True)

# --- podtytul: 512x64 (rysowane jako 128x14 z 128x16) -> tresc w y < 56
W2, H2 = 512, 64
t = text_mask("NON-PREMIUM  •  PVP", 60, spacing=4)
t = t.resize((int(t.width * 30 / t.height), 30), Image.LANCZOS)
if t.width > 330:
    t = t.resize((330, int(t.height * 330 / t.width)), Image.LANCZOS)
tx, ty = (W2 - t.width) // 2, (56 - t.height) // 2
cols2 = np.ones((H2, W2, 3)) * np.array([236, 238, 246.0])
ed = compose((W2, H2), t, (tx, ty), cols2, glow=0.8)
d = ImageDraw.Draw(ed)
cy = ty + t.height // 2
d.rounded_rectangle([tx - 58, cy - 3, tx - 22, cy + 3], radius=3, fill=(139, 92, 246, 255))
d.rounded_rectangle([tx + t.width + 22, cy - 3, tx + t.width + 58, cy + 3], radius=3, fill=(34, 211, 238, 255))
ed.save(OUT + "edition.png", optimize=True)

# podglad
bg = Image.open(f"{S}/runs/pano_face.png").convert("RGBA").crop((0, 0, 1024, 320))
bg.alpha_composite(logo.crop((0, 0, 1024, 176)), (0, 0))
bg.alpha_composite(ed.resize((512, 64)).crop((0, 0, 512, 56)), (256, 148))
bg.save(f"{S}/runs/logo_new.png")
print("ok", m.size, t.size)
