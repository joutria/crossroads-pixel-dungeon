"""Lantern Night's art from Jose's Gemini pictures (Dec 28): each picture is cut out of its magenta background,
split into its figures, shrunk to the game's size and written over what lantern_art.py, looks.py and places.py drew.
The pictures stay outside the repository (about 8 MB); give their folder as the first argument:
    python3 tools/art/lantern/gemini.py /path/to/gemini
It reads 01_nian, 02_lin, 03_animals, 04_creatures, 05_items, 06_liondancer, 07_newyear, 08_splash_lion,
09_splash_mage and 10_tiles (.png or .jpg). Needs numpy and scipy. Run lantern_art.py, looks.py and places.py first:
this only replaces their pictures, it keeps their sheets' layout."""
import glob, os, sys
import numpy as np
from PIL import Image, ImageEnhance
from scipy import ndimage

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import lantern_art as L

A, OUT = L.A, L.OUT
SRC = sys.argv[1] if len(sys.argv) > 1 else '.'


def load(name):
    path = sorted(glob.glob(os.path.join(SRC, name + '.*')))[0]
    return np.asarray(Image.open(path).convert('RGB')).astype(np.float32)


#--- cutting out: how magenta a pixel is says how much of it is background ---
def cut(rgb):
    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    m = np.minimum(r, b) - g
    a = np.clip((150 - m) / 90, 0, 1)
    #take the background's share back out of the edge pixels, so no pink rim stays
    bg = np.array([255, 0, 255], np.float32)
    safe = np.maximum(a, 0.05)[..., None]
    col = np.clip((rgb - (1 - a[..., None]) * bg) / safe, 0, 255)
    return col, a


def figures(a, grow=12, smallest=400):
    """The figures' boxes, top to bottom and left to right."""
    lab, n = ndimage.label(ndimage.binary_dilation(a > 0.5, iterations=grow))
    boxes = []
    for s in ndimage.find_objects(lab):
        y0, y1, x0, x1 = s[0].start, s[0].stop, s[1].start, s[1].stop
        if (a[y0:y1, x0:x1] > 0.5).sum() >= smallest:
            boxes.append((y0 + grow, y1 - grow, x0 + grow, x1 - grow))
    rows = []
    for b in sorted(boxes, key=lambda b: (b[0] + b[1]) / 2):
        mid = (b[0] + b[1]) / 2
        for row in rows:
            if abs(row[0] - mid) < 60:
                row[1].append(b)
                break
        else:
            rows.append([mid, [b]])
    return [b for _, row in rows for b in sorted(row, key=lambda b: b[2])]


