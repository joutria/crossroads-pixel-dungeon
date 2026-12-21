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

package com.shatteredpixel.shatteredpixeldungeon.fork.ai;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.watabou.utils.PathFinder;

import java.util.LinkedHashMap;

/**
 * Environment-aware movement for "special" enemies (see {@link MobTraits}).
 *
 * Hazard-aware pathing: cells holding a blob that would hurt the enemy are treated as walls,
 * except fire when the enemy is already burning (Brogue's rule).
 *
 * Smart fleeing: a burning enemy runs for nearby water, and an enemy standing in harmful gas
 * steps out to the nearest clean cell.
 */
public class HazardAI {

	//blob -> status effect it inflicts; a char immune to either is not harmed by the blob
	private static final LinkedHashMap<Class<? extends Blob>, Class<?>> HARMFUL = new LinkedHashMap<>();
	static {
		HARMFUL.put(Fire.class,         Burning.class);
		HARMFUL.put(Inferno.class,      Burning.class);
		HARMFUL.put(Freezing.class,     Frost.class);
		HARMFUL.put(Blizzard.class,     Frost.class);
		HARMFUL.put(ToxicGas.class,     ToxicGas.class);
		HARMFUL.put(CorrosiveGas.class, Corrosion.class);
		HARMFUL.put(ConfusionGas.class, Vertigo.class);
		HARMFUL.put(ParalyticGas.class, Paralysis.class);
		HARMFUL.put(StenchGas.class,    Paralysis.class);
		HARMFUL.put(Electricity.class,  Electricity.class);
	}

	//lets other fork features (e.g. new element blobs) register their own hazards
	public static void registerHazard( Class<? extends Blob> blob, Class<?> effect ){
		HARMFUL.put(blob, effect);
	}

	private static final int WATER_SEARCH = 6;
	private static final int AIR_SEARCH = 4;

	//set while computing an escape route, so the route may cross the hazard being escaped
	private static boolean ignoreHazards = false;

	public static boolean harms( Char ch, Class<? extends Blob> blob ){
		Class<?> effect = HARMFUL.get(blob);
		if (effect == null) return false;
		return !ch.isImmune(blob) && !ch.isImmune(effect);
	}

	//true if any harmful blob is present at cell for ch
	public static boolean hazardAt( Char ch, int cell, boolean ignoreFire ){
		return hazardAmount(ch, cell, ignoreFire) > 0;
	}

	//total concentration of blobs at cell that would harm ch
	public static int hazardAmount( Char ch, int cell, boolean ignoreFire ){
		int total = 0;
		for (Class<? extends Blob> b : HARMFUL.keySet()){
			if (ignoreFire && (b == Fire.class || b == Inferno.class)) continue;
			Blob blob = Dungeon.level.blobs.get(b);
			int amt = com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.at(blob, cell);
			if (amt > 0 && harms(ch, b)){
				total += amt;
			}
		}
		return total;
	}

	/**
	 * Hook from Dungeon.findPassable: marks harmful cells as impassable for adapting enemies.
	 */
	public static void modifyPassable( Char ch, boolean[] passable ){
		if (ignoreHazards || !ForkSettings.on(ForkSettings.Feature.HAZARD_AI) || !MobTraits.adapts(ch)) {
			return;
		}
		boolean ignoreFire = ch.buff(Burning.class) != null;
		int width = Dungeon.level.width();
		for (Class<? extends Blob> b : HARMFUL.keySet()){
			if (ignoreFire && (b == Fire.class || b == Inferno.class)) continue;
			Blob blob = Dungeon.level.blobs.get(b);
			if (!com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.live(blob) || !harms(ch, b)) continue;
			//area may be stale by a turn, so pad it by 1
			int top = Math.max(0, blob.area.top - 1), bottom = Math.min(Dungeon.level.height()-1, blob.area.bottom + 1);
			int left = Math.max(0, blob.area.left - 1), right = Math.min(width-1, blob.area.right + 1);
			if (blob.area.isEmpty()){
				top = 0; bottom = Dungeon.level.height()-1; left = 0; right = width-1;
			}
			for (int y = top; y <= bottom; y++){
				for (int x = left; x <= right; x++){
					int cell = x + y*width;
					if (cell != ch.pos && blob.cur[cell] > 0){
						passable[cell] = false;
					}
				}
			}
		}
	}

