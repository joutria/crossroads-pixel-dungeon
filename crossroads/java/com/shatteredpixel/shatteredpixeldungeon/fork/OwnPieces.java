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
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.DevourAbilities;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.TimeAbilities;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.ForkTrinkets;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.Arbalest;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.BarbedWhip;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.BeardedAxe;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.Buckler;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.Chain;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.Claws;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.Halberd;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.HandCrossbow;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.KiteShield;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.Pike;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.Stiletto;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;

/** Our own pieces, and those that mix several versions. {@link Assembly} puts them into the game. */
class OwnPieces {

	//trinkets from ARranged and Magic Ling, as likely as SPD's own
	static void trinkets( ForkLoot loot ){
		loot.add(Category.TRINKET, 1, Feature.MOD_TRINKETS, ForkTrinkets.ALL);
	}

	//weapons for the families that had few, as likely as SPD's own of their tier
	static void weapons( ForkLoot loot ){
		loot.add(Category.WEP_T2, 2, Feature.FORK_WEAPONS, Buckler.class, Chain.class);
		loot.add(Category.WEP_T3, 2, Feature.FORK_WEAPONS, Stiletto.class, BeardedAxe.class, Pike.class, HandCrossbow.class);
		loot.add(Category.WEP_T4, 2, Feature.FORK_WEAPONS, KiteShield.class, Halberd.class, Claws.class);
		loot.add(Category.WEP_T5, 2, Feature.FORK_WEAPONS, RitualDagger.class, BarbedWhip.class, Arbalest.class);
	}

	static ArmorAbility[] abilities( HeroClass cls ){
		if (cls == HeroClass.DEVOURER) return new ArmorAbility[]{ new DevourAbilities.FeedingFrenzy(), new DevourAbilities.Spew(), new DevourAbilities.LongTongue() };
		if (cls != HeroClass.TIME_SHIFTER) return null;
		return new ArmorAbility[]{ new TimeAbilities.StoppedHour(), new TimeAbilities.Echo(), new TimeAbilities.ThousandYears() };
	}
}
