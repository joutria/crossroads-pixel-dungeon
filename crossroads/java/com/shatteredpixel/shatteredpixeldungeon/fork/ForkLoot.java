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

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Adds what {@link Assembly} lists to SPD's loot tables without editing SPD's own lists.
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
	private static final ArrayList<Class<?>> resisted = new ArrayList<>();

	private ForkLoot(){}

	/**
	 * Hook from the end of Generator.Category's static setup.
	 */
	public static void registerItems(){
		if (!entries.isEmpty()) return;
		ForkLoot loot = new ForkLoot();
		for (Assembly.Loot piece : Assembly.LOOT) piece.add(loot);
	}

	//what the pieces call: things of one kind, each with that chance, while their switch is on
	void add( Generator.Category cat, float prob, ForkSettings.Feature feature, Class<?>... things ){
		for (Class<?> cls : things) add(cat, cls, prob, feature);
	}

	//damaging wands are resisted by the Anti-Magic glyph like SPD's own
	void resisted( Class<?>... sources ){
		resisted.addAll(Arrays.asList(sources));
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

	/** What the pieces with bombs call: the thing mixed with a bomb, the bomb it makes and its cost in energy. */
	static class Bombs {
		final Map<Class<? extends Item>, Class<? extends Bomb>> recipes = new LinkedHashMap<>();
		final Map<Class<? extends Bomb>, Integer> costs = new LinkedHashMap<>();

		void add( Class<? extends Item> with, Class<? extends Bomb> bomb, int cost ){
			recipes.put(with, bomb);
			costs.put(bomb, cost);
		}
	}

	private static Bombs bombs(){
		Bombs bombs = new Bombs();
		for (Assembly.Bombs piece : Assembly.BOMBS) piece.add(bombs);
		return bombs;
	}

	/** Hooks from Bomb.EnhanceBomb's static setup. */
	public static void registerBombs( Map<Class<? extends Item>, Class<? extends Bomb>> recipes ){
		if (ForkSettings.on(ForkSettings.Feature.MOD_BOMBS)) recipes.putAll(bombs().recipes);
	}

	public static void registerBombCosts( Map<Class<? extends Bomb>, Integer> costs ){
		costs.putAll(bombs().costs);
	}

	/** Hook from Catalog's static setup. */
	public static Class<?>[] modBombs(){
		return bombs().costs.keySet().toArray(new Class<?>[0]);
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
		AntiMagic.RESISTS.addAll(resisted);
	}
}
