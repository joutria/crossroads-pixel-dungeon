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
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** The coal cellar's stoves. One lights up when you walk up to it, and from then on you see further near it. */
public class Stove extends Blob {

	public static final int COLD = 1, LIT = 2, RADIUS = 5;

	//Dungeon.level may still be the floor before this one
	static void put( Level level, int cell, boolean lit ){
		level.map[cell] = Terrain.EMPTY_SP;
		Blob.seed(cell, lit ? LIT : COLD, Stove.class, level);
		Look look = new Look();
		look.lit = lit;
		look.pos(cell, level);
		level.customTiles.add(look);
	}

	@Override
	protected void evolve(){
		Level level = Dungeon.level;
		int w = level.width();
		for (int y = area.top; y < area.bottom; y++) for (int x = area.left; x < area.right; x++){
			int cell = x + y*w;
			off[cell] = cur[cell];
			if (off[cell] <= 0) continue;
			if (off[cell] == COLD && level.distance(cell, Dungeon.hero.pos) <= 1){
				off[cell] = LIT;
				light(level, cell);
			}
			volume += off[cell];
			if (off[cell] == LIT && level.distance(cell, Dungeon.hero.pos) <= RADIUS) Buff.prolong(Dungeon.hero, Light.class, 2f);
		}
	}

	private void light( Level level, int cell ){
		CellEmitter.get(cell).burst(FlameParticle.FACTORY, 10);
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		for (CustomTilemap t : level.customTiles){
			if (t instanceof Look && t.tileX + t.tileY*level.width() == cell) ((Look) t).light();
		}
	}

	@Override
	public String tileDesc(){
		return null;
	}

	public static class Look extends CustomTilemap {

		{
			texture = "custom/workshop/props.png";
		}

		boolean lit = false;

		void light(){
			lit = true;
			if (vis != null && ShatteredPixelDungeon.scene() instanceof GameScene) vis.map(new int[]{3}, 1);
		}

		@Override
		public Tilemap create(){
			Tilemap v = super.create();
			v.map(new int[]{ lit ? 3 : 2 }, 1);
			return v;
		}

		@Override
		public String name( int tileX, int tileY ){
			return Messages.get(Stove.class, "name");
		}

		@Override
		public String desc( int tileX, int tileY ){
			return Messages.get(Stove.class, lit ? "lit_desc" : "desc");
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
}
