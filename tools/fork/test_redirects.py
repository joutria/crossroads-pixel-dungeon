#!/usr/bin/env python3
"""What tools/fork/redirects.py (and the build, which reads the same list) does with Shattered's code: a pretend Shattered update
that calls what we changed goes to ours, and a rule whose line Shattered changed stops the checks with what to do."""
import os
import tempfile
import unittest

import redirects
from redirects import Layer, read_rules

SPD = 'com/shatteredpixel/shatteredpixeldungeon/'
FILES = [SPD + 'items/trinkets/' + n + '.java' for n in ('Trinket', 'TrinketCatalyst', 'MossyClump', 'RatSkull')] + \
        [SPD + 'actors/hero/Hero.java', SPD + 'scenes/RankingsScene.java', SPD + 'windows/WndHero.java']

RULES = '''import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.ForkStatsTab

# The Rat King counts as each of Shattered's six heroes
everywhere: heroClass == HeroClass\\.(WARRIOR|MAGE|ROGUE|HUNTRESS|DUELIST|CLERIC)\\b  =>  heroClass.is(HeroClass.$1)
  except scenes/RankingsScene.java: rec.heroClass == HeroClass.ROGUE
everywhere: ((?:\\(\\(Hero\\) ?\\w+\\)|\\b[\\w.]+)\\.|\\b)heroClass != HeroClass\\.(WARRIOR|MAGE|ROGUE|HUNTRESS|DUELIST|CLERIC)\\b  =>  !$1heroClass.is(HeroClass.$2)

# A trinket can also be held as an ability
everywhere: \\bDungeon\\.hero\\.belongings\\.getItem\\(({trinket})\\.class\\)  =>  ForkHooks.trinket($1.class)

# Our stats tab
in windows/WndHero.java: stats = new StatsTab();  =>  stats = new ForkStatsTab(WIDTH, HEIGHT);
'''


def layer(files=FILES, rules=RULES):
    with tempfile.NamedTemporaryFile('w', suffix='.txt', delete=False, encoding='utf-8') as f:
        f.write(rules)
    try:
        return Layer(files, f.name)
    finally:
        os.unlink(f.name)


def java(*lines):
    return '\n'.join(('package com.shatteredpixel.shatteredpixeldungeon.actors.hero;', '') + lines)


class AShatteredUpdate(unittest.TestCase):
    """lines a new release of Shattered could bring, calling what we changed"""

    def test_a_new_check_of_the_heros_class_counts_the_rat_king(self):
        l = layer()
        out = l.transform(SPD + 'actors/hero/Hero.java', java('\t\tif (hero.heroClass == HeroClass.MAGE && level > 3){'))
        self.assertEqual(out.split('\n')[2], '\t\tif (hero.heroClass.is(HeroClass.MAGE) && level > 3){')

    def test_not_a_class_check(self):
        out = layer().transform(SPD + 'actors/hero/Hero.java',
                                java('if (((Hero) ch).heroClass != HeroClass.ROGUE || Dungeon.hero.heroClass != HeroClass.CLERIC) {'))
        self.assertEqual(out.split('\n')[2], 'if (!((Hero) ch).heroClass.is(HeroClass.ROGUE) || !Dungeon.hero.heroClass.is(HeroClass.CLERIC)) {')

    def test_a_hero_of_ours_is_compared_as_shattered_wrote_it(self):
        line = 'if (heroClass == HeroClass.ELF) grow();'
        self.assertEqual(layer().transform(SPD + 'actors/hero/Hero.java', java(line)).split('\n')[2], line)

    def test_a_new_trinket_of_shattered_is_looked_up_through_ours(self):
        files = FILES + [SPD + 'items/trinkets/GlassEye.java']  # a trinket that does not exist yet
        out = layer(files).transform(SPD + 'items/trinkets/GlassEye.java',
                                     java('GlassEye eye = Dungeon.hero.belongings.getItem(GlassEye.class);'))
        self.assertIn('GlassEye eye = ForkHooks.trinket(GlassEye.class);', out)

    def test_what_is_not_a_trinket_stays_theirs(self):
        line = 'SpiritBow bow = Dungeon.hero.belongings.getItem(SpiritBow.class);'
        self.assertEqual(layer().transform(SPD + 'actors/buffs/SnipersMark.java', java(line)).split('\n')[2], line)

    def test_the_line_we_replace_is_ours_with_its_indent_and_import(self):
        l = layer()
        out = l.transform(SPD + 'windows/WndHero.java', java('\t\tstats = new StatsTab();', 'add( stats );')).split('\n')
        self.assertEqual(out[2], '\t\tstats = new ForkStatsTab(WIDTH, HEIGHT);')
        self.assertEqual(out[0], 'package com.shatteredpixel.shatteredpixeldungeon.actors.hero;'
                                 ' import com.shatteredpixel.shatteredpixeldungeon.fork.hero.ForkStatsTab;')
        self.assertFalse([p for p in l.problems() if 'WndHero' in p])

    def test_line_numbers_stay_those_of_shattereds_file(self):
        text = java('// heroClass == HeroClass.MAGE', '/* x', ' * heroClass == HeroClass.MAGE', ' */',
                    'String s = "a // b"; if (heroClass == HeroClass.MAGE) go(); // heroClass == HeroClass.MAGE')
        out = layer().transform(SPD + 'actors/hero/Hero.java', text).split('\n')
        self.assertEqual(len(out), len(text.split('\n')))
        self.assertEqual(out[2:6], text.split('\n')[2:6])  # comments are never changed
        self.assertEqual(out[6], 'String s = "a // b"; if (heroClass.is(HeroClass.MAGE)) go(); // heroClass == HeroClass.MAGE')

    def test_where_shattereds_own_call_is_right(self):
        line = 'if (rec.heroClass == HeroClass.ROGUE){'
        l = layer()
        self.assertEqual(l.transform(SPD + 'scenes/RankingsScene.java', java(line)).split('\n')[2], line)


class WhenShatteredChangesALineWeRedirect(unittest.TestCase):

    def test_the_checks_stop_and_say_what_to_do(self):
        l = layer()
        l.transform(SPD + 'windows/WndHero.java', java('stats = new StatsTab(this);'))  # Shattered changed it
        problems = l.problems()
        self.assertEqual(len(problems), 2, problems)  # that line, and the exception of RankingsScene found nothing
        line = [p for p in problems if 'WndHero' in p][0]
        self.assertIn('Shattered no longer has the line `stats = new StatsTab();` in windows/WndHero.java', line)
        self.assertIn('write this rule for its new line', line)
        self.assertTrue([p for p in problems if 'RankingsScene' in p and 'Remove this exception' in p])


class TheList(unittest.TestCase):

    def test_every_rule_can_be_read(self):
        imports, rules = read_rules()
        self.assertTrue(imports and rules)
        for r in rules:
            self.assertNotIn('\n', r.new)
            if r.kind == 'in':
                self.assertTrue(os.path.exists(os.path.join(redirects.ROOT, redirects.JAVA, SPD, r.where)), r.where)

    def test_todays_code_is_redirected_without_problems(self):
        l, _ = redirects.run_tree()
        self.assertEqual(l.problems(), [])
        self.assertGreater(len(l.lines), 100)

    def test_java_groups_are_read_as_python_groups(self):
        self.assertEqual(redirects.java_replacement('!$1heroClass.is(HeroClass.$2)'), r'!\1heroClass.is(HeroClass.\2)')


if __name__ == '__main__':
    unittest.main()
