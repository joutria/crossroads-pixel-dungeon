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

package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.HazardAI;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Element combination rules, run after each blob's turn:
 *  - fire touching toxic gas makes it explode, which spreads more fire through the cloud
 *  - fire touching oil sets the whole slick ablaze
 *  - fire next to water or ice raises scalding steam (and melts the ice)
 *  - freezing water turns it to slippery ice, and frost condenses steam
 */
public class ElementReactions {

	static {
		//special enemies also avoid the new hazards
		HazardAI.registerHazard(Steam.class, Burning.class);
	}

	//toxic gas needs at least this much concentration in a cell to explode
	private static final int MIN_GAS = 5;

	private static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ELEMENT_COMBOS);
	}

	/**
	 * Hook from Blob.act, after the blob has evolved and swapped buffers.
	 */
	public static void afterTick( Blob blob ){
		com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorWeather.afterTick(blob);
		if (!on() || Dungeon.level == null || blob.volume <= 0) return;

		if (blob instanceof Fire || blob instanceof Inferno){
			afterFire(blob);
		} else if (blob instanceof Freezing || blob instanceof Blizzard){
			afterFreeze(blob);
		}
	}

	private static ArrayList<Integer> activeCells( Blob blob ){
		ArrayList<Integer> cells = new ArrayList<>();
		if (blob == null || blob.cur == null) return cells;
		int w = Dungeon.level.width();
		int top = Math.max(0, blob.area.top - 1), bottom = Math.min(Dungeon.level.height() - 1, blob.area.bottom);
		int left = Math.max(0, blob.area.left - 1), right = Math.min(w - 1, blob.area.right);
		for (int y = top; y <= bottom; y++){
			for (int x = left; x <= right; x++){
				int cell = x + y*w;
				if (blob.cur[cell] > 0) cells.add(cell);
			}
		}
		return cells;
	}

	private static int amountAt( Class<? extends Blob> type, int cell ){
		Blob b = Dungeon.level.blobs.get(type);
		if (b == null || b.volume <= 0 || b.cur == null) return 0;
		return b.cur[cell];
	}

	private static void afterFire( Blob fire ){
		ArrayList<Integer> cells = activeCells(fire);
		if (cells.isEmpty()) return;

		HashSet<Integer> gasCells = new HashSet<>();
		HashSet<Integer> oilCells = new HashSet<>();
		HashSet<Integer> steamCells = new HashSet<>();

		for (int cell : cells){
			for (int n : PathFinder.NEIGHBOURS9){
				int c = cell + n;
				if (!Dungeon.level.insideMap(c)) continue;
				if (amountAt(ToxicGas.class, c) >= MIN_GAS) gasCells.add(c);
				if (amountAt(Oil.class, c) > 0) oilCells.add(c);
				if (n != 0 && (Dungeon.level.water[c] || amountAt(Ice.class, c) > 0)) steamCells.add(c);
			}
		}

		if (!gasCells.isEmpty()) explodeGas(gasCells);
		for (int c : oilCells) igniteOil(c);

		Blob ice = Dungeon.level.blobs.get(Ice.class);
		for (int c : steamCells){
			if (ForkBlobs.at(ice, c) > 0){
				ice.clear(c);
				GameScene.add(Blob.seed(c, 10, Steam.class));
			} else if (Random.Int(3) == 0){
				GameScene.add(Blob.seed(c, 4, Steam.class));
			}
		}
	}

	private static void afterFreeze( Blob freeze ){
		Blob steam = Dungeon.level.blobs.get(Steam.class);
		for (int cell : activeCells(freeze)){
			com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots.douse(cell);
			if (Dungeon.level.water[cell] && amountAt(Ice.class, cell) < 20){
				GameScene.add(Blob.seed(cell, 40, Ice.class));
			}
			if (ForkBlobs.at(steam, cell) > 0){
				steam.clear(cell);
			}
		}
	}

	/**
	 * Burns away the oil in a cell with a strong, short fire.
	 */
	public static void igniteOil( int cell ){
		Blob oil = Dungeon.level.blobs.get(Oil.class);
		if (oil == null || oil.volume <= 0 || oil.cur[cell] <= 0) return;
		oil.clear(cell);
		if (!Dungeon.level.solid[cell]) {
			GameScene.add(Blob.seed(cell, 6, Fire.class));
			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 3);
			}
		}
	}

	private static void explodeGas( HashSet<Integer> gasCells ){
		Blob gas = Dungeon.level.blobs.get(ToxicGas.class);
		HashSet<Char> hit = new HashSet<>();
		boolean seen = false;

		for (int cell : gasCells){
			gas.clear(cell);
			if (Dungeon.level.heroFOV[cell]){
				seen = true;
				CellEmitter.center(cell).burst(BlastParticle.FACTORY, 6);
			}
			for (int n : PathFinder.NEIGHBOURS9){
				int c = cell + n;
				if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c]) continue;
				Char ch = Actor.findChar(c);
				if (ch != null) hit.add(ch);
				if (n != 0 && Random.Int(2) == 0){
					GameScene.add(Blob.seed(c, 3, Fire.class));
				}
				Heap heap = Dungeon.level.heaps.get(c);
				if (heap != null) heap.burn();
			}
		}

		GasExplosion cause = new GasExplosion();
		for (Char ch : hit){
			if (!ch.isAlive()) continue;
			int dmg = Random.NormalIntRange(2 + Dungeon.scalingDepth()/2, 6 + Dungeon.scalingDepth());
			dmg -= ch.drRoll();
			if (dmg > 0) ch.damage(dmg, cause);
			if (ch == Dungeon.hero && !ch.isAlive()){
				GLog.n(Messages.get(GasExplosion.class, "ondeath"));
				Dungeon.fail(cause);
			}
		}

		if (seen) Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.8f);
	}

	//damage source for exploding gas
	public static class GasExplosion {}

	/**
	 * Explosion used by barrels: bomb-like damage in a radius, plus fire and burning oil.
	 */
	public static void explode( int cell, int range, Object cause ){
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.center(cell).burst(BlastParticle.FACTORY, 30);
		}

		PathFinder.buildDistanceMap( cell, com.watabou.utils.BArray.not( Dungeon.level.solid, null ), range );
		ArrayList<Char> hit = new ArrayList<>();
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;
			Char ch = Actor.findChar(i);
			if (ch != null) hit.add(ch);
			if (Dungeon.level.heroFOV[i]) CellEmitter.get(i).burst(SmokeParticle.FACTORY, 4);
			Heap heap = Dungeon.level.heaps.get(i);
			if (heap != null) heap.explode();
			if (on()) {
				GameScene.add(Blob.seed(i, 4, Fire.class));
			}
		}

		for (Char ch : hit){
			if (!ch.isAlive()) continue;
			int dmg = Random.NormalIntRange(3 + Dungeon.scalingDepth(), 10 + 2*Dungeon.scalingDepth());
			dmg -= ch.drRoll();
			if (dmg > 0) ch.damage(dmg, cause);
			if (ch == Dungeon.hero && !ch.isAlive()){
				GLog.n(Messages.get(cause, "ondeath"));
				Dungeon.fail(cause);
			}
		}
	}
}
