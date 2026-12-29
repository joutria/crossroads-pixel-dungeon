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
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.FloorBeacon;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.Blinding;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.Stunning;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfAvalanche;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;
import java.util.List;

/** The pieces of older versions of Shattered that {@link Assembly} puts back into the game. */
class OldShatteredAddon {

	static void wands( ForkLoot loot ){
		loot.add(Category.WAND, 3, Feature.RESTORED_WANDS,
				WandOfBlink.class, WandOfFlock.class, WandOfTeleportation.class, WandOfAvalanche.class);
		loot.resisted(WandOfAvalanche.class);
	}

	static void artifacts( ForkLoot loot ){
		loot.add(Category.ARTIFACT, 1, Feature.RESTORED_ARTIFACTS, FloorBeacon.class, CapeOfThorns.class);
	}

	static void enchants( List<Class<?>> enchants ){
		if (!ForkSettings.on(Feature.OLD_ENCHANTMENTS)) return;
		enchants.add(Stunning.class);
		enchants.add(Blinding.class);
	}
}
