#!/usr/bin/env python3
"""Draws every PNG of the mod. Deterministic: same input, same pixels."""
import math, random
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/bloxfruits_ie/textures"
ICE = [(10, 38, 82), (24, 104, 178), (62, 190, 236), (168, 236, 255), (255, 255, 255)]
FIRE = [(74, 16, 6), (170, 40, 8), (240, 108, 14), (255, 196, 44), (255, 250, 200)]
OUTLINE = (14, 12, 24, 255)

def ramp(pal, t, a=255):
    t = max(0.0, min(1.0, t)) * (len(pal) - 1)
    i = min(int(t), len(pal) - 2)
    f = t - i
    return tuple(round(pal[i][c] * (1 - f) + pal[i + 1][c] * f) for c in range(3)) + (a,)

def new(w, h=None):
    return Image.new("RGBA", (w, h or w), (0, 0, 0, 0))

def save(img, path):
    p = OUT / path
    p.parent.mkdir(parents=True, exist_ok=True)
    img.save(p)

def outlined(img, color=OUTLINE):
    a = img.split()[3].point(lambda v: 255 if v > 40 else 0)
    ring = new(*img.size)
    ring.paste(Image.new("RGBA", img.size, color), (0, 0), a.filter(ImageFilter.MaxFilter(3)))
    ring.alpha_composite(img)
    return ring

def fruit(pal, flame):
    img = new(32)
    px = img.load()
    cx, cy, r = 15.5, 18.0, 11.2
    for y in range(32):
        for x in range(32):
            dx, dy = x - cx, (y - cy) * 1.04
            d = math.hypot(dx, dy)
            if d > r:
                continue
            light = 0.66 - (dx * 0.62 + dy * 0.78) / (2.3 * r)
            ang = math.atan2(dy, dx)
            # Devil Fruit swirls: spiral arms; jagged for flame, smooth for ice
            wobble = 0.9 * abs(math.sin(ang * 5)) if flame else 0.0
            if math.sin(ang * 3 + d * 0.95 + wobble) > 0.62 and 2 < d < r - 1.2:
                light += 0.27
            if d > r - 1.3:
                light = 0.82 if dx + dy < -5 else light - 0.14  # highlight rim
            px[x, y] = ramp(pal, light)
    g = ImageDraw.Draw(img)
    g.ellipse((8, 11, 12, 14), fill=(255, 255, 255, 235))
    g.point((13, 15), fill=(255, 255, 255, 200))
    stem = (92, 140, 58, 255) if not flame else (120, 92, 34, 255)
    g.line([(16, 7), (16, 4), (18, 2), (21, 2), (23, 4), (22, 6), (20, 5)], fill=stem, width=2)
    g.polygon([(15, 7), (9, 3), (8, 6), (12, 8)], fill=(74, 170, 84, 255))
    img = outlined(img)
    shadow = new(32)
    ImageDraw.Draw(shadow).ellipse((7, 27, 26, 31), fill=(0, 0, 0, 90))
    shadow.alpha_composite(img)
    return shadow

