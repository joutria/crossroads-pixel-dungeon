package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

/**
 * A place drawn with letters for a cutscene, with a region's own tiles. It needs no level, so it works
 * outside of a run too. Each place has two layers: the floor and walls, and what goes over the characters.
 */
class StageTiles extends Tilemap {

	private static final int NOTHING = -1;

	private StageTiles( String tex, int[] visuals, int width ){
		super( tex, new TextureFilm( tex, DungeonTilemap.SIZE, DungeonTilemap.SIZE ) );
		map( visuals, width );
	}

	@Override
	protected boolean needsRender( int pos ) {
		return data[pos] >= 0;
	}

	static StageTiles ground( String tex, int[][] rows ){
		return layer( tex, rows, false );
	}

	static StageTiles above( String tex, int[][] rows ){
		return layer( tex, rows, true );
	}

	//what shows through the water tiles, or null if the place has none
	static SkinnedBlock water( String tex, int[][] rows ){
		for (int[] row : rows){
			for (int tile : row){
				if (tile == Terrain.WATER) return new SkinnedBlock( row.length * DungeonTilemap.SIZE, rows.length * DungeonTilemap.SIZE, tex );
			}
		}
		return null;
	}

	//a place drawn with letters
	static int[][] read( String[] letters ){
		int[][] rows = new int[letters.length][letters[0].length()];
		for (int y = 0; y < rows.length; y++){
			for (int x = 0; x < rows[y].length; x++) rows[y][x] = terrain( letters[y].charAt(x) );
		}
		return rows;
	}

	static String waterOf( String tex ){
		switch (tex){
			case Assets.Environment.TILES_PRISON: return Assets.Environment.WATER_PRISON;
			case Assets.Environment.TILES_CAVES:  return Assets.Environment.WATER_CAVES;
			case Assets.Environment.TILES_CITY:   return Assets.Environment.WATER_CITY;
			case Assets.Environment.TILES_HALLS:  return Assets.Environment.WATER_HALLS;
			default:                              return Assets.Environment.WATER_SEWERS;
		}
	}

	private static StageTiles layer( String tex, int[][] rows, boolean above ){
		int w = rows[0].length, h = rows.length;
		int[] visuals = new int[w * h];
		for (int y = 0; y < h; y++){
			for (int x = 0; x < w; x++){
				visuals[y * w + x] = above ? overhang( rows, x, y ) : base( rows, x, y );
			}
		}
		return new StageTiles( tex, visuals, w );
	}

	//what each letter stands for; a space is left black
	private static int terrain( char letter ){
		switch (letter){
			case '.': return Terrain.EMPTY;
			case ',': return Terrain.EMPTY_DECO;
			case ':': return Terrain.EMPTY_SP;
			case '"': return Terrain.GRASS;
			case 'G': return Terrain.HIGH_GRASS;
			case '*': return Terrain.EMBERS;
			case 'P': return Terrain.PEDESTAL;
			case 'S': return Terrain.STATUE;
			case 'B': return Terrain.BOOKSHELF;
			case 'D': return Terrain.WALL_DECO;
			case '#': return Terrain.WALL;
			case '~': return Terrain.WATER;
			case '+': return Terrain.DOOR;
			case 'L': return Terrain.LOCKED_DOOR;
			case 'E': return Terrain.ENTRANCE;
			case 'X': return Terrain.EXIT;
			default:  return NOTHING;
		}
	}

	//beyond the edges everything counts as more wall
	private static int at( int[][] rows, int x, int y ){
		if (y < 0 || y >= rows.length || x < 0 || x >= rows[y].length) return Terrain.WALL;
		return rows[y][x];
	}

	//the inside of a wall: black but for its edges
	static boolean solid( int[][] rows, int x, int y ){
		int tile = at( rows, x, y );
		return tile == NOTHING || (DungeonTileSheet.wallStitcheable( tile ) && DungeonTileSheet.wallStitcheable( at( rows, x, y + 1 ) ));
	}

