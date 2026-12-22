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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Brandistock;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Club;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Cutlass;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.DwarvenAxe;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Falx;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Guandao;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.SpikedKnuckles;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AssassinsBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BattleAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cudgel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dirk;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gauntlet;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Glaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatshield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HandAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Katana;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Quarterstaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarScythe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.Locale;

/**
 * Equipment sets, as in FATE: wearing 2, 3 or 4 matching pieces among helmet, shield, armor and weapon grants a bonus.
 * Armor counts by its weight, and the class armors count for every set, so a set can be kept for the whole run.
 */
public enum GearSet {

	SENTINEL( true, new Class<?>[]{ GuardHelm.class }, new Class<?>[]{ RoyalShield.class, BracedShield.class },
			Shortsword.class, WornShortsword.class, Sword.class, Longsword.class, Greatsword.class, RoundShield.class, Greatshield.class, Rapier.class ),
	WARLORD( true, new Class<?>[]{ HornedHelm.class }, new Class<?>[]{ Buckler.class, BracedShield.class },
			HandAxe.class, BattleAxe.class, Greataxe.class, WarHammer.class, Club.class, DwarvenAxe.class, Flail.class, Gauntlet.class, SpikedKnuckles.class, Falx.class ),
	HUNTER( false, new Class<?>[]{ HunterHood.class, FeatherHeaddress.class }, new Class<?>[]{ Buckler.class },
			Dagger.class, Dirk.class, AssassinsBlade.class, Sai.class, Gloves.class, Crossbow.class, Whip.class, Spear.class, Glaive.class, Katana.class, Scimitar.class, Cutlass.class ),
	ARCHMAGE( false, new Class<?>[]{ SageHat.class, EmeraldCirclet.class }, new Class<?>[]{ RuneShield.class },
			MagesStaff.class, Quarterstaff.class, RunicBlade.class, Sickle.class, WarScythe.class ),
	CRUSADER( true, new Class<?>[]{ HolyCoif.class, DwarvenCrown.class }, new Class<?>[]{ BracedShield.class, RoyalShield.class, RuneShield.class },
			Cudgel.class, Mace.class, WarHammer.class, Sword.class, Longsword.class, Greatsword.class, Guandao.class, Brandistock.class ),
	SUMMONER( false, new Class<?>[]{ DwarvenCrown.class, FeatherHeaddress.class }, new Class<?>[]{ RuneShield.class, Buckler.class },
			com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff.class );

	private final boolean heavy;
	private final Class<?>[] helmets, shields, weapons;

	GearSet( boolean heavy, Class<?>[] helmets, Class<?>[] shields, Class<?>... weapons ){
		this.heavy = heavy;
		this.helmets = helmets;
		this.shields = shields;
		this.weapons = weapons;
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.GEAR_SETS) && Gear.on();
	}

	//subclasses count: unique weapons belong to the set of the weapon they are based on
	private static boolean in( Object item, Class<?>[] classes ){
		if (item == null) return false;
		for (Class<?> c : classes) if (c.isInstance(item)) return true;
		return false;
	}

	private boolean fits( Armor a ){
		if (a == null) return false;
		if (a instanceof ClassArmor) return true;
		return heavy == (a.tier >= 3);
	}

	private boolean fits( Shield s ){
		return s != null && (s instanceof ChaosShield || in(s, shields));
	}

	//the worn helmet or shield starts a set: without either there is nothing to count
	public static int pieces( Hero hero, GearSet set ){
		Helmet h = hero.belongings.helmet();
		Shield s = hero.belongings.shield();
		if ((h == null && s == null) || !on()) return 0;
		int n = 0;
		if (in(h, set.helmets)) n++;
		if (set.fits(s)) n++;
		if (n == 0) return 0;
		if (set.fits(hero.belongings.armor())) n++;
		if (in(hero.belongings.weapon(), set.weapons)) n++;
		return n;
	}

	public String title(){
		return Messages.get(GearSet.class, name().toLowerCase(Locale.ENGLISH));
	}

	private String bonus( int n ){
		return Messages.get(GearSet.class, name().toLowerCase(Locale.ENGLISH) + "_" + n);
	}

	//what the sets a piece belongs to ask for and give, with the bonuses in use highlighted
	static String info( Gear gear ){
		if (!on()) return "";
		StringBuilder s = new StringBuilder();
		Hero hero = Dungeon.hero;
		if (gear instanceof ChaosShield) return "\n\n" + Messages.get(GearSet.class, "any");
		for (GearSet set : values()){
			if (!(gear instanceof Shield ? set.fits((Shield) gear) : in(gear, set.helmets))) continue;
			int n = hero == null ? 0 : pieces(hero, set);
			s.append("\n\n").append(Messages.get(GearSet.class, "header", set.title(), n)).append(" ")
					.append(Messages.get(GearSet.class, "asks_" + set.name().toLowerCase(Locale.ENGLISH)));
			for (int i = 2; i <= 4; i++){
				s.append("\n").append(n >= i ? "_" + i + ":_ " : i + ": ").append(set.bonus(i));
			}
		}
		return s.toString();
	}

	//HeroDetails: what each number of pieces gives, with the bonuses in use highlighted
	public String detail( int pieces ){
		StringBuilder s = new StringBuilder(Messages.get(GearSet.class, "asks_" + name().toLowerCase(Locale.ENGLISH)));
		for (int i = 2; i <= 4; i++){
			s.append("\n\n").append(pieces >= i ? "_" + i + ":_ " : i + ": ").append(bonus(i));
		}
		return s.toString();
	}
}
