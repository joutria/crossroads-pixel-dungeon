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

import com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons.*;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.FloorBeacon;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.CloakOfSheep;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.CrackedCoin;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyeOfElderLeft;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyeOfElderRight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.GoldPlatedStatue;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandOfElder;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandleOfAbyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HeartOfSatan;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.ManifoldShield;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandOfMidas;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfAvalanche;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.DemolitionBomb;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.DizzyBomb;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.ShockBomb;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.WebBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Adds the fork's items to SPD's loot tables without editing SPD's own lists.
 * Fork items are appended after SPD's entries, and their drop weight is set to 0
 * at the start of each game when their feature is switched off.
 */
public class ForkLoot {

	private static class Entry {
		Generator.Category cat;
		int index;
		float prob;
		ForkSettings.Feature feature;
	}

	private static final ArrayList<Entry> entries = new ArrayList<>();

	/**
	 * Hook from the end of Generator.Category's static setup.
	 */
	public static void registerItems(){
		if (!entries.isEmpty()) return;

		add(Generator.Category.WAND, WandOfBlink.class,         3, ForkSettings.Feature.RESTORED_WANDS);
		add(Generator.Category.WAND, WandOfFlock.class,         3, ForkSettings.Feature.RESTORED_WANDS);
		add(Generator.Category.WAND, WandOfTeleportation.class, 3, ForkSettings.Feature.RESTORED_WANDS);
		add(Generator.Category.WAND, WandOfAvalanche.class,     3, ForkSettings.Feature.RESTORED_WANDS);

		//wands from Summoning PD
		for (Class<?> cls : new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfStars.class, com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfConjuration.class, com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfReflection.class, com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfCrystal.class, com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfStench.class }){
			add(Generator.Category.WAND, cls, 2, ForkSettings.Feature.SUMMONING_WANDS);
		}

		//weapons from Renewed PD
		add(Generator.Category.WEP_T2, com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.SpikedKnuckles.class, 1, ForkSettings.Feature.RENEWED_WEAPONS);
		add(Generator.Category.WEP_T2, com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Cutlass.class, 1, ForkSettings.Feature.RENEWED_WEAPONS);
		add(Generator.Category.WEP_T2, com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Brandistock.class, 1, ForkSettings.Feature.RENEWED_WEAPONS);
		add(Generator.Category.WEP_T3, com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Club.class, 1, ForkSettings.Feature.RENEWED_WEAPONS);
		add(Generator.Category.WEP_T4, com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.DwarvenAxe.class, 1, ForkSettings.Feature.RENEWED_WEAPONS);
		add(Generator.Category.WEP_T4, com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Falx.class, 1, ForkSettings.Feature.RENEWED_WEAPONS);
		add(Generator.Category.WEP_T5, com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Guandao.class, 1, ForkSettings.Feature.RENEWED_WEAPONS);

		//summoning staffs: about one weapon in six
		Generator.Category[] tiers = { Generator.Category.WEP_T2, Generator.Category.WEP_T3, Generator.Category.WEP_T4, Generator.Category.WEP_T5 };
		for (int i = 0; i < com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Staffs.ALL.length; i++){
			add(tiers[i / 4], com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Staffs.ALL[i], 0.5f, ForkSettings.Feature.SUMMON_STAFFS);
		}

