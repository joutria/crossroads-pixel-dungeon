"""Lantern Night's art, drawn from small letter maps in the game's pixel size (fork/lantern).
Run from the repository root: python3 tools/art/lantern/lantern_art.py
Writes custom/lantern/creatures.png (one row per creature, the twelve animals from row 9, each with its paper
lantern in frames 11 and 12), custom/lantern/nian.png (22x24 frames), custom/lantern/props.png (red lantern out and
lit), the event's items into row 29 of custom/items_custom.png, and the floors' tiles, recoloured from SPD's own."""
import colorsys, os
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..')
A = os.path.join(ROOT, 'core', 'src', 'main', 'assets')
OUT = os.path.join(A, 'custom', 'lantern')

def hx(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)

#--- palette, one letter each ---
PAL = {
    'k': '#1a1014', 'K': '#3a2a2a', 'r': '#c0302a', 'R': '#e8483a', 'd': '#7a1a18', 'y': '#f2c94c', 'Y': '#fff0a0',
    'o': '#e07a28', 'O': '#f8a848', 'w': '#f6f2e8', 'W': '#ffffff', 'g': '#8a8a90', 'G': '#b8b8c0', 'h': '#5a5a64',
    'b': '#3a5aa8', 'B': '#7ab0f0', 'c': '#bfe0ff', 'C': '#e8f4ff', 'e': '#2f7a3a', 'E': '#58b060', 'n': '#6b4426',
    'N': '#9a6a3a', 'p': '#f0b8a0', 'P': '#d89078', 's': '#e8dcc8', 'S': '#c8b898', 'v': '#40306a', 'j': '#3aa070',
}

def sprite(rows, pal=PAL, w=16, h=16):
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    top = h - len(rows)
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                img.putpixel((x, top + y), hx(pal[ch]))
    return img

def shift(img, dx, dy):
    out = Image.new('RGBA', img.size, (0, 0, 0, 0))
    out.paste(img, (dx, dy), img)
    return out

def squash(img, keep):
    """Dying: the picture sinks into the floor, keeping 'keep' of its height."""
    w, h = img.size
    bb = img.getbbox()
    if not bb:
        return img
    part = img.crop(bb)
    nh = max(1, int(part.height * keep))
    part = part.resize((part.width, nh), Image.NEAREST)
    out = Image.new('RGBA', img.size, (0, 0, 0, 0))
    out.paste(part, (bb[0], h - nh - (h - bb[3])), part)
    return out

def fade(img, a):
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3]:
                px[x, y] = p[:3] + (int(p[3] * a),)
    return out

def tint(img, color, amount):
    c = hx(color)
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3]:
                px[x, y] = tuple(int(p[i] * (1 - amount) + c[i] * amount) for i in range(3)) + (p[3],)
    return out

def mirror(img):
    return img.transpose(Image.FLIP_LEFT_RIGHT)

#drawn looking left; the game's sheets look right
LEFT_FACING = ('LION', 'GUARD')
LEFT_ANIMALS = ('rat', 'ox', 'tiger', 'rabbit', 'dragon', 'horse', 'goat', 'monkey', 'rooster', 'dog', 'pig')

def frames(base, flying=False):
    """The eleven frames of a row: idle 0-1, run 2-5, attack 6-7, die 8-10."""
    f = [base, shift(base, 0, 1) if not flying else shift(base, 0, -1)]
    for i in range(4):
        f.append(shift(base, 0, (-1 if i % 2 else 0)) if not flying else shift(base, 0, -1 + (i % 2)))
    f.append(shift(base, 1, 0))
    f.append(shift(base, 2, 0))
    f.append(squash(base, 0.75)); f.append(fade(squash(base, 0.5), 0.8)); f.append(fade(squash(base, 0.25), 0.5))
    return f

#--- the creatures, 16x16, facing right ---
LION = [
    '....yy..yy......',
    '...yRRyyRRy.....',
    '..yRRRRRRRRy....',
    '..RRWkRRWkRRy...',
    '.yRRWkRRWkRRRy..',
    '.yRRRRyyRRRRRRy.',
    '.yRRRyrryRRRRRy.',
    '.ywwwwwwwwwRRRy.',
    '..wkWkWkWkwRRy..',
    '..wwwwwwwwwRRy..',
    '...yyyyyyyyyy...',
    '...wwwwwwwwww...',
    '....ww.ww.ww....',
    '....kk.kk.kk....']
