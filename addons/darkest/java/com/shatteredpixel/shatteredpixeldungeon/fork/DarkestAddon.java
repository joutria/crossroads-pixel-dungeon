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
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ArcaneWard;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ExileCry;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.LanceCharge;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.LastDrink;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.Malediction;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.Starfall;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.CloakOfSheep;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.CrackedCoin;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyeOfElderLeft;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyeOfElderRight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.GoldPlatedStatue;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandOfElder;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandOfMidas;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandleOfAbyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HeartOfSatan;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.ManifoldShield;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;

/** The pieces of Darkest Pixel Dungeon that {@link Assembly} puts into the game. */
class DarkestAddon {

	//the merged Eyes of the Elder only come from merging the two halves
	static void artifacts( ForkLoot loot ){
		loot.add(Category.ARTIFACT, 0.5f, Feature.DARKEST_ARTIFACTS,
				CloakOfSheep.class, CrackedCoin.class, EyeOfElderLeft.class, EyeOfElderRight.class, GoldPlatedStatue.class,
				HandOfElder.class, HandleOfAbyss.class, HeartOfSatan.class, ManifoldShield.class, HandOfMidas.class);
	}

	static ArmorAbility[] abilities( HeroClass cls ){
		switch (cls){
			case SORCERESS: return new ArmorAbility[]{ new Starfall(), new Malediction(), new ArcaneWard() };
			case EXILE:     return new ArmorAbility[]{ new LanceCharge(), new ExileCry(), new LastDrink() };
			default:        return null;
		}
	}
}
