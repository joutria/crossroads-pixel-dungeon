package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * The fork's five extra regions on the main way down.
 *
 * SPD's five regions keep their own depths (1-25, the Amulet on 26) and everything tied to them
 * (quests, the mine, the vault, the fork's zones and echoes) stays where it was. Each new region
 * is a five-floor stretch on its own branch, placed after a boss floor:
 *
 *   Sewers 1-5 > Spider Nest > Prison 6-10 > Earthen Deep > Caves 11-15 > Frozen Ruins >
 *   City 16-20 > Necropolis > Halls 21-25 > Bowels of Yog > the Amulet (26)
 *
 * Region k (1-5) lives on branch 10+k at depths 5k+1 to 5k+5, so it scales like the SPD region
 * that follows it, and its fifth floor holds its boss. The boss guards the stairs but nothing is
 * sealed: you can run past it. The floor shown to the player counts every floor (1-51).
 *
 * Runs started before this existed keep SPD's layout (the "regions_on" key is missing from them).
 */
public class ForkRegions {

	public static final int REGIONS = 5;
	private static final int BRANCH_OFFSET = 10;
	private static final String KEY = "regions_on";

	//a new run always has the extra regions
	public static void newRun(){
		ForkQuests.set(KEY, 1);
		ShopRescue.newRun();
		ShopRepair.newRun();
	}

	public static boolean on(){
		return ForkQuests.get(KEY) > 0;
	}

	public static boolean isRegionBranch( int branch ){
		return branch > BRANCH_OFFSET && branch <= BRANCH_OFFSET + REGIONS;
	}

	public static boolean inRegion(){
		return isRegionBranch(Dungeon.branch);
	}

	public static int branchOf( int region ){
		return BRANCH_OFFSET + region;
	}

	//1-5, or 0 when not in one of the new regions
	public static int regionOf( int branch ){
		return isRegionBranch(branch) ? branch - BRANCH_OFFSET : 0;
	}

	public static Region current(){
		return Region.of(regionOf(Dungeon.branch));
	}

	//1-5 inside a region
	public static int floorOf( int depth ){
		return (depth - 1) % 5 + 1;
	}

	public static boolean bossFloor(){
		return inRegion() && floorOf(Dungeon.depth) == 5;
	}

	public static int firstDepth( int region ){
		return 5*region + 1;
	}

	//Dungeon.newLevel: levels for the regions' branches
	public static Level newLevel( int depth, int branch ){
		Region r = Region.of(regionOf(branch));
		if (r == null) return null;
		return r.newLevel(floorOf(depth) == 5);
	}

	//LevelTransition: the default stairs are rewired through the new regions while a level is made
	public static void remap( LevelTransition t ){
		Abyss.remap(t);
		if (!on() || t.type == null) return;
		int d = Dungeon.depth;
		int b = Dungeon.branch;
		boolean down = t.type == LevelTransition.Type.REGULAR_EXIT;
		boolean up = t.type == LevelTransition.Type.REGULAR_ENTRANCE;
		if (b == 0){
			//the stairs down from a SPD boss floor lead into the next new region
			if (down && d % 5 == 0 && d >= 5 && d <= 25){
				t.destDepth = d + 1;
				t.destBranch = branchOf(d / 5);
			//the stairs up from the first floor of a SPD region (or the Amulet floor) lead back into one
			} else if (up && d % 5 == 1 && d >= 6 && d <= 26){
				int k = (d - 1) / 5;
				t.destDepth = 5*k + 5;
				t.destBranch = branchOf(k);
			}
		} else if (isRegionBranch(b)){
			int k = regionOf(b);
			if (down && d == 5*k + 5){
				t.destDepth = 5*k + 1;
				t.destBranch = 0;
			} else if (up && d == 5*k + 1){
				t.destDepth = 5*k;
				t.destBranch = 0;
			}
		}
	}

	//InterlevelScene.fall: where you land. Falling off a region's last floor lands on the
	//first floor of the SPD region after it (the branch is switched to 0 there too)
	public static int fallTarget( int depth, int branch ){
		if (branch == com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop.BRANCH) return depth + 2;
		if (branch == com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.BRANCH) return depth + 2;
		if (isRegionBranch(branch) && floorOf(depth) == 5) return depth - 4;
		return depth + 1;
	}

	//trips between a SPD region and one of the new ones (allies always follow you there)
	public static boolean isRegionTrip( LevelTransition t ){
		return t != null && (isRegionBranch(t.destBranch) || isRegionBranch(Dungeon.branch));
	}

	//InterlevelScene: the text shown the first time you walk into one of the new regions, or null
	public static String intro( LevelTransition t ){
		if (t == null || !isRegionBranch(t.destBranch) || floorOf(t.destDepth) != 1
				|| Dungeon.levelHasBeenGenerated(t.destDepth, t.destBranch)) return null;
		return Messages.get(ForkRegions.class, "intro_" + Region.of(regionOf(t.destBranch)).id);
	}

	//the floor number shown to the player: every floor of the descent counts, 1-51
	public static int displayDepth( int depth, int branch ){
		if (branch == com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush.BRANCH) return com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush.stage(depth); //the boss rush counts bosses
		if (branch == com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop.BRANCH) return com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop.floor(depth); //its floors go two by two
		if (branch == com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.BRANCH) return com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.floor(depth);
		if (branch == com.shatteredpixel.shatteredpixeldungeon.fork.farewell.Farewell.BRANCH) return 0; //still outside
		return shown(on(), depth, branch);
	}

	private static int shown( boolean on, int depth, int branch ){
		if (!on) return depth;
		if (Abyss.is(branch)) return 5*REGIONS + depth;
		if (isRegionBranch(branch)){
			int k = regionOf(branch);
			return 10*k - 5 + floorOf(depth);
		}
		//a SPD floor (or a side area beside it): add the new regions above it
		int above = Math.min(REGIONS, Math.max(0, (depth - 1) / 5));
		return depth + 5*above;
	}

	//the deepest floor reached, as shown to the player (SPD's own count skips the new regions)
	public static int deepestShown(){
		return deepestShown(on(), com.shatteredpixel.shatteredpixeldungeon.Statistics.deepestFloor, Dungeon.generatedLevels);
	}

	private static int deepestShown( boolean on, int deepest, Iterable<Integer> generated ){
		int best = shown(on, deepest, 0);
		for (int g : generated){
			int b = g / 1000;
			if ((on && isRegionBranch(b)) || Abyss.is(b)) best = Math.max(best, shown(on, g % 1000, b));
		}
		return best;
	}

	//Dungeon.preview: the floor numbers of a saved game, for the list of games
	public static void preview( com.shatteredpixel.shatteredpixeldungeon.GamesInProgress.Info info,
			com.watabou.utils.Bundle bundle, int branch, int[] generated ){
		boolean on = ForkQuests.peek(bundle.getBundle("quests"), KEY) > 0;
		java.util.ArrayList<Integer> list = new java.util.ArrayList<>();
		if (generated != null) for (int g : generated) list.add(g);
		info.depth = shown(on, info.depth, branch);
		info.maxDepth = deepestShown(on, info.maxDepth, list);
	}

	//journal notes only remember a depth, and the new regions share theirs with SPD's floors
	public static int noteDepth( int depth, int branch ){
		return isRegionBranch(branch) || Abyss.is(branch) ? 1000*branch + depth : depth;
	}

	public static int noteDepth(){
		return noteDepth(Dungeon.depth, Dungeon.branch);
	}

	//the other way round, for the dev menu: {depth, branch} of a shown floor number
	public static int[] fromDisplay( int shown ){
		int last = on() ? 51 : 26;
		if (shown > last) return new int[]{26 + shown - last, Abyss.BRANCH};
		if (!on() || shown <= 5) return new int[]{shown, 0};
		if (shown == 51) return new int[]{26, 0};
		int region10 = (shown - 1) / 10;       //0-4: which pair of regions
		int inPair = (shown - 1) % 10 + 1;     //1-10
		if (inPair >= 6){
			//one of the new regions
			int k = region10 + 1;
			return new int[]{5*k + (inPair - 5), branchOf(k)};
		}
		return new int[]{5*region10 + inPair, 0};
	}

	public static int displayDepth(){
		return displayDepth(Dungeon.depth, Dungeon.branch);
	}

	//visual depth for tile sheets: the last region borrows the Halls' tiles, so it reads as 21-25
	public static int visualDepth(){
		if (Abyss.in()) return Abyss.visualDepth();
		if (Dungeon.branch == branchOf(5)) return Dungeon.depth - 5;
		return Dungeon.depth;
	}

	//which "floor set" a floor belongs to for the guaranteed drops (upgrade scrolls, strength
	//potions, styli): every region, old or new, is a set of its own, so the new regions add theirs
	public static int dropDepth(){
		return displayDepth();
	}
}
