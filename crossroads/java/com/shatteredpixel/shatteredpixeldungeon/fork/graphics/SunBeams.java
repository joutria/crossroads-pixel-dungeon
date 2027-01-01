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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

/**
 * Sunlight, in the fork's sunbeams (fork/living/LightSpots) and Shattered's gardens: slanted shafts that end in a pool of
 * light on the floor, with dust drifting down them. Before, it was Shattered's upright white lines (Jose, Jan 1 2027:
 * "sunshine still looks weird as vertical lines, look for hdri light and get ideas from it. Diagonal is the way").
 *
 * From HDRI light: there is one sun, so every shaft on the floor leans the same way; the sun is warm and much stronger
 * than what is around it, so its core is clear and its edge soft; and it is seen where it lands, not only in the air.
 * At night a garden gets the moon's light instead, blue and fainter. Like the torches, it is drawn whatever the graphics
 * setting: LightSources gives it its light when that is on.
 */
public class SunBeams extends Group {

	public static final String SHEET = "custom/fork_sunbeams.png";
	private static final int W = 48, H = 64, FOOT = 52, POOL = 3;
	//pixels to the right for each one down, as in tools/art/sunbeams
	static final float SLANT = 0.5f;
	//cells between two groups of shafts, and the most of them on a floor
	static final int APART = 3, MOST = 24;
	static final int SUN = 0xFFD98A, MOON = 0xA8C4FF;

	private final Level level;
	private long shown = Long.MIN_VALUE;
	private float wait = 0;

	public SunBeams( Level level ){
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

	//only when the sun rises or sets, or a garden loses a cell
	private void rebuild(){
		boolean night = DayNight.isNight();
		Blob sun = night ? null : level.blobs.get(LightSpots.Sunbeam.class), garden = level.blobs.get(Foliage.class);
		long sig = (TorchProps.signature(sun) * 31 + TorchProps.signature(garden)) * 2 + (night ? 1 : 0);
		if (sig == shown) return;
		shown = sig;
		clear();
		for (int c : spots(level, sun)) shafts(c, SUN, 1f);
		for (int c : spots(level, garden)) shafts(c, night ? MOON : SUN, night ? 0.6f : 0.85f);
	}

	//the cells where shafts land: those with the most light around them first, a few cells apart
	public static List<Integer> spots( Level level, Blob b ){
		ArrayList<Integer> out = new ArrayList<>();
		if (b == null || b.volume <= 0 || b.cur == null) return out;
		int w = level.width();
		for (int full = 9; full > 0; full--) for (int i = 0; i < b.cur.length && i < level.length(); i++){
			if (b.cur[i] <= 0 || around(b, i, w) != full) continue;
			boolean free = true;
			for (int o : out) if (level.distance(o, i) < APART){ free = false; break; }
			if (free) out.add(i);
			if (out.size() >= MOST) return out;
		}
		return out;
	}

	private static int around( Blob b, int cell, int w ){
		int n = 0;
		for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++){
			int c = cell + x + y * w;
			if (c >= 0 && c < b.cur.length && Math.abs(c % w - cell % w) <= 1 && b.cur[c] > 0) n++;
		}
		return n;
	}

	private void shafts( int cell, int rgb, float strength ){
		float x = (cell % level.width() + 0.5f) * DungeonTilemap.SIZE, y = (cell / level.width() + 0.5f) * DungeonTilemap.SIZE;
		add(new Ray(cell, POOL, x - W / 2f, y - H / 2f, rgb, 0.3f * strength, 0));
		//a wide one in the middle and two thinner ones beside it, each landing a little higher or lower; never two groups alike
		int side = cell % 2 == 0 ? 1 : -1;
		add(new Ray(cell, 2, x - W / 2f, y + 2 - FOOT, rgb, 0.34f * strength, 1));
		add(new Ray(cell, 1, x - W / 2f - side * 15, y - 4 - FOOT, rgb, 0.26f * strength, 2));
		add(new Ray(cell, 0, x - W / 2f + side * 14, y + 6 - FOOT, rgb, 0.3f * strength, 3));
	}

	//one shaft: it breathes slowly, as when clouds pass, and comes and goes softly as the hero sees its cell or not
	private static class Ray extends Image {
		private final int cell, number;
		private final float strength;
		private float seen = 0, time;

		Ray( int cell, int column, float x, float y, int rgb, float strength, int number ){
			super(SHEET, column * W, 0, W, H);
			this.cell = cell;
			this.number = number;
			this.strength = strength;
			this.x = x;
			this.y = y;
			time = cell * 1.7f;
			hardlight(rgb);
			alpha(0);
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			boolean sees = Dungeon.level != null && cell < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[cell];
			time += Game.elapsed;
			seen = Math.max(0, Math.min(1, seen + (sees ? 3 : -3) * Game.elapsed));
			visible = seen > 0;
			if (visible) alpha(strength * seen * (0.85f + 0.15f * (float) Math.sin(time * (0.5f + 0.13f * number) + number * 2.1f)));
		}

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	}

	/** Dust that shines in the light as it drifts down it, in place of the upright lines. */
	public static class Dust extends PixelParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				//a speck now and then: the emitter asks once for every lit cell
				if (Random.Int(3) == 0) ((Dust) emitter.recycle(Dust.class)).reset(x, y);
			}
			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public void reset( float x, float y ){
			revive();
			left = lifespan = Random.Float(2.5f, 4f);
			float down = Random.Float(2f, 4f);
			speed.set(down * SLANT, down);
			//above the cell, where the shaft that lands on it passes
			float up = Random.Float(20f);
			this.x = x - up * SLANT;
			this.y = y - up;
			color(DayNight.isNight() ? MOON : SUN);
			size(1);
			am = 0;
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = 0.7f * (p < 0.5f ? p : 1 - p) * 2;
		}
	}
}
