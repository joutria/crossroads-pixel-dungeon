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

package com.shatteredpixel.shatteredpixeldungeon.fork.fx;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.function.IntPredicate;

/**
 * The fork's animations wait their turn here. Anyone may ask for one, from the turns or from the screen, and nothing
 * waits for it: the turns go on whether it plays or not. Each frame, on the screen's own thread (ForkHooks.sceneUpdated,
 * inside GameScene.update), the waiting ones start, so the pictures are only ever added while the screen is not drawing.
 *
 * One tile plays one animation at a time; the next on that tile waits until it is over, in the order they came.
 * An animation already waiting on a tile is not asked twice, a tile keeps at most PER_TILE waiting, the whole queue
 * at most MAX, and one that waited too long, whose tile went out of sight or whose floor was left is dropped.
 * What an animation does when it starts must only draw: never change the run. If it fails it is dropped, once
 * reported, and the game goes on.
 */
public final class FxQueue {

	//most that may wait at once, on one tile, and to start in one frame
	public static final int MAX = 48;
	public static final int PER_TILE = 3;
	public static final int STARTS_PER_FRAME = 6;
	//seconds an animation may wait before it no longer belongs to what happened
	public static final float STALE = 1.5f;
	//for those that belong to no tile
	public static final int NO_TILE = -1;

	private static final class Fx {
		final int cell;
		final String key;
		final float length;
		final Runnable start;
		final Object level;
		final float asked;

		Fx( int cell, String key, float length, Runnable start, Object level, float asked ){
			this.cell = cell;
			this.key = key;
			this.length = length;
			this.start = start;
			this.level = level;
			this.asked = asked;
		}
	}

	private static final ArrayList<Fx> waiting = new ArrayList<>();
	//tile -> screen time at which its animation is over
	private static final HashMap<Integer, Float> busy = new HashMap<>();
	//screen time, in seconds; only the screen's thread moves it
	private static float clock = 0;
	private static int dropped = 0, failed = 0;
	private static boolean reported = false;

	//whether the hero sees a tile now; the checks put their own
	static IntPredicate seen = cell -> {
		Level level = Dungeon.level;
		return level != null && level.heroFOV != null && cell >= 0 && cell < level.heroFOV.length && level.heroFOV[cell];
	};
	//the floor the animation is for; the checks put their own
	static java.util.function.Supplier<Object> floor = () -> Dungeon.level;

	private FxQueue(){}

	/**
	 * Asks for an animation on a tile (or NO_TILE). length is how long it keeps the tile, in seconds.
	 * Returns false when it was left out because the tile or the queue is full. Never waits.
	 */
	public static boolean play( int cell, String key, float length, Runnable start ){
		if (start == null) return false;
		synchronized (waiting){
			int onTile = 0;
			for (Fx f : waiting){
				if (f.cell != cell || cell == NO_TILE) continue;
				if (f.key.equals(key)) return true; //the same one is already coming
				onTile++;
			}
			if (onTile >= PER_TILE || waiting.size() >= MAX){
				dropped++;
				return false;
			}
			waiting.add(new Fx(cell, key == null ? "" : key, Math.max(0, length), start, floor.get(), clock));
			return true;
		}
	}

	/** Each frame, on the screen's thread only. */
	public static void frame( float elapsed ){
		clock += Math.max(0, elapsed);
		ArrayList<Fx> starting = new ArrayList<>();
		synchronized (waiting){
			if (waiting.isEmpty()) return;
			Object level = floor.get();
			//tiles already passed over in this frame: what waits behind them keeps its place
			java.util.HashSet<Integer> held = new java.util.HashSet<>();
			Iterator<Fx> it = waiting.iterator();
			while (it.hasNext()){
				Fx f = it.next();
				if (f.level != level || clock - f.asked > STALE){
					it.remove();
					dropped++;
					continue;
				}
				if (f.cell != NO_TILE){
					if (held.contains(f.cell)) continue;
					Float until = busy.get(f.cell);
					if (until != null && until > clock){
						held.add(f.cell);
						continue;
					}
					if (!seen.test(f.cell)){
						it.remove();
						dropped++;
						continue;
					}
				}
				if (starting.size() >= STARTS_PER_FRAME) break;
				it.remove();
				if (f.cell != NO_TILE){
					busy.put(f.cell, clock + f.length);
					held.add(f.cell);
				}
				starting.add(f);
			}
			//tiles that are free again are forgotten, so the map stays small
			if (busy.size() > 64) busy.values().removeIf(until -> until <= clock);
		}
		//outside the lock: an animation that asks for another must not wait for itself
		for (Fx f : starting){
			try {
				f.start.run();
			} catch (Throwable t){
				failed++;
				if (!reported){
					reported = true;
					Game.reportException(t);
				}
			}
		}
	}

	/** A new run or a loaded one: nothing waits from before. */
	public static void reset(){
		synchronized (waiting){
			waiting.clear();
			busy.clear();
		}
	}

	public static int waiting(){
		synchronized (waiting){
			return waiting.size();
		}
	}

	public static int dropped(){
		return dropped;
	}

	public static int failed(){
		return failed;
	}
}
