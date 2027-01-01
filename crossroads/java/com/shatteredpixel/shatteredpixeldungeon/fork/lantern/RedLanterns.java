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
package com.shatteredpixel.shatteredpixeldungeon.fork.lantern;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/**
 * The street's red lanterns. Nian blew them out; one lights again when you walk up to it with your paper lantern
 * burning. A lit one lights the cells around it, and Nian and its cubs fear its red light.
 */
public class RedLanterns extends Blob {

	public static final int OUT = 1, LIT = 2;

	//Dungeon.level may still be the floor before this one
	public static void put( Level level, int cell, boolean lit ){
		level.map[cell] = Terrain.EMPTY_SP;
		Blob.seed(cell, lit ? LIT : OUT, RedLanterns.class, level);
		Look look = new Look();
		look.lit = lit;
		look.pos(cell, level);
		level.customTiles.add(look);
	}

	public static boolean litAt( Level level, int cell ){
		return blobAt(level, cell) == LIT;
	}

	private static int blobAt( Level level, int cell ){
		Blob b = level.blobs.get(RedLanterns.class);
		return b == null || b.cur == null ? 0 : b.cur[cell];
	}

	//is a cell in the light of a lit red lantern?
	public static boolean lightAt( Level level, int cell ){
		Blob b = level.blobs.get(RedLanterns.class);
		if (b == null || b.volume == 0 || b.cur == null) return false;
		int w = level.width();
		int x0 = cell % w, y0 = cell / w, r = LanternNight.RED_LIGHT;
		for (int y = Math.max(0, y0 - r); y <= Math.min(level.height() - 1, y0 + r); y++){
			for (int x = Math.max(0, x0 - r); x <= Math.min(w - 1, x0 + r); x++){
				if (b.cur[x + y*w] == LIT) return true;
			}
		}
		return false;
	}

	//Nian's roar: every lantern goes out
	static int snuffAll( Level level ){
		Blob b = level.blobs.get(RedLanterns.class);
		if (b == null || b.cur == null) return 0;
		int n = 0;
		for (int c = 0; c < b.cur.length; c++){
			if (b.cur[c] != LIT) continue;
			b.cur[c] = OUT;
			n++;
			look(level, c, false);
		}
		return n;
	}

	public static int lit( Level level ){
		Blob b = level.blobs.get(RedLanterns.class);
		if (b == null || b.cur == null) return 0;
		int n = 0;
		for (int v : b.cur) if (v == LIT) n++;
		return n;
	}

	@Override
	protected void evolve(){
		Level level = Dungeon.level;
		int w = level.width();
		for (int y = area.top; y < area.bottom; y++) for (int x = area.left; x < area.right; x++){
			int cell = x + y*w;
			off[cell] = cur[cell];
			if (off[cell] <= 0) continue;
			if (off[cell] == OUT && Dungeon.hero != null && level.distance(cell, Dungeon.hero.pos) <= 1 && PaperLantern.burning(Dungeon.hero)){
				off[cell] = LIT;
				CellEmitter.get(cell).burst(FlameParticle.FACTORY, 10);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				look(level, cell, true);
				GLog.i(Messages.get(RedLanterns.class, "lit"));
			}
			volume += off[cell];
		}
	}

	private static void look( Level level, int cell, boolean lit ){
		for (CustomTilemap t : level.customTiles){
			if (t instanceof Look && t.tileX + t.tileY*level.width() == cell) ((Look) t).set(lit);
		}
	}

	@Override
	public String tileDesc(){
		return null;
	}

	public static class Look extends CustomTilemap {

		{
			texture = "custom/lantern/props.png";
		}

		boolean lit = false;

		void set( boolean on ){
			lit = on;
			if (vis != null && ShatteredPixelDungeon.scene() instanceof GameScene) vis.map(new int[]{ on ? 1 : 0 }, 1);
		}

		@Override
		public Tilemap create(){
			Tilemap v = super.create();
			v.map(new int[]{ lit ? 1 : 0 }, 1);
			return v;
		}

		@Override
		public String name( int tileX, int tileY ){
			return Messages.get(RedLanterns.class, "name");
		}

		@Override
		public String desc( int tileX, int tileY ){
			return Messages.get(RedLanterns.class, lit ? "lit_desc" : "desc");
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