WISP = [
    '.......c........',
    '......cC........',
    '.....cCCc.......',
    '....cCWWCc......',
    '....cWWWWc......',
    '...cCWkWkCc.....',
    '...cCWWWWCc.....',
    '...cCCWWCCc.....',
    '....cCCCCc......',
    '....KcBBcK......',
    '....KBBBBK......',
    '.....KKKK.......',
    '......B.........']
STEAM = [
    '....ww..ww......',
    '...wWWwwWWw.....',
    '..wWWWWWWWWw....',
    '.wWWkWWWkWWWw...',
    '.wWWWkWkWWWWw...',
    '.wWWWWWWWWWWw...',
    '.wWWWkkkWWWWw...',
    '..wWWWWWWWWw....',
    '...wwWWWWww.....',
    '....w.ww.w......',
    '.....w..w.......']
DUMP = [
    '.....sswss......',
    '...sswswswss....',
    '..ssssssssssss..',
    '.sssskssskssss..',
    '.ssssssssssssss.',
    '.sSssssssssssSs.',
    '..SSSSSSSSSSSS..',
    '....kk....kk....']
IMP = [
    '..........Y.....',
    '.........YOY....',
    '..rr....YOY.....',
    '.rRRr....n......',
    'rRYRYr...n......',
    'rRRRRr..n.......',
    '.rRkRr.n........',
    '..rRRrrn........',
    '.rrRRRr.........',
    '.r.rRr..........',
    '...r.r..........',
    '..kk.kk.........']
GUARD = [
    '..gGGg..........',
    '.gGkGGg.........',
    '.gGGGGGg........',
    'gGGGkkGGg.......',
    '.gGGGGGGgg......',
    '..ghhGGGGGg.....',
    '..gGGGGGGGGg....',
    '..gGhGGGGhGg....',
    '..gGhGGGGhGg....',
    '.hhhhhhhhhhhh...',
    '.gggggggggggg...',
    '.hhhhhhhhhhhh...']
CUB = [
    '........y.......',
    '.......yy.......',
    '......yRRy......',
    '.....yRWkRy.....',
    '.yyyyRRRRRRr....',
    'yrrrrrRwkRRr....',
    'yrrrrrrRRRr.....',
    '.rrrrrrrrr......',
    '.r.r...r.r......',
    '.k.k...k.k......']
LIN = [
    '.....gGg........',
    '....gGGGg.......',
    '....pppp........',
    '....pkpk........',
    '....pppP........',
    '...bbbbbb.......',
    '..bbbbbbbb.n....',
    '..pbbbbbbbpn....',
    '...bbbbbbb.RR...',
    '...bbbbbbb.RyR..',
    '...bbbbbbb.RRR..',
    '...bbbbbbb..R...',
    '...kk...kk......']
HEARTH = [
    '................',
    '.....o..O.......',
    '....oOooOo......',
    '...oOYOOYOo.....',
    '..hhhhhhhhhh....',
    '..hgggggggggh...',
    '..hgkkkkkkkgh...',
    '..hgkoOOOokgh...',
    '..hgkkkkkkkgh...',
    '..hgggggggggh...',
    '..hhhhhhhhhhh...']

