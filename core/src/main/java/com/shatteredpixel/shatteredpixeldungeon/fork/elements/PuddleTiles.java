package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.CursedWands;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.SlipperyIce;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

import java.util.Arrays;

/**
 * Draws a blob that covers the floor (ice, oil, mud, acid) as real tiles with a shaped edge,
 * the way the game draws water. One draw call for the whole floor, however big the puddle.
 * Sheets are 256x64: a column for each of the 16 edges (1 top, 2 right, 4 bottom, 8 left are
 * open floor) and a row for each quarter of a 32x32 surface, so that it repeats every two tiles.
 */
public class PuddleTiles extends Tilemap {

	private static final float REFRESH = 0.1f;

	private final Blob blob;
	private final boolean[] shown;
	private float time = 0;

	//null if this blob has no floor texture
	public static PuddleTiles of( Blob blob ){
		String tex = texture(blob);
		return tex == null ? null : new PuddleTiles(blob, tex);
	}

	private static String texture( Blob blob ){
		if (blob instanceof Ice || blob instanceof SlipperyIce) return "custom/puddle_ice.png";
		if (blob instanceof Oil)                                return "custom/puddle_oil.png";
		if (blob instanceof Mud)                                return "custom/puddle_mud.png";
		if (blob instanceof CursedWands.AcidPool)               return "custom/puddle_acid.png";
		return null;
	}

	private PuddleTiles( Blob blob, String tex ){
		super(tex, new TextureFilm(tex, DungeonTilemap.SIZE, DungeonTilemap.SIZE));
		this.blob = blob;
		Level level = Dungeon.level;
		shown = new boolean[level.length()];
		int[] tiles = new int[level.length()];
		Arrays.fill(tiles, -1);
		map(tiles, level.width());
		refresh(true);
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (time >= REFRESH){
			time = 0;
			refresh(false);
		}
	}

	//cells out of sight keep the look they had when last seen
	private void refresh( boolean all ){
		Level level = Dungeon.level;
		if (level == null || level.length() != shown.length) return;
		boolean changed = false;
		for (int c = 0; c < shown.length; c++){
			if (!all && !level.heroFOV[c]) continue;
			boolean now = ForkBlobs.at(blob, c) > 0;
			if (now != shown[c]){
				shown[c] = now;
				changed = true;
			}
		}
		if (!changed) return;

		int w = level.width();
		for (int c = 0; c < shown.length; c++){
			int tile = -1;
			if (shown[c]){
				tile = ((c / w) % 2 * 2 + (c % w) % 2) * 16;
				if (open(level, c - w)) tile += 1;
				if (open(level, c + 1)) tile += 2;
				if (open(level, c + w)) tile += 4;
				if (open(level, c - 1)) tile += 8;
			}
			if (data[c] != tile){
				data[c] = tile;
				updateMapCell(c);
			}
		}
	}

	private boolean open( Level level, int cell ){
		return cell >= 0 && cell < shown.length && !shown[cell] && !level.solid[cell];
	}
}