def glyph(kind, pal):
    """32x32 skill icon: dark rounded tile with a bright symbol."""
    img = new(32)
    g = ImageDraw.Draw(img)
    for y in range(32):
        g.line([(0, y), (31, y)], fill=ramp(pal, 0.34 - y / 120))
    mask = new(32)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, 31, 31), 6, fill=(255, 255, 255, 255))
    tile = new(32)
    tile.paste(img, (0, 0), mask)
    s = new(32)
    d = ImageDraw.Draw(s)
    hi, mid, lo = ramp(pal, 1), ramp(pal, 0.75), ramp(pal, 0.52)
    def flame(cx, cy, h, col):
        d.polygon([(cx, cy - h), (cx + h * .35, cy - h * .45), (cx + h * .6, cy - h * .65), (cx + h * .62, cy),
                   (cx, cy + h * .45), (cx - h * .62, cy), (cx - h * .45, cy - h * .5), (cx - h * .15, cy - h * .35)], fill=col)
    if kind == "spears":
        for o in (-7, 0, 7):
            d.line([(5 + o, 27), (21 + o, 11)], fill=lo, width=2)
            d.polygon([(27 + o, 5), (19 + o, 9), (23 + o, 13)], fill=hi)
    elif kind == "surge":
        for x, top, w in ((7, 17, 4), (16, 5, 6), (25, 12, 5)):
            d.polygon([(x - w, 28), (x + 1, top), (x + w, 28)], fill=mid)
            d.polygon([(x - w, 28), (x + 1, top), (x, 28)], fill=hi)
    elif kind == "bird":
        d.polygon([(16, 12), (2, 5), (6, 13), (3, 14), (10, 19), (16, 18)], fill=mid)
        d.polygon([(16, 12), (30, 5), (26, 13), (29, 14), (22, 19), (16, 18)], fill=mid)
        d.polygon([(16, 7), (19, 13), (17, 22), (21, 29), (16, 25), (11, 29), (15, 22), (13, 13)], fill=hi)
    elif kind == "epoch":
        for i in range(6):
            a = i * math.pi / 3
            ex, ey = 16 + 12 * math.cos(a), 16 + 12 * math.sin(a)
            d.line([(16, 16), (ex, ey)], fill=hi, width=2)
            bx, by = 16 + 7 * math.cos(a), 16 + 7 * math.sin(a)
            for t in (-0.8, 0.8):
                d.line([(bx, by), (bx + 5 * math.cos(a + t), by + 5 * math.sin(a + t))], fill=mid, width=2)
    elif kind == "skate":
        d.polygon([(9, 7), (17, 7), (18, 15), (27, 18), (27, 22), (9, 22)], fill=hi)
        d.line([(6, 26), (29, 26)], fill=mid, width=3)
        for y in (10, 15, 20):
            d.line([(1, y), (6, y)], fill=lo, width=2)
    elif kind == "bullets":
        for cx, cy in ((22, 9), (19, 22), (10, 14)):
            d.line([(cx - 9, cy + 6), (cx, cy)], fill=lo, width=3)
            d.ellipse((cx - 4, cy - 4, cx + 4, cy + 4), fill=mid)
            d.ellipse((cx - 2, cy - 2, cx + 2, cy + 2), fill=hi)
    elif kind == "column":
        d.polygon([(9, 27), (11, 14), (9, 8), (14, 12), (16, 2), (19, 12), (23, 7), (21, 16), (23, 27)], fill=mid)
        d.polygon([(13, 27), (14, 17), (16, 9), (18, 17), (19, 27)], fill=hi)
        d.ellipse((4, 24, 28, 30), outline=lo, width=2)
    elif kind == "emperor":
        for i in range(10):
            a = i * math.pi / 5
            d.polygon([(16 + 14 * math.cos(a + .35), 16 + 14 * math.sin(a + .35)),
                       (16 + 8 * math.cos(a - .3), 16 + 8 * math.sin(a - .3)),
                       (16 + 8 * math.cos(a + .3), 16 + 8 * math.sin(a + .3))], fill=lo)
        d.ellipse((7, 7, 25, 25), fill=mid)
        d.ellipse((11, 11, 21, 21), fill=hi)
    elif kind == "flight":
        flame(8, 18, 9, lo); flame(24, 18, 9, lo); flame(16, 17, 14, mid); flame(16, 19, 7, hi)
    else:  # dash / heat shower
        for y, x0 in ((9, 3), (16, 1), (23, 5)):
            d.line([(x0, y), (16, y)], fill=lo, width=2)
        d.polygon([(30, 16), (18, 6), (21, 13), (12, 16), (21, 19), (18, 26)], fill=mid)
        d.polygon([(28, 16), (20, 11), (22, 16), (20, 21)], fill=hi)
    tile.alpha_composite(outlined(s))
    ImageDraw.Draw(tile).rounded_rectangle((0, 0, 31, 31), 6, outline=ramp(pal, 0.72), width=1)
    return tile

def frame(pal, size, alpha, glow):
    img = new(size)
    g = ImageDraw.Draw(img)
    e = size - 1
    g.rounded_rectangle((0, 0, e, e), 5, fill=(10, 12, 22, alpha), outline=(0, 0, 0, 230))
    g.rounded_rectangle((1, 1, e - 1, e - 1), 4, outline=ramp(pal, glow))
    g.rounded_rectangle((2, 2, e - 2, e - 2), 3, outline=ramp(pal, glow - 0.3, 150))
    for x, y in ((2, 2), (e - 2, 2), (2, e - 2), (e - 2, e - 2)):
        g.point((x, y), fill=ramp(pal, 1))
    return img

def crystal(pal, seed, alpha, edge_alpha):
    rnd = random.Random(seed)
    pts = [(rnd.randrange(16), rnd.randrange(16), rnd.uniform(.4, .85)) for _ in range(7)]
    img = new(16)
    for y in range(16):
        for x in range(16):
            # tiled Voronoi facets
            near = sorted((math.hypot(min(abs(x - a), 16 - abs(x - a)), min(abs(y - b), 16 - abs(y - b))), s)
                          for a, b, s in pts)
            crack = near[1][0] - near[0][0] < 0.8
            img.putpixel((x, y), ramp(pal, 0.93 if crack else near[0][1], edge_alpha if crack else alpha))
    return img

def cage():
    img = crystal(ICE, 7, 105, 190)
    g = ImageDraw.Draw(img)
    g.rectangle((0, 0, 15, 15), outline=ramp(ICE, .9, 215))
    g.line([(3, 9), (9, 3)], fill=(255, 255, 255, 220))
    g.line([(8, 13), (13, 8)], fill=(255, 255, 255, 150))
    return img

