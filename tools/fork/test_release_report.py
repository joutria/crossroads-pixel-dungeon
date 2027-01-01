#!/usr/bin/env python3
"""What tools/fork/release_report.py finds in a new Shattered release."""
import re
import unittest

from release_report import BRANCH, CONVERSION, added_lines, class_names, enum_values, loot_lists, needs_wording, text_keys, wordings, written


class Found(unittest.TestCase):

    def test_classes_but_not_words_in_comments_or_texts(self):
        self.assertEqual(class_names('/* a class Old */ public class Ring { //class Not\n static class Seed {} String s = "class No"; }'),
                         {'Ring', 'Seed'})

    def test_values_of_an_enum(self):
        text = 'public enum HeroClass {\n WARRIOR( Sub.A, Sub.B ), //the first, LAST\n MAGE( Sub.C ){ int x(){ return ONE; } },\n CLERIC;\n int OTHER, MORE;\n}'
        self.assertEqual(enum_values(text), ['WARRIOR', 'MAGE', 'CLERIC'])

    def test_loot_of_each_category(self):
        text = '\t\t\tARTIFACT.classes = new Class<?>[]{\n A.class,\n //B.class,\n C.class\n };\n\t\t\tRING.classes = new Class<?>[]{ D.class };'
        self.assertEqual(loot_lists(text), {'ARTIFACT': ['A', 'C'], 'RING': ['D']})

    def test_floors_that_are_ours(self):
        for line in ('if (Dungeon.branch == 2) {', 'branch = 3;', 'new LevelTransition(this, cell, LevelTransition.Type.BRANCH_EXIT, 5, 2, LevelTransition.Type.X)'):
            self.assertTrue(BRANCH.search(line), line)
        for line in ('if (Dungeon.branch == 1) {', 'Dungeon.branch != 0', 'branch = 0;', 'new LevelTransition(this, cell, LevelTransition.Type.BRANCH_EXIT, 5, 1, LevelTransition.Type.X)'):
            self.assertFalse(BRANCH.search(line), line)

    def test_lines_without_our_wording(self):
        rules = wordings()
        self.assertEqual(needs_wording('protected synchronized void onRemove() {', rules), 'protected void onRemove() {')
        self.assertIsNone(needs_wording('protected void onRemove() {', rules))
        self.assertIsNone(needs_wording('x(); //protected synchronized void onRemove()', rules))
        # the build redirects these, Shattered's files keep its words (tools/fork/redirects.txt)
        self.assertIsNone(needs_wording('if (hero.heroClass == HeroClass.MAGE){', rules))

    def test_older_saves(self):
        self.assertTrue(CONVERSION.search('if (version < ShatteredPixelDungeon.v4_1_0){'))

    def test_keys_and_added_lines(self):
        self.assertEqual(text_keys('#a=b\nitems.x.name=y = z\n\n'), {'items.x.name'})
        self.assertEqual(added_lines('--- a/F\n+++ b/F\n@@ -1 +1 @@\n-old\n+new\n--- a/G\n+++ /dev/null\n-x\n'), [('F', 'new')])

    def test_the_page(self):
        page = written('v2', 'v1', [('Names', ['`A`'])], [('New', ['B'])])
        self.assertTrue(re.search(r'To settle.*Names.*- \[ \] `A`.*To know.*New.*- B', page, re.S))
        self.assertIn('Nothing to settle', written('v2', 'v1', [], []))


if __name__ == '__main__':
    unittest.main()
