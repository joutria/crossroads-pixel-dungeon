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

package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.BracedShield;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Buckler;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.ChaosShield;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.DwarvenCrown;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.EmeraldCirclet;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.FeatherHeaddress;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.GuardHelm;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.HolyCoif;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.HornedHelm;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.HunterHood;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.RoyalShield;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.RuneShield;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.SageHat;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfConjuration;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfStars;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfStench;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.GameMath;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

/**
 * A choice of one item out of three, themed after the hero's class (idea from Renewed PD).
 * New runs find it in the backpack on the first floor; runs saved before this get it the next time they are opened,
 * with levels to match how deep they are.
 */
public class StartGift {

	private static final String KEY = "start_gift";

	private static Class<?>[] choices( HeroClass cls ){
		switch (cls){
			case WARRIOR: default: return new Class<?>[]{ GuardHelm.class, BracedShield.class, RingOfTenacity.class };
			case MAGE:        return new Class<?>[]{ SageHat.class, RuneShield.class, WandOfStars.class };
			case ROGUE:       return new Class<?>[]{ HunterHood.class, Buckler.class, RingOfEvasion.class };
			case HUNTRESS:    return new Class<?>[]{ FeatherHeaddress.class, HunterHood.class, RingOfSharpshooting.class };
			case DUELIST:     return new Class<?>[]{ EmeraldCirclet.class, Buckler.class, RingOfFuror.class };
			case CLERIC:      return new Class<?>[]{ HolyCoif.class, RoyalShield.class, RingOfTenacity.class };
			case SORCERESS:   return new Class<?>[]{ EmeraldCirclet.class, RuneShield.class, WandOfStench.class };
			case EXILE:       return new Class<?>[]{ HornedHelm.class, Buckler.class, RingOfForce.class };
			case NECROMANCER: return new Class<?>[]{ DwarvenCrown.class, ChaosShield.class, WandOfConjuration.class };
			case GNOLL:       return new Class<?>[]{ HornedHelm.class, BracedShield.class, com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting.class };
			case DOCTOR:      return new Class<?>[]{ EmeraldCirclet.class, Buckler.class, WandOfStench.class };
			case HIGH_PRIEST: return new Class<?>[]{ HolyCoif.class, RoyalShield.class, com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy.class };
			case TIME_SHIFTER: return new Class<?>[]{ EmeraldCirclet.class, BracedShield.class, RingOfFuror.class };
			case DEVOURER:    return new Class<?>[]{ HornedHelm.class, Buckler.class, RingOfFuror.class };
			case CONJURER:    return new Class<?>[]{ DwarvenCrown.class, com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Staffs.Crab.class, WandOfConjuration.class };
			case RAT_KING:    return new Class<?>[]{ DwarvenCrown.class, RoyalShield.class, com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.class };
			case ELF:         return new Class<?>[]{ HunterHood.class, FeatherHeaddress.class, WandOfRegrowth.class };
		}
	}

	//ForkHooks.levelSwitched
	public static void check( Hero hero ){
		if (!ForkSettings.on(ForkSettings.Feature.START_GIFT) || ForkQuests.get(KEY) > 0) return;
		ForkQuests.set(KEY, 1);
		RewardParcel.leave(Messages.get(StartGift.class, "title"), Messages.get(StartGift.class, "text"),
				options(hero, ForkRegions.deepestShown()));
		GLog.p(Messages.get(StartGift.class, "found"));
	}

	public static ArrayList<Item> options( Hero hero, int depth ){
		ArrayList<Item> list = new ArrayList<>();
		for (Class<?> c : choices(hero.heroClass)){
			Item i = (Item) Reflection.newInstance(c);
			if (i instanceof Gear){
				if (!Gear.on()) continue;
				((Gear) i).tier = (int) GameMath.gate(1, 1 + depth / 5, 5);
				i.level(1 + depth / 8);
			} else {
				i.level(depth / 8);
			}
			list.add(i);
		}
		//without helmets and shields: other rings and wands, so that there are always three
		while (list.size() < 3){
			Item i = Generator.randomUsingDefaults(list.size() == 1 ? Generator.Category.WAND : Generator.Category.RING);
			i.level(depth / 8);
			boolean repeated = false;
			for (Item other : list) if (other.getClass() == i.getClass()) repeated = true;
			if (!repeated) list.add(i);
		}
		for (Item i : list){
			i.cursed = false;
			i.identify(false);
		}
		return list;
	}
}
