package com.shatteredpixel.shatteredpixeldungeon.fork.route;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import java.util.ArrayList;

/**
 * The run's route: which floors the hero has been to, which stairs they took between them and which floors
 * they skipped by choosing the other path. Floors are written as SPD's own list of generated levels does:
 * depth + 1000*branch. Shown by WndRouteMap.
 *
 * The stairs taken are saved with the fork's quest progress, one "way_a_b" key each. Runs saved before this
 * existed get them worked out once, from the order in which their floors were first visited.
 */
public class RouteMap {

	public enum State {
		VISITED,
		PENDING, //can be reached, but the hero went past it or hasn't gone in yet
		AHEAD    //further down than the hero has been
	}

	private static final String LAST = "route_last";

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ROUTE_MAP);
	}

	public static int code( int depth, int branch ){
		return depth + 1000*branch;
	}

	public static int depth( int code ){
		return code % 1000;
	}

	public static int branch( int code ){
		return code / 1000;
	}

	public static int here(){
		return code(Dungeon.depth, Dungeon.branch);
	}

	public static int shown( int code ){
		return ForkRegions.displayDepth(depth(code), branch(code));
	}

	public static boolean visited( int code ){
		return Dungeon.generatedLevels.contains(code);
	}

	//--- the dungeon's layout ---

	//the floor with a zone's way in, and the zone's first floor (some old runs had it elsewhere)
	public static int door( Zone z ){
		int door = ForkQuests.get(z.id + "_door");
		if (door > 0) return door;
		return z.entryDepth() > 0 ? z.entryDepth() - 1 : z.doorDepth;
	}

	public static int first( Zone z ){
		return z.entryDepth() > 0 ? z.entryDepth() : z.doorDepth + 1;
	}

	//part of this run: switched on, or already visited
	public static boolean inRun( Zone z ){
		return z.on() || visited(code(first(z), z.branch));
	}

	//the floors right above this one
	public static ArrayList<Integer> above( int code ){
		ArrayList<Integer> up = new ArrayList<>();
		int d = depth(code), b = branch(code);
		Zone own = ForkZones.ofBranch(b);
		if (own != null){
			if (d == first(own)) up.add(code(door(own), 0));
			else if (d == first(own) + 1) up.add(code(d - 1, b));
		} else if (Abyss.is(b)){
			up.add(abyssTop(d) ? code(d - 1, 0) : code(d - 1, b));
		} else if (ForkRegions.isRegionBranch(b)){
			boolean top = ForkRegions.floorOf(d) == 1;
			up.add(code(d - 1, top ? 0 : b));
		} else if (b == 0 && d > 1){
			if (ForkRegions.on() && d % 5 == 1) up.add(code(d + 4, ForkRegions.branchOf((d - 1) / 5)));
			else up.add(code(d - 1, 0));
			for (Zone z : Zone.values()){
				if (!inRun(z)) continue;
				if (d == first(z) + 1 || d == first(z) + 2) up.add(code(d - 1, z.branch));
			}
		}
		return up;
	}

	private static boolean abyssTop( int depth ){
		return Abyss.floor(depth) == 1;
	}

	private static boolean joined( int a, int b ){
		return above(a).contains(b) || above(b).contains(a);
	}

	public static State state( int code ){
		if (visited(code)) return State.VISITED;
		Zone z = ForkZones.ofBranch(branch(code));
		//an alternate path is known from the moment the hero reaches the floor with its way in
		if (z != null) return visited(code(door(z), 0)) ? State.PENDING : State.AHEAD;
		return shown(code) <= deepest() ? State.PENDING : State.AHEAD;
	}

	//the lowest floor visited on either path
	private static int deepest(){
		int best = 0;
		for (int g : Dungeon.generatedLevels) best = Math.max(best, shown(g));
		return best;
	}

	public static int count( State state ){
		int n = 0;
		for (int code : floors()) if (state(code) == state) n++;
		return n;
	}

	//every floor of both paths (without the Abyss, which has no end)
	private static ArrayList<Integer> floors(){
		ArrayList<Integer> all = new ArrayList<>();
		for (int d = 1; d <= 26; d++) all.add(code(d, 0));
		if (ForkRegions.on()){
			for (int k = 1; k <= ForkRegions.REGIONS; k++){
				for (int i = 0; i < 5; i++) all.add(code(ForkRegions.firstDepth(k) + i, ForkRegions.branchOf(k)));
			}
		}
		for (Zone z : Zone.values()){
			if (!inRun(z)) continue;
			all.add(code(first(z), z.branch));
			all.add(code(first(z) + 1, z.branch));
		}
		for (int g : Dungeon.generatedLevels) if (!all.contains(g)) all.add(g);
		return all;
	}

	//--- the stairs taken ---

	private static String key( int a, int b ){
		return "way_" + Math.min(a, b) + "_" + Math.max(a, b);
	}

	public static boolean taken( int a, int b ){
		return ForkQuests.get(key(a, b)) > 0;
	}

	//Dungeon.switchLevel, on every floor change and when a run is loaded
	public static void onSwitch( Level level ){
		RouteLog.workOut(level);
		int last = ForkQuests.get(LAST), now = here();
		if (last == 0) workOut();
		else if (last != now && joined(last, now)) ForkQuests.set(key(last, now), 1);
		ForkQuests.set(LAST, now);
	}

	private static void workOut(){
		ArrayList<Integer> seen = Dungeon.generatedLevels;
		for (int i = 1; i < seen.size(); i++){
			int floor = seen.get(i);
			Zone z = ForkZones.ofBranch(branch(floor));
			int from = -1;
			if (z != null && depth(floor) == first(z)){
				from = code(door(z), 0); //the only way in the first time
			} else {
				//usually the floor visited just before; if not, the latest one next to it
				for (int j = i - 1; j >= 0 && from < 0; j--) if (joined(seen.get(j), floor)) from = seen.get(j);
			}
			if (from >= 0) ForkQuests.set(key(from, floor), 1);
		}
	}
}
