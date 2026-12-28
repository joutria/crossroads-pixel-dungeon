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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.spells;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** From ARranged Pixel Dungeon: a wooden barricade that blocks the way for a while. Fire burns it down. */
public class Barricade extends Spell {

	public static final int TURNS = 40;

	{
		image = ForkItemSprites.FORK_BARRICADE;
		usesTargeting = false;
	}

	@Override
	protected void onCast( Hero hero ){
		GameScene.selectCell(placer);
	}

	public static boolean canPlace( Hero hero, int cell ){
		int t = Dungeon.level.map[cell];
		return Dungeon.level.insideMap(cell) && Dungeon.level.distance(hero.pos, cell) <= 2 && Dungeon.level.heroFOV[cell]
				&& (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS || t == Terrain.HIGH_GRASS
					|| t == Terrain.FURROWED_GRASS || t == Terrain.EMBERS || t == Terrain.EMPTY_SP)
				&& Dungeon.level.heaps.get(cell) == null && Actor.findChar(cell) == null && Dungeon.level.traps.get(cell) == null;
	}

	public boolean place( Hero hero, int cell ){
		if (!canPlace(hero, cell)){
			GLog.w(Messages.get(this, "cant"));
			return false;
		}
		if (Dungeon.level.plants.get(cell) != null) Dungeon.level.uproot(cell);
		Timer timer = Blob.seed(cell, TURNS + 1, Timer.class);
		timer.floor[cell] = Dungeon.level.map[cell] == Terrain.EMPTY_SP ? Terrain.EMPTY_SP : Terrain.EMPTY;
		GameScene.add(timer);
		Level.set(cell, Terrain.BARRICADE);
		GameScene.updateMap(cell);
		Dungeon.observe();
		CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 5);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.7f, 1.3f);
		detach(hero.belongings.backpack);
		updateQuickslot();
		hero.sprite.operate(cell);
		hero.spendAndNext(1f);
		Catalog.countUse(getClass());
		return true;
	}

	private final CellSelector.Listener placer = new CellSelector.Listener(){
		@Override
		public void onSelect( Integer cell ){
			if (cell != null && Dungeon.hero.belongings.backpack.contains(Barricade.this)) place(Dungeon.hero, cell);
		}
		@Override
		public String prompt(){
			return Messages.get(Barricade.class, "prompt");
		}
	};

	@Override
	public int value(){
		return 20 * quantity;
	}

	@Override
	public int energyVal(){
		return 3 * quantity;
	}

	/** Counts down each barricade and takes it away. Burned ones are already gone by then. */
	public static class Timer extends Blob {
		int[] floor = new int[Dungeon.level == null ? 0 : Dungeon.level.length()];

		@Override
		protected void evolve(){
			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					int cell = i + j * Dungeon.level.width();
					if (cur[cell] <= 0) continue;
					off[cell] = cur[cell] - 1;
					if (off[cell] <= 0 && Dungeon.level.map[cell] == Terrain.BARRICADE){
						Level.set(cell, floor[cell] == 0 ? Terrain.EMPTY : floor[cell]);
						GameScene.updateMap(cell);
						if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 4);
						Dungeon.observe();
					}
					volume += off[cell];
				}
			}
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("floor", floor);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			floor = bundle.getIntArray("floor");
		}
	}
}
