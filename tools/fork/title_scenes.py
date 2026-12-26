#!/usr/bin/env python3
"""Makes the scenery of the main menu (core/src/main/assets/custom/title/<scene>_<back|mid|front>.png).

Each region has three layers, 512x256 and tileable sideways, built with the wall, grass and statue tiles of that
region's own tileset, so they change with it. The game moves each layer at its own speed over a sky with day and
night (fork/ui/TitleScenery.java). After changing a tileset, run it again:

    python3 tools/fork/title_scenes.py [scene...]

Needs Pillow and numpy.
"""
import os
import sys
import numpy as np
from PIL import Image

ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'core', 'src', 'main', 'assets')
W, H, FLOOR = 512, 256, 226

SPD = 'environment/tiles_%s.png'
OURS = 'custom/tiles_region_%s.png'
# tileset, built by hands or a cave, colour of the distant air
SCENES = {
    'surface': (SPD % 'sewers', 'hills', (120, 150, 170)),
    'sewers':  (SPD % 'sewers', 'halls', (38, 56, 52)),
    'prison':  (SPD % 'prison', 'halls', (62, 44, 34)),
    'caves':   (SPD % 'caves', 'cave', (34, 44, 62)),
    'city':    (SPD % 'city', 'halls', (40, 58, 78)),
    'halls':   (SPD % 'halls', 'halls', (74, 26, 20)),
    'ice':     (OURS % 'ice', 'cave', (58, 92, 132)),
    'spiders': (OURS % 'spiders', 'halls', (58, 52, 34)),
    'earth':   (OURS % 'earth', 'cave', (78, 56, 30)),
    'necro':   (OURS % 'necro', 'halls', (32, 58, 44)),
    'guts':    (OURS % 'guts', 'cave', (84, 22, 30)),
}


