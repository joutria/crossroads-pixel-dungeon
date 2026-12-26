package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.underground.CitadelRoom;
import com.watabou.utils.Point;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.DwarfVault;
import com.shatteredpixel.shatteredpixeldungeon.fork.underground.NestRoom;
import com.shatteredpixel.shatteredpixeldungeon.fork.underground.Waterfall;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * The underground look (fork/underground) must never close a way: on many floors of every region, the stairs down
 * are reached from the stairs up, every door of a nest or a keep is reached too, and each waterfall runs down a
 * wall into water. It also checks that each kind of decoration does show up, and that none does with the switch off.
 */
public class UndergroundTest extends Check {

	private static final int SEEDS = 8;
	//{depth, branch}: SPD's regions on the main path, and the fork's five regions on their branches
	private static final int[][] FLOORS = {
			{2, 0}, {3, 0}, {4, 0}, {7, 0}, {8, 0}, {12, 0}, {13, 0}, {14, 0}, {17, 0}, {18, 0}, {19, 0}, {22, 0}, {23, 0},
			{7, 11}, {8, 11}, {12, 12}, {13, 12}, {17, 13}, {18, 13}, {22, 14}, {23, 14}, {27, 15}, {28, 15}
	};

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Test
	public void neverClosesAWay() throws Exception {
		setAll(true);
		List<String> faults = new ArrayList<>();
		int falls = 0, nests = 0, keeps = 0;
		for (int s = 0; s < SEEDS; s++){
			for (int[] f : FLOORS){
				Level level = make(7000 + s, f[0], f[1]);
				String where = "seed " + (7000 + s) + ", floor " + f[0] + "/" + f[1];
				boolean[] reached = reach(level, level.entrance());
				if (!reached[level.exit()]) faults.add("the stairs down can't be reached on " + where);
				Blob fall = level.blobs.get(Waterfall.class);
				if (fall != null){
					for (int c = 0; c < level.length(); c++){
						if (fall.cur[c] <= 0) continue;
						falls++;
						if (!level.solid[c] || level.map[c + level.width()] != Terrain.WATER) faults.add("a waterfall not on a wall above water on " + where);
					}
				}
				if (level instanceof RegularLevel){
					for (Room r : ((RegularLevel) level).rooms()){
						if (!(r instanceof NestRoom) && !(r instanceof CitadelRoom)) continue;
						if (r instanceof NestRoom) nests++; else keeps++;
						for (Room.Door d : r.connected.values()){
							if (!reached[level.pointToCell(d)]) faults.add("a door of a " + r.getClass().getSimpleName() + " can't be reached on " + where);
						}
						//v2.3.2: the frozen vault stands in the middle of the keep's hall, where it can be reached
						if (r instanceof CitadelRoom){
							int center = level.pointToCell(new Point((r.left + r.right) / 2, (r.top + r.bottom) / 2));
							boolean vault = false;
							for (Mob m : level.mobs) if (m instanceof DwarfVault && m.pos == center) vault = true;
							if (!vault) faults.add("a keep without its frozen vault on " + where);
							if (!reached[center]) faults.add("a keep's frozen vault can't be reached on " + where);
						}
					}
				}
			}
		}
		System.out.println("underground: " + falls + " waterfalls, " + nests + " nests, " + keeps + " keeps");
		Assert.assertTrue(String.join("\n", faults), faults.isEmpty());
		Assert.assertTrue("no waterfall on any floor", falls > 0);
		Assert.assertTrue("no nest in any cave", nests > 0);
		Assert.assertTrue("no keep in any city", keeps > 0);
	}

	@Test
	public void offMeansOff() throws Exception {
		setAll(true);
		ForkSettings.set(Feature.UNDERGROUND, false);
		for (int s = 0; s < 3; s++){
			for (int[] f : FLOORS){
				Level level = make(8000 + s, f[0], f[1]);
				Assert.assertNull("a waterfall with the switch off", level.blobs.get(Waterfall.class));
				if (level instanceof RegularLevel){
					for (Room r : ((RegularLevel) level).rooms()){
						Assert.assertFalse("a nest or keep with the switch off", r instanceof NestRoom || r instanceof CitadelRoom);
					}
				}
			}
		}
	}

	private static void setAll( boolean on ){
		for (Feature f : Feature.values()) ForkSettings.set(f, on && f.defaultOn);
	}

	private static Level make( long seed, int depth, int branch ) throws Exception {
		HeroClass[] classes = HeroClass.values();
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = classes[(int) (seed % classes.length)];
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
		Headless.seedRandom(seed * 31 + depth + 1000L * branch);
		Dungeon.depth = depth;
		Dungeon.branch = branch;
		return Dungeon.newLevel();
	}

	//every cell that can be walked to from here, through any door, secret or locked
	private static boolean[] reach( Level level, int from ){
		boolean[] seen = new boolean[level.length()];
		if (from < 0) return seen;
		ArrayDeque<Integer> open = new ArrayDeque<>();
		seen[from] = true;
		open.add(from);
		int w = level.width();
		while (!open.isEmpty()){
			int c = open.poll();
			for (int n : new int[]{-w, w, -1, 1, -w - 1, -w + 1, w - 1, w + 1}){
				int p = c + n;
				if (p < 0 || p >= level.length() || seen[p] || !walkable(level, p)) continue;
				seen[p] = true;
				open.add(p);
			}
		}
		return seen;
	}

	private static boolean walkable( Level level, int c ){
		if (c < 0 || c >= level.length()) return false;
		int t = level.map[c];
		return level.passable[c] || level.secret[c] || t == Terrain.LOCKED_DOOR || t == Terrain.CRYSTAL_DOOR
				|| t == Terrain.HERO_LKD_DR || t == Terrain.BARRICADE || t == Terrain.LOCKED_EXIT;
	}
}
