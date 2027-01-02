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

import com.shatteredpixel.shatteredpixeldungeon.fork.borders.Borders;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Water that moves and answers what happens on it (Jose, Jan 1 2027: "Not only the reflection but movement and
 * effects"). It lies right over Shattered's water and under the floor tiles, which are see-through only where there is
 * water, so all of it shows on water alone:
 *
 * - Movement: a second copy of the floor's water drifts across the first the other way, faintly, so the surface waves.
 * - Reflections: creatures, the hero and items standing in or at the edge of water are drawn again upside down under
 *   their feet, faint, tinted like the water, and rippling.
 * - Glints: where a light reaches the water, small sparks of its colour come and go on the surface, more the brighter
 *   the light there, so torches shimmer on it.
 * - Splashes: a creature stepping into water, or an item falling in, throws up drops (Shattered already draws the ring
 *   of ripples).
 *
 * Only the look: it reads where things are and changes nothing. Off with the graphics setting; the halls' "water",
 * which is fire, gets its waves but no reflections or glints.
 */
public class Water extends Group {

	private static final float REFLECT = 0.32f, ITEM = 0.8f;

	private final Level level;
	private final SkinnedBlock waves;
	private final Group reflections = new Group();
	private final Group glints = new Group();
	private final ArrayList<Image> pool = new ArrayList<>();
	private final HashMap<Char, Integer> lastPos = new HashMap<>();
	private final HashMap<Integer, Heap> lastHeaps = new HashMap<>();
	private final boolean fire;

	private float time, listAge = 99;
	private int[] wet = new int[0], found = new int[0];

	public Water( Level level ){
		this.level = level;
		fire = LightSources.region(level) == LightSources.Region.HALLS;
		waves = new SkinnedBlock(level.width() * DungeonTilemap.SIZE, level.height() * DungeonTilemap.SIZE, Borders.water(level));
		waves.autoAdjust = true;
		waves.alpha(0.3f);
		add(waves);
		add(reflections);
		add(glints);
	}

	@Override
	public void update() {
		boolean on = GraphicsSettings.on() && Dungeon.level == level;
		visible = on;
		if (!on) return;
		super.update();
		float e = Game.elapsed;
		time += e;
		//the other way from Shattered's water, which drifts down
		waves.offsetTo(time * 3.1f, time * 1.7f);

		int used = 0;
		if (!fire){
			for (Mob m : level.mobs.toArray(new Mob[0])) used = reflect(m, used);
			used = reflect(Dungeon.hero, used);
			for (Heap h : level.heaps.valueList()) used = reflect(h, used);
		}
		for (int i = used; i < pool.size(); i++) pool.get(i).visible = false;

		splashes();
		if (!fire) glints(e);
	}

	// *** reflections ***

	private boolean wetBelow( int cell ){
		return reflects(level, cell);
	}

	//something on this cell shows in the water: it stands in it, or at its edge with water right below
	public static boolean reflects( Level level, int cell ){
		int below = cell + level.width();
		return level.water[cell] || (below < level.length() && level.water[below]);
	}

	//how likely a glint is on one of the cells looked at this frame: about four a second on a brightly lit cell
	public static float glintChance( float reach, float elapsed, int wetCells, int looked ){
		return reach * elapsed * 4f * wetCells / Math.max(1, looked);
	}

	private int reflect( Char c, int used ){
		if (c == null || c.sprite == null || !c.sprite.visible || c.sprite.parent == null) return used;
		if (c.pos < 0 || c.pos >= level.length() || !level.heroFOV[c.pos] || !wetBelow(c.pos)) return used;
		CharSprite s = c.sprite;
		return mirror(used, s, s.flipHorizontal, s.alpha() * faint(c), s.x, s.y + s.height(), s.width, s.height, s.scale.x, c.pos);
	}

	//a mimic that still hides shows in the water as faintly as the chest it pretends to be
	public static float faint( Char c ){
		return c instanceof Mimic && c.alignment == Char.Alignment.NEUTRAL ? ITEM : 1f;
	}

	private int reflect( Heap h, int used ){
		if (h.sprite == null || !h.sprite.visible || h.pos < 0 || h.pos >= level.length()) return used;
		if (!level.heroFOV[h.pos] || !wetBelow(h.pos)) return used;
		return mirror(used, h.sprite, false, ITEM, h.sprite.x, h.sprite.y + h.sprite.height(), h.sprite.width, h.sprite.height, 1f, h.pos);
	}

	private int mirror( int used, Image src, boolean flip, float alpha, float x, float feet, float w, float h, float scale, int cell ){
		Image img;
		if (used < pool.size()) img = pool.get(used);
		else { img = new Image(); pool.add(img); reflections.add(img); }
		img.texture(src.texture);
		img.frame(src.frame());
		img.width = w;
		img.height = h;
		img.flipHorizontal = flip;
		img.flipVertical = true;
		img.origin.set(w / 2f, 0);
		//ripples: the picture sways a little, and stretches and shrinks as the surface moves
		img.x = x + 0.7f * (float) Math.sin(time * 2.3f + cell * 0.9f);
		img.y = feet + 1;
		img.scale.set(scale, scale * (0.78f + 0.05f * (float) Math.sin(time * 3.1f + cell)));
		img.rm = 0.6f; img.gm = 0.78f; img.bm = 0.95f;
		img.ra = img.ga = img.ba = 0;
		img.am = REFLECT * alpha;
		img.aa = 0;
		img.visible = true;
		return used + 1;
	}

	// *** splashes ***

	private void splashes(){
		for (Mob m : level.mobs.toArray(new Mob[0])) stepped(m);
		stepped(Dungeon.hero);
		//items that land in water
		HashMap<Integer, Heap> now = new HashMap<>();
		for (Heap h : level.heaps.valueList()){
			now.put(h.pos, h);
			if (!lastHeaps.containsKey(h.pos) && !lastHeaps.isEmpty() && h.pos >= 0 && h.pos < level.length()
					&& level.water[h.pos] && level.heroFOV[h.pos]){
				Splash.at(h.pos, color(), 6);
			}
		}
		if (lastHeaps.isEmpty() && now.isEmpty()) now.put(-1, null); //an empty floor still counts as seen
		lastHeaps.clear();
		lastHeaps.putAll(now);
	}

	private void stepped( Char c ){
		if (c == null) return;
		Integer before = lastPos.put(c, c.pos);
		if (before == null || before == c.pos || c.pos < 0 || c.pos >= level.length()) return;
		//what flies over it doesn't touch it
		if (!c.flying && level.water[c.pos] && level.heroFOV[c.pos] && c.sprite != null && c.sprite.visible){
			Splash.at(c.pos, color(), fire ? 3 : 5);
		}
	}

	private int color(){
		return fire ? 0xFF6A2A : 0xB8D8F0;
	}

	// *** glints ***

	//the water the hero sees, looked up twice a second
	private void glints( float e ){
		if ((listAge += e) > 0.5f){
			listAge = 0;
			//kept from one look to the next: no garbage twice a second (phone tuning)
			if (found.length < level.length()) found = new int[level.length()];
			int n = 0;
			for (int i = 0; i < level.length(); i++) if (level.water[i] && level.heroFOV[i]) found[n++] = i;
			wet = java.util.Arrays.copyOf(found, n);
		}
		if (wet.length == 0 || LightMap.current == null) return;
		List<LightField.Light> lights = LightMap.current.lights();
		if (lights.isEmpty()) return;
		int tries = Math.min(wet.length, 12);
		int w = level.width();
		for (int t = 0; t < tries; t++){
			int cell = wet[Random.Int(wet.length)];
			float px = cell % w + Random.Float(), py = cell / w + Random.Float();
			LightField.Light best = null;
			float reach = 0;
			for (LightField.Light l : lights){
				float r = l.reach(px, py);
				//past the walls only, as the light itself
				if (r > reach && LightMap.current.field().clear(l.baseX, l.baseY, px, py)){ reach = r; best = l; }
			}
			if (best == null || Random.Float() > glintChance(reach, e, wet.length, tries)) continue;
			Glint g = (Glint) glints.recycle(Glint.class);
			int color = 0xFF000000 | ((int) (Math.min(1f, 0.4f + best.r * 0.6f) * 255) << 16)
					| ((int) (Math.min(1f, 0.4f + best.g * 0.6f) * 255) << 8) | (int) (Math.min(1f, 0.4f + best.b * 0.6f) * 255);
			g.reset(px * DungeonTilemap.SIZE, py * DungeonTilemap.SIZE, color, 1f, Random.Float(0.35f, 0.7f));
		}
	}

	public static class Glint extends PixelParticle {
		@Override
		public void update() {
			super.update();
			//up and down again, over its life
			float p = left / lifespan;
			am = 0.9f * (p > 0.5f ? (1f - p) * 2f : p * 2f);
			//a short streak along the surface, as light catches a ripple
			float grow = p > 0.5f ? 1f : 1f + (0.5f - p) * 2f;
			scale.set(2f * grow, 1f);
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
		lastPos.clear();
		lastHeaps.clear();
	}
}
