package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;

/**
 * Runs saved before the new regions had shops missed the shop on each region's first floor
 * they had already reached. On the next floor the hero is on, one missing shop is built into
 * solid rock next to a reachable spot, one per floor until none is owed. If a floor has no
 * room for it, the next floor the hero reaches gets it.
 */
public class ShopRepair {

	private static final String CHECKED = "region_shops";
	private static final String OWED = "region_shops_owed";

	//new runs have the shops from the start
	public static void newRun(){
		ForkQuests.set(CHECKED, 1);
	}

	//Dungeon.switchLevel, before the floor's actors start
	public static void onSwitch( Level level ){
		if (!ForkRegions.on()) return;
		if (ForkQuests.get(CHECKED) == 0){
			ForkQuests.set(CHECKED, 1);
			int owed = 0;
			for (int k = 1; k <= ForkRegions.REGIONS; k++){
				int depth = ForkRegions.firstDepth(k), branch = ForkRegions.branchOf(k);
				if (!Dungeon.generatedLevels.contains(depth + 1000 * branch)) continue;
				if (Dungeon.depth == depth && Dungeon.branch == branch && hasShop(level)) continue;
				owed++;
			}
			ForkQuests.set(OWED, owed);
		}
		int owed = ForkQuests.get(OWED);
		if (owed <= 0 || !(level instanceof RegularLevel) || Dungeon.bossLevel()) return;
		if (build(level)){
			ForkQuests.set(OWED, owed - 1);
			GLog.p(Messages.get(ShopRepair.class, "built"));
		}
	}

	private static boolean hasShop( Level level ){
		for (Mob m : level.mobs){
			if (m instanceof Shopkeeper || m instanceof CapturedShopkeeper) return true;
		}
		return false;
	}

	//builds a shop in solid wall, with its door onto a floor cell the hero can walk to
	static boolean build( Level level ){
		ShopRoom shop = new ShopRoom();
		int w = shop.minWidth(), h = shop.minHeight();
		int W = level.width();

		//cells the hero can reach from the stairs
		boolean[] walk = new boolean[level.length()];
		for (int i = 0; i < walk.length; i++) walk[i] = level.passable[i] || level.map[i] == Terrain.DOOR;
		LevelTransition start = level.getTransition(null);
		if (start == null) return false;
		PathFinder.buildDistanceMap(start.cell(), walk);

		for (int y = 1; y + h <= level.height() - 1; y++){
			for (int x = 1; x + w <= W - 1; x++){
				if (!solidRock(level, x, y, w, h)) continue;
				Point door = doorFor(level, x, y, w, h);
				if (door == null) continue;
				shop.set(x, y, x + w - 1, y + h - 1);
				shop.connected.put(new EmptyRoom(), new Room.Door(door));
				shop.paint(level);
				level.map[level.pointToCell(door)] = Terrain.DOOR;
				level.buildFlagMaps();
				return true;
			}
		}
		return false;
	}

	//only plain wall, so nothing on the floor is covered
	private static boolean solidRock( Level level, int x, int y, int w, int h ){
		for (int j = y; j < y + h; j++){
			for (int i = x; i < x + w; i++){
				int c = i + j * level.width();
				if (level.map[c] != Terrain.WALL) return false;
				if (level.heaps.get(c) != null || level.traps.get(c) != null || level.plants.get(c) != null) return false;
			}
		}
		return true;
	}

	//a cell on a side of the room (not a corner) that opens onto reachable floor
	private static Point doorFor( Level level, int x, int y, int w, int h ){
		int W = level.width();
		for (int i = x + 2; i < x + w - 2; i++){
			Point p = check(level, i, y, 0, -1, W); if (p != null) return p;
			p = check(level, i, y + h - 1, 0, 1, W); if (p != null) return p;
		}
		for (int j = y + 2; j < y + h - 2; j++){
			Point p = check(level, x, j, -1, 0, W); if (p != null) return p;
			p = check(level, x + w - 1, j, 1, 0, W); if (p != null) return p;
		}
		return null;
	}

	private static Point check( Level level, int px, int py, int dx, int dy, int W ){
		int out = (px + dx) + (py + dy) * W;
		if (out < 0 || out >= level.length()) return null;
		if (!level.passable[out] || level.map[out] == Terrain.DOOR || level.map[out] == Terrain.OPEN_DOOR) return null;
		if (PathFinder.distance[out] == Integer.MAX_VALUE) return null;
		for (LevelTransition t : level.transitions) if (t.inside(level.cellToPoint(out))) return null;
		return new Point(px, py);
	}
}
