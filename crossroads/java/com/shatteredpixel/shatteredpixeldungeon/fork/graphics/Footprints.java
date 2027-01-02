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
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Footprints (Jose, Jan 1 2027: "small details like mud marks or water marks from your steps, that vanishes as you walk
 * from puddles"). Whoever walks out of water leaves wet prints on the dry floor for the next few steps, each fainter
 * than the one before, and each print dries away by itself after a while. In the sewers and the caves the water is
 * muddy, so the prints are mud; elsewhere they are dark and wet. The halls' "water" is fire: nothing there.
 *
 * Two small prints a step, one for each foot, side by side across the way the walker went. A creature as small as a
 * rat leaves smaller ones. What flies leaves none. Only the look: it reads where things walk and changes nothing. Off
 * with the graphics setting. Drawn over the floor, under items and creatures (ForkUi.sunlight).
 *
 * Wet, as realistic Minecraft shader packs do it (Jose, Jan 2 2027: "look at how hyper realistic Minecraft mods are
 * developed"): their materials (LabPBR) carry a porosity, how much water a surface drinks. A porous floor goes darker
 * when wet and barely shines; a smooth one shines more and darkens less. So each region's floor has a porosity here:
 * every print darkens the floor by it, and on High a wet print also has a sheen, a glint in the colour of the light that
 * reaches it. Drying goes as it does on real stone: the shine goes first, then the dark mark. Mud stays longer.
 */
public class Footprints extends Group {

	//steps of wet prints after leaving water, the first the strongest
	public static final int STEPS = 4;
	//how long a print stays, in seconds, the last FADE of them drying away
	public static final float LIFE = 12f, FADE = 5f;
	//the most prints on a floor at once: the oldest goes first
	public static final int MOST = 96;
	private static final float ALPHA = 0.9f;

	public static final int MUD = 0x5A3C20, WET = 0x0C121C;

	private final Level level;
	private final boolean fire, muddy;
	//how much water the floor drinks, 0 to 1 (LabPBR's porosity): darker and duller prints, that last longer
	private final float porosity;
	private final Group marks = new Group();
	private final Group sheens = new Group(){
		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	};
	private final HashMap<Char, Integer> lastPos = new HashMap<>();
	private final HashMap<Char, Integer> wet = new HashMap<>();
	private final ArrayList<Print> prints = new ArrayList<>();

	//the prints of the floor on the screen, for the test bot's pictures
	public static Footprints current;

	public Footprints( Level level ){
		this.level = level;
		current = this;
		LightSources.Region r = LightSources.region(level);
		fire = r == LightSources.Region.HALLS;
		muddy = r == LightSources.Region.SEWERS || r == LightSources.Region.CAVES;
		porosity = porosity(r);
		add(marks);
		add(sheens); //over every print
	}

	//sewers' slimy stone and mud; prison's rough stone; caves' earth; city's polished tiles
	static float porosity( LightSources.Region r ){
		switch (r){
			case SEWERS: return 0.55f;
			case PRISON: return 0.3f;
			case CAVES: return 0.8f;
			case CITY: return 0.1f;
			default: return 0.35f;
		}
	}

	//this floor's porosity
	public float porosity(){
		return porosity;
	}

	//how dark a fresh print of full strength is
	public static float darkness( float porosity ){
		return ALPHA * (0.75f + 0.35f * porosity);
	}

	//how long a print stays, in seconds: longer on a floor that drank more
	public static float life( float porosity ){
		return LIFE * (0.7f + 0.6f * porosity);
	}

	//how bright a fresh print's shine is: a smooth floor shines, a porous one hardly
	public static float gloss( float porosity ){
		return 0.55f * (1f - porosity);
	}

	@Override
	public void update() {
		boolean on = GraphicsSettings.on() && Dungeon.level == level && !fire;
		visible = on;
		if (!on) return;
		super.update();
		watch(Dungeon.hero);
		for (Mob m : level.mobs.toArray(new Mob[0])) watch(m);
		//creatures gone from the floor are forgotten
		if (lastPos.size() > level.mobs.size() + 1){
			ArrayList<Char> gone = new ArrayList<>();
			for (Char c : lastPos.keySet()) if (c != Dungeon.hero && !level.mobs.contains(c)) gone.add(c);
			for (Char c : gone){ lastPos.remove(c); wet.remove(c); }
		}
	}

	private void watch( Char c ){
		if (c == null) return;
		Integer before = lastPos.put(c, c.pos);
		if (before != null && before != c.pos) moved(c, before, c.pos);
	}

	//someone went from one cell to another: out of water they leave prints for a few steps
	public void moved( Char c, int from, int to ){
		if (fire || c == null || c.flying || to < 0 || to >= level.length()) return;
		if (level.water[to]){
			wet.put(c, STEPS);
			return;
		}
		Integer left = wet.get(c);
		if (left == null || left <= 0) return;
		wet.put(c, left - 1);
		if (c != Dungeon.hero && c.invisible > 0) return; //they would tell where it is
		if (level.solid[to] || !level.heroFOV[to]) return; //a door's frame keeps none; nor what the hero doesn't see
		boolean small = c.sprite != null && c.sprite.width() < 12;
		step(from, to, left / (float) STEPS, small);
	}

	//how many wet steps this walker has left
	public int wet( Char c ){
		Integer w = wet.get(c);
		return w == null ? 0 : w;
	}

	//the prints on the floor now
	public int count(){
		int n = 0;
		for (Print p : prints) if (p.alive) n++;
		return n;
	}

	//the strongest print on a cell now, 0 if none
	public float strength( int cell ){
		float s = 0;
		for (Print p : prints) if (p.alive && p.cell == cell) s = Math.max(s, p.strength * p.dryness());
		return s;
	}

	private void step( int from, int to, float strength, boolean small ){
		int w = level.width();
		int dx = Integer.signum(to % w - from % w), dy = Integer.signum(to / w - from / w);
		float size = DungeonTilemap.SIZE;
		//the middle of the cell, a little toward the feet
		float cx = (to % w + 0.5f) * size, cy = (to / w + 0.62f) * size;
		//the two feet side by side, across the way of the step
		float ax = -dy, ay = dx;
		float len = (float) Math.sqrt(ax * ax + ay * ay);
		if (len == 0){ ax = 1; ay = 0; len = 1; }
		float apart = small ? 1f : 1.5f;
		ax = ax / len * apart;
		ay = ay / len * apart;
		//the foot in front a little ahead of the other
		float fx = dx * 1.5f, fy = dy * 1.5f;
		add(to, cx + ax + fx * 0.5f, cy + ay + fy * 0.5f, strength, small);
		add(to, cx - ax - fx * 0.5f, cy - ay - fy * 0.5f, strength, small);
	}

	private void add( int cell, float x, float y, float strength, boolean small ){
		Print p = null;
		for (Print q : prints) if (!q.alive){ p = q; break; }
		if (p == null && prints.size() >= MOST){
			//the oldest gives its place
			p = prints.get(0);
			for (Print q : prints) if (q.age > p.age) p = q;
		}
		if (p == null){
			p = new Print(muddy ? MUD : WET, porosity);
			prints.add(p);
			marks.add(p);
			sheens.add(p.sheen);
		}
		p.reset(cell, x, y, strength, small, shine(cell));
	}

	//the colour of the light that reaches a cell most, for a wet print's shine; none on Low
	private int shine( int cell ){
		if (GraphicsSettings.quality() != GraphicsSettings.Quality.HIGH || LightMap.current == null) return -1;
		int w = level.width();
		float px = cell % w + 0.5f, py = cell / w + 0.5f, best = 0.15f;
		int color = -1;
		for (LightField.Light l : LightMap.current.lights()){
			float r = l.reach(px, py);
			if (r > best && LightMap.current.field().clear(l.baseX, l.baseY, px, py)){
				best = r;
				color = ((int) (l.r * 255) << 16) | ((int) (l.g * 255) << 8) | (int) (l.b * 255);
			}
		}
		return color;
	}

	//the shine of the prints on a cell now, 0 if none
	public float shineOf( int cell ){
		float s = 0;
		for (Print p : prints) if (p.alive && p.cell == cell && p.sheen.visible) s = Math.max(s, p.sheen.alpha());
		return s;
	}

	//lets checks pass time without frames
	public void age( float seconds ){
		for (Print p : prints) if (p.alive) p.dry(seconds);
	}

	public static class Print extends ColorBlock {
		int cell;
		float strength, age;
		final float porosity, life;
		final ColorBlock sheen = new ColorBlock(1, 1, 0xFFFFFFFF);
		private float gloss;

		Print( int color, float porosity ){
			super(2, 2, 0xFF000000 | color);
			this.porosity = porosity;
			life = life(porosity);
		}

		void reset( int cell, float x, float y, float strength, boolean small, int light ){
			this.cell = cell;
			this.strength = strength;
			age = 0;
			//a foot: longer than wide
			float s = small ? 1 : 2, l = small ? 2 : 3;
			size(s, l);
			this.x = Math.round(x - s / 2f);
			this.y = Math.round(y - l / 2f);
			revive();
			alpha(darkness(porosity) * strength);
			//the shine: one pixel on the print's upper side, in the light's colour, only where a light reaches
			gloss = light < 0 ? 0 : gloss(porosity) * strength;
			sheen.hardlight(light < 0 ? 0xFFFFFF : light);
			sheen.x = this.x + (s > 1 ? 1 : 0);
			sheen.y = this.y;
			sheen.revive();
			sheen.visible = gloss > 0;
			sheen.alpha(gloss);
		}

		//1 while fresh, then down to 0 as it dries
		float dryness(){
			return Math.max(0, Math.min(1, (life - age) / FADE));
		}

		//the shine dries first, in the first 40% of the print's life
		float wetness(){
			return Math.max(0, 1f - age / (life * 0.4f));
		}

		void dry( float seconds ){
			age += seconds;
			if (age >= life){
				kill();
				sheen.kill();
				return;
			}
			alpha(darkness(porosity) * strength * dryness());
			float w = wetness();
			sheen.visible = gloss > 0 && w > 0;
			if (sheen.visible) sheen.alpha(gloss * w);
		}

		@Override
		public void update() {
			super.update();
			dry(Game.elapsed);
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (current == this) current = null;
		lastPos.clear();
		wet.clear();
		prints.clear();
	}

	//for checks: the colour of the prints on this floor
	public int color(){
		return muddy ? MUD : WET;
	}

}
