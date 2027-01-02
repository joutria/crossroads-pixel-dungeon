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

package com.shatteredpixel.shatteredpixeldungeon.fork.borders;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.RegionLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ColdLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.VolcanicLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.LastShopLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;

/**
 * What holds each floor in: brick, timber, rock, flesh or nothing at all (docs/fork/BORDERS.md). Jose, Jan 1 2027: "think about
 * new exterior walls that contain the maze/dungeon ... not everything has to be a type of wall".
 *
 * Only pictures: a look is found from the kind of floor each time it is drawn, so nothing is saved and floors already made get
 * it too. Level.tilesTex() still says which region a floor is; what is drawn is Borders.tiles() (tools/fork/redirects.txt).
 */
public class Borders {

	private static final String DIR = "custom/borders/";

	public enum Look {
		//water: its own water; things: the row of Shattered's plant, door and statue sheets it has its own pictures for, or -1
		SEWERS(true, -1), SPIDERS(true, 1), EARTH(true, 2), CAVES(false, 2), CITY(true, -1), ICE(false, -1), NECRO(false, 4),
		GUTS(true, 4), VOLCANIC(false, 2), COLD(true, 3), ABYSS(true, -1);

		public final boolean water;
		public final int things;

		Look( boolean water, int things ){
			this.water = water;
			this.things = things;
		}

		public String file( String what ){
			return DIR + name().toLowerCase(java.util.Locale.ENGLISH) + what + ".png";
		}
	}

	//null: as Shattered draws it. The old bosses' floors stay so: their own big pictures are drawn to match
	public static Look of( Level level ){
		if (level == null) return null;
		if (level instanceof RegionLevel){
			if (((RegionLevel) level).region() == null) return null;
			switch (((RegionLevel) level).region()){
				case SPIDERS: return Look.SPIDERS;
				case EARTH:   return Look.EARTH;
				case ICE:     return Look.ICE;
				case NECRO:   return Look.NECRO;
				case GUTS:    return Look.GUTS;
				default:      return null;
			}
		}
		if (level instanceof AbyssLevel) return Look.ABYSS;
		if (level instanceof VolcanicLevel) return Look.VOLCANIC;
		if (level instanceof ColdLevel) return Look.COLD;
		//these exactly: Goo's sewers, the mines and the imp's vault are made from them
		Class<?> c = level.getClass();
		if (c == SewerLevel.class) return Look.SEWERS;
		if (c == CavesLevel.class) return Look.CAVES;
		if (c == CityLevel.class || c == LastShopLevel.class) return Look.CITY;
		return null;
	}

	public static Look here(){
		return of(Dungeon.level);
	}

	public static String tiles(){
		Look l = here();
		return l == null ? Dungeon.level.tilesTex() : l.file("");
	}

	public static String water(){
		return water(Dungeon.level);
	}

	public static String water( Level level ){
		Look l = of(level);
		return l == null || !l.water ? level.waterTex() : l.file("_water");
	}

	public static String carpet(){
		return here() == Look.COLD ? Look.COLD.file("_carpet") : Assets.Environment.CARPET;
	}

	//the flat sheet of plants, doors and statues, and the one of tall plants: Shattered's, with this look's row over its own.
	//Made here rather than kept as whole pictures, so a new trap or plant of Shattered's is never missing from ours
	public static String features(){
		return things(Assets.Environment.TERRAIN_FEATURES, 8, 0);
	}

	public static String tallPlants(){
		return things(Assets.Environment.RAISED_TERRAIN, 0, 1);
	}

	private static String things( String sheet, int firstRow, int stripRow ){
		Look l = here();
		if (l == null || l.things < 0) return sheet;
		String key = "borders:" + l.name() + ":" + sheet;
		if (!TextureCache.contains(key)){
			Pixmap base = TextureCache.getBitmap(sheet), strip = TextureCache.getBitmap(l.file("_things"));
			SmartTexture tx = TextureCache.create(key, base.getWidth(), base.getHeight());
			tx.bitmap.setBlending(Pixmap.Blending.None);
			tx.bitmap.drawPixmap(base, 0, 0);
			int w = Math.min(base.getWidth(), strip.getWidth());
			tx.bitmap.drawPixmap(strip, 0, (firstRow + l.things) * 16, 0, stripRow * 16, w, 16);
			tx.filter(SmartTexture.NEAREST, SmartTexture.NEAREST);
			base.dispose();
			strip.dispose();
		}
		return key;
	}

	//row 16 of the nest's sheet: stone with roots through it, eight of them
	public static final int NEST_ROOTS = 16 * 16, NEST_ROOTS_KINDS = 8;

	//rows 16 and 17 of the guts' sheet: plain flesh bricks, and what is walled up in them
	public static final int GUTS_BRICK = 16 * 16, GUTS_BRICKS = 8;
	public static final int GUTS_NICHE = 17 * 16, GUTS_BODIES = 11, GUTS_BARS = 3;

