#!/usr/bin/env python3
"""What tools/fork/resolve_merge.py settles by itself in a merge, and what it leaves for a person."""
import unittest

from resolve_merge import balanced, read_wordings, settle_text


def java(ours, base, theirs):
    return settle_text("Foo.java", ours, base, theirs)


class Settled(unittest.TestCase):

    def test_our_wording_goes_on_shattereds_new_line(self):
        self.assertEqual(
            java("if (hero.heroClass.is(HeroClass.MAGE)){\n", "if (hero.heroClass == HeroClass.MAGE){\n",
                 "if (hero.heroClass == HeroClass.MAGE && level > 3){\n"),
            "if (hero.heroClass.is(HeroClass.MAGE) && level > 3){\n")

    def test_shattered_removes_a_line_where_only_the_wording_was_ours(self):
        self.assertEqual(
            java("if (hero.heroClass.is(HeroClass.MAGE)) charge();\n", "if (hero.heroClass == HeroClass.MAGE) charge();\n",
                 ""), "")

    def test_a_line_of_ours_stays_beside_a_changed_one(self):
        base, new, ours = "damage = roll();\n", "strike(enemy, roll(), bonus);\n", "ForkHooks.struck(this);\n"
        self.assertEqual(java(base + ours, base, new), new + ours)
        self.assertEqual(java(ours + base, base, new), ours + new)

    def test_imports_of_both(self):
        self.assertEqual(java("import a.A;\nimport f.Ours;\n", "import a.A;\n", "import a.A;\nimport b.New;\n"),
                         "import a.A;\nimport f.Ours;\nimport b.New;\n")


class LeftForAPerson(unittest.TestCase):

    def test_shattered_removes_what_a_line_of_ours_stood_beside(self):
        self.assertIsNone(java("damage = roll();\nForkHooks.struck(this);\n", "damage = roll();\n", ""))

    def test_both_change_the_same_words(self):
        self.assertIsNone(java("damage = ours();\n", "damage = roll();\n", "damage = theirs();\n"))

    def test_half_a_block_of_ours(self):
        self.assertIsNone(java("if (ForkHooks.may()) {\ndamage = roll();\n", "damage = roll();\n",
                               "strike(enemy, bonus);\n"))


class Pieces(unittest.TestCase):

    def test_balanced(self):
        self.assertTrue(balanced('if (a) { b("{"); } // }\n'))
        self.assertFalse(balanced("}\nelse {\n"))

    def test_every_wording_can_be_read(self):
        for pattern, wording in read_wordings():
            self.assertNotIn("\n", wording)
            pattern.sub(wording, "")  # a group that the pattern lacks would fail here


if __name__ == "__main__":
    unittest.main()
