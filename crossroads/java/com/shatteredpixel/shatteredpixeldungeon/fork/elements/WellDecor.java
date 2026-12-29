package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.WaterOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

import java.util.Arrays;

/**
 * What surrounds a magic well and tints its water, so its kind shows from afar: flowers for health, candles
 * for awareness, a ritual circle for transmutation. Only drawn, never saved, so it also shows in runs in
 * progress. It fades away once the water is used. One draw call per kind of water.
 */
public class WellDecor extends Tilemap {

	private static final String TEX = "custom/well_decor.png"; //one 5x5 block per kind, the well in the middle
	private static final int SIDE = 5, KINDS = 3;

	private final WellWater water;
	private final int[] wells;

	//null if this blob is not a well with water
	public static WellDecor of( Blob blob ){
		int kind = blob instanceof WaterOfHealth ? 0 : blob instanceof WaterOfAwareness ? 1 : blob instanceof WaterOfTransmutation ? 2 : -1;
		return kind == -1 || blob.volume <= 0 || blob.cur == null ? null : new WellDecor((WellWater) blob, kind);
	}

	//the kind of well in this cell, null if there is none with water
	public static String name( int cell ){
		if (Dungeon.level.map[cell] != Terrain.WELL) return null;
		for (Blob b : Dungeon.level.blobs.values()) {
			if (b instanceof WellWater && ForkBlobs.at(b, cell) > 0 && b.landmark() != null) {
				return Messages.titleCase(Messages.get(b.landmark().getClass(), b.landmark().name()));
			}
		}
		return null;
	}

	private WellDecor( WellWater water, int kind ){
		super(TEX, new TextureFilm(TEX, DungeonTilemap.SIZE, DungeonTilemap.SIZE));
		this.water = water;
		Level level = Dungeon.level;
		int w = level.width();
		int[] tiles = new int[level.length()];
		Arrays.fill(tiles, -1);
		int[] found = new int[level.length()];
		int n = 0;
		for (int c = 0; c < tiles.length; c++){
			if (water.cur[c] <= 0 || level.map[c] != Terrain.WELL) continue;
			found[n++] = c;
			for (int y = 0; y < SIDE; y++) for (int x = 0; x < SIDE; x++){
				int col = c % w + x - SIDE/2, row = c / w + y - SIDE/2;
				if (col < 0 || row < 0 || col >= w || row >= level.height()) continue;
				int at = col + row * w;
				if (at == c || (!level.solid[at] && !level.pit[at])) tiles[at] = y * SIDE * KINDS + kind * SIDE + x;
			}
		}
		wells = Arrays.copyOf(found, n);
		map(tiles, w);
	}

	@Override
	public void update() {
		super.update();
		for (int c : wells) if (ForkBlobs.at(water, c) > 0) return;
		am -= Game.elapsed;
		if (am <= 0) killAndErase();
	}
}
