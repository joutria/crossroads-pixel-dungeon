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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.borders.Borders;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Lantern;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.PaperLantern;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.RedLanterns;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GlowWorm;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonProps;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Stove;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Brazier;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Lava;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

import java.util.List;

/**
 * What gives light on a floor, and how dark it is without it. Only reads the floor: nothing here changes the game.
 *
 * Every light has something on the screen that gives it, and everything drawn burning or glowing gives light
 * (docs/fork/GRAPHICS.md, Jose Jan 1 2027: "fix all those inconsistencies"): the prison's wall torches, the city's green
 * flames, the halls' streams of fire, the glints in the caves' walls, fire and inferno, sacrificial fire, the fork's
 * torches on their walls (TorchProps) and sunbeams (fork/living), the Veil's lit braziers, the rifts' lava, fire
 * elementals, glow worms and anything burning, the holidays' candles and burning doll, the workshop's lit stoves and
 * Lantern Night's lit red lanterns. The hero carries a soft light, larger with a lantern or a Light buff.
 * Flames flicker, and their light moves a little with them, and so do the shadows it casts. What casts shadows
 * is in {@link #occluders}.
 */
public class LightSources {

	//the colour and strength of a region's light where nothing shines (1 = as Shattered draws it)
	public static int ambientColor( Level level ){
		switch (region(level)){
			case SEWERS: return 0xE4F0FF;
			case PRISON: return 0xFFF4EA;
			case CAVES:  return 0xD4E2FF;
			case CITY:   return 0xF0F0FF;
			case HALLS:  return 0xFFDCD4;
			default:     return 0xFFFFFF;
		}
	}

	public static float ambientLevel( Level level ){
		float a;
		switch (region(level)){
			case SEWERS: a = 0.72f; break;
			case PRISON: a = 0.64f; break;
			case CAVES:  a = 0.54f; break;
			case CITY:   a = 0.6f; break;
			case HALLS:  a = 0.52f; break;
			default:     a = 0.7f;
		}
		if (level.feeling == Level.Feeling.DARK) a *= 0.8f;
		if (DayNight.isNight()) a *= 0.9f;
		return a;
	}

	enum Region { SEWERS, PRISON, CAVES, CITY, HALLS, OTHER }

	static Region region( Level level ){
		String t = level.tilesTex();
		if (t == null) return Region.OTHER;
		if (t.equals(Assets.Environment.TILES_SEWERS)) return Region.SEWERS;
		if (t.equals(Assets.Environment.TILES_PRISON)) return Region.PRISON;
		if (t.startsWith("environment/tiles_caves")) return Region.CAVES;
		if (t.equals(Assets.Environment.TILES_CITY)) return Region.CITY;
		if (t.equals(Assets.Environment.TILES_HALLS)) return Region.HALLS;
		return Region.OTHER;
	}

	public static final int TORCH = 0xFFA458, GREEN_FLAME = 0x70FF78, HALLS_FIRE = 0xFF5A28, VEIN = 0x88B8FF,
			FIRE = 0xFF8434, SUN = 0xFFF2CC, HERO = 0xFFEEDD, SACRIFICE = 0xC070FF, GLOW = 0xC8FF70, RED_PAPER = 0xFF4A38, MOON = 0xA8C4FF;

	//whether this water cell gives the light of its 3x3 block: the block's middle cell, or, when that is dry, the
	//block's first wet cell
	public static boolean poolCenter( Level level, int cell ){
		int w = level.width(), x = cell % w, y = cell / w;
		int bx = x - x % 3, by = y - y % 3;
		int mid = (bx + 1) + (by + 1) * w;
		if (bx + 1 < w && (by + 1) * w < level.length() && level.map[mid] == Terrain.WATER) return cell == mid;
		for (int yy = by; yy < by + 3 && yy < level.height(); yy++)
			for (int xx = bx; xx < bx + 3 && xx < w; xx++)
				if (level.map[xx + yy * w] == Terrain.WATER) return xx + yy * w == cell;
		return false;
	}

