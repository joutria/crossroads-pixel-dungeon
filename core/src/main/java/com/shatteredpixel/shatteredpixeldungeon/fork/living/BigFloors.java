package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

/**
 * Bigger floors, with slower hunger so there is time to explore them. Only new floors change size;
 * hunger changes in every run. A floor keeps its usual one food item, so both numbers go together.
 */
public class BigFloors {

	public static final float ROOMS = 1.9f;
	public static final float MOBS = 1.3f;
	public static final float HUNGER = 0.7f;
	public static final int EXTRA_ITEMS = 1;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.BIG_FLOORS)
				&& (Dungeon.branch == 0 || com.shatteredpixel.shatteredpixeldungeon.fork.ForkWorld.onDescent())
				&& !Dungeon.bossLevel() && !ForkRegions.bossFloor();
	}

	//RegularLevel.initRooms. SPD's large floors already have 1.5x, so they grow less
	//(only plain rooms are counted here: about 40% more floor to walk in all)
	public static int rooms( int standards, Level.Feeling feeling ){
		if (!on()) return standards;
		return (int)Math.ceil(standards * (feeling == Level.Feeling.LARGE ? 1.4f : ROOMS));
	}

	//RegularLevel.mobLimit
	public static int mobs( int limit ){
		return on() ? Math.round(limit * MOBS) : limit;
	}

	//RegularLevel.createItems
	public static int items( int items ){
		return on() ? items + EXTRA_ITEMS : items;
	}

	public static float hungerMulti(){
		return ForkSettings.on(ForkSettings.Feature.SLOW_HUNGER) ? HUNGER : 1f;
	}
}