#the twelve, small and glowing; 'q' is the animal's own colour, 'Q' a lighter one
ANIMALS = {
    'rat': ['............',
            '.qq.........',
            'qQq.........',
            'qQqqqqqq....',
            '.qkqQQQQq...',
            '.qqqqqqqqq..',
            '..q.q..q.qqq',
            '..k.k..k.k..'],
    'ox': ['q........q..',
           'Qq......qQ..',
           '.qqqqqqqq...',
           '.qkqqqqkqqqq',
           '.qqqqqqqqqqq',
           '..qwwqqqqqqq',
           '..qq.qq..qq.',
           '..kk.kk..kk.'],
    'tiger': ['.q.q........',
              'qQqQq.......',
              'qkqkqqqqqqq.',
              'qQQqkqkqkqqq',
              '.qwqqqqqqqqk',
              '..qq.qq.qq..',
              '..kk.kk.kk..'],
    'rabbit': ['.Q.Q........',
               '.Q.Q........',
               '.qQqQ.......',
               'qqkqq.......',
               'qqqqqqqq....',
               '.qqqqqqqqq..',
               '..qqqqqqqQ..',
               '..kk...kk...'],
    'dragon': ['..y.y.......',
               '.qqqq.......',
               'qkqqqq....q.',
               'qqqwq.q..qQ.',
               '..qqqqQqqqq.',
               '...qq.qqq...',
               '...k...k....'],
    'snake': ['............',
              '......qqq...',
              '.....qkqQq..',
              '..qq.qqqqr..',
              '.qQqq.......',
              'qq..qqqq.qq.',
              '.qqqq..qqQq.'],
    'horse': ['.qq.........',
              'qQqq........',
              'qkqqq.......',
              'qqqqqqqqqq..',
              '...qqqqqqqqq',
              '...qqqqqqq.q',
              '...q.q..q.q.',
              '...k.k..k.k.'],
    'goat': ['QQ..........',
             '.QQ.........',
             '.qqq........',
             'qkqqqqqqqq..',
             '.qqqqqqqqqq.',
             '.qq.qqqqqqq.',
             '.q..q.q.q.q.',
             '....k.k.k.k.'],
    'monkey': ['..qqq.......',
               '.qQkQq......',
               '.qQQQq...q..',
               '..qqq....q..',
               '.qqqqq..q...',
               'q.qqqq.q....',
               '..qqqqq.....',
               '..k..k......'],
    'rooster': ['..rr........',
                '.rqq........',
                '.qkqy.......',
                '..qqrq...QQ.',
                '..qqqqq.QqQ.',
                '...qqqqqqq..',
                '....qqqq....',
                '....y.y.....'],
    'dog': ['.q..........',
            'qQq.........',
            'qkqq........',
            'qqqkqqqqqq.q',
            '..qqqqqqqqq.',
            '..qqqqqqqqq.',
            '..q.q..q.q..',
            '..k.k..k.k..'],
    'pig': ['............',
            '.qq.........',
            'qqqq........',
            'qkqqqqqqqq..',
            'QQqqqqqqqqq.',
            'QkQqqqqqqqqq',
            '.qqqqqqqqqq.',
            '..qq.qq.qq..'],
}
ORDER = ['rat', 'ox', 'tiger', 'rabbit', 'dragon', 'snake', 'horse', 'goat', 'monkey', 'rooster', 'dog', 'pig']
COLORS = {'rat': '#b8b0a8', 'ox': '#9a6a44', 'tiger': '#f0a030', 'rabbit': '#f4f0f0', 'dragon': '#40c070', 'snake': '#80b040',
          'horse': '#b06030', 'goat': '#e8e0c8', 'monkey': '#c08850', 'rooster': '#e04030', 'dog': '#d0a060', 'pig': '#f0a0a8'}

def lighter(h, t=0.45):
    c = hx(h)
    return '#%02x%02x%02x' % tuple(int(c[i] + (255 - c[i]) * t) for i in range(3))

def animal(name):
    pal = dict(PAL)
    pal['q'] = COLORS[name]
    pal['Q'] = lighter(COLORS[name])
    rows = ['..' + r + '..' for r in ANIMALS[name]]
    base = sprite(rows, pal)
    if name in LEFT_ANIMALS:
        base = mirror(base)
    #a little glow below it: it is a spirit
    px = base.load()
    for x in range(3, 13):
        if not px[x, 15][3]:
            px[x, 15] = hx(lighter(COLORS[name], 0.7))[:3] + (90,)
    return base

def caged(name, glow):
    """Its paper lantern: red, with the animal's shape glowing through."""
    pal = dict(PAL)
    pal['q'] = lighter(COLORS[name], 0.6 if glow else 0.4)
    if glow:
        pal['r'] = '#f06a3a'
    rows = ['.......kk.......',
            '......yyyy......',
            '....RRRRRRRR....',
            '...RRrrrrrrRR...',
            '..RRrrrrrrrrRR..',
            '..RrrrrrrrrrrR..',
            '..RrrrrrrrrrrR..',
            '..RrrrrrrrrrrR..',
            '..RRrrrrrrrrRR..',
            '...RRrrrrrrRR...',
            '....RRRRRRRR....',
            '......yyyy......',
            '.......yy.......',
            '.......y........']
    img = sprite(rows, pal)
    small = animal(name).crop((2, 8, 14, 16)).resize((8, 5), Image.NEAREST)
    sil = Image.new('RGBA', small.size, (0, 0, 0, 0))
    sp, ss = small.load(), sil.load()
    for y in range(small.height):
        for x in range(small.width):
            if small.getpixel((x, y))[3] > 120:
                ss[x, y] = hx(pal['q'])[:3] + (255,)
    img.paste(sil, (4, 7), sil)
    return img

