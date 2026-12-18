"""Generuje białe ikony modułów (64x64 PNG) do assets/pvphud/textures/gui/sprites/icon/.
Uruchom: python3 tools/make_icons.py  (wymaga Pillow)."""
import math
import os
from PIL import Image, ImageDraw

S = 256          # rysujemy w dużej rozdzielczości i zmniejszamy (wygładzenie)
OUT = 64
W = 20           # grubość linii
WHITE = (255, 255, 255, 255)
CLEAR = (0, 0, 0, 0)
DIR = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "nonclient",
                   "textures", "gui", "sprites", "icon")


def canvas():
    img = Image.new("RGBA", (S, S), CLEAR)
    return img, ImageDraw.Draw(img)


def line(d, pts, w=W):
    d.line(pts, fill=WHITE, width=w, joint="curve")
    for p in (pts[0], pts[-1]):
        d.ellipse([p[0] - w / 2, p[1] - w / 2, p[0] + w / 2, p[1] + w / 2], fill=WHITE)


def ring(d, cx, cy, r, w=W):
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=WHITE, width=w)


def disc(d, cx, cy, r, fill=WHITE):
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=fill)


def fps():
    img, d = canvas()
    d.arc([28, 48, 228, 248], 180, 360, fill=WHITE, width=W + 4)
    for a in range(180, 361, 30):
        r1, r2 = 100, 76
        x1, y1 = 128 + r1 * math.cos(math.radians(a)), 148 + r1 * math.sin(math.radians(a))
        x2, y2 = 128 + r2 * math.cos(math.radians(a)), 148 + r2 * math.sin(math.radians(a))
        line(d, [(x1, y1), (x2, y2)], 10)
    line(d, [(128, 148), (182, 92)], 16)
    disc(d, 128, 148, 20)
    return img


def cps():
    img, d = canvas()
    d.rounded_rectangle([66, 28, 190, 228], radius=62, outline=WHITE, width=W)
    line(d, [(70, 104), (186, 104)], 14)
    line(d, [(128, 34), (128, 104)], 14)
    return img


def ping():
    img, d = canvas()
    for i, h in enumerate([50, 90, 130, 170]):
        x = 40 + i * 50
        d.rounded_rectangle([x, 210 - h, x + 32, 210], radius=8, fill=WHITE)
    return img


def coords():
    img, d = canvas()
    ring(d, 128, 128, 100, 16)
    d.polygon([(128, 46), (156, 128), (128, 210), (100, 128)], fill=WHITE)
    d.polygon([(128, 128), (156, 128), (128, 210), (100, 128)], fill=CLEAR)
    d.polygon([(128, 140), (146, 128 + 4), (128, 196), (110, 132)], outline=WHITE, width=8)
    disc(d, 128, 128, 10)
    return img


def minimap():
    img, d = canvas()
    pts = [(30, 66), (96, 40), (160, 66), (226, 40), (226, 190), (160, 216), (96, 190), (30, 216)]
    d.polygon(pts, outline=WHITE, width=W)
    line(d, [(96, 46), (96, 186)], 14)
    line(d, [(160, 70), (160, 210)], 14)
    return img


def waypoints():
    img, d = canvas()
    disc(d, 128, 100, 74)
    d.polygon([(64, 132), (192, 132), (128, 236)], fill=WHITE)
    disc(d, 128, 100, 30, CLEAR)
    return img


def armor():
    img, d = canvas()
    pts = [(56, 40), (100, 40), (114, 70), (142, 70), (156, 40), (200, 40), (232, 96), (196, 116),
           (196, 220), (60, 220), (60, 116), (24, 96)]
    d.polygon(pts, fill=WHITE)
    line(d, [(128, 92), (128, 200)], 10)
    d.line([(128, 92), (128, 200)], fill=CLEAR, width=10)
    return img


def potions():
    img, d = canvas()
    disc(d, 128, 160, 76)
    d.rectangle([100, 40, 156, 110], fill=WHITE)
    d.rounded_rectangle([86, 24, 170, 50], radius=8, fill=WHITE)
    disc(d, 128, 160, 54, CLEAR)
    d.rectangle([116, 50, 140, 112], fill=CLEAR)
    d.chord([74, 106, 182, 214], 20, 160, fill=WHITE)
    return img