	//a wall's face, seen from the room below it
	public static int face( int tile, int pos, int right, int below, int left ){
		int visual = DungeonTileSheet.getRaisedWallTile(tile, pos, right, below, left);
		Look look = here();
		int at = visual - DungeonTileSheet.RAISED_WALL;
		if (look == null || at < 0 || at >= 32) return visual;
		int kind = at % 16 / 4;
		if (kind > 1) return visual; //over doors, and bookshelves

		int w = Dungeon.level.width();
		if (look == Look.GUTS) return guts(Dungeon.level.map, DungeonTileSheet.tileVariance, w, pos, kind == 1);
		//the faces in the ice, and pillars on their own (bare, or wrapped in roots): cell by cell, as Shattered does, or a
		//stretch would show the same one in a row
		if (look == Look.ICE || lonePillar(Dungeon.level.map, w, pos)) return visual;
		boolean alt = stretch(pos % w, pos / w);
		if (look == Look.SPIDERS && alt && kind == 0) return NEST_ROOTS + Math.floorMod(pos % w * 5 + pos / w * 3, NEST_ROOTS_KINDS);
		return DungeonTileSheet.RAISED_WALL + at % 16 + (alt ? 16 : 0);
	}

	//the second picture of a wall (moss, planks, roots) comes in stretches: cell by cell it looked like noise
	static boolean stretch( int x, int y ){
		int h = (x / 5 * 73856093) ^ (y / 4 * 19349663);
		h ^= h >>> 13;
		return ((h * 31) >>> 4) % 5 < 2;
	}

	static boolean lonePillar( int[] map, int w, int pos ){
		if (pos < w || pos + w >= map.length) return false;
		for (int n : new int[]{ -1, 1, -w, w }) if (DungeonTileSheet.wallStitcheable(map[pos + n])) return false;
		return true;
	}

	//a wall with a room below it, the only ones whose face is drawn
	private static boolean seen( int[] map, int w, int pos ){
		return DungeonTileSheet.wallStitcheable(map[pos]) && pos + w < map.length && !DungeonTileSheet.wallStitcheable(map[pos + w]);
	}

	//Jose, Jan 2 2027: "gut walls have many repetitive pattern", then "you can add one or two corpses here and there". Mostly plain
	//brick; a body where a cell's own number is the lowest of the wall faces up to two cells away on each side, so a wall tends to
	//have one or two and there are always two bricks or more between them; and which body goes by the cell's place, so the same
	//one is never closer than three cells in any direction
	static int guts( int[] map, byte[] variance, int w, int pos, boolean bars ){
		int x = pos % w, y = pos / w;
		if (bars) return GUTS_NICHE + GUTS_BODIES + Math.floorMod(x + y, GUTS_BARS);
		boolean body = variance[pos] < 60;
		for (int n = -2; n <= 2 && body; n++){
			if (n == 0 || x + n < 0 || x + n >= w || !seen(map, w, pos + n)) continue;
			int other = variance[pos + n];
			if (map[pos + n] == Terrain.WALL_DECO || other < variance[pos] || (other == variance[pos] && n < 0)) body = false;
		}
		if (body) return GUTS_NICHE + Math.floorMod(x + 4 * y, GUTS_BODIES);
		return GUTS_BRICK + Math.floorMod(x * 5 + y * 3, GUTS_BRICKS);
	}

	//the nest's cocoons come in three shapes, beside the first one on their sheets; column of Shattered's picture of a region's
	//own thing -> this cell's. The three layers that draw it ask with the same cell, so they always agree
	public static int cocoon( int visual, int pos, int toSecond ){
		if (here() != Look.SPIDERS) return visual;
		int w = Dungeon.level.width();
		int kind = Math.floorMod(pos % w + pos / w, 3);
		return kind == 0 ? visual : visual + toSecond + kind - 1;
	}

	//the city's vents became windows, and a window that smokes looks like a fire
	public static boolean smokes( Level level ){
		return of(level) != Look.CITY;
	}

	//what a cell is called; a hidden door is called what the wall round it is
	public static String name( int cell ){
		String key = words(cell);
		return key == null ? Dungeon.level.tileName(Dungeon.level.map[cell]) : Messages.get(Borders.class, key + "_name");
	}

	public static String desc( int cell ){
		String key = words(cell);
		return key == null ? Dungeon.level.tileDesc(Dungeon.level.map[cell]) : Messages.get(Borders.class, key + "_desc");
	}

	private static String words( int cell ){
		Look look = here();
		if (look == null) return null;
		switch (Dungeon.level.map[cell]){
			case Terrain.WALL: case Terrain.SECRET_DOOR:
				return look == Look.ABYSS ? "void" : look == Look.CITY ? "timber" : null;
			case Terrain.WALL_DECO:
				return look == Look.ABYSS ? "void" : look == Look.CITY ? "window" : null;
			case Terrain.REGION_DECO:
				return look == Look.SPIDERS ? "cocoon" : null;
			case Terrain.REGION_DECO_ALT:
				return look == Look.SPIDERS ? "hanging" : null;
			default:
				return null;
		}
	}
}