def creatures():
    sheet = Image.new('RGBA', (256, 352), (0, 0, 0, 0))
    rows = [(LION, False), (WISP, True), (STEAM, True), (DUMP, False), (IMP, False), (GUARD, False), (CUB, False),
            (LIN, False), (HEARTH, False)]
    for r, (art, flying) in enumerate(rows):
        base = sprite(art)
        if art is LION or art is GUARD:
            base = mirror(base)
        fs = frames(base, flying)
        if art is HEARTH:  # the fire flickers, the stove stays
            fs = [base, sprite([HEARTH[0], '......o..O......', '.....oOooOo.....'] + HEARTH[3:])] * 6
            fs = fs[:11]
        for i, f in enumerate(fs):
            sheet.paste(f, (i * 16, r * 16), f)
    for i, name in enumerate(ORDER):
        r = 9 + i
        for j, f in enumerate(frames(animal(name), True)):
            sheet.paste(f, (j * 16, r * 16), f)
        for j, glow in ((11, False), (12, True)):
            c = caged(name, glow)
            sheet.paste(c, (j * 16, r * 16), c)
    sheet.save(os.path.join(OUT, 'creatures.png'))

#--- Nian, 22x24 ---
NIAN = [
    '..........y...........',
    '.........yy...........',
    '........yYy...........',
    '.......yyy..yy........',
    '....yyyrrryyyyy.......',
    '...yyRRRRRRRyyyy......',
    '..yyRRWkRRRRRyyyy.....',
    '..yRRRWkRRRRRRyyy.....',
    '.yRRRRRRRRRRRRRyyy....',
    '.yRRRRRRRRRRRRRRyy....',
    'yRRwRwRwRRRRRRRRRryy..',
    'yRRkkkkkRRRRRRRRRRryy.',
    '.yRwRwRwRRRRRRRRRRRry.',
    '..yRRRRRRRRRRRRRRRRRr.',
    '...yrrRRRRRRRRRRRRRRr.',
    '....rrRRRRrrRRRRRRRrr.',
    '....rrRRRrrrrRRRRRrrr.',
    '....rrRRrr..rRRRRrr.y.',
    '....rrRr.....rRRr..yy.',
    '....rrr......rrr...y..',
    '....kwk......kwk......',
    '....kkk......kkk......']

def nian():
    base = mirror(sprite(NIAN, w=22, h=24))
    fs = frames(base)
    sheet = Image.new('RGBA', (256, 24), (0, 0, 0, 0))
    for i, f in enumerate(fs):
        sheet.paste(f, (i * 22, 0), f)
    sheet.save(os.path.join(OUT, 'nian.png'))

#--- props: the street's red lantern, out and lit ---
RED_LANTERN = ['.......kk.......',
               '......yyyy......',
               '....RRRRRRRR....',
               '...RRrrrrrrRR...',
               '..RRrrrYYrrrRR..',
               '..RrrrYYYYrrrR..',
               '..RrrrYYYYrrrR..',
               '..RRrrrYYrrrRR..',
               '...RRrrrrrrRR...',
               '....RRRRRRRR....',
               '......yyyy......',
               '.......yy.......',
               '.......n........',
               '.......n........',
               '......nnn.......']

def props():
    sheet = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    lit = sprite(RED_LANTERN)
    out = tint(sprite([r.replace('Y', 'r') for r in RED_LANTERN]), '#301010', 0.55)
    sheet.paste(out, (0, 0), out)
    sheet.paste(lit, (16, 0), lit)
    sheet.save(os.path.join(OUT, 'props.png'))