def spike():
    img = new(16)
    g = ImageDraw.Draw(img)
    for x, top, w in ((3, 7, 3), (12, 5, 3), (8, 0, 4)):
        g.polygon([(x - w, 15), (x, top), (x, 15)], fill=ramp(ICE, .85))
        g.polygon([(x, top), (x + w, 15), (x, 15)], fill=ramp(ICE, .55))
        g.line([(x, top), (x, top + 4)], fill=(255, 255, 255, 255))
    return outlined(img, ramp(ICE, .2))

def scorched():
    rnd = random.Random(11)
    img = new(16)
    for y in range(16):
        for x in range(16):
            v = rnd.randint(18, 46)
            img.putpixel((x, y), (v + 8, v, v - 4, 255))
    g = ImageDraw.Draw(img)
    for line in ([(0, 4), (4, 6), (7, 3), (11, 5), (15, 4)], [(4, 6), (5, 11), (2, 15)],
                 [(5, 11), (10, 10), (13, 13), (15, 12)], [(11, 5), (10, 10)]):
        g.line(line, fill=ramp(FIRE, .5))
    for p in ((4, 6), (10, 10), (11, 5), (5, 11)):
        g.point(p, fill=ramp(FIRE, .8))
    return img

def glow(pal, size, spikes, seed):
    """Soft radial sprite used by the entity renderers."""
    rnd = random.Random(seed)
    img = new(size)
    c = (size - 1) / 2
    phase = rnd.random() * 6
    for y in range(size):
        for x in range(size):
            dx, dy = x - c, y - c
            d = math.hypot(dx, dy) / c
            a = math.atan2(dy, dx)
            edge = 0.78 + 0.22 * math.sin(a * spikes + phase + d * 5)
            if d < edge:
                k = 1 - d / edge
                img.putpixel((x, y), ramp(pal, 0.35 + k * 0.85, int(255 * min(1, k * 2.4))))
    return img

def tongue(pal):
    img = new(32, 64)
    for y in range(64):
        for x in range(32):
            h = y / 63
            half = 3 + 12 * h + 2.5 * math.sin(y * 0.45 + (x > 16) * 2)
            off = 2.5 * math.sin(y * 0.2)
            k = 1 - abs(x - 16 - off) / max(1, half)
            if k > 0:
                img.putpixel((x, y), ramp(pal, 0.3 + k * 0.7, int(235 * min(1, k * 2, h * 3 + .2))))
    return img

def shard(pal):
    img = new(32, 8)
    g = ImageDraw.Draw(img)
    g.polygon([(0, 4), (8, 0), (31, 4), (8, 7)], fill=ramp(pal, .7, 235))
    g.line([(2, 4), (30, 4)], fill=ramp(pal, 1))
    return img

def wing(pal):
    img = new(32)
    g = ImageDraw.Draw(img)
    g.polygon([(0, 6), (12, 3), (31, 8), (24, 12), (28, 15), (19, 17), (22, 22), (12, 21), (13, 27), (0, 24)], fill=ramp(pal, .62, 220))
    for y, x in ((8, 30), (12, 26), (17, 21), (22, 15)):
        g.line([(1, y), (x, y)], fill=ramp(pal, .95))
    return outlined(img, ramp(pal, .3))

def effect_icon(pal, kind):
    return glyph(kind, pal).resize((18, 18), Image.LANCZOS)

def main():
    save(fruit(ICE, False), "item/ice_fruit.png")
    save(fruit(FIRE, True), "item/flame_fruit.png")
    for key, kind in zip("zxcvf", ("spears", "surge", "bird", "epoch", "skate")):
        save(glyph(kind, ICE), f"gui/skill/ice_{key}.png")
    for key, kind in zip("zxcvf", ("bullets", "column", "emperor", "flight", "dash")):
        save(glyph(kind, FIRE), f"gui/skill/flame_{key}.png")
    save(frame(ICE, 48, 200, .72), "gui/hud_panel_ice.png")
    save(frame(FIRE, 48, 200, .62), "gui/hud_panel_flame.png")
    save(frame(ICE, 32, 215, .9), "gui/slot_ready.png")
    save(frame([(30, 30, 36), (60, 62, 72), (100, 102, 115), (140, 140, 150), (190, 190, 200)], 32, 215, .6), "gui/slot_cooldown.png")
    save(crystal(ICE, 3, 225, 245), "block/ice_floor.png")
    save(cage(), "block/ice_cage.png")
    save(spike(), "block/ice_spike.png")
    save(scorched(), "block/scorched_ground.png")
    save(effect_icon(ICE, "epoch"), "mob_effect/frozen.png")
    save(effect_icon(FIRE, "column"), "mob_effect/ignited.png")
    save(glow(FIRE, 32, 7, 1), "entity/fire_orb.png")
    save(glow(FIRE, 64, 11, 2), "entity/flame_emperor.png")
    save(tongue(FIRE), "entity/fire_column.png")
    save(glow(ICE, 32, 6, 4), "entity/frost_glow.png")
    save(shard(ICE), "entity/ice_spear.png")
    save(wing(ICE), "entity/ice_wing.png")

if __name__ == "__main__":
    main()