def head_x(a, box):
    """Where the figure's head is across: the middle of its top tenth."""
    y0, y1, x0, x1 = box
    top = a[y0:y0 + max(1, (y1 - y0) // 10), x0:x1] > 0.5
    xs = np.where(top.any(axis=0))[0]
    return x0 + (xs.mean() if len(xs) else (x1 - x0) / 2)


def kmeans(rgb, mask, k, rounds=12):
    """The figure's k colours, so every pixel is one of a few, as hand-drawn sprites are."""
    pts = rgb[mask].astype(np.float32)
    seed = Image.fromarray(pts.reshape(-1, 1, 3).astype(np.uint8), 'RGB').quantize(
        colors=k, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    cent = np.array(seed.getpalette()[:3 * k], np.float32).reshape(-1, 3)
    for _ in range(rounds):
        lab = ((pts[:, None, :] - cent[None]) ** 2).sum(-1).argmin(1)
        for j in range(len(cent)):
            if (lab == j).any():
                cent[j] = pts[lab == j].mean(0)
    lab = ((rgb.reshape(-1, 1, 3).astype(np.float32) - cent[None]) ** 2).sum(-1).argmin(1)
    return cent[lab].reshape(rgb.shape).astype(np.uint8)


def sprite(col, a, box, w, h, fill=0.94, colours=8, scale=None, anchor=None, at=None):
    """One figure as a w x h sprite. It is drawn three times bigger, cut to a few colours, and each pixel of the
    sprite takes the colour most of its 3x3 block has (an average would turn edges to mud). Feet on the bottom row;
    centred, or with the picture's x 'anchor' put at the sprite's x 'at'. With a 'scale', every pose of a figure
    keeps one size, and what sticks out of the frame (a sword at full stretch) is cut."""
    y0, y1, x0, x1 = box
    src = Image.fromarray(col.astype(np.uint8), 'RGB')
    src = ImageEnhance.Contrast(ImageEnhance.Color(src).enhance(1.2)).enhance(1.1)
    c = np.asarray(src).astype(np.float32)[y0:y1, x0:x1]
    al = a[y0:y1, x0:x1]
    s = scale or min(w * fill / (x1 - x0), h * fill / (y1 - y0))
    if scale and anchor is None:
        s = min(scale, w / (x1 - x0), h / (y1 - y0))
    k = 3
    nw, nh = max(1, round((x1 - x0) * s * k)), max(1, round((y1 - y0) * s * k))
    pre = np.dstack([c * al[..., None], al * 255]).astype(np.uint8)
    small = Image.fromarray(pre, 'RGBA').resize((nw, nh), Image.BOX)
    canvas = Image.new('RGBA', (w * k, h * k), (0, 0, 0, 0))
    ox = (w * k - nw) // 2 if anchor is None else round(at * k - (anchor - x0) * s * k)
    canvas.paste(small, (ox, h * k - nh))
    big = np.asarray(canvas).astype(np.float32)
    ba = big[..., 3] / 255
    rgb = np.where(ba[..., None] > 0, big[..., :3] / np.maximum(ba, 1e-3)[..., None], 0)
    m = ba > 0.5
    if not m.any():
        return Image.new('RGBA', (w, h), (0, 0, 0, 0))
    q = kmeans(np.clip(rgb, 0, 255), m, colours)
    out = np.zeros((h, w, 4), np.uint8)
    for y in range(h):
        for x in range(w):
            bm = m[y * k:y * k + k, x * k:x * k + k]
            if bm.sum() >= 4:
                vals, cnt = np.unique(q[y * k:y * k + k, x * k:x * k + k][bm].reshape(-1, 3), axis=0, return_counts=True)
                best = np.lexsort((vals.astype(int).sum(1), -cnt))[0]  #a tie goes to the darker: lines stay
                out[y, x, :3], out[y, x, 3] = vals[best], 255
    return clean(outline(out))


def outline(px):
    """A dark rim on the figure's own edge pixels, as the game's sprites have."""
    a = px[..., 3] > 0
    edge = a & ~ndimage.binary_erosion(a, structure=np.array([[0, 1, 0], [1, 1, 1], [0, 1, 0]]), border_value=0)
    px = px.copy()
    px[edge, :3] = (px[edge, :3] * 0.35 + np.array([26, 16, 20]) * 0.65).astype(np.uint8)
    return px


def clean(px, smallest=3):
    """No crumbs: specks of under three pixels go, and a lone pixel unlike all its neighbours takes theirs."""
    px = px.copy()
    lab, n = ndimage.label(px[..., 3] > 0)
    for i in range(1, n + 1):
        if (lab == i).sum() < smallest:
            px[lab == i] = 0
    a = px[..., 3] > 0
    src = px.copy()
    h, w = a.shape
    for y in range(h):
        for x in range(w):
            if not a[y, x] or int(src[y, x, :3].sum()) < 120:
                continue
            nb = [tuple(src[j, i, :3]) for j, i in ((y - 1, x), (y + 1, x), (y, x - 1), (y, x + 1))
                  if 0 <= j < h and 0 <= i < w and a[j, i]]
            if len(nb) >= 3 and tuple(src[y, x, :3]) not in nb:
                vals, cnt = np.unique(np.array(nb), axis=0, return_counts=True)
                px[y, x, :3] = vals[cnt.argmax()]
    return Image.fromarray(px, 'RGBA')


def mirror(img):
    return img.transpose(Image.FLIP_LEFT_RIGHT)


#--- Nian: stand, walk, walk, crouch, leap, roar ---
def nian():
    col, a = cut(load('01_nian'))
    bs = figures(a, grow=4)
    assert len(bs) == 6, len(bs)
    s = 21 / (bs[0][3] - bs[0][2])  #the standing one fills the frame's width; the others keep its size
    p = [sprite(col, a, b, 22, 24, scale=s, colours=9) for b in bs]
    stand, w1, w2, crouch, leap, roar = p
    fs = [stand, L.shift(stand, 0, 1), w1, w2, L.shift(w1, 0, -1), w2, crouch, roar,
          L.squash(stand, 0.75), L.fade(L.squash(stand, 0.5), 0.8), L.fade(L.squash(stand, 0.25), 0.5)]
    sheet = Image.new('RGBA', (256, 24), (0, 0, 0, 0))
    for i, f in enumerate(fs):
        sheet.paste(f, (i * 22, 0), f)
    sheet.save(os.path.join(OUT, 'nian.png'))
    return p


#--- the creatures' rows: lion head, wisp, steam, dumpling, imp, guardian, cub, then Lin and the hearth ---
def creatures():
    sheet = Image.open(os.path.join(OUT, 'creatures.png')).convert('RGBA')
    col, a = cut(load('04_creatures'))
    bs = figures(a, grow=4)
    assert len(bs) == 7, len(bs)
    flying = (False, True, True, False, False, False, False)
    made = []
    for r, b in enumerate(bs):
        base = sprite(col, a, b, 16, 16, fill=0.94)
        if r == 0:
            base = mirror(base)  #the lion head looks left in the picture
        made.append(base)
        row(sheet, r, L.frames(base, flying[r]))
    #Lin: standing, and waving now and then
    col, a = cut(load('02_lin'))
    bs = figures(a)
    assert len(bs) == 2, len(bs)
    s = min(15 / (b[1] - b[0]) for b in bs)
    stand, wave = (sprite(col, a, b, 16, 16, scale=s, anchor=head_x(a, b), at=7) for b in bs)
    made += [stand, wave]
    row(sheet, 7, [stand, wave] + L.frames(stand)[2:])
    #the hearth: the kitchen's stove from the tiles picture, its fire flickering
    hearth = hearth_from_tiles()
    made.append(hearth)
    row(sheet, 8, ([hearth, flicker(hearth)] * 6)[:11])
    #the twelve, and their paper lanterns
    col, a = cut(load('03_animals'))
    bs = figures(a, grow=6)
    assert len(bs) == 12, len(bs)
    for i, (name, b) in enumerate(zip(L.ORDER, bs)):
        base = sprite(col, a, b, 16, 15, fill=0.92)
        if name == 'dragon' or name == 'snake' or name == 'monkey':
            pass  #already look right
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        img.paste(base, (0, 0), base)
        #the little glow underneath: it is a spirit
        px = img.load()
        glow = L.hx(L.lighter('#9fe8e0', 0.5))[:3]
        for x in range(3, 13):
            if not px[x, 15][3]:
                px[x, 15] = glow + (90,)
        made.append(img)
        r = L.SPIRITS_ROW + i if hasattr(L, 'SPIRITS_ROW') else 9 + i
        fs = L.frames(img, True)
        row(sheet, r, fs + [caged(img, False), caged(img, True)])
    sheet.save(os.path.join(OUT, 'creatures.png'))
    return made


def row(sheet, r, fs):
    clear = Image.new('RGBA', (16 * len(fs), 16), (0, 0, 0, 0))
    sheet.paste(clear, (0, r * 16))
    for i, f in enumerate(fs):
        sheet.paste(f, (i * 16, r * 16), f)


def caged(animal, glow):
    """Its paper lantern, with the animal's shape glowing through (as lantern_art.caged)."""
    pal = dict(L.PAL)
    if glow:
        pal['r'] = '#f06a3a'
    rows = ['.......kk.......', '......yyyy......', '....RRRRRRRR....', '...RRrrrrrrRR...', '..RRrrrrrrrrRR..',
            '..RrrrrrrrrrrR..', '..RrrrrrrrrrrR..', '..RrrrrrrrrrrR..', '..RRrrrrrrrrRR..', '...RRrrrrrrRR...',
            '....RRRRRRRR....', '......yyyy......', '.......yy.......', '.......y........']
    img = L.sprite(rows, pal)
    bb = animal.getbbox()
    small = animal.crop(bb).resize((8, 5), Image.NEAREST)
    shine = L.hx('#ffd8a0' if glow else '#e89a80')[:3]
    sil = Image.new('RGBA', small.size, (0, 0, 0, 0))
    for y in range(small.height):
        for x in range(small.width):
            if small.getpixel((x, y))[3] > 120:
                sil.putpixel((x, y), shine + (255,))
    img.paste(sil, (4, 7), sil)
    return img


def flicker(img):
    """The same stove with its fire a shade brighter and one pixel taller."""
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3] and p[0] > 180 and p[1] < 170 and p[2] < 90:
                px[x, y] = (255, min(255, p[1] + 50), min(255, p[2] + 30), 255)
                if y > 0 and px[x, y - 1][3] and px[x, y - 1][0] < 120:
                    px[x, y - 1] = (240, 120, 40, 255)
    return out


#--- the tiles picture: five rows (street, kitchen, yard, gates, den) of floor, wall, door, two decorations ---
def tile_cells():
    rgb = load('10_tiles')
    #a 5x5 grid of framed squares on a flat grey: find its outer edges and the first square's width
    d = np.abs(rgb - rgb[5, 5]).sum(axis=2) > 30
    cols, rows = np.where(d.mean(axis=0) > 0.3)[0], np.where(d.mean(axis=1) > 0.3)[0]
    left, right, top, bottom = cols[0], cols[-1] + 1, rows[0], rows[-1] + 1
    size = next(i for i in range(left, right) if d.mean(axis=0)[i] <= 0.3) - left
    sx, sy = (right - left - size) / 4, (bottom - top - size) / 4
    return rgb, [[(int(top + r * sy), int(top + r * sy) + size, int(left + c * sx), int(left + c * sx) + size)
                  for c in range(5)] for r in range(5)]


def tile(rgb, box, inset=6):
    y0, y1, x0, x1 = box
    part = rgb[y0 + inset:y1 - inset, x0 + inset:x1 - inset].astype(np.uint8)
    img = Image.fromarray(part, 'RGB').resize((16, 16), Image.BOX)
    return img.quantize(colors=10, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).convert('RGBA')


def hearth_from_tiles():
    rgb, cells = tile_cells()
    y0, y1, x0, x1 = cells[1][3]
    part = rgb[y0 + 4:y1 - 4, x0 + 4:x1 - 4]
    bg = part[2, 2]
    a = np.clip((np.abs(part - bg).sum(axis=2) - 20) / 40, 0, 1)
    return sprite(part, a, (0, part.shape[0], 0, part.shape[1]), 16, 16, fill=0.95)


FLOORS = ('tiles_street.png', 'tiles_kitchen.png', 'tiles_yard.png', 'tiles_gates.png', 'tiles_den.png')


#each floor's colours, read off its row of the tiles picture (the floor square's hue, how strong, how light).
#The squares themselves shrink to mush at 16 pixels and repeat badly, so SPD's tiles keep their shapes and take
#these colours instead.
FLOOR_COLOURS = (
    ('tiles_city.png', 'tiles_street.png', 0.10, 0.30, 1.15, 0.90),   #grey stones, a little warm
    ('tiles_prison.png', 'tiles_kitchen.png', 0.055, 1.30, 1.25, 0.50),  #terracotta
    ('tiles_caves.png', 'tiles_yard.png', 0.075, 1.10, 1.20, 0.50),   #packed earth
    ('tiles_city.png', 'tiles_gates.png', 0.02, 0.90, 1.10, 0.70),    #grey stone under red gates
    ('tiles_halls.png', 'tiles_den.png', 0.05, 0.50, 0.90, 0.80),     #dark brown rock
)


def floors():
    for src, dst, hue, sat, val, grey in FLOOR_COLOURS:
        L.recolour(src, dst, hue, sat=sat, val=val, keep_grey=grey)


#--- items: row 29 of items_custom.png, in lantern_art.ITEMS' order ---
def items():
    col, a = cut(load('05_items'))
    bs = figures(a, grow=10)
    assert len(bs) == 15, len(bs)
    path = os.path.join(A, 'custom', 'items_custom.png')
    sheet = Image.open(path).convert('RGBA')
    y = 448
    sheet.paste(Image.new('RGBA', (16 * 15, 16), (0, 0, 0, 0)), (0, y))
    made = []
    for i, b in enumerate(bs):
        img = sprite(col, a, b, 16, 16, fill=0.94, colours=10)
        #centre it upright in its cell
        bb = img.getbbox()
        cell = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        part = img.crop(bb)
        cell.paste(part, ((16 - part.width) // 2, (16 - part.height) // 2), part)
        sheet.paste(cell, (i * 16, y), cell)
        made.append(cell)
    sheet.save(path)
    #the street's red lantern: the item, lit and out
    lit = made[0]
    out = L.tint(lit, '#301010', 0.55)
    props = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    props.paste(out, (0, 0), out)
    props.paste(lit, (16, 0), lit)
    props.save(os.path.join(OUT, 'props.png'))
    return made


#--- the two looks: every row of the hero's sheet (one per armour) gets the same 21 frames ---
def look(src, sheet_name, last, sprites=False):
    col, a = cut(load(src))
    bs = figures(a, grow=6)
    assert len(bs) == 8, len(bs)
    s = min(14 / (b[1] - b[0]) for b in bs[:5])
    p = [sprite(col, a, b, 12, 15, scale=s, colours=9, anchor=head_x(a, b), at=6) for b in bs]
    stand, walk, act = p[0], p[1:5], p[5:8]
    fs = [stand, L.shift(stand, 0, 1)] + [walk[0], walk[1], walk[2], walk[3], walk[0], walk[1]]
    fs += [L.squash(stand, 0.8), L.squash(stand, 0.6), L.fade(L.squash(stand, 0.4), 0.8),
           L.fade(L.squash(stand, 0.25), 0.6), L.fade(L.squash(stand, 0.15), 0.4)]
    fs += [act[0], act[1], act[2], act[0], act[2], walk[1], stand, stand]
    assert len(fs) == 21
    #at 12x15 these come out too dark and small to read, so the sheet keeps looks.py's frames unless asked
    sheet = Image.open(os.path.join(OUT, sheet_name)).convert('RGBA')
    for r in (range(sheet.height // 15) if sprites else ()):
        sheet.paste(Image.new('RGBA', (sheet.width, 15), (0, 0, 0, 0)), (0, r * 15))
        for i, f in enumerate(fs):
            sheet.paste(f, (i * 12, r * 15), f)
    if sprites:
        sheet.save(os.path.join(OUT, sheet_name))
    #its portrait: head and shoulders of the standing picture
    y0, y1, x0, x1 = bs[0]
    w = x1 - x0
    hgt = int(w * 32 / 24)
    portrait = sprite(col, a, (y0, min(y1, y0 + hgt), x0, x1), 24, 32, fill=1.0, colours=12)
    sheets = Image.open(os.path.join(A, 'custom', 'workshop', 'skin_portraits.png')).convert('RGBA')
    sheets.paste(Image.new('RGBA', (24, 32), (0, 0, 0, 0)), (last * 24, 0))
    sheets.paste(portrait, (last * 24, 0), portrait)
    sheets.save(os.path.join(A, 'custom', 'workshop', 'skin_portraits.png'))
    return p + [portrait]


def splash(src, dst, hero_x=None):
    """The look's picture for the hero screen. The screen shows the picture's middle (on a phone held upright only
    about a quarter of its width), so the hero is moved to the middle: the picture slides over and the edge it
    uncovers is filled with its own mirror image. hero_x: the hero's middle in the picture, from 0 to 1."""
    rgb = load(src).astype(np.uint8)
    if hero_x is not None:
        w = rgb.shape[1]
        move = int(round(w / 2 - hero_x * w))
        if move > 0:
            rgb = np.concatenate([rgb[:, 1:move + 1][:, ::-1], rgb], axis=1)[:, :w]
        elif move < 0:
            rgb = np.concatenate([rgb, rgb[:, move - 1:-1][:, ::-1]], axis=1)[:, -move:]
    #the heroes' places are pixel art of 240x135, each pixel 4x4 texels (ForkUi.SPLASH_PIXEL, SkinsTest)
    img = Image.fromarray(rgb, 'RGB').resize((240, 135), Image.BOX)
    img = ImageEnhance.Sharpness(img).enhance(1.6)
    img = img.quantize(colors=96, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).convert('RGB')
    img.resize((960, 540), Image.NEAREST).save(os.path.join(A, 'splashes', dst), optimize=True)


if __name__ == '__main__':
    nian()
    creatures()
    items()
    floors()
    look('06_liondancer', 'skin_liondancer.png', 2)
    look('07_newyear', 'skin_newyear.png', 3)
    splash('08_splash_lion', 'fork_skin_liondancer.png')
    splash('09_splash_mage', 'fork_skin_newyear.png', hero_x=0.355)
    print('done')
