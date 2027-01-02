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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.borders.Borders;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.particles.PixelParticle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/**
 * Grass that moves (Jose, Jan 1 2027: "Grass that moves as characters or enemies walk through"). Over the floor's own
 * grass, near the hero and in sight, stand thin blades in the colours of that floor's own plants (none where the "grass" is
 * mushrooms, polyps or embers):
 *
 * - On High a light breeze sways them, each tuft a little after its neighbour, as a wave passing through a field.
 * - Whoever walks into or out of grass (the hero, creatures; not what flies) pushes its blades away from the step, and
 *   they spring back and settle, like a plant bent by a passing foot. That happens on Low too, where the blades show
 *   only while they move, so a phone draws nothing more while the grass is still.
 * - Trampled tall grass (Shattered makes it short when walked on) throws a few cut leaves.
 *
 * From Core Keeper (Jose, Jan 2: "Some graphics and mechanics you could look at are the ones from corekeeper"): the
 * plants answer the player's step, and everything sits in the light, so the blades are drawn under the walls and the light map and
 * go dark with the floor. Only the look: it reads the floor and where things walk, and changes nothing. Off with the
 * graphics setting. Shattered's grass tiles stay as they are under the blades.
 */
public class Grass extends Group {

	//cells around the hero that get blades: High, Low
	public static final int NEAR_HIGH = 6, NEAR_LOW = 4;
	//blades at most on the screen: High, Low (each blade is one more thing to draw)
	public static final int MOST_HIGH = 180, MOST_LOW = 60;
	//how strongly a step pushes the blades, in degrees, and how the spring brings them back
	static final float PUSH = 28f, STIFF = 70f, DAMP = 7f, WIND = 7f;
	//a push that has died down below this, in degrees, is still
	static final float STILL = 0.6f;
	//how often the blades near the hero are looked for again, in seconds
	static final float LOOK = 0.25f;

	private final Level level;
	//body and tip of short grass, tall grass and trampled tall grass
	private final int[] shortColors, tallColors, trodColors;
	private final boolean bladed;
	//short grass's blades: on the floor, under items and creatures (ForkUi.sunlight); the tall ones are in this group, over them
	public final Group low = new Group();
	//each grass cell that moves: its bend and how fast it changes, in degrees
	private final HashMap<Integer, float[]> springs = new HashMap<>();
	private final HashMap<Char, Integer> lastPos = new HashMap<>();
	private final ArrayList<Blade> blades = new ArrayList<>(), lowBlades = new ArrayList<>();
	private final Group leaves = new Group();
	private int[] lastMap;
	private float time, look;
	private int heroAt = -1;

	//the grass of the floor on the screen, for the test bot's pictures
	public static Grass current;

	public Grass( Level level ){
		this.level = level;
		current = this;
		String file = Borders.tiles();
		SmartTexture sheet = TextureCache.get(file);
		shortColors = colors(sheet, DungeonTileSheet.GRASS);
		tallColors = colors(sheet, DungeonTileSheet.RAISED_HIGH_GRASS);
		trodColors = colors(sheet, DungeonTileSheet.RAISED_FURROWED_GRASS);
		bladed = hasBlades(file);
		add(leaves);
	}

	//the sheets whose "grass" is mushrooms, polyps or embers: no blades grow there, only bits fly when trampled
	static boolean hasBlades( String sheet ){
		for (String s : new String[]{"halls", "guts", "abyss", "tiles_den"}) if (sheet.contains(s)) return false;
		return true;
	}

	//a plant's body and tip colours, from the picture the floor is drawn with: what its tile has and the bare floor doesn't.
	//So each region's blades match its plants, and a new region needs nothing here
	static int[] colors( SmartTexture sheet, int tile ){
		HashSet<Integer> bare = new HashSet<>();
		for (int f : new int[]{DungeonTileSheet.FLOOR, DungeonTileSheet.FLOOR_ALT_1, DungeonTileSheet.FLOOR_ALT_2}){
			for (int i = 0; i < 256; i++) bare.add(pixel(sheet, f, i));
		}
		ArrayList<Integer> plant = new ArrayList<>();
		for (int i = 0; i < 256; i++){
			int p = pixel(sheet, tile, i);
			if ((p >>> 24) > 128 && !bare.contains(p)) plant.add(p & 0xFFFFFF);
		}
		if (plant.isEmpty()) return null;
		Collections.sort(plant, (a, b) -> bright(a) - bright(b));
		int n = plant.size();
		return new int[]{mean(plant.subList(n / 3, Math.max(n / 3 + 1, n * 2 / 3))), mean(plant.subList(n * 2 / 3, n))};
	}

