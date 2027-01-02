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

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

import java.nio.ByteBuffer;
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
 *
 * Walls, the hero's sight and depth (Jose, Jan 2: "it still has to take into account the walls, view and depth") are in
 * {@link SunPatch}, which works out the picture. Here, the order of the layers does the rest: the light goes over the floor and
 * under items, creatures and the tops of walls, so what stands in front of it hides it; and those who stand in it or behind it
 * get it on them ({@link #lit}), right over their own picture.
 */
public class SunBeams extends Group {

	//cells between two groups of shafts, and the most of them on a floor
	static final int APART = 3, MOST = 24;
	static final int SUN = 0xFFD98A, MOON = 0xA8C4FF;
	//the picture changes at most this often
	private static final float STEP = 0.1f;

	//the sunlight of the floor on the screen
	public static SunBeams current;

	private final Level level;
	private final LightField rays;
	private final boolean[] solid, pit;
	private final float[] seen;
	private final ArrayList<Patch> patches = new ArrayList<>();
	private final ArrayList<LightField.Occluder> none = new ArrayList<>();
	private long shown = Long.MIN_VALUE;
	private float wait = 0, step = 0;

	//the light on creatures and items
	public final Group lit = new Lit();

	public SunBeams( Level level ){
		this.level = level;
		rays = new LightField(level.width(), level.height(), 1);
		solid = new boolean[level.length()];
		pit = new boolean[level.length()];
		seen = new float[level.length()];
		rebuild();
		current = this;
	}

	@Override
	public void update() {
		if (Dungeon.level != level) return;
		super.update();
		if ((wait -= Game.elapsed) <= 0){
			wait = 0.25f;
			rebuild();
		}
		if (patches.isEmpty() || (step -= Game.elapsed) > 0) return;
		step = STEP;
		//comes and goes softly as the hero sees a cell or not
		for (int i = 0; i < seen.length; i++){
			if (level.heroFOV[i]) seen[i] = Math.min(1, seen[i] + 0.35f);
			else if (seen[i] > 0) seen[i] = Math.max(0, seen[i] - 0.35f);
		}
		boolean walls = false;
		for (int i = 0; i < solid.length; i++){
			//what stops the sun is as high as a wall: it passes over tall grass, which stops the hero's sight
			boolean s = level.solid[i] && level.losBlocking[i];
			if (s != solid[i]){ solid[i] = s; walls = true; }
			if (pit[i] != level.pit[i]){ pit[i] = level.pit[i]; walls = true; }
		}
		if (walls) rays.walls(solid);
		List<LightField.Occluder> things = GraphicsSettings.on() && LightMap.current != null ? LightMap.current.things() : none;
		for (Patch p : patches) p.refresh(walls, things);
	}

	//only when the sun rises or sets, or a garden loses a cell
	private void rebuild(){
		boolean night = DayNight.isNight();
		Blob sun = night ? null : level.blobs.get(LightSpots.Sunbeam.class), garden = level.blobs.get(Foliage.class);
		long sig = (TorchProps.signature(sun) * 31 + TorchProps.signature(garden)) * 2 + (night ? 1 : 0);
		if (sig == shown) return;
		shown = sig;
		for (Patch p : patches) p.destroy();
		patches.clear();
		clear();
		for (int c : spots(level, sun)) patch(c, SUN, 1f);
		for (int c : spots(level, garden)) patch(c, night ? MOON : SUN, night ? 0.6f : 0.85f);
	}

	private void patch( int cell, int rgb, float strength ){
		Patch p = new Patch(cell, rgb, strength);
		patches.add(p);
		add(p);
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

	//one group of shafts. Its texture is made when the hero first sees it, and again when the walls, the hero's sight or what
	//stands near it changes
	private class Patch extends Image {
		private final String key = "fork_Sun@" + System.identityHashCode(this);
		private final SunPatch sun;
		private final int cell, rgb;
		private final float strength;
		private final ArrayList<LightField.Occluder> near = new ArrayList<>();
		private float[] light;
		private boolean walled = false;
		private long made = Long.MIN_VALUE;
		private float time;

		Patch( int cell, int rgb, float strength ){
			this.cell = cell;
			this.rgb = rgb;
			this.strength = strength;
			sun = new SunPatch(level.width(), level.height(), cell);
			x = sun.left;
			y = sun.top;
			time = cell * 1.7f;
			visible = false;
		}

		void refresh( boolean wallsChanged, List<LightField.Occluder> things ){
			if (wallsChanged) walled = false;
			int w = level.width(), cx = cell % w, cy = cell / w, r = SunPatch.REACH;
			long sig = 1;
			boolean any = false;
			for (int y = Math.max(0, cy - r - 1); y <= Math.min(level.height() - 1, cy + r); y++){
				for (int x = Math.max(0, cx - r); x <= Math.min(w - 1, cx + r); x++){
					float s = seen[y * w + x];
					if (s > 0) any = true;
					sig = sig * 31 + Math.round(s * 20);
				}
			}
			visible = any;
			if (!any) return;
			near.clear();
			for (int i = 0; i < things.size(); i++){
				LightField.Occluder o = things.get(i);
				if (Math.abs(o.x - cx) > r || Math.abs(o.y - cy) > r + 1) continue;
				near.add(o);
				sig = sig * 131 + Math.round(o.x * 8) * 977 + Math.round(o.y * 8);
			}
			if (walled && sig == made) return;
			made = sig;
			if (!walled){
				walled = true;
				sun.walls(rays, solid, pit);
			}
			paint();
		}

		private void paint(){
			if (light == null){
				light = new float[SunPatch.SIZE * SunPatch.SIZE];
				texture(TextureCache.create(key, 128, 128));
				texture.filter(Texture.NEAREST, Texture.NEAREST);
				frame(0, 0, SunPatch.SIZE, SunPatch.SIZE);
				hardlight(rgb);
				breathe();
			}
			sun.light(seen, near, light);
			Pixmap p = texture.bitmap;
			ByteBuffer px = p.getPixels();
			for (int y = 0; y < SunPatch.SIZE; y++){
				px.position(y * 128 * 4);
				for (int x = 0; x < SunPatch.SIZE; x++){
					px.put((byte) 0xFF).put((byte) 0xFF).put((byte) 0xFF).put((byte) (int) (light[y * SunPatch.SIZE + x] * 255));
				}
			}
			px.position(0);
			texture.bitmap(p);
		}

		//slowly, as when clouds pass
		private void breathe(){
			alpha(strength * (0.88f + 0.12f * (float) Math.sin(time * 0.6f)));
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			if (visible && light != null) breathe();
		}

		@Override
		public void draw() {
			if (light == null) return;
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}

		@Override
		public void destroy() {
			super.destroy();
			if (light != null) TextureCache.remove(key);
		}
	}

	//how much sunlight falls on something, and its colour: its middle and its feet, in the floor's pixels
	private float on( float x, float y, float feet, float[] rgb ){
		float best = 0;
		for (int i = 0; i < patches.size(); i++){
			Patch p = patches.get(i);
			if (!p.visible || p.light == null) continue;
			float a = p.sun.on(x, y, feet) * p.strength;
			if (a <= best) continue;
			best = a;
			rgb[0] = (p.rgb >> 16 & 0xFF) / 255f;
			rgb[1] = (p.rgb >> 8 & 0xFF) / 255f;
			rgb[2] = (p.rgb & 0xFF) / 255f;
		}
		return best;
	}

	/** Each creature and item the sunlight falls on, drawn once more in its colour, so that the light is on it and not on its outline. */
	private class Lit extends Group {

		private final ArrayList<Image> pool = new ArrayList<>();
		private final float[] rgb = new float[3];

		@Override
		public void update() {
			if (Dungeon.level != level) return;
			int used = 0;
			if (!patches.isEmpty()){
				for (Heap h : level.heaps.valueList()){
					if (h.sprite != null && level.heroFOV[h.pos] && level.findMob(h.pos) == null && Dungeon.hero.pos != h.pos){
						used = still(h.sprite, h.pos, used);
					}
				}
				for (Mob m : level.mobs.toArray(new Mob[0])) used = character(m, used);
				used = character(Dungeon.hero, used);
			}
			for (int i = used; i < pool.size(); i++) pool.get(i).visible = false;
		}

		private int character( Char c, int used ){
			CharSprite s = c == null ? null : c.sprite;
			if (s == null || s.parent == null || c.pos < 0 || c.pos >= level.length() || !level.heroFOV[c.pos]) return used;
			//a mimic that still hides is lit just as a chest is
			if (c instanceof Mimic && c.alignment == Char.Alignment.NEUTRAL) return still(s, c.pos, used);
			return copy(s, s.flipHorizontal, s.x + s.width() / 2, s.y + s.height() / 2, s.y + s.height() - 3, used);
		}

		private int still( Image s, int cell, int used ){
			float x = (cell % level.width() + 0.5f) * DungeonTilemap.SIZE, y = (cell / level.width() + 0.5f) * DungeonTilemap.SIZE;
			return copy(s, s.flipHorizontal, x, y, y + 5, used);
		}

		private int copy( Image s, boolean flip, float x, float y, float feet, int used ){
			if (!s.visible || s.texture == null) return used;
			//less with light and shadow on, which already light it there
			float much = GraphicsSettings.on() ? 0.55f : 1f;
			float a = Math.min(0.6f, 1.1f * on(x, y, feet, rgb)) * much * s.alpha();
			if (a < 0.03f) return used;
			Image img;
			if (used < pool.size()) img = pool.get(used);
			else { img = new Image(); pool.add(img); add(img); }
			img.texture(s.texture);
			img.frame(s.frame());
			img.width = s.width;
			img.height = s.height;
			img.flipHorizontal = flip;
			img.origin.set(s.origin);
			img.angle = s.angle;
			img.scale.set(s.scale);
			img.x = s.x;
			img.y = s.y;
			img.hardlight(rgb[0], rgb[1], rgb[2]);
			img.alpha(a);
			img.visible = true;
			return used + 1;
		}

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (current == this) current = null;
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

		private static boolean inWall( float x, float y ){
			int w = Dungeon.level.width(), c = (int) (x / DungeonTilemap.SIZE) + (int) (y / DungeonTilemap.SIZE) * w;
			return c < 0 || c >= Dungeon.level.length() || Dungeon.level.solid[c];
		}

		public void reset( float x, float y ){
			revive();
			left = lifespan = Random.Float(2.5f, 4f);
			float down = Random.Float(2f, 4f);
			speed.set(down * SunPatch.SLANT, down);
			//above the cell, where the shaft that lands on it passes
			float up = Random.Float(20f);
			if (inWall(x - up * SunPatch.SLANT, y - up)) up = 0;
			this.x = x - up * SunPatch.SLANT;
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