	//the floor's own lights; time moves the flames of those that flicker
	public static void collect( Level level, Hero hero, List<LightField.Light> out, boolean flicker, float time ){
		Region region = region(level);
		for (int i = 0; i < level.length(); i++){
			int t = level.map[i];
			switch (region){
				case PRISON:
					if (t == Terrain.WALL_DECO) mark(add(level, out, i, 5.5f, TORCH, 0.7f, flicker, time, true), WALL_HIGH, -1);
					break;
				case CITY:
					if (t == Terrain.REGION_DECO || t == Terrain.REGION_DECO_ALT) mark(add(level, out, i, 3.5f, GREEN_FLAME, 0.5f, flicker, time, true), WALL_HIGH, -1);
					break;
				case HALLS:
					//the burning water: one light for each 3x3 block of it, so a big pool glows as a small one does
					//instead of adding up to a flat sheet (and no halo: it already glows on its own)
					if (t == Terrain.WATER && poolCenter(level, i)) mark(add(level, out, i, 3f, HALLS_FIRE, 0.45f, flicker, time, false), 0.1f, -1);
					break;
				case CAVES:
					if (t == Terrain.WALL_DECO) mark(add(level, out, i, 2f, Borders.of(level) == Borders.Look.VOLCANIC ? FIRE : VEIN, 0.3f, false, time, false), 1f, -1);
					break;
				default:
			}
		}

		//what burns only where the hero sees it: light must not tell what is out of sight
		int n = out.size();
		blob(level, out, Fire.class, 4f, FIRE, 0.9f, true, flicker, time, true);
		n = mark(out, n, 0.5f, 0.2f);
		blob(level, out, Inferno.class, 4.5f, FIRE, 1f, true, flicker, time, true);
		n = mark(out, n, 0.7f, 0.25f);
		blob(level, out, SacrificialFire.class, 3f, SACRIFICE, 0.6f, true, flicker, time, false);
		n = mark(out, n, 0.5f, 0.2f);
		blob(level, out, Lava.class, 2.5f, HALLS_FIRE, 0.5f, true, flicker, time, false);
		n = mark(out, n, 0.1f, 0.1f);
		//a floor's own torches and braziers are known once seen, like the prison's
		blob(level, out, Brazier.Lit.class, 4f, TORCH, 0.8f, false, flicker, time, true);
		n = mark(out, n, 0.9f, 0.45f);
		//the holidays' candles, on tables; the workshop's stoves, fire low in their mouth; Lantern Night's red paper
		//lanterns, hung overhead, which glow all over
		blob(level, out, SeasonProps.CandleLight.class, 2.5f, TORCH, 0.6f, false, flicker, time, true);
		n = mark(out, n, 0.5f, 0.15f);
		//these two keep their cold ones in the same blob
		blob(level, out, Stove.class, Stove.LIT, 4.5f, TORCH, 0.8f, false, flicker, time, true);
		n = mark(out, n, 0.6f, 0.25f);
		blob(level, out, RedLanterns.class, RedLanterns.LIT, 4f, RED_PAPER, 0.8f, false, flicker, time, true);
		mark(out, n, 1.4f, 0.6f);
		Blob torches = level.blobs.get(LightSpots.Torch.class);
		if (live(torches)) for (int i = 0; i < torches.cur.length && i < level.length(); i++){
			if (torches.cur[i] > 0) torch(level, out, i, flicker, time);
		}
		int suns = out.size();
		Blob sun = level.blobs.get(LightSpots.Sunbeam.class);
		if (live(sun) && !DayNight.isNight()) for (int i = 0; i < sun.cur.length && i < level.length(); i++){
			if (sun.cur[i] > 0) mark(add(level, out, i, 1.6f, SUN, 0.5f, false, time, false), 3f, -1);
		}

		n = out.size();
		//sunlight in the gardens, and at night the moon's (SunBeams)
		boolean night = DayNight.isNight();
		blob(level, out, Foliage.class, 1.6f, night ? MOON : SUN, night ? 0.15f : 0.3f, false, false, time, false);
		mark(out, n, 3f, -1);
		//weaker close to a wall, as its shafts are
		for (int i = suns; i < out.size(); i++){
			LightField.Light l = out.get(i);
			l.power *= SunPatch.nearWall(level.solid, level.losBlocking, level.width(), l.from % level.width(), l.from / level.width(), l.x, l.y);
		}

		//creatures that glow or burn
		for (Mob m : level.mobs.toArray(new Mob[0])){
			if (m.pos < 0 || m.pos >= level.length() || !level.heroFOV[m.pos]) continue;
			if (m.buff(Burning.class) != null || m instanceof SeasonProps.BurningDoll) mark(add(level, out, m.pos, 3.5f, FIRE, 0.8f, flicker, time, true), 0.6f, 0.35f);
			else if (m instanceof Elemental.FireElemental) mark(add(level, out, m.pos, 3f, FIRE, 0.6f, flicker, time, true), 0.6f, 0.35f);
			else if (m instanceof GlowWorm) mark(add(level, out, m.pos, 2.5f, GLOW, 0.45f, false, time, false), 0.3f, 0.15f);
		}

		if (hero != null && hero.pos >= 0 && hero.pos < level.length()){
			int w = level.width();
			boolean carries = Lantern.lit(hero) || PaperLantern.burning(hero) || hero.buff(Light.class) != null;
			boolean burning = hero.buff(Burning.class) != null;
			float ambient = ambientLevel(level);
			float power = burning ? 0.8f : carries ? 0.6f : Math.max(0.15f, 1.02f - ambient);
			LightField.Light l = new LightField.Light(hero.pos, hero.pos % w + 0.5f, hero.pos / w + 0.5f,
					carries ? 7f : 6f, burning ? FIRE : carries ? TORCH : HERO, power, carries || burning);
			if (l.flickers && flicker) flame(l, hero.pos, time);
			//carried at the chest; burning, all over
			out.add(l.casting().high(burning ? 0.6f : 0.9f));
		}
	}