		//from Cursed PD
		for (Class<?> cls : com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.CursedWands.ALL){
			add(Generator.Category.WAND, cls, 2, ForkSettings.Feature.CURSED_WANDS);
		}
		for (Class<?> cls : new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.CupOfSuffering.class, com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.GarbOfRetribution.class, com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.TomeOfGreed.class }){
			add(Generator.Category.ARTIFACT, cls, 0.5f, ForkSettings.Feature.CURSED_ARTIFACTS);
		}

		//trinkets, as likely as SPD's own
		for (Class<?> cls : com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.ForkTrinkets.ALL){
			add(Generator.Category.TRINKET, cls, 1, ForkSettings.Feature.MOD_TRINKETS);
		}

		add(Generator.Category.ARTIFACT, FloorBeacon.class,     1, ForkSettings.Feature.RESTORED_ARTIFACTS);
		add(Generator.Category.ARTIFACT, CapeOfThorns.class,    1, ForkSettings.Feature.RESTORED_ARTIFACTS);

		//Darkest PD artifacts; the merged Eyes of the Elder only come from merging the two halves
		for (Class<?> cls : new Class<?>[]{ CloakOfSheep.class, CrackedCoin.class, EyeOfElderLeft.class,
				EyeOfElderRight.class, GoldPlatedStatue.class, HandOfElder.class, HandleOfAbyss.class,
				HeartOfSatan.class, ManifoldShield.class, HandOfMidas.class }){
			add(Generator.Category.ARTIFACT, cls, 0.5f, ForkSettings.Feature.DARKEST_ARTIFACTS);
		}

		//weapons for the families that had few, as likely as SPD's own of their tier
		ForkSettings.Feature weapons = ForkSettings.Feature.FORK_WEAPONS;
		add(Generator.Category.WEP_T2, Buckler.class,      2, weapons);
		add(Generator.Category.WEP_T2, Chain.class,        2, weapons);
		add(Generator.Category.WEP_T3, Stiletto.class,     2, weapons);
		add(Generator.Category.WEP_T3, BeardedAxe.class,   2, weapons);
		add(Generator.Category.WEP_T3, Pike.class,         2, weapons);
		add(Generator.Category.WEP_T3, HandCrossbow.class, 2, weapons);
		add(Generator.Category.WEP_T4, KiteShield.class,   2, weapons);
		add(Generator.Category.WEP_T4, Halberd.class,      2, weapons);
		add(Generator.Category.WEP_T4, Claws.class,        2, weapons);
		add(Generator.Category.WEP_T5, RitualDagger.class, 2, weapons);
		add(Generator.Category.WEP_T5, BarbedWhip.class,   2, weapons);
		add(Generator.Category.WEP_T5, Arbalest.class,     2, weapons);
	}

	/**
	 * Generator.restoreFromBundle: a save from before the last artifacts were added keeps what it had already dropped.
	 * False for saves older than the fork's artifacts, which SPD converts by itself.
	 */
	public static boolean olderArtifacts( float[] saved, float[] now ){
		int own = now.length;
		for (Entry e : entries) if (e.cat == Generator.Category.ARTIFACT) own = Math.min(own, e.index);
		if (saved.length < own || saved.length > now.length) return false;
		System.arraycopy(saved, 0, now, 0, saved.length);
		return true;
	}

	/** Hooks from Bomb.EnhanceBomb's static setup. */
	public static void registerBombs( java.util.Map<Class<? extends Item>, Class<? extends Bomb>> recipes ){
		if (!ForkSettings.on(ForkSettings.Feature.MOD_BOMBS)) return;
		recipes.put(ScrollOfTerror.class,          WebBomb.class);
		recipes.put(PotionOfLevitation.class,      DizzyBomb.class);
		recipes.put(PotionOfParalyticGas.class,    ShockBomb.class);
		recipes.put(ScrollOfRetribution.class,     DemolitionBomb.class);
	}

	public static void registerBombCosts( java.util.Map<Class<? extends Bomb>, Integer> costs ){
		costs.put(WebBomb.class,        1);
		costs.put(DizzyBomb.class,      1);
		costs.put(ShockBomb.class,      2);
		costs.put(DemolitionBomb.class, 4);
	}

	/** Hook from Catalog's static setup. */
	public static Class<?>[] modBombs(){
		return new Class<?>[]{ WebBomb.class, DizzyBomb.class, ShockBomb.class, DemolitionBomb.class };
	}

	private static void add( Generator.Category cat, Class<?> cls, float prob, ForkSettings.Feature feature ){
		int idx = cat.classes.length;
		cat.classes = Arrays.copyOf(cat.classes, idx+1);
		cat.classes[idx] = cls;
		if (cat.defaultProbs != null) {
			cat.defaultProbs = Arrays.copyOf(cat.defaultProbs, idx + 1);
			cat.defaultProbs[idx] = prob;
		}
		if (cat.defaultProbs2 != null) {
			cat.defaultProbs2 = Arrays.copyOf(cat.defaultProbs2, idx + 1);
			cat.defaultProbs2[idx] = prob;
		}
		cat.probs = Arrays.copyOf(cat.probs, idx+1);
		cat.probs[idx] = prob;

		Entry e = new Entry();
		e.cat = cat;
		e.index = idx;
		e.prob = prob;
		e.feature = feature;
		entries.add(e);
	}

	/**
	 * Hook from the start of Generator.fullReset: applies the feature switches to a new game's loot.
	 */
	public static void applySettings(){
		for (Entry e : entries){
			float p = ForkSettings.on(e.feature) ? e.prob : 0;
			if (e.cat.defaultProbs != null)  e.cat.defaultProbs[e.index] = p;
			if (e.cat.defaultProbs2 != null) e.cat.defaultProbs2[e.index] = p;
			if (e.cat.defaultProbsTotal != null) {
				e.cat.defaultProbsTotal[e.index] = (e.cat.defaultProbs != null ? e.cat.defaultProbs[e.index] : 0)
						+ (e.cat.defaultProbs2 != null ? e.cat.defaultProbs2[e.index] : 0);
			}
			e.cat.probs[e.index] = p;
		}
		//damaging fork wands are resisted by the Anti-Magic glyph like SPD's own
		AntiMagic.RESISTS.add(WandOfAvalanche.class);
		AntiMagic.RESISTS.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfStars.class);
		AntiMagic.RESISTS.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.ConjuredBlade.class);
		AntiMagic.RESISTS.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfReflection.class);
		AntiMagic.RESISTS.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfCrystal.class);
		for (Class<?> cls : com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.CursedWands.ALL) AntiMagic.RESISTS.add(cls);

	}
}