def clock():
    img, d = canvas()
    ring(d, 128, 128, 98)
    line(d, [(128, 128), (128, 66)], 18)
    line(d, [(128, 128), (172, 150)], 18)
    disc(d, 128, 128, 14)
    return img


def speed():
    img, d = canvas()
    line(d, [(56, 52), (128, 128), (56, 204)], W + 4)
    line(d, [(128, 52), (200, 128), (128, 204)], W + 4)
    return img


def server():
    img, d = canvas()
    for y in (36, 104, 172):
        d.rounded_rectangle([40, y, 216, y + 52], radius=12, outline=WHITE, width=16)
        disc(d, 76, y + 26, 10)
        line(d, [(110, y + 26), (180, y + 26)], 10)
    return img


def keystrokes():
    img, d = canvas()
    d.rounded_rectangle([18, 62, 238, 198], radius=22, outline=WHITE, width=16)
    for row, y in enumerate((88, 124)):
        for i in range(5 - row):
            x = 44 + row * 16 + i * 38
            d.rounded_rectangle([x, y, x + 24, y + 22], radius=5, fill=WHITE)
    d.rounded_rectangle([72, 158, 184, 176], radius=6, fill=WHITE)
    return img


def toggle_sprint():
    img, d = canvas()
    disc(d, 158, 42, 24)
    line(d, [(146, 76), (118, 148)], W + 2)                  # tułów
    line(d, [(118, 148), (162, 186), (150, 236)], W)          # noga przednia
    line(d, [(118, 148), (84, 182), (40, 182)], W)            # noga tylna
    line(d, [(142, 88), (184, 116), (214, 100)], W - 2)       # ręka
    line(d, [(140, 90), (98, 96), (72, 128)], W - 2)          # ręka
    for y in (110, 140, 170):
        line(d, [(24, y - 60 + 40), (60, y - 60 + 40)], 10)
    return img


def combo():
    img, d = canvas()
    for flip in (False, True):
        a, b = ((52, 52), (196, 196)) if not flip else ((204, 52), (60, 196))
        line(d, [a, b], W)
        cx, cy = (166, 166) if not flip else (90, 166)
        line(d, [(cx - 28, cy + 28), (cx + 28, cy - 28)] if not flip else [(cx - 28, cy - 28), (cx + 28, cy + 28)], W)
    return img


def reach():
    img, d = canvas()
    line(d, [(40, 128), (216, 128)], W)
    line(d, [(80, 88), (40, 128), (80, 168)], W)
    line(d, [(176, 88), (216, 128), (176, 168)], W)
    line(d, [(20, 60), (20, 196)], 14)
    line(d, [(236, 60), (236, 196)], 14)
    return img


def item_counter():
    img, d = canvas()
    d.ellipse([40, 76, 136, 220], fill=WHITE)
    d.ellipse([120, 76, 216, 220], fill=WHITE)
    line(d, [(128, 84), (136, 40)], 16)
    d.ellipse([140, 30, 200, 66], fill=WHITE)
    return img


def zoom():
    img, d = canvas()
    ring(d, 108, 108, 72)
    line(d, [(160, 160), (222, 222)], W + 10)
    line(d, [(108, 78), (108, 138)], 16)
    line(d, [(78, 108), (138, 108)], 16)
    return img


def crosshair():
    img, d = canvas()
    ring(d, 128, 128, 84, 16)
    for a, b in [((128, 20), (128, 92)), ((128, 164), (128, 236)), ((20, 128), (92, 128)), ((164, 128), (236, 128))]:
        line(d, [a, b], 18)
    disc(d, 128, 128, 12)
    return img


def fullbright():
    img, d = canvas()
    disc(d, 128, 128, 52)
    for k in range(8):
        a = math.radians(k * 45)
        line(d, [(128 + 78 * math.cos(a), 128 + 78 * math.sin(a)), (128 + 108 * math.cos(a), 128 + 108 * math.sin(a))], 18)
    return img


