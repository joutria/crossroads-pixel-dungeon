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
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.DizzyBomb;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Binding;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Brandistock;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Charging;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Club;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Culling;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Cutlass;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.DwarvenAxe;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Falx;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Guandao;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Initializing;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Melding;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.SpikedKnuckles;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import java.util.List;

/** The pieces of Renewed Pixel Dungeon that {@link Assembly} puts into the game. */
class RenewedAddon {

	static void weapons( ForkLoot loot ){
		loot.add(Category.WEP_T2, 1, Feature.RENEWED_WEAPONS, SpikedKnuckles.class, Cutlass.class, Brandistock.class);
		loot.add(Category.WEP_T3, 1, Feature.RENEWED_WEAPONS, Club.class);
		loot.add(Category.WEP_T4, 1, Feature.RENEWED_WEAPONS, DwarvenAxe.class, Falx.class);
		loot.add(Category.WEP_T5, 1, Feature.RENEWED_WEAPONS, Guandao.class);
	}

	static void enchants( List<Class<?>> enchants ){
		if (!ForkSettings.on(Feature.RENEWED_ENCHANTS)) return;
		enchants.add(Culling.class);
		enchants.add(Initializing.class);
		enchants.add(Binding.class);
	}

	static void glyphs( List<Class<?>> glyphs ){
		if (!ForkSettings.on(Feature.RENEWED_ENCHANTS)) return;
		glyphs.add(Melding.class);
		glyphs.add(Charging.class);
	}

	static void dizzyBomb( ForkLoot.Bombs bombs ){
		bombs.add(PotionOfLevitation.class, DizzyBomb.class, 1);
	}
}