	private static boolean live( Blob b ){
		return b != null && b.volume > 0 && b.cur != null;
	}

	private static void blob( Level level, List<LightField.Light> out, Class<? extends Blob> type, float radius, int rgb,
							  float power, boolean inSight, boolean flicker, float time, boolean shadows ){
		blob(level, out, type, 1, radius, rgb, power, inSight, flicker, time, shadows);
	}

	//only the cells where the blob has at least this much
	private static void blob( Level level, List<LightField.Light> out, Class<? extends Blob> type, int least, float radius, int rgb,
							  float power, boolean inSight, boolean flicker, float time, boolean shadows ){
		Blob b = level.blobs.get(type);
		if (!live(b)) return;
		for (int i = 0; i < b.cur.length && i < level.length(); i++){
			if (b.cur[i] >= least && (!inSight || level.heroFOV[i])) add(level, out, i, radius, rgb, power, flicker, time, shadows);
		}
	}

	/**
	 * One of the fork's torches (fork/living/LightSpots): it hangs on the wall over its cell when there is one
	 * (TorchProps draws it there), and its light comes from that wall; otherwise it stands on its cell.
	 */
	static void torch( Level level, List<LightField.Light> out, int cell, boolean flicker, float time ){
		int w = level.width();
		//on a wall, the flame is at the wall's foot, just inside the floor cell: rays never start inside a wall
		float y = onWall(level, cell) ? cell / w + 0.05f : cell / w + 0.35f;
		LightField.Light l = new LightField.Light(cell, cell % w + 0.5f, y, 5.5f, TORCH, 0.7f, true);
		if (flicker) flame(l, cell, time);
		out.add(l.casting().high(onWall(level, cell) ? WALL_HIGH : 1.2f));
	}

	//a torch on this floor cell hangs on the wall right above it
	public static boolean onWall( Level level, int cell ){
		int above = cell - level.width();
		if (above < 0) return false;
		int t = level.map[above];
		return level.losBlocking[above] && level.solid[above] && t != Terrain.DOOR && t != Terrain.LOCKED_DOOR
				&& t != Terrain.CRYSTAL_DOOR && t != Terrain.BARRICADE && t != Terrain.BOOKSHELF;
	}

	//torches and flames on walls hang above a standing hero
	static final float WALL_HIGH = 1.35f;

	//sets the height, and a glow (up >= 0, on High, drawn by Glows) of a light just added
	static void mark( LightField.Light l, float height, float up ){
		if (l == null) return;
		l.high(height);
		if (up >= 0) l.glowing(up);
	}

	//the same for every light added since start; returns where the list ends now
	static int mark( List<LightField.Light> out, int start, float height, float up ){
		for (int i = start; i < out.size(); i++) mark(out.get(i), height, up);
		return out.size();
	}

	//a light in a wall shines on the floor in front of it
	static LightField.Light add( Level level, List<LightField.Light> out, int cell, float radius, int rgb, float power,
					 boolean flicker, float time, boolean shadows ){
		int w = level.width();
		int x = cell % w, y = cell / w;
		int from = cell;
		float cy = y + 0.5f;
		if (level.losBlocking[cell]){
			int below = cell + w;
			if (below >= level.length() || level.losBlocking[below]) return null; //faces no floor: nothing to light
			from = below;
			cy = y + 1.05f;
		}
		LightField.Light l = new LightField.Light(from, x + 0.5f, cy, radius, rgb, power, flicker);
		if (flicker) flame(l, cell, time);
		if (shadows) l.casting();
		out.add(l);
		return l;
	}

