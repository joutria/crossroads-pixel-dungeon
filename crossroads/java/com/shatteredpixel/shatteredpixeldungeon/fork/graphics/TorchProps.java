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

package com.shatteredpixel.shatteredpixeldungeon.fork.graphics;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.watabou.noosa.Halo;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;

/**
 * The fork's torches (fork/living/LightSpots) as torches: an iron and wood torch on the wall over its cell, or on a pole
 * where its room has no wall there, with Shattered's flames on top, or smoke once it has gone cold. Before, they were
 * only flames on the floor (Jose, Jan 1 2027: "torches should be torches on the wall, not just glowing spots on the
 * floor"). They are part of the game, so they are drawn whatever the graphics setting; LightSources gives them their
 * light from the same place.
 *
 * Two layers: the torches go under the light map, so they are lit like the wall they hang on, and the flames over it,
 * so they keep their own glow.
 */
public class TorchProps extends Group {

	public static final String SHEET = "custom/fork_torches.png";
	static final int WALL_LIT = 0, WALL_COLD = 1, POLE_LIT = 2, POLE_COLD = 3;

	private final Level level;
	public final Group flames = new Group();
	private long shown = Long.MIN_VALUE;
	private float wait = 0;

	public TorchProps( Level level ){
		this.level = level;
		rebuild();
	}

	@Override
	public void update() {
		super.update();
		if ((wait -= Game.elapsed) > 0) return;
		wait = 0.25f;
		rebuild();
	}

	//only when a torch is lit, put out or placed
	private void rebuild(){
		Blob lit = level.blobs.get(LightSpots.Torch.class);
		Blob cold = level.blobs.get(LightSpots.ColdTorch.class);
		long sig = signature(lit) * 31 + signature(cold);
		if (sig == shown) return;
		shown = sig;
		clear();
		flames.clear();
		add(lit, true);
		add(cold, false);
	}

	private static long signature( Blob b ){
		if (b == null || b.cur == null) return 0;
		long s = 1;
		for (int i = 0; i < b.cur.length; i++) if (b.cur[i] > 0) s = s * 131 + i;
		return s;
	}

	private void add( Blob b, boolean lit ){
		if (b == null || b.cur == null) return;
		for (int i = 0; i < b.cur.length && i < level.length(); i++){
			if (b.cur[i] > 0) torch(i, lit);
		}
	}

	private void torch( int cell, boolean lit ){
		int w = level.width();
		boolean wall = LightSources.onWall(level, cell);
		int at = wall ? cell - w : cell;
		float x = (at % w) * DungeonTilemap.SIZE, y = (at / w) * DungeonTilemap.SIZE;
		Image img = new Image(SHEET, (wall ? (lit ? WALL_LIT : WALL_COLD) : (lit ? POLE_LIT : POLE_COLD)) * 16, 0, 16, 16);
		img.x = x;
		img.y = y;
		add(img);

		//the flame sits on top of the torch: y 3 on the wall, 2 on the pole
		float top = y + (wall ? 3 : 2);
		Flame f = new Flame(cell, lit);
		f.pos(x + 7, top - 1, 2, 0);
		if (lit) f.add(new Halo(12, 0xFFFFCC, 0.4f).point(x + 8, top));
		flames.add(f);
	}

	//seen only while the hero sees the torch's cell, like the prison's torches
	private static class Flame extends Emitter {
		private final int cell;

		Flame( int cell, boolean lit ){
			this.cell = cell;
			if (lit) pour(FlameParticle.FACTORY, 0.15f);
			else pour(SmokeParticle.FACTORY, 0.8f);
		}

		@Override
		public void update() {
			if (visible = (Dungeon.level != null && cell < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[cell])) {
				super.update();
			}
		}
	}
}
