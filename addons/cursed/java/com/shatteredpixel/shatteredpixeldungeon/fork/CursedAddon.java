/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.CupOfSuffering;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.GarbOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.TomeOfGreed;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.CursedWands;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;

/** The pieces of Cursed Pixel Dungeon that {@link Assembly} puts into the game. */
class CursedAddon {

	static void wands( ForkLoot loot ){
		loot.add(Category.WAND, 2, Feature.CURSED_WANDS, CursedWands.ALL);
		loot.resisted(CursedWands.ALL);
	}

	static void artifacts( ForkLoot loot ){
		loot.add(Category.ARTIFACT, 0.5f, Feature.CURSED_ARTIFACTS, CupOfSuffering.class, GarbOfRetribution.class, TomeOfGreed.class);
	}
}