	private static int pixel( SmartTexture sheet, int tile, int i ){
		return sheet.getPixel(tile % 16 * 16 + i % 16, tile / 16 * 16 + i / 16);
	}

	private static int bright( int c ){
		return (c >> 16 & 0xFF) * 3 + (c >> 8 & 0xFF) * 6 + (c & 0xFF);
	}

	private static int mean( List<Integer> colors ){
		int r = 0, g = 0, b = 0, n = colors.size();
		for (int c : colors){ r += c >> 16 & 0xFF; g += c >> 8 & 0xFF; b += c & 0xFF; }
		return r / n << 16 | g / n << 8 | b / n;
	}

	static boolean tallGrass( int t ){
		return t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS;
	}

	static boolean grass( int t ){
		return tallGrass(t) || t == Terrain.GRASS;
	}

	@Override
	public void update() {
		boolean on = GraphicsSettings.on() && Dungeon.level == level;
		visible = low.visible = on;
		if (!on) return;
		super.update();
		float e = Game.elapsed;
		watch(Dungeon.hero);
		for (Mob m : level.mobs.toArray(new Mob[0])) watch(m);
		//creatures gone from the floor are forgotten
		if (lastPos.size() > level.mobs.size() + 1) lastPos.keySet().removeIf(c -> c != Dungeon.hero && !level.mobs.contains(c));
		trampled();
		step(e);
		if ((look -= e) <= 0 || (Dungeon.hero != null && Dungeon.hero.pos != heroAt)){
			look = LOOK;
			rebuild();
		}
		place();
	}

	private void watch( Char c ){
		if (c == null) return;
		Integer before = lastPos.put(c, c.pos);
		if (before != null && before != c.pos) moved(c, before, c.pos);
	}

	//someone stepped from one cell to another: the grass they leave and the grass they enter is pushed away from the step
	public void moved( Char c, int from, int to ){
		if (c == null || c.flying) return;
		if (c != Dungeon.hero && c.invisible > 0) return; //it would tell where it is
		int w = level.width();
		float dx = Math.signum(to % w - from % w);
		if (dx == 0) dx = (to / w > from / w) ? 0.5f : -0.5f; //straight up or down: a little to one side
		if (from >= 0 && from < level.length() && grass(level.map[from])) push(from, dx);
		if (to >= 0 && to < level.length() && grass(level.map[to])) push(to, dx);
	}

	private void push( int cell, float dir ){
		float[] s = springs.get(cell);
		if (s == null){ s = new float[2]; springs.put(cell, s); }
		s[1] += dir * PUSH * 9f; //a kick in speed: it swings past, springs back, settles
	}

	//how bent a cell's blades are by steps now, in degrees
	public float bend( int cell ){
		float[] s = springs.get(cell);
		return s == null ? 0 : s[0];
	}

	//the springs move on: checks call it to pass time without frames
	public void step( float e ){
		time += e;
		if (springs.isEmpty()) return;
		ArrayList<Integer> still = new ArrayList<>();
		//small steps, so a slow frame can't make the spring fly off
		for (java.util.Map.Entry<Integer, float[]> en : springs.entrySet()){
			float[] s = en.getValue();
			float left = e;
			while (left > 0){
				float dt = Math.min(left, 1f / 60f);
				s[1] += (-STIFF * s[0] - DAMP * s[1]) * dt;
				s[0] += s[1] * dt;
				left -= dt;
			}
			s[0] = Math.max(-60f, Math.min(60f, s[0]));
			if (Math.abs(s[0]) < STILL && Math.abs(s[1]) < STILL * 4) still.add(en.getKey());
		}
		for (int c : still) springs.remove(c);
	}

	//tall grass that became short since the last look throws cut leaves
	private void trampled(){
		if (lastMap == null || lastMap.length != level.length()){
			lastMap = level.map.clone();
			return;
		}
		for (int i = 0; i < level.length(); i++){
			if (lastMap[i] == level.map[i]) continue;
			if (tallGrass(lastMap[i]) && !tallGrass(level.map[i]) && level.heroFOV[i]) cut(i);
			lastMap[i] = level.map[i];
		}
	}

	//a few leaves fall from a trampled tuft
	public void cut( int cell ){
		if (tallColors == null) return;
		int w = level.width();
		float x = (cell % w + 0.5f) * DungeonTilemap.SIZE, y = (cell / w + 0.7f) * DungeonTilemap.SIZE;
		for (int i = 0; i < 5; i++){
			Leaf l = (Leaf) leaves.recycle(Leaf.class);
			l.reset(x, y, tallColors[i % 2]);
		}
	}

	//the leaves falling now
	public int leaves(){
		return leaves.countLiving();
	}

	// *** the blades ***

	private final ArrayList<Integer> cells = new ArrayList<>();