class Tiles:
    def __init__(self, path, rng):
        self.px = np.asarray(Image.open(os.path.join(ASSETS, path)).convert('RGBA')).astype(float)
        self.rng = rng

    def at(self, x, y):
        return self.px[y:y + 16, x:x + 16]

    def wall(self, special=0.12, seam=0.0):
        """the whole layer covered in wall: plain tiles, cracks and pipes now and then"""
        out = np.zeros((H, W, 4))
        for r in range(H // 16):
            for c in range(W // 16):
                kind = 64 if self.rng.random() < special else 0
                t = self.at(kind, 80 if self.rng.random() < seam else 96)
                if seam == 0:
                    t = t.copy()
                    t[:4] = self.at(0, 96)[8:12]        # without the lit border every tile has on top
                out[r * 16:r * 16 + 16, c * 16:c * 16 + 16] = t
        out[..., 3] = 255
        return out

    def cut(self, x, y, floor=(0, 0)):
        """what stands on a tile, without the floor under it"""
        t = self.at(x, y).copy()
        diff = np.abs(t[..., :3] - self.at(*floor)[..., :3]).sum(-1)
        t[..., 3] = np.where(diff > 6, t[..., 3], 0)
        return t


def noise(rng, n, octaves):
    """a wavy line of n points that joins with itself"""
    x = np.arange(n) / n * 2 * np.pi
    out = np.zeros(n)
    for k, a in octaves:
        out += a * np.sin(k * x + rng.random() * 7)
    return out


def arches(bay, width, spring, bottom, start=0, pointed=False):
    """solid everywhere but in arches, one per bay"""
    y, x = np.mgrid[0:H, 0:W]
    dx = np.abs((x - start) % bay - bay / 2 + 0.5)
    r = width / 2
    if pointed:                                         # two wider circles that meet at the top
        R = width * 0.95
        inside = (dx + R - r) ** 2 + (y - spring) ** 2 < R * R
        return ~((dx < r) & (y < bottom) & ((y >= spring) | inside))
    open_ = (dx < r) & (y < bottom) & ((y >= spring) | (dx ** 2 + ((y - spring) * 1.0) ** 2 < r * r))
    return ~open_


def depth(mask):
    """how many pixels inside the solid part, up to 8"""
    d = np.zeros((H, W))
    m = mask.copy()
    for _ in range(8):
        d += m
        m = m & np.roll(m, 1, 1) & np.roll(m, -1, 1) & np.vstack([m[:1], m[:-1]]) & np.vstack([m[1:], m[-1:]])
    return d


def shade(img, mask, air, far, light):
    """edges catch the light, and distance fades into the air"""
    d = depth(mask)
    k = np.select([d == 1, d == 2, d == 3], [1.35, 1.2, 0.8], 1.0) * light
    out = img.copy()
    # a slow fall of light towards the top
    fall = np.linspace(0.62, 1.05, H)[:, None]
    out[..., :3] = np.clip(out[..., :3] * (k * fall)[..., None], 0, 255) * (1 - far) + np.array(air) * far
    out[..., 3] = np.where(mask, 255, 0)
    return out


def put(img, t, x, y, k=1.0):
    h, w = t.shape[:2]
    for j in range(h):
        for i in range(w):
            if t[j, i, 3] > 0 and 0 <= y + j < H:
                img[y + j, (x + i) % W] = [min(255, c * k) for c in t[j, i, :3]] + [255]


def halls(t, rng, air, name):
    pointed = name in ('halls', 'necro')
    windows = arches(128, 72, 124 if pointed else 110, 206, pointed=pointed)
    y, x = np.mgrid[0:H, 0:W]
    back = shade(t.wall(0.1), windows, air, 0.42, 0.62)
    if name == 'prison':                                # bars
        bars = ~windows & ((x % 12 < 2) | (np.abs(y - 112) < 2) | (np.abs(y - 164) < 2))
        back[bars] = [30, 26, 24, 255]
        back[bars & (x % 12 == 0)] = [70, 62, 54, 255]
    if name == 'spiders':
        webs(back, windows, rng, (150, 146, 122))
    if name == 'city':                                  # the library
        shelf = np.concatenate([t.at(192 + 16 * i, 96) for i in range(3)], 1)
        for i in range(4):
            for j in range(3):
                put(back, shelf, 104 + i * 128, 158 + j * 16, 0.55)
    m = arches(256, 206, 128 if pointed else 96, H, 40, pointed)
    # capitals and feet of the columns
    dx = np.abs((x - 40) % 256)
    dx = np.minimum(dx, 256 - dx)
    m |= (dx < 31) & (np.abs(y - (130 if pointed else 100)) < 5) | (dx < 34) & (y > 214)
    mid = shade(t.wall(0.08), m, air, 0.18, 0.8)
    if name == 'spiders':
        webs(mid, m, rng, (190, 186, 160))
    return back, mid


def webs(img, solid, rng, color):
    """threads from side to side of the holes, sagging"""
    for _ in range(9):
        y0 = int(rng.integers(20, 150))
        edge = [x for x in range(W) if solid[y0, x] and not solid[y0, (x + 1) % W]]
        if not edge:
            continue
        x0 = edge[rng.integers(0, len(edge))]
        n = int(rng.integers(26, 60))
        for k in range(5):
            for i in range(n):
                f = i / n
                y = int(y0 - n * 0.55 * f + k * (7 - 5 * f) + 8 * np.sin(f * np.pi) * (k / 4))
                x = (x0 + i) % W
                if 0 <= y < H and not solid[y, x]:
                    img[y, x] = list(color) + [255]


def cave(t, rng, air, name):
    y, x = np.mgrid[0:H, 0:W]
    def hollow(n, roof, ground, thick):
        top = roof + noise(rng, W, [(2, 14), (5, 12), (9, 7), (23, 4), (51, 3)])
        low = ground + noise(rng, W, [(3, 10), (7, 6), (17, 3), (41, 2)])
        m = (y < top) | (y > low)
        for i in range(n):                              # columns of rock, thinner in the middle
            cx = (i + 0.5) * W / n + rng.integers(-24, 24)
            half = thick * (0.45 + ((y - 135) / 100.0) ** 2) + np.roll(noise(rng, W, [(9, 2), (31, 2)]), 0)[y]
            ddx = np.abs((x - cx + W / 2) % W - W / 2)
            m |= ddx < half
        return m
    back = shade(t.wall(0.06), hollow(4, 70, 200, 20), air, 0.42, 0.62)
    mid = shade(t.wall(0.10), hollow(2, 34, 222, 15), air, 0.18, 0.8)
    return back, mid


def hills(t, rng, air, name):
    y, x = np.mgrid[0:H, 0:W]
    back = np.zeros((H, W, 4))
    for base, waves, near, far in ((150, [(2, 16), (5, 12), (11, 5), (29, 2)], (104, 128, 160), (134, 158, 184)),
                                   (182, [(3, 9), (7, 6), (19, 2)], (78, 112, 112), (92, 128, 124))):
        line = base + noise(rng, W, waves)
        inside = y >= line
        lit = (np.gradient(line)[None, :] < 0)
        # two tones with a dithered border, like the clouds
        c = np.where((lit & ((y - line) < 16 + 6 * ((x + y) % 2)))[..., None], far, near)
        back[inside, :3] = c[inside]
        back[inside, 3] = 255
    # what is left of a castle over the way down
    m = arches(128, 76, 150, H, 20)
    top = 108 + np.abs(noise(rng, W, [(1, 60), (3, 40), (13, 8)])) + (np.arange(W) // 8 % 3) * 5
    m &= y > top
    m |= y > 212 + noise(rng, W, [(2, 5), (5, 3)])
    mid = shade(t.wall(0.08), m, air, 0.12, 0.9)
    grass(mid, rng, 0.8)
    return back, mid


def grass(img, rng, k):
    """blades on every flat top"""
    solid = img[..., 3] > 0
    for x in range(W):
        ys = np.nonzero(solid[:, x])[0]
        if len(ys) and rng.random() < 0.8:
            for j in range(rng.integers(1, 7)):
                if ys[0] - j - 1 > 0:
                    img[ys[0] - j - 1, x] = [84 * k, 118 * k, 52 * k, 255]
            img[ys[0]:ys[0] + 3, x] = [66 * k, 96 * k, 44 * k, 255]


def front(t, rng, name, style):
    img = np.zeros((H, W, 4))
    ground = FLOOR + (np.round(noise(rng, W, [(2, 1.5), (5, 1.2), (13, 0.8)])) if style != 'halls' else np.zeros(W))
    y, x = np.mgrid[0:H, 0:W]
    m = y >= ground
    wall = t.wall(0.1, seam=0.0)
    img = shade(np.roll(wall, FLOOR % 16, 0), m, (0, 0, 0), 0.0, 1.0)
    if name == 'surface':
        grass(img, rng, 1.0)
        tufts = np.asarray(Image.open(os.path.join(ASSETS, 'interfaces/surface.png')).convert('RGBA')).astype(float)
        for i in range(34):
            k = rng.integers(0, 4) * 16
            put(img, tufts[60:74, 88 + k:104 + k], int(rng.integers(0, W)), FLOOR - 12)
    # things of the region, always off the floor's border
    grassy = [t.cut(32, 64), t.cut(80, 64)]
    dry = [t.cut(48, 64)]
    statue = [t.cut(128, 64), t.cut(160, 64)]
    x0 = 10
    while x0 < W - 20:
        r = rng.random()
        gy = int(ground[min(W - 1, x0 + 8)])
        if r < 0.5:
            for i in range(rng.integers(1, 4)):
                put(img, (grassy + dry)[rng.integers(0, 3)], x0 + i * 13, gy - 14, 0.95)
            x0 += 44
        elif r < 0.72 and name != 'surface':
            put(img, statue[rng.integers(0, 2)], x0, gy - 15)
            x0 += 34
        x0 += int(rng.integers(20, 60))
    return img


def save(name, layer, img):
    im = Image.fromarray(np.clip(img, 0, 255).astype('uint8'), 'RGBA')
    # 63 colours are enough and keep the download small
    alpha = im.getchannel('A')
    pal = im.convert('RGB').quantize(63, dither=Image.Dither.NONE)
    out = Image.new('P', im.size, 63)
    out.putpalette((pal.getpalette() + [0] * 189)[:63 * 3] + [0, 0, 0])
    out.paste(pal, mask=alpha)
    out.save(os.path.join(ASSETS, 'custom', 'title', '%s_%s.png' % (name, layer)), transparency=63, optimize=True)


def sky():
    """the sun and the moon, 32x32 each"""
    img = np.zeros((32, 64, 4))
    y, x = np.mgrid[0:32, 0:32]
    r = np.hypot(x - 15.5, y - 15.5)
    for size, color in ((15, (255, 226, 130, 60)), (12.5, (255, 220, 110, 255)), (10.5, (255, 244, 190, 255))):
        img[:, :32][r < size] = color
    moon = r < 11
    img[:, 32:][moon] = (206, 214, 232, 255)
    img[:, 32:][moon & (np.hypot(x - 18, y - 13) > 11)] = (160, 170, 200, 255)
    for cx, cy, cr in ((12, 12, 2.6), (19, 17, 2), (13, 20, 1.6), (20, 10, 1.3)):
        img[:, 32:][np.hypot(x - cx, y - cy) < cr] = (150, 160, 192, 255)
    Image.fromarray(img.astype('uint8'), 'RGBA').save(os.path.join(ASSETS, 'custom', 'title', 'sky.png'), optimize=True)


def thumbs():
    """small pictures for the window where the player picks one: changing, SPD's own, and each place"""
    small = []
    for name, (path, style, air) in SCENES.items():
        light = (150, 200, 245) if style == 'hills' else tuple(min(255, int(c * 2.6)) for c in air)
        im = Image.new('RGBA', (W, H), light + (255,))
        for layer in ('back', 'mid', 'front'):
            im.alpha_composite(Image.open(os.path.join(ASSETS, 'custom', 'title', '%s_%s.png' % (name, layer))).convert('RGBA'))
        small.append(im.crop((130, 60, 130 + 294, 256)).resize((36, 24), Image.LANCZOS).convert('RGB'))
    changing = Image.new('RGB', (36, 24))
    for i, k in enumerate((0, 3, 5, 6)):
        changing.paste(small[k].crop((i * 9, 0, i * 9 + 9, 24)), (i * 9, 0))
    archs = Image.open(os.path.join(ASSETS, 'splashes', 'title', 'archs.png')).convert('RGB')
    small = [changing, archs.crop((0, 0, 150, 100)).resize((36, 24), Image.LANCZOS)] + small
    out = Image.new('RGB', (256, 64))
    for i, im in enumerate(small):
        out.paste(im, (i % 7 * 36, i // 7 * 24))
    out.save(os.path.join(ASSETS, 'custom', 'title', 'thumbs.png'), optimize=True)


def main():
    os.makedirs(os.path.join(ASSETS, 'custom', 'title'), exist_ok=True)
    for i, (name, (path, style, air)) in enumerate(SCENES.items()):
        if len(sys.argv) > 1 and name not in sys.argv[1:]:
            continue
        rng = np.random.default_rng(40 + i)
        t = Tiles(path, rng)
        back, mid = {'halls': halls, 'cave': cave, 'hills': hills}[style](t, rng, air, name)
        save(name, 'back', back)
        save(name, 'mid', mid)
        save(name, 'front', front(t, rng, name, style))
    sky()
    thumbs()


if __name__ == '__main__':
    main()
