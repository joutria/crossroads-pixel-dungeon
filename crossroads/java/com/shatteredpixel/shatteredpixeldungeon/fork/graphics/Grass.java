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
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.particles.PixelParticle;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Grass that moves (Jose, Jan 1 2027: "Grass that moves as characters or enemies walk through"). Over the floor's own
 * grass, near the hero and in sight, stand thin blades of its colour:
 *
 * - On High a light breeze sways them, each tuft a little after its neighbour, as a wave passing through a field.
 * - Whoever walks into or out of grass (the hero, creatures; not what flies) pushes its blades away from the step, and
 *   they spring back and settle, like a plant bent by a passing foot. That happens on Low too, where the blades show
 *   only while they move, so a phone draws nothing more while the grass is still.
 * - Trampled tall grass (Shattered makes it short when walked on) throws a few cut leaves.
 *
 * From Core Keeper (Jose, Jan 2: "Some graphics and mechanics you could look at are the ones from corekeeper"): the
 * plants answer the player's step, and everything sits in the light, so the blades are drawn under the light map and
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
	private final int tall, tip;
	//each grass cell that moves: its bend and how fast it changes, in degrees
	private final HashMap<Integer, float[]> springs = new HashMap<>();
	private final HashMap<Char, Integer> lastPos = new HashMap<>();
	private final ArrayList<Blade> blades = new ArrayList<>();
	private final Group leaves = new Group();
	private int[] lastMap;
	private float time, look;
	private int heroAt = -1;

	//the grass of the floor on the screen, for the test bot's pictures
	public static Grass current;

	public Grass( Level level ){
		this.level = level;
		current = this;
		int[] c = colors(LightSources.region(level));
		tall = c[0];
		tip = c[1];
		add(leaves);
	}

	//the grass's body and tip colours in each region, from Shattered's own grass tiles
	static int[] colors( LightSources.Region r ){
		switch (r){
			case SEWERS: return new int[]{0x4C7A2C, 0x78A83E};
			case PRISON: return new int[]{0x586F30, 0x86A048};
			case CAVES: return new int[]{0x6E7A30, 0xA2AE4C};
			case CITY: return new int[]{0x3C6838, 0x68984C};
			case HALLS: return new int[]{0x7A3028, 0xA85438};
			default: return new int[]{0x4C7A2C, 0x78A83E};
		}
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
		visible = on;
		if (!on) return;
		super.update();
		float e = Game.elapsed;
		watch(Dungeon.hero);
		for (Mob m : level.mobs.toArray(new Mob[0])) watch(m);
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
		int w = level.width();
		float x = (cell % w + 0.5f) * DungeonTilemap.SIZE, y = (cell / w + 0.7f) * DungeonTilemap.SIZE;
		for (int i = 0; i < 5; i++){
			Leaf l = (Leaf) leaves.recycle(Leaf.class);
			l.reset(x, y, i % 2 == 0 ? tall : tip);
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
		if (hero == null) return;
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
		int used = 0, w = level.width();
		float size = DungeonTilemap.SIZE;
		for (int c : cells){
			boolean isTall = tallGrass(level.map[c]);
			float bend = bend(c);
			//on Low the blades show only while a step moves them
			if (!high && Math.abs(bend) < STILL) continue;
			int k = isTall ? 4 : 2;
			float cx = (c % w) * size, base = (c / w + 1) * size - 1;
			for (int i = 0; i < k; i++){
				Blade b = used < blades.size() ? blades.get(used) : make();
				used++;
				//spread across the cell; each blade a little different, and the same every frame
				int seed = c * 7 + i * 13;
				float bx = cx + 2.5f + i * (size - 5f) / Math.max(1, k - 1) + ((seed % 3) - 1) * 0.6f;
				float len = isTall ? 5 + (seed % 3) : 2 + (seed % 2);
				float wind = high ? WIND * (float) Math.sin(time * 1.7f + (c % w) * 0.55f + (c / w) * 0.3f + i * 0.4f) : 0;
				b.set(bx, base, len, i % 2 == 0 ? tall : tip, wind + bend * (0.8f + 0.1f * i));
			}
		}
		for (int i = used; i < blades.size(); i++) blades.get(i).visible = false;
		shown = used;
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

	private Blade make(){
		Blade b = new Blade();
		blades.add(b);
		addToBack(b);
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
	}
}
