package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;

import java.util.ArrayList;

/**
 * The Tamer's own room: she stands in the middle and her animals for sale wait along the
 * walls, one of each species. Talking to an animal shows what it does and lets you buy one.
 */
public class PetShopRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }

	@Override
	public int minHeight() { return 7; }

	@Override
	public int maxWidth() { return 7; }

	@Override
	public int maxHeight() { return 7; }

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );
		//a ring of grass along the walls, where the animals live
		for (int x = left + 1; x <= right - 1; x++){
			for (int y = top + 1; y <= bottom - 1; y++){
				if (x == left + 1 || x == right - 1 || y == top + 1 || y == bottom - 1){
					Painter.set(level, x, y, Terrain.GRASS);
				}
			}
		}
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		Tamer tamer = new Tamer();
		tamer.pos = level.pointToCell(center());
		level.mobs.add(tamer);

		//cells along the walls, away from the doors so the way in stays open
		ArrayList<Integer> spots = new ArrayList<>();
		for (int x = left + 1; x <= right - 1; x++){
			for (int y = top + 1; y <= bottom - 1; y++){
				if (!(x == left + 1 || x == right - 1 || y == top + 1 || y == bottom - 1)) continue;
				boolean nearDoor = false;
				for (Door d : connected.values()){
					if (Math.abs(d.x - x) <= 1 && Math.abs(d.y - y) <= 1) nearDoor = true;
				}
				if (!nearDoor) spots.add(level.pointToCell(new Point(x, y)));
			}
		}
		//spread the animals out along the ring
		int n = Tamer.SPECIES.length;
		for (int i = 0; i < n && !spots.isEmpty(); i++){
			int idx = Math.min(spots.size() - 1, (int)((i + 0.5f) * spots.size() / n));
			PetDisplay d = new PetDisplay();
			d.setSpecies(i);
			d.pos = spots.remove(idx);
			level.mobs.add(d);
		}
	}

	@Override
	public boolean canPlaceCharacter( Point p, Level l ) {
		return false; //no wandering monsters in the pet shop
	}

	public static boolean onLevel( Level level ){
		if (!(level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel)) return false;
		for (com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room r : ((com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel) level).rooms()){
			if (r instanceof PetShopRoom) return true;
		}
		return false;
	}
}
