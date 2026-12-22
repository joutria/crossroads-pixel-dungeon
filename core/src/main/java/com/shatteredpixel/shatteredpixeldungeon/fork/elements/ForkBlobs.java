package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;

/**
 * Safe reads of a blob's amount in a cell. A blob can sit in level.blobs with no array at all:
 * one restored from a save while it was empty has cur == null until something seeds it again,
 * so reading blob.cur[cell] directly crashes (that was the mud crash on Android).
 */
public class ForkBlobs {

	public static int at( Blob b, int cell ){
		if (b == null || b.volume <= 0 || b.cur == null || cell < 0 || cell >= b.cur.length) return 0;
		return b.cur[cell];
	}

	public static int at( Class<? extends Blob> type, int cell ){
		if (Dungeon.level == null) return 0;
		return at(Dungeon.level.blobs.get(type), cell);
	}

	//true if the blob has an array to read from
	public static boolean live( Blob b ){
		return b != null && b.volume > 0 && b.cur != null;
	}

	//puddles, mud and ice are drawn under creatures and items instead of over them
	public static boolean onFloor( Blob b ){
		return b instanceof Oil || b instanceof Ice || b instanceof Mud
				|| b instanceof com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.CursedWands.AcidPool
				|| b instanceof com.shatteredpixel.shatteredpixeldungeon.fork.zones.SlipperyIce;
	}
}
