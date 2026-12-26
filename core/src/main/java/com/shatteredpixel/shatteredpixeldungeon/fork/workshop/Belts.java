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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The factory's belts: each cell holds the way it goes. They carry what lies on them one cell a turn, never
 * anybody standing there. Presents ride on them, and bombs that go off a turn after somebody comes near.
 */
public class Belts extends Blob {

	public static final int EAST = 1, WEST = 2;
	private static final int EVERY = 5;

	private int clock = 0, presents = 4;

	@Override
	protected void evolve(){
		Level level = Dungeon.level;
		int w = level.width();
		clock++;
		ArrayList<Integer> bombs = new ArrayList<>();
		for (int y = area.top; y < area.bottom; y++){
			//the end of the belt first, so that nothing moves twice
			for (int x = area.right - 1; x >= area.left; x--) if (cur[x + y*w] == EAST) carry(level, x + y*w, 1, bombs);
			for (int x = area.left; x < area.right; x++) if (cur[x + y*w] == WEST) carry(level, x + y*w, -1, bombs);
		}
		for (int cell : bombs) near(level, cell);
	}

	private boolean belt( int cell, int way ){
		return cell >= 0 && cell < cur.length && cur[cell] == way;
	}

	private void carry( Level level, int cell, int step, ArrayList<Integer> bombs ){
		int way = cur[cell];
		off[cell] = way;
		volume += way;
		Heap heap = level.heaps.get(cell);
		if (heap != null && heap.type == Heap.Type.HEAP){
			int next = cell + step;
			if (belt(next, way)){
				if (level.heaps.get(next) == null) move(level, heap, next);
			} else if (heap.peek() instanceof ToyBomb){
				//the end of the belt: bombs fall in the sorting box
				heap.destroy();
				return;
			} else {
				//and presents beside it, so that they don't block the way
				int w = level.width();
				for (int side : new int[]{ cell + w, cell - w, cell + w - step, cell - w - step }){
					if (!level.passable[side] || level.heaps.get(side) != null || cur[side] != 0) continue;
					move(level, heap, side);
					return;
				}
			}
			if (heap.peek() instanceof ToyBomb) bombs.add(heap.pos);
		} else if (heap == null && !belt(cell - step, way) && clock % EVERY == 0 && Actor.findChar(cell) == null){
			Item item = null;
			if (presents > 0 && Random.Int(8) == 0){
				presents--;
				item = WorkshopLevel.gift();
			} else if (Random.Int(3) > 0) item = new ToyBomb();
			if (item != null) level.drop(item, cell);
		}
	}

	private void move( Level level, Heap heap, int to ){
		level.heaps.remove(heap.pos);
		heap.pos = to;
		heap.seen = level.heroFOV[to];
		level.heaps.put(to, heap);
		if (heap.sprite != null){
			heap.sprite.place(to);
			heap.sprite.visible = heap.seen;
		}
	}

	//only while the hero can see it, so that the factory doesn't blow itself up on its own
	private void near( Level level, int cell ){
		Heap heap = level.heaps.get(cell);
		if (heap == null || !(heap.peek() instanceof ToyBomb) || !level.heroFOV[cell]) return;
		ToyBomb bomb = (ToyBomb) heap.peek();
		if (bomb.lit){
			heap.destroy();
			ToyBomb.blow(cell);
			return;
		}
		for (int n : PathFinder.NEIGHBOURS9){
			Char ch = Actor.findChar(cell + n);
			if (ch == null || !ch.isAlive() || ch.alignment == Char.Alignment.NEUTRAL) continue;
			bomb.lit = true;
			CellEmitter.center(cell).burst(SparkParticle.FACTORY, 6);
			Sample.INSTANCE.play(Assets.Sounds.TRAP);
			if (ch == Dungeon.hero){
				GLog.w(Messages.get(ToyBomb.class, "ticks"));
				Dungeon.hero.interrupt();
			}
			return;
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("clock", clock);
		bundle.put("presents", presents);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		clock = bundle.getInt("clock");
		presents = bundle.getInt("presents");
	}

	/** It can't be picked up: it would go off in your hands. */
	public static class ToyBomb extends Item {

		boolean lit = false;

		{
			image = ItemSpriteSheet.BOMB;
		}

		@Override
		public boolean doPickUp( Hero hero, int pos ){
			GLog.w(Messages.get(this, "no"));
			return false;
		}

		@Override
		public boolean isUpgradable(){
			return false;
		}

		@Override
		public boolean isIdentified(){
			return true;
		}

		static void blow( int cell ){
			if (Dungeon.level.heroFOV[cell]){
				CellEmitter.center(cell).burst(BlastParticle.FACTORY, 20);
				CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 4);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
			}
			Blast blast = new Blast();
			for (int n : PathFinder.NEIGHBOURS9){
				Char ch = Actor.findChar(cell + n);
				if (ch == null || !ch.isAlive() || ch.alignment == Char.Alignment.NEUTRAL) continue;
				int dmg = Random.NormalIntRange(5, 11) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, blast);
			}
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("lit", lit);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			lit = bundle.getBoolean("lit");
		}
	}

	/** What did it, for the rankings. */
	public static class Blast implements Hero.Doom {
		@Override
		public void onDeath(){
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "ondeath"));
		}
	}
}
