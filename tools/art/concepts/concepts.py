"""Turns Jose's upright concept pictures (Dec 27) into hero-select pictures with the soft look of Shattered's
own splash art: the figure fills the height in the middle (all a phone held upright shows), the sides are the
scene's edges, blurred and darkened, as a wide screen shows them; then a little softer, a dark frame and a faint grain.
Run: python3 tools/art/concepts/concepts.py CONCEPT_DIR core/src/main/assets/splashes [hero ...]
It writes painted_<hero>.jpg, which the game scales smoothly like Shattered's own pictures (not as whole pixels).
CONCEPT_DIR holds exile.jpg, sorceress.jpg, elf.jpg, gnoll.jpg, necromancer.jpg, devourer.jpg and doctor.jpg (Jan 1 2027)."""
import sys, os, random
from PIL import Image, ImageFilter, ImageEnhance, ImageOps, ImageChops

W, H = 800, 450          # Shattered's own splash size
HEROES = ['exile', 'sorceress', 'elf', 'gnoll', 'necromancer', 'devourer', 'doctor']


def side(strip, width, flip):
    """A side of the scene from the concept's own edge, stretched outward so the horizon and ground carry on,
    soft-focused and darkened toward the screen's edge. flip: the side is on the left (the strip's left edge is the screen's)."""
    t = strip.resize((width, H), Image.BICUBIC)
    t = t.filter(ImageFilter.GaussianBlur(6))
    t = ImageEnhance.Color(t).enhance(0.8)
    g = Image.linear_gradient('L').rotate(-90 if flip else 90, expand=True).resize((width, H))  # 0 at the screen's edge
    g = g.point(lambda v: int(70 + v * 0.73))
    return Image.composite(t, Image.new('RGB', (width, H)), g)


def splash(src, out, seed):
    c = Image.open(src).convert('RGB')
    cw = round(c.width * H / c.height)
    mid = c.resize((cw, H), Image.LANCZOS)
    sw = (W - cw) // 2
    can = Image.new('RGB', (W, H))
    edge = 52
    can.paste(side(mid.crop((0, 0, edge, H)), sw + 60, True), (0, 0))
    can.paste(side(mid.crop((cw - edge, 0, cw, H)), W - sw - cw + 60, False), (sw + cw - 60, 0))
    # the middle, feathered into the sides
    mask = Image.new('L', (cw, H), 255)
    for x in range(60):
        a = int(255 * (x / 60) ** 1.5)
        for y in range(H):
            mask.putpixel((x, y), a)
            mask.putpixel((cw - 1 - x, y), a)
    can.paste(mid, (sw, 0), mask)
    # Shattered's look: a little softer and duller, a dark frame, a faint grain (Jose, Dec 27: the first try was too grainy)
    can = can.filter(ImageFilter.GaussianBlur(0.6))
    can = ImageEnhance.Color(can).enhance(0.85)
    can = ImageEnhance.Contrast(can).enhance(1.05)
    vig = Image.radial_gradient('L').resize((W, H)).point(lambda v: int(255 - max(0, v - 150) * 0.8))
    can = Image.composite(can, Image.new('RGB', (W, H)), vig)
    rnd = random.Random(seed)
    grain = Image.new('L', can.size)
    grain.putdata([max(0, min(255, int(128 + rnd.gauss(0, 1.5)))) for _ in range(can.width * can.height)])
    can = ImageChops.add(can, Image.merge('RGB', (grain, grain, grain)), scale=1.0, offset=-128)
    can.save(out, quality=90)


if __name__ == '__main__':
    src, dst = sys.argv[1], sys.argv[2]
    pick = sys.argv[3:] or HEROES
    for i, h in enumerate(HEROES):
        if h in pick:
            splash(os.path.join(src, h + '.jpg'), os.path.join(dst, 'painted_' + h + '.jpg'), i)
