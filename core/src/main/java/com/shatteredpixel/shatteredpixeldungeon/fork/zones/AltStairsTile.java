package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

/**
 * Draws an alternate path's stairs in a slightly different colour, tinted towards its zone
 * (teal Cisterns, green Quarantine, orange Rifts, icy Vaults, purple Veil), over the region's
 * own stairs tile. Texture: assets/custom/alt_stairs.png, one row per zone (in ForkZones order
 * of regions: sewers, prison, caves, city, halls), columns stairs up, stairs down, stairs up (special floor).
 */
public class AltStairsTile extends CustomTilemap {

	{
		texture = "custom/alt_stairs.png";
	}

	public int row = 0, col = 0;

	//the Abyss's way in, after the zones' rows
	public static final int ABYSS_ROW = 5;

	public static AltStairsTile add( Level level, ForkZones.Zone zone, int cell ){
		return add(level, rowOf(zone), cell);
	}

	public static AltStairsTile add( Level level, int row, int cell ){
		int t = level.map[cell];
		int col;
		if (t == Terrain.ENTRANCE) col = 0;
		else if (t == Terrain.EXIT) col = 1;
		else if (t == Terrain.ENTRANCE_SP) col = 2;
		else return null;
		AltStairsTile tile = new AltStairsTile();
		tile.row = row;
		tile.col = col;
		tile.pos(cell, level);
		level.customTiles.add(tile);
		return tile;
	}

	private static int rowOf( ForkZones.Zone zone ){
		switch (zone){
			case CISTERNS:   return 0;
			case QUARANTINE: return 1;
			case VOLCANIC:   return 2;
			case COLD:       return 3;
			case VEIL: default: return 4;
		}
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		v.map(new int[]{row * 3 + col}, 1);
		return v;
	}

	@Override
	public String desc( int tileX, int tileY ) {
		//on a normal floor these are the stairs back up to the alternate path
		if (row == ABYSS_ROW) return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this, "abyss_desc");
		if (com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch == 0){
			return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this, "link_desc");
		}
		return null;
	}

	private static final String ROW = "row";
	private static final String COL = "col";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ROW, row);
		bundle.put(COL, col);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		row = bundle.getInt(ROW);
		col = bundle.getInt(COL);
	}
}
