# Painted hero pictures from concepts

Jose's concept pictures (Dec 27, upright, 756x1344) for the Exile, Sorceress, Elf, Gnoll and Necromancer, and the
Doctor's (Jan 1), turned into hero-select pictures with the soft, grainy look of Shattered's own splash art (800x450 jpg, scaled smoothly):

    python3 tools/art/concepts/concepts.py CONCEPT_DIR core/src/main/assets/splashes [hero ...]

CONCEPT_DIR holds exile.jpg, sorceress.jpg, elf.jpg, gnoll.jpg, necromancer.jpg and doctor.jpg. The figure fills the height in
the middle, which is all a phone held upright shows; on a wide screen the sides are the concept's own edges,
stretched outward, soft-focused and darkened. Then a little softer, a dark frame and a faint grain (a first try with
fewer colours and heavy grain was too grainy).
