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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ConjurerAbilities;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.DemolitionBomb;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.ShockBomb;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.WebBomb;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Staffs;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.ConjuredBlade;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfConjuration;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfCrystal;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfReflection;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfStars;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfStench;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;

/** The pieces of Summoning Pixel Dungeon that {@link Assembly} puts into the game. */
class SummoningAddon {

	static void wands( ForkLoot loot ){
		loot.add(Category.WAND, 2, Feature.SUMMONING_WANDS,
				WandOfStars.class, WandOfConjuration.class, WandOfReflection.class, WandOfCrystal.class, WandOfStench.class);
		loot.resisted(WandOfStars.class, ConjuredBlade.class, WandOfReflection.class, WandOfCrystal.class);
	}

	//about one weapon in six
	static void staffs( ForkLoot loot ){
		Category[] tiers = { Category.WEP_T2, Category.WEP_T3, Category.WEP_T4, Category.WEP_T5 };
		for (int i = 0; i < Staffs.ALL.length; i++) loot.add(tiers[i / 4], 0.5f, Feature.SUMMON_STAFFS, Staffs.ALL[i]);
	}

	static void webBomb( ForkLoot.Bombs bombs ){
		bombs.add(ScrollOfTerror.class, WebBomb.class, 1);
	}

	static void strongBombs( ForkLoot.Bombs bombs ){
		bombs.add(PotionOfParalyticGas.class, ShockBomb.class, 2);
		bombs.add(ScrollOfRetribution.class, DemolitionBomb.class, 4);
	}

	static ArmorAbility[] abilities( HeroClass cls ){
		if (cls != HeroClass.CONJURER) return null;
		return new ArmorAbility[]{ new ConjurerAbilities.GreatCall(), new ConjurerAbilities.SoulSwap(), new ConjurerAbilities.Sacrifice() };
	}
}