	/**
	 * Hook from Mob.act: returns a cell to step to in order to escape a hazard, or -1.
	 */
	public static int escapeStep( Mob mob ){
		if (!ForkSettings.on(ForkSettings.Feature.SMART_FLEEING) || !MobTraits.adapts(mob)) return -1;
		if (mob.rooted || mob.paralysed > 0 || mob.state == mob.SLEEPING || mob.state == mob.PASSIVE) return -1;
		if (mob.fieldOfView == null) return -1;

		//burning: run for water
		if (mob.buff(Burning.class) != null && !mob.isImmune(Burning.class) && !Dungeon.level.water[mob.pos]){
			boolean[] passable = escapePassable(mob, false);
			int goal = nearest(mob.pos, passable, WATER_SEARCH, Dungeon.level.water, null);
			if (goal != -1) return stepTowards(mob, goal, passable);
			return -1;
		}

		//standing in harmful gas or frost: step out to the nearest clean cell,
		//or towards the thinnest part of the cloud if it is too big to leave quickly
		int here = hazardAmount(mob, mob.pos, false);
		if (here > 0){
			boolean[] passable = escapePassable(mob, true);
			int goal = nearest(mob.pos, passable, AIR_SEARCH, null, mob);
			if (goal == -1) goal = thinnest(mob, passable, here);
			if (goal != -1) return stepTowards(mob, goal, passable);
		}
		return -1;
	}

	private static boolean[] escapePassable( Mob mob, boolean ignoreAllHazards ){
		boolean prev = ignoreHazards;
		ignoreHazards = ignoreAllHazards;
		boolean[] passable = Dungeon.findPassable(mob, Dungeon.level.passable, mob.fieldOfView, true).clone();
		ignoreHazards = prev;
		passable[mob.pos] = true;
		return passable;
	}

	//nearest reachable cell that is either flagged in goals, or (when safeFor != null) free of hazards for that char
	private static int nearest( int from, boolean[] passable, int limit, boolean[] goals, Char safeFor ){
		PathFinder.buildDistanceMap(from, passable, limit);
		int best = -1;
		int bestDist = Integer.MAX_VALUE;
		for (int cell = 0; cell < PathFinder.distance.length; cell++){
			int d = PathFinder.distance[cell];
			if (d == 0 || d > limit || d >= bestDist || !passable[cell]) continue;
			if (Actor.findChar(cell) != null) continue;
			boolean isGoal = goals != null ? goals[cell] : !hazardAt(safeFor, cell, false);
			if (isGoal){
				best = cell;
				bestDist = d;
			}
		}
		return best;
	}

	//reachable cell with clearly less hazard than the current one, or -1
	private static int thinnest( Char ch, boolean[] passable, int here ){
		PathFinder.buildDistanceMap(ch.pos, passable, AIR_SEARCH);
		int best = -1;
		int bestAmount = here / 2; //only worth moving for a real improvement
		for (int cell = 0; cell < PathFinder.distance.length; cell++){
			int d = PathFinder.distance[cell];
			if (d == 0 || d > AIR_SEARCH || !passable[cell] || Actor.findChar(cell) != null) continue;
			int amount = hazardAmount(ch, cell, false);
			if (amount < bestAmount){
				best = cell;
				bestAmount = amount;
			}
		}
		return best;
	}

	private static int stepTowards( Mob mob, int goal, boolean[] passable ){
		int step = PathFinder.getStep(mob.pos, goal, passable);
		if (step == -1 || Actor.findChar(step) != null) return -1;
		return step;
	}
}