#--- items, row 29 of items_custom.png ---
ITEMS = [
    RED_LANTERN,
    ['.......n........', '......nn........', '.....n..........', '....yyyy........', '...RRRRRR.......', '..RRrYYrRR......',
     '..RrYYYYrR......', '..RrYYYYrR......', '..RRrYYrRR......', '...RRRRRR.......', '....yyyy........', '.....yy.........'],
    ['......kk........', '......ss........', '.....gGGg.......', '....gOOOOg......', '....gOYOOg......', '....gOOOOg......',
     '....gOOOOg......', '.....gggg.......'],
    ['................', '..RRRRRRRRRRR...', '..RrrrrrrrrrR...', '..RrrryyyrrrR...', '..RrrryYyrrrR...', '..RrrryyyrrrR...',
     '..RrrrrrrrrrR...', '..RRRRRRRRRRR...'],
    ['.....ss.........', '....sSSs........', '...sWWWWs.......', '..sWWWWWWs......', '..sWWWWWWs......', '..sSWWWWSs......',
     '...ssssss.......'],
    ['................', '...PPPPP........', '..PpPpPpP.......', '..pPpPpPp.......', '..PpPpPpP.......', '...PPPPP........'],
    ['....e.E.........', '...eEeEe........', '..eEEeEEe.......', '..EeeEeeE.......', '...eEEEe........', '....eee.........'],
    ['................', '.b......bb......', '.bb..bbbbBb.....', '..bbbbBbbkbb....', '.bb..bbbbbb.....', '.b......bb......'],
    ['................', '...pP...........', '..pPPp..........', '..PppPp.........', '...pPPpp.p......', '....pppPpp......', '.....ppp........'],
    ['................', '...kkkkkk.......', '..kKKkKKKk......', '..kKkKKkKk......', '...kkkkkk.......'],
    ['................', '................', '...sswss........', '..swswsws.......', '.ssssssss.......', '.sSSSSSSs.......',
     '..nnnnnnnn......', '..nNNNNNNn......'],
    ['................', '................', '...eswes........', '..seswses.......', '.sEsssEss.......', '.sSSSSSSs.......',
     '..nnnnnnnn......', '..nNNNNNNn......'],
    ['................', '..b......bb.....', '..bb..bbbBbb....', '...bbbbBbbkbb...', '..bb..bbbbbb....', '.wwwwwwwwwwwww..',
     '..wwwwwwwwwww...'],
    ['................', '................', '...cWcWc........', '..cWpWpWc.......', '.cWWPWPWWc......', '.cSSSSSSSc......',
     '..nnnnnnnn......', '..nNNNNNNn......'],
    ['................', '................', '...WW..WW.......', '..WWWWWWWW......', '..WWkWWWkWW.....', '...WWWWWWW......',
     '..ccccccccc.....', '...ccccccc......'],
]

def items():
    path = os.path.join(A, 'custom', 'items_custom.png')
    sheet = Image.open(path).convert('RGBA')
    y = (448 // 16) * 16
    clear = Image.new('RGBA', (16 * len(ITEMS), 16), (0, 0, 0, 0))
    sheet.paste(clear, (0, y))
    for i, art in enumerate(ITEMS):
        img = sprite(art)
        sheet.paste(img, (i * 16, y), img)
    sheet.save(path)

#--- floors: SPD's tiles, recoloured ---
def recolour(src, dst, hue, sat=1.0, val=1.0, keep_grey=0.0):
    img = Image.open(os.path.join(A, 'environment', src)).convert('RGBA')
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if not a:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            s2 = min(1, (s * (1 - keep_grey) + 0.25 * keep_grey) * sat + 0.12)
            r2, g2, b2 = colorsys.hsv_to_rgb(hue, s2, min(1, v * val))
            px[x, y] = (int(r2 * 255), int(g2 * 255), int(b2 * 255), a)
    img.save(os.path.join(OUT, dst))

def tiles():
    recolour('tiles_city.png', 'tiles_street.png', 0.0, sat=1.1, val=0.95, keep_grey=0.6)
    recolour('tiles_prison.png', 'tiles_kitchen.png', 0.07, sat=1.0, val=1.0, keep_grey=0.5)
    recolour('tiles_caves.png', 'tiles_yard.png', 0.04, sat=1.2, val=0.9, keep_grey=0.5)
    recolour('tiles_city.png', 'tiles_gates.png', 0.40, sat=0.9, val=0.95, keep_grey=0.6)
    recolour('tiles_halls.png', 'tiles_den.png', 0.98, sat=1.2, val=0.85, keep_grey=0.6)

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    creatures()
    nian()
    props()
    items()
    tiles()
    print('done')
