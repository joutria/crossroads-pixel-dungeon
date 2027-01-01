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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.HashMap;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the Devourer takes from each family of creatures. Related species feed the same trait, each species gives its
 * own health. What a trait does is in Traits, with the numbers given here for its three ranks.
 */
public enum Trait {

	RAT      ( 4, 7, 10,   "Rat" ),
	SNAKE    ( 8, 14, 20,  "Snake" ),
	GNOLL    ( 5, 8, 12,   "Gnoll GnollGuard GnollSapper GnollGeomancer FrostKobold" ),
	CRAB     ( 1, 2, 3,    "Crab HermitCrab" ),
	SWARM    ( 10, 18, 26, "Swarm Bee" ),
	SLIME    ( 30, 25, 20, "Slime MudSlug RockSnail DeepSnail BurrowWorm GlowWorm" ),
	BONES    ( 15, 25, 35, "Skeleton SkeletonWarrior DeathKnight DreadKnight ExplodingSkull Deathling HollowKnight" ),
	THIEF    ( 8, 14, 20,  "Thief" ),
	SPARK    ( 10, 18, 25, "DM100 DM200 ShockElemental Pylon ElectricEel WindUp TinSoldier" ),
	GUARD    ( 10, 18, 25, "Guard GuardDog Watchman ExSoldier" ),
	NECRO    ( 2, 4, 6,    "Necromancer SoulEater JarOfSouls" ),
	BAT      ( 6, 11, 16,  "Bat AshBat Leech Vampire SmallBat" ),
	BRUTE    ( 15, 30, 45, "Brute" ),
	SHAMAN   ( 15, 25, 35, "Shaman ChaosElemental CourtMage KoboldIcemancer HatMage" ),
	SPIDER   ( 15, 25, 35, "Spinner SpiderServant SpiderGuard SpiderElite SpiderBomber SpiderMind SpiderEgg" ),
	FIRE     ( 0, 15, 30,  "FireElemental Salamander MagmaElemental MagmaColossus CoalImp BurningFist Fizzler" ),
	FROST    ( 0, 20, 35,  "FrostElemental IceElemental ColdSpirit BlizzardSpirit FrostWraith FrostGuardian" ),
	GHOUL    ( 15, 10, 6,  "Ghoul Zombie InfectedPatient PlagueNest PlagueDoctor" ),
	GOLEM    ( 5, 10, 15,  "Golem Statue Gargoyle EarthSpirit StoneGuard CrystalGuardian CrystalWisp CrystalSentry" ),
	WARLOCK  ( 10, 18, 25, "Warlock Succubus" ),
	MONK     ( 20, 14, 9,  "Monk" ),
	WRAITH   ( 4, 7, 10,   "Wraith EnslavedSoul SpiritOfPain MazeGhost GutWraith" ),
	EYE      ( 8, 6, 4,    "Eye YogsEye YogsBrain" ),
	CLAW     ( 15, 25, 35, "Scorpio RipperDemon YogsTeeth MinerMole LabBeast" ),
	PIRANHA  ( 10, 20, 30, "Piranha EelMother" ),
	MIMIC    ( 4, 7, 10,   "Mimic" ),
	ROOT     ( 0, 10, 18,  "RotHeart RotLasher FungalSpinner FungalSentry FungalCore" ),
	SHADE    ( 10, 20, 30, "Shade AbyssNightmare VeilStalker ShadowLord Nightmare DemonSpawner Larva" );

	//meals for each rank: a single one teaches nothing but its taste
	public static final int[] MEALS = { 2, 4, 7 };

	private final int[] values;
	private final String[] species;

	Trait( int one, int two, int three, String species ){
		values = new int[]{ 0, one, two, three };
		this.species = species.split(" ");
	}

	private static final HashMap<String, Trait> BY_SPECIES = new HashMap<>();
	static {
		for (Trait t : values()) for (String s : t.species) BY_SPECIES.put(s, t);
	}

	//for the check that every name still exists
	public String[] species(){
		return species.clone();
	}

	public int value( int rank ){
		return values[rank];
	}

	static int rank( int meals ){
		int r = 0;
		while (r < MEALS.length && meals >= MEALS[r]) r++;
		return r;
	}

	/** Its own family, or that of the species it descends from, or the closest one. */
	public static Trait of( Mob mob ){
		for (Class<?> c = mob.getClass(); c != null && c != Mob.class; c = c.getSuperclass()){
			Trait t = BY_SPECIES.get(c.getSimpleName());
			if (t != null) return t;
		}
		if (Char.hasProp(mob, Char.Property.FIERY))     return FIRE;
		if (Char.hasProp(mob, Char.Property.ICY))       return FROST;
		if (Char.hasProp(mob, Char.Property.ELECTRIC))  return SPARK;
		if (Char.hasProp(mob, Char.Property.ACIDIC))    return SLIME;
		if (Char.hasProp(mob, Char.Property.INORGANIC)) return GOLEM;
		if (Char.hasProp(mob, Char.Property.UNDEAD))    return BONES;
		if (Char.hasProp(mob, Char.Property.DEMONIC))   return CLAW;
		return mob.flying ? BAT : GNOLL;
	}

	private String key(){
		return "trait_" + name().toLowerCase(Locale.ENGLISH);
	}

	public String title(){
		return Messages.get(Belly.class, key());
	}

	public String desc(){
		return Messages.get(Belly.class, key() + "_desc");
	}

	/** What it does at one rank only: of "_15%/25%/35%_", the number that counts. */
	public String desc( int rank ){
		Matcher m = THREE.matcher(desc());
		StringBuffer txt = new StringBuffer();
		while (m.find()) m.appendReplacement(txt, Matcher.quoteReplacement("_" + m.group(Math.max(1, rank)) + m.group(4) + "_"));
		return m.appendTail(txt).toString();
	}

	private static final Pattern THREE = Pattern.compile("_(\\d+%?)/(\\d+%?)/(\\d+%?)([^_]*)_");

	/** Pairs that make something new inside a Chimera. */
	public enum Blend {
		THIRSTY_FIRE ( BAT, FIRE ),
		SPIKED_SHELL ( CRAB, BONES ),
		VENOM        ( SPIDER, CLAW ),
		TREASURE     ( THIEF, MIMIC ),
		LIVE_WATER   ( SPARK, PIRANHA ),
		FLOW         ( SNAKE, MONK ),
		BANQUET      ( GHOUL, RAT ),
		PHANTOM      ( SHADE, WRAITH ),
		WAR_BLOOD    ( BRUTE, GNOLL ),
		PERMAFROST   ( FROST, GOLEM );

		public final Trait one, two;

		Blend( Trait one, Trait two ){
			this.one = one;
			this.two = two;
		}

		private String key(){
			return "blend_" + name().toLowerCase(Locale.ENGLISH);
		}

		public String title(){
			return Messages.get(Belly.class, key());
		}

		public String desc(){
			return Messages.get(Belly.class, key() + "_desc", one.title(), two.title());
		}
	}
}