	private static int base( int[][] rows, int x, int y ){
		int tile = at( rows, x, y );
		if (tile == NOTHING) return NOTHING;
		if (DungeonTileSheet.wallStitcheable( tile )) return wall( rows, x, y, tile );
		if (DungeonTileSheet.doorTile( tile )) return DungeonTileSheet.getRaisedDoorTile( tile, at( rows, x, y + 1 ) );
		switch (tile){
			case Terrain.STATUE:     return DungeonTileSheet.RAISED_STATUE;
			case Terrain.STATUE_SP:  return DungeonTileSheet.RAISED_STATUE_SP;
			case Terrain.HIGH_GRASS: return odd( x, y ) ? DungeonTileSheet.RAISED_HIGH_GRASS : DungeonTileSheet.RAISED_HIGH_GRASS_ALT;
			case Terrain.WATER:      return DungeonTileSheet.stitchWaterTile( at( rows, x, y - 1 ), at( rows, x + 1, y ), at( rows, x, y + 1 ), at( rows, x - 1, y ) );
			case Terrain.EMPTY:      return odd( x, y ) ? DungeonTileSheet.FLOOR : DungeonTileSheet.FLOOR_ALT_1;
			case Terrain.GRASS:      return odd( x, y ) ? DungeonTileSheet.GRASS : DungeonTileSheet.GRASS_ALT;
			default:                 return DungeonTileSheet.directVisuals.get( tile );
		}
	}

	private static int wall( int[][] rows, int x, int y, int tile ){
		int right = at( rows, x + 1, y ), below = at( rows, x, y + 1 ), left = at( rows, x - 1, y );
		if (DungeonTileSheet.wallStitcheable( below )){
			return DungeonTileSheet.stitchInternalWallTile( tile, right, at( rows, x + 1, y + 1 ), below, at( rows, x - 1, y + 1 ), left );
		}
		int visual = DungeonTileSheet.doorTile( below ) ? DungeonTileSheet.RAISED_WALL_DOOR
				: tile == Terrain.WALL_DECO ? DungeonTileSheet.RAISED_WALL_DECO
				: tile == Terrain.BOOKSHELF ? DungeonTileSheet.RAISED_WALL_BOOKSHELF
				: DungeonTileSheet.RAISED_WALL;
		if (!DungeonTileSheet.wallStitcheable( right )) visual += 1;
		if (!DungeonTileSheet.wallStitcheable( left ))  visual += 2;
		return visual;
	}

	//the top of whatever stands one row further down, which hides who is behind it
	private static int overhang( int[][] rows, int x, int y ){
		int tile = at( rows, x, y );
		if (tile == NOTHING || y + 1 >= rows.length || DungeonTileSheet.wallStitcheable( tile )) return NOTHING;
		int below = at( rows, x, y + 1 );
		if (DungeonTileSheet.wallStitcheable( below )){
			return DungeonTileSheet.stitchWallOverhangTile( tile, at( rows, x + 1, y + 1 ), below, at( rows, x - 1, y + 1 ) );
		}
		switch (below){
			case Terrain.DOOR: case Terrain.LOCKED_DOOR: return DungeonTileSheet.DOOR_OVERHANG;
			case Terrain.STATUE:     return DungeonTileSheet.STATUE_OVERHANG;
			case Terrain.STATUE_SP:  return DungeonTileSheet.STATUE_SP_OVERHANG;
			case Terrain.HIGH_GRASS: return odd( x, y + 1 ) ? DungeonTileSheet.HIGH_GRASS_OVERHANG : DungeonTileSheet.HIGH_GRASS_OVERHANG_ALT;
			default:                 return NOTHING;
		}
	}

	//the same place always looks the same
	private static boolean odd( int x, int y ){
		return ((x * 7 + y * 13 + x * y * 3) & 2) == 0;
	}
}
