package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RiftMarks;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.Temple;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkPortal;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * The rival's rift (Dec 2026): players walked past it, because it was one more floor tile with a few red drops. On the
 * floor before each SPD boss that has a rival there is exactly one, it can be walked to without keys or searching,
 * it is named and described as a rift, the route map lists it, the drops show on a mapped floor, and once the rival
 * is beaten the floor stops announcing it. Runs begun before that get the same. In the den, the rival is in sight from the door.
 */
public class RiftTest extends Check {

	private static final int SEEDS = 6;
	//the floor before each boss with a rival, on the main path
	private static final int[] FLOORS = { 4, 14, 19, 24 };

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Test
	public void eachRiftCanBeFoundAndUsed() throws Exception {
		List<String> faults = new ArrayList<>();
		for (int s = 0; s < SEEDS; s++){
			newRun(9100 + s);
			for (int depth : FLOORS){
				String where = "seed " + (9100 + s) + ", floor " + depth;
				Level level = make(9100 + s, depth);
				Dungeon.level = level;
				List<LevelTransition> rifts = new ArrayList<>();
				for (LevelTransition t : level.transitions) if (RiftMarks.isRift(t)) rifts.add(t);
				if (rifts.size() != 1){ faults.add(rifts.size() + " rifts on " + where); continue; }
				LevelTransition t = rifts.get(0);
				int cell = t.cell();
				if (t.destDepth != depth + 1) faults.add("the rift leads to floor " + t.destDepth + " on " + where);
				if (!reach(level, level.entrance())[cell]) faults.add("the rift can't be walked to from the stairs on " + where);
				Blob drops = level.blobs.get(ForkPortal.Rival.class);
				if (drops == null || drops.cur[cell] <= 0) faults.add("no red drops on the rift on " + where);
				else if (!drops.alwaysVisible) faults.add("the drops don't show on a mapped floor on " + where);
				if (!Messages.get(RiftMarks.class, "name").equals(RiftMarks.name(cell))) faults.add("the rift isn't named on " + where);
				String desc = RiftMarks.desc(cell);
				if (desc == null || desc.contains("!!!")) faults.add("the rift has no description on " + where);
				int floor = RouteMap.code(depth, 0);
				Dungeon.generatedLevels.add(floor);
				boolean listed = false;
				for (String u : RouteLog.unfinished(floor)) if (u.startsWith(Messages.get(RiftMarks.class, "todo", "").trim())) listed = true;
				if (!listed) faults.add("the route map doesn't list the rift on " + where);
				if (Temple.announcement(t) == null) faults.add("the floor doesn't announce the rift on " + where);

				//once the rival is beaten the rift closes: no more announcement, no route map entry
				ForkQuests.set("rival_" + t.destDepth, 2);
				if (Temple.announcement(t) != null) faults.add("a beaten rival is still announced on " + where);
				if (!Messages.get(RiftMarks.class, "name_closed").equals(RiftMarks.name(cell))) faults.add("a beaten rival's rift isn't shown closed on " + where);
				if (RiftMarks.waitingOn(floor) != null) faults.add("the route map still lists a beaten rival on " + where);
			}
		}
		Assert.assertTrue(String.join("\n", faults), faults.isEmpty());
	}

	//a run whose rifts were opened before v2.7.19 has no floor saved for them: the route map must still list each one,
	//on the floor that has it and only there, also when that floor is on an alternate path
	@Test
	public void olderRunsListTheirRifts() throws Exception {
		String todo = Messages.get(RiftMarks.class, "todo", "").trim();
		for (int depth : FLOORS){
			for (Zone path : new Zone[]{ null, Zone.values()[0] }){
				newRun(9300);
				int main = RouteMap.code(depth, 0);
				int side = RouteMap.code(depth, Zone.values()[0].branch);
				int region = RouteMap.code(depth, ForkRegions.branchOf(1)); //the new regions never hold one
				int has = path == null ? main : side, hasNot = path == null ? side : main;
				Dungeon.generatedLevels.add(region);
				Dungeon.generatedLevels.add(has);
				Dungeon.generatedLevels.add(hasNot);
				ForkQuests.set("rival_" + (depth + 1), 1);
				Assert.assertTrue("an older run's rift isn't listed on floor " + has, listed(has, todo));
				Assert.assertFalse("an older run's rift is listed on floor " + hasNot, listed(hasNot, todo));
				Assert.assertFalse("an older run's rift is listed in a new region", listed(region, todo));
			}
		}
	}

	private static boolean listed( int floor, String todo ){
		for (String u : RouteLog.unfinished(floor)) if (u.startsWith(todo)) return true;
		return false;
	}

	//the rival is in sight from where the hero comes in, so the den never looks empty
	@Test
	public void theRivalIsSeenFromTheDoor() throws Exception {
		newRun(9300);
		for (int boss : new int[]{ 5, 15, 20, 25 }){
			Headless.seedRandom(9300L + boss);
			Dungeon.depth = boss;
			Dungeon.branch = com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel.BRANCH;
			Level level = Dungeon.newLevel();
			Assert.assertTrue("the den of " + boss + " is " + level.getClass().getSimpleName(), level instanceof com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalArena);
			int far = level.distance(level.entrance(), ((com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalArena) level).bossCell());
			Assert.assertTrue("the rival of " + boss + " waits " + far + " tiles from the door, out of the den's sight of " + level.viewDistance,
					level.viewDistance >= far);
			//really seen, past the pillars, and also at midnight, which takes 4 tiles of sight (DayNight.heroSight)
			boolean[] seen = new boolean[level.length()];
			int door = level.entrance(), waits = ((com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalArena) level).bossCell();
			com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster.castShadow(door % level.width(), door / level.width(), level.width(),
					seen, level.losBlocking, level.viewDistance - 4);
			Assert.assertTrue("the rival of " + boss + " can't be seen from the door at midnight", seen[waits]);
			boolean rival = false;
			for (Mob m : level.mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalBoss) rival = true;
			Assert.assertTrue("no rival in the den of " + boss, rival);
		}
	}

	@Test
	public void offMeansOff() throws Exception {
		newRun(9200);
		ForkSettings.set(Feature.RIVAL_BOSSES, false);
		for (int depth : FLOORS){
			Level level = make(9200, depth);
			for (LevelTransition t : level.transitions) Assert.assertFalse("a rift with the switch off", RiftMarks.isRift(t));
		}
	}

	private static void newRun( long seed ) throws Exception {
		for (Feature f : Feature.values()) ForkSettings.set(f, f.defaultOn);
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
	}

	private static Level make( long seed, int depth ) throws Exception {
		Headless.seedRandom(seed * 31 + depth);
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		return Dungeon.newLevel();
	}

	//every cell the hero walks to from here without a key or searching (over a known trap if need be, as SPD's corridors do)
	private static boolean[] reach( Level level, int from ){
		boolean[] seen = new boolean[level.length()];
		ArrayDeque<Integer> open = new ArrayDeque<>();
		seen[from] = true;
		open.add(from);
		int w = level.width();
		while (!open.isEmpty()){
			int c = open.poll();
			for (int n : new int[]{-w, w, -1, 1, -w - 1, -w + 1, w - 1, w + 1}){
				int p = c + n;
				if (p < 0 || p >= level.length() || seen[p] || !(level.passable[p] || level.avoid[p]) || level.pit[p]) continue;
				seen[p] = true;
				open.add(p);
			}
		}
		return seen;
	}
}