def low_fire():
    img, d = canvas()
    pts = [(128, 20), (170, 80), (196, 130), (196, 170)]
    outer = [(128, 20), (160, 70), (196, 118), (206, 160), (190, 206), (150, 236), (106, 236), (66, 206), (50, 160),
             (62, 112), (88, 132), (92, 86)]
    d.polygon(outer, fill=WHITE)
    inner = [(128, 116), (152, 156), (160, 190), (144, 222), (112, 222), (96, 190), (104, 156)]
    d.polygon(inner, fill=CLEAR)
    return img


def no_hurt_cam():
    img, d = canvas()
    d.rounded_rectangle([24, 72, 232, 212], radius=24, outline=WHITE, width=16)
    d.rounded_rectangle([86, 44, 170, 80], radius=10, fill=WHITE)
    ring(d, 128, 142, 42, 16)
    return img


def general():
    img, d = canvas()
    for k in range(8):
        a = math.radians(k * 45)
        cx, cy = 128 + 92 * math.cos(a), 128 + 92 * math.sin(a)
        d.regular_polygon((cx, cy, 26), 4, rotation=k * 45, fill=WHITE)
    disc(d, 128, 128, 88)
    disc(d, 128, 128, 36, CLEAR)
    return img


def logo():
    """Logo NonClient: zaokrąglony kwadrat z gradientem fiolet → błękit i białe N (512x512)."""
    from PIL import ImageFont
    size = 512
    grad = Image.new("RGBA", (size, size))
    gd = ImageDraw.Draw(grad)
    for y in range(size):
        for x in range(0, size, 4):
            t = (x + y) / (2 * size)
            c = (int(0x8B + (0x22 - 0x8B) * t), int(0x5C + (0xD3 - 0x5C) * t), int(0xF6 + (0xEE - 0xF6) * t), 255)
            gd.line([(x, y), (x + 3, y)], fill=c)
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, size - 1, size - 1], radius=120, fill=255)
    img = Image.new("RGBA", (size, size), CLEAR)
    img.paste(grad, (0, 0), mask)
    font_path = os.path.join(DIR, "..", "..", "..", "..", "font", "poppins.ttf")
    font = ImageFont.truetype(os.path.normpath(font_path), 380)
    d = ImageDraw.Draw(img)
    box = d.textbbox((0, 0), "N", font=font)
    w, h = box[2] - box[0], box[3] - box[1]
    d.text(((size - w) / 2 - box[0], (size - h) / 2 - box[1]), "N", font=font, fill=WHITE)
    return img


def help_icon():
    img, d = canvas()
    d.arc([70, 30, 186, 146], 180, 400, fill=WHITE, width=W + 6)
    line(d, [(152, 128), (128, 150), (128, 176)], W + 6)
    disc(d, 128, 218, 16)
    return img


def eye():
    img, d = canvas()
    top = [(24 + 208 * t / 40, 128 - 78 * math.sin(math.pi * t / 40)) for t in range(41)]
    bottom = [(24 + 208 * t / 40, 128 + 78 * math.sin(math.pi * t / 40)) for t in range(40, -1, -1)]
    d.polygon(top + bottom, outline=WHITE, width=16)
    disc(d, 128, 128, 40)
    disc(d, 128, 128, 16, CLEAR)
    return img

ICONS = dict(fps=fps, cps=cps, ping=ping, coords=coords, minimap=minimap, waypoints=waypoints, armor=armor,
             potions=potions, clock=clock, speed=speed, server=server, keystrokes=keystrokes,
             toggle_sprint=toggle_sprint, combo=combo, reach=reach, item_counter=item_counter, zoom=zoom,
             crosshair=crosshair, fullbright=fullbright, low_fire=low_fire, no_hurt_cam=no_hurt_cam, general=general,
             help=help_icon, eye=eye)

if __name__ == "__main__":
    os.makedirs(DIR, exist_ok=True)
    for name, fn in ICONS.items():
        fn().resize((OUT, OUT), Image.LANCZOS).save(os.path.join(DIR, name + ".png"))
    logo().resize((128, 128), Image.LANCZOS).save(os.path.join(DIR, "logo.png"))
    logo().resize((256, 256), Image.LANCZOS).save(os.path.join(DIR, "..", "..", "..", "..", "logo_256.png"))
    print(len(ICONS), "ikon ->", os.path.normpath(DIR))
