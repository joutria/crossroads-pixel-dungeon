package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;

/**
 * The control room of a floor whose vents never stop: a panel that shuts them all for good,
 * and the keeper who won't let you near it. See GasControl.
 */
public class GasControlRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	@Override
	public int minHeight() { return 7; }
	@Override
	public int maxWidth() { return 8; }
	@Override
	public int maxHeight() { return 8; }

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );
		entrance().set( Door.Type.UNLOCKED ); //a regular door can end up hidden
		GasControl.furnish( level, left + 1, top + 1, right - 1, bottom - 1, entrance() );
	}

	@Override
	public boolean canPlaceCharacter( Point p, Level l ) {
		return false; //only the keeper lives here
	}

	@Override
	public boolean canPlaceTrap( Point p ) {
		return false;
	}
}