	//a flame's strength and place move a few times a second, different for every cell
	static void flame( LightField.Light l, int cell, float time ){
		l.power = l.basePower * strength(cell, time);
		l.x = l.baseX + 0.06f * (float) Math.sin(time * 9.1f + cell * 0.73f);
		l.y = l.baseY + 0.04f * (float) Math.sin(time * 6.7f + cell * 1.31f);
	}

	//between 0.8 and 1
	static float strength( int cell, float time ){
		float a = (float) Math.sin(time * 7.3f + cell * 1.7f);
		float b = (float) Math.sin(time * 12.9f + cell * 0.61f);
		return 0.9f + 0.06f * a + 0.04f * b;
	}

	/**
	 * What casts shadows (LightField.Occluder): creatures and the hero where the hero sees them (where their picture
	 * is, so shadows follow them as they walk), items on the floor, statues, barricades and other obstacles, and on High
	 * tall grass. Walls and closed doors cast theirs by blocking the rays.
	 */
	public static void occluders( Level level, Hero hero, List<LightField.Occluder> out, boolean grass ){
		for (Mob m : level.mobs.toArray(new Mob[0])) character(level, m, out);
		character(level, hero, out);
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap h : level.heaps.valueList()){
			if (h.pos < 0 || h.pos >= level.length() || !level.heroFOV[h.pos]) continue;
			//a chest, a tomb or remains stand up; a loose item lies flat
			if (h.type == com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.HEAP) cell(level, h.pos, 0.22f, 0.6f, 0.25f, out);
			else chest(level, h.pos, out);
		}
		for (int i = 0; i < level.length(); i++){
			if (!level.heroFOV[i]) continue;
			switch (level.map[i]){
				case Terrain.STATUE: case Terrain.STATUE_SP: cell(level, i, 0.4f, 0.9f, 1.5f, out); break;
				case Terrain.BARRICADE: cell(level, i, 0.45f, 0.8f, 1f, out); break;
				case Terrain.ALCHEMY: cell(level, i, 0.35f, 0.7f, 0.6f, out); break;
				case Terrain.PEDESTAL: cell(level, i, 0.3f, 0.5f, 0.6f, out); break;
				case Terrain.HIGH_GRASS: case Terrain.FURROWED_GRASS: if (grass) cell(level, i, 0.42f, 0.6f, 0.6f, out); break;
				default:
			}
		}
	}

	private static void character( Level level, com.shatteredpixel.shatteredpixeldungeon.actors.Char c, List<LightField.Occluder> out ){
		if (c == null || c.pos < 0 || c.pos >= level.length() || !level.heroFOV[c.pos]) return;
		//a mimic that still hides casts a chest's shadow: its own would give it away
		if (c instanceof Mimic && c.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.NEUTRAL){
			chest(level, c.pos, out);
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite s = c.sprite;
		if (s != null && (!s.visible || s.alpha() < 0.2f)) return;
		float size = com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.SIZE;
		float x, y, wide = 0.32f, tall = 0.9f;
		if (s != null && s.parent != null){
			x = (s.x + s.width() / 2f) / size;
			y = (s.y + s.height()) / size - 0.3f;
			//as wide and as tall as its picture: a rat is low, a golem tall
			wide = Math.max(0.2f, Math.min(0.6f, s.width() / size * 0.33f));
			tall = Math.max(0.3f, Math.min(2.5f, s.height() / size * 0.9f));
		} else {
			x = c.pos % level.width() + 0.5f;
			y = c.pos / level.width() + 0.6f;
		}
		out.add(new LightField.Occluder(x, y, wide, 0.9f, tall));
	}

	//a chest, a box or a hiding mimic: one shape for all, so the light never tells them apart
	private static void chest( Level level, int i, List<LightField.Occluder> out ){
		cell(level, i, 0.32f, 0.8f, 0.55f, out);
	}

	private static void cell( Level level, int i, float radius, float strength, float height, List<LightField.Occluder> out ){
		out.add(new LightField.Occluder(i % level.width() + 0.5f, i / level.width() + 0.55f, radius, strength, height));
	}
}