	//which cells near the hero get blades, and how many blades each
	public void rebuild(){
		cells.clear();
		Char hero = Dungeon.hero;
		if (hero == null || !bladed) return;
		heroAt = hero.pos;
		boolean high = GraphicsSettings.quality() == GraphicsSettings.Quality.HIGH;
		int near = high ? NEAR_HIGH : NEAR_LOW, most = high ? MOST_HIGH : MOST_LOW;
		int w = level.width(), hx = hero.pos % w, hy = hero.pos / w, n = 0;
		//nearest first, so the cap leaves out the far edge
		for (int r = 0; r <= near && n < most; r++){
			for (int y = hy - r; y <= hy + r; y++) for (int x = hx - r; x <= hx + r; x++){
				if (Math.max(Math.abs(x - hx), Math.abs(y - hy)) != r) continue;
				if (x < 0 || y < 0 || x >= w || y >= level.height()) continue;
				int c = x + y * w;
				if (!level.heroFOV[c] || !grass(level.map[c])) continue;
				//short grass sways only on High
				if (!high && !tallGrass(level.map[c])) continue;
				int k = tallGrass(level.map[c]) ? 4 : 2;
				if (n + k > most) continue;
				cells.add(c);
				n += k;
			}
		}
	}

	//blades on the cells found, each at its bend and in the breeze
	private void place(){
		boolean high = GraphicsSettings.quality() == GraphicsSettings.Quality.HIGH;
		int usedTall = 0, usedLow = 0, w = level.width();
		float size = DungeonTilemap.SIZE;
		for (int c : cells){
			boolean isTall = tallGrass(level.map[c]);
			int[] color = level.map[c] == Terrain.HIGH_GRASS ? tallColors : isTall ? trodColors : shortColors;
			if (color == null || !grass(level.map[c])) continue;
			float bend = bend(c);
			//on Low the blades show only while a step moves them
			if (!high && Math.abs(bend) < STILL) continue;
			int k = isTall ? 4 : 2;
			float cx = (c % w) * size, base = (c / w + 1) * size - 1;
			for (int i = 0; i < k; i++){
				Blade b = isTall ? blade(blades, usedTall++, this) : blade(lowBlades, usedLow++, low);
				//spread across the cell; each blade a little different, and the same every frame
				int seed = c * 7 + i * 13;
				float bx = cx + 2.5f + i * (size - 5f) / Math.max(1, k - 1) + ((seed % 3) - 1) * 0.6f;
				float len = isTall ? 5 + (seed % 3) : 2 + (seed % 2);
				float wind = high ? WIND * (float) Math.sin(time * 1.7f + (c % w) * 0.55f + (c / w) * 0.3f + i * 0.4f) : 0;
				b.set(bx, base, len, color[i % 2], wind + bend * (0.8f + 0.1f * i));
			}
		}
		for (int i = usedTall; i < blades.size(); i++) blades.get(i).visible = false;
		for (int i = usedLow; i < lowBlades.size(); i++) lowBlades.get(i).visible = false;
		shown = usedTall + usedLow;
	}

	private int shown = 0;

	//the blades drawn now
	public int blades(){
		return shown;
	}

	//for checks: makes the blades as a frame would
	public void frame(){
		place();
	}

	private static Blade blade( ArrayList<Blade> made, int i, Group in ){
		if (i < made.size()) return made.get(i);
		Blade b = new Blade();
		made.add(b);
		in.addToBack(b);
		return b;
	}

	//one blade: a line of pixels that turns at its root
	public static class Blade extends ColorBlock {
		Blade(){
			super(1, 1, 0xFFFFFFFF);
			origin.set(0.5f, 1f);
		}

		void set( float x, float base, float len, int color, float angle ){
			size(1, len);
			this.x = x - 0.5f;
			this.y = base - 1f;
			hardlight(color);
			this.angle = angle;
			visible = true;
		}
	}

	//a cut leaf: out and down, turning, then gone
	public static class Leaf extends PixelParticle {
		public void reset( float x, float y, int color ){
			revive();
			this.x = x + com.watabou.utils.Random.Float(-4, 4);
			this.y = y + com.watabou.utils.Random.Float(-3, 1);
			color(color);
			size(1);
			left = lifespan = com.watabou.utils.Random.Float(0.5f, 0.9f);
			speed.set(com.watabou.utils.Random.Float(-14, 14), com.watabou.utils.Random.Float(-18, -8));
			acc.set(0, 40);
			am = 1;
		}

		@Override
		public void update() {
			super.update();
			am = left / lifespan;
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (current == this) current = null;
		springs.clear();
		lastPos.clear();
		blades.clear();
		lowBlades.clear();
	}
}
