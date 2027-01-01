package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkProfile;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Walks whole runs by their stairs, without a screen: every floor is made, entered, saved to disk and
 * loaded again, alternate paths and side areas included. No turns are played, so nothing here depends on
 * sprites or luck: the same code always gives the same result.
 *
 * To look for rare faults: ./gradlew -p tools/checks test --tests '*FloorsTest*' -Pruns=100 -Pseed=5000
 */
public class FloorsTest extends Check {

	private static final int ABYSS_FLOORS = 6;
	private static final int RUSH_STAGES = Rush.COUNT + 1;

	private static final long SEED = Long.parseLong(property("checks.seed", "1000"));
	private static final int RUNS = Integer.parseInt(property("checks.runs", "" + HeroClass.values().length));

	//a floor that never finishes fails here, and the report shows the line it was going round
	@Rule
	public final Timeout limit = Timeout.seconds(300 + 20L * RUNS);

	//what went wrong, and the floors where it did
	private final Map<String, List<String>> faults = new LinkedHashMap<>();
	private String run;
	private int floors;
	private long digest;
	private boolean switching;

	private static String property( String key, String otherwise ){
		String value = System.getProperty(key, "");
		return value.isEmpty() ? otherwise : value;
	}

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Test
	public void everythingOn() throws Exception {
		for (int i = 0; i < RUNS; i++) wholeRun("everything on", i, true);
		finish();
	}

	@Test
	public void asShipped() throws Exception {
		for (int i = 0; i < 2; i++) wholeRun("as shipped", i, null);
		finish();
	}

	@Test
	public void everythingOff() throws Exception {
		for (int i = 0; i < 2; i++) wholeRun("everything off", i, false);
		finish();
	}

	@Test
	public void profiles() throws Exception {
		for (ForkProfile p : ForkProfile.values()){
			features(p.ordinal() % 2 == 0); //whatever was there before must not matter
			ForkSettings.set(Feature.RUN_LOG, false);
			p.use();
			Assert.assertEquals("two profiles are the same, or one is not fully set", p, ForkProfile.current());
			Assert.assertFalse(p + " touched the run log, which is for the player to allow", ForkSettings.on(Feature.RUN_LOG));
			//other heroes for each
			for (int i = 0; i < 2; i++) walk("profile " + p, p.ordinal() + i * ForkProfile.values().length);
		}
		finish();
	}

	//a run that goes from one profile to another on every floor, also while it is saved
	@Test
	public void profileChangedMidRun() throws Exception {
		for (int i = 0; i < 2; i++){
			features(null);
			switching = true;
			try {
				walk("changing profile", i);
			} finally {
				switching = false;
			}
		}
		finish();
	}

	@Test
	public void tutorial() throws Exception {
		features(true);
		for (int floor = 1; floor <= 2; floor++){
			//what Tutorial.start does before it changes scene
			Field picked = Tutorial.class.getDeclaredField("picked");
			picked.setAccessible(true);
			picked.setInt(null, floor);
			newRun("tutorial from floor " + floor, 0);
			Assert.assertEquals("the tutorial did not start", Tutorial.BRANCH, Dungeon.branch);
			make(Dungeon.depth, Dungeon.branch, null);
		}
		finish();
	}

	@Test
	public void bossRush() throws Exception {
		features(true);
		Rush.picked = true;
		newRun("boss rush", 0);
		Assert.assertEquals("the boss rush did not start", Rush.BRANCH, Dungeon.branch);
		for (int stage = 1; stage <= RUSH_STAGES; stage++) make(Rush.depth(stage), Rush.BRANCH, null);
		finish();
	}

	@Test
	public void workshop() throws Exception {
		features(true);
		for (int i = 0; i < 2; i++){
			Workshop.picked = i == 0 ? Workshop.EXPEDITION : Workshop.KRAMPUS_NIGHT;
			newRun(i == 0 ? "workshop" : "workshop, Krampus Night", i);
			Assert.assertEquals("the expedition did not start", Workshop.BRANCH, Dungeon.branch);
			//down by its own stairs, which count two by two
			int depth = Dungeon.depth, floors = 0;
			Type arrive = null;
			while (depth > 0){
				floors++;
				Map<String, LevelTransition> stairs = make(depth, Workshop.BRANCH, arrive);
				depth = 0;
				if (stairs != null) for (LevelTransition t : stairs.values()){
					if (t.type != Type.REGULAR_EXIT) continue;
					depth = t.destDepth;
					arrive = t.destType;
				}
			}
			Assert.assertEquals("floors of the workshop", Workshop.FLOORS, floors);
		}
		finish();
	}

	@Test
	public void lanternNight() throws Exception {
		features(true);
		for (int i = 0; i < 2; i++){
			com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.picked = i == 0
					? com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.EXPEDITION
					: com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.NIAN_NIGHT;
			newRun(i == 0 ? "Lantern Night" : "Lantern Night, Nian Night", i);
			Assert.assertEquals("the expedition did not start", com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.BRANCH, Dungeon.branch);
			int depth = Dungeon.depth, floors = 0;
			Type arrive = null;
			while (depth > 0){
				floors++;
				Map<String, LevelTransition> stairs = make(depth, com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.BRANCH, arrive);
				depth = 0;
				if (stairs != null) for (LevelTransition t : stairs.values()){
					if (t.type != Type.REGULAR_EXIT) continue;
					depth = t.destDepth;
					arrive = t.destType;
				}
			}
			Assert.assertEquals("floors of Lantern Night", com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.FLOORS, floors);
		}
		finish();
	}

	private static void features( Boolean on ){
		for (Feature f : Feature.values()) ForkSettings.set(f, on == null ? f.defaultOn : on);
	}

	private void newRun( String name, int i ) throws Exception {
		HeroClass[] classes = HeroClass.values();
		HeroClass hero = classes[i % classes.length];
		long seed = SEED + i;
		run = name + ", " + hero + ", seed " + seed;
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = hero;
		Dungeon.hero = null;
		Dungeon.level = null; //nobody comes along from the run before
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
	}

	private void wholeRun( String name, int i, Boolean on ) throws Exception {
		features(on);
		walk(name, i);
	}

	//a whole run with the switches as they are
	private void walk( String name, int i ) throws Exception {
		newRun(name, i);

		int[] floor = {1, 0};
		Type arrive = null;
		int main = 0;
		while (floor != null){
			main++;
			Map<String, LevelTransition> stairs = make(floor[0], floor[1], arrive);
			if (stairs == null) break; //without this floor the rest would only repeat the fault

			//the alternate path that starts here, once its way in is on the floor
			for (Zone z : Zone.values()){
				if (floor[1] == 0 && floor[0] == z.doorDepth && z.entryDepth() > 0){
					make(z.entryDepth(), z.branch, null);
					make(z.entryDepth() + 1, z.branch, null);
				}
			}

			LevelTransition down = null;
			for (LevelTransition t : stairs.values()){
				if (t.type == Type.REGULAR_EXIT) down = t;
				else if (t.type == Type.BRANCH_EXIT && !Dungeon.levelHasBeenGenerated(t.destDepth, t.destBranch)) {
					int last = Abyss.is(t.destBranch) ? ABYSS_FLOORS : 1;
					for (int f = 0; f < last; f++) make(t.destDepth + f, t.destBranch, f == 0 ? t.destType : null);
				}
			}
			//some boss floors only get their stairs down when the boss dies
			if (down == null && floor[0] % 5 == 0){
				Dungeon.depth = floor[0];
				Dungeon.branch = floor[1];
				down = new LevelTransition(Dungeon.level, 0, Type.REGULAR_EXIT);
			}
			floor = down == null || floor[0] >= 26 && floor[1] == 0 ? null : new int[]{down.destDepth, down.destBranch};
			arrive = down == null ? null : down.destType;
			if (main > 60){
				fault("the stairs down never end", "");
				break;
			}
		}
		if (main != 51) fault("a run has 51 floors on its way down, this one had " + main, "");
	}

	//Makes a floor the way the game does when the hero takes the stairs, and quits and continues on it.
	//Returns its stairs, or null if it could not be made
	private Map<String, LevelTransition> make( int depth, int branch, Type arrive ){
		String where = run + ", floor " + depth + "/" + branch;
		try {
			Headless.seedRandom(Dungeon.seed * 31 + depth + 1000L * branch);
			if (Dungeon.level != null){
				Mob.holdAllies(Dungeon.level);
				Dungeon.saveAll();
			}
			Dungeon.depth = depth;
			Dungeon.branch = branch;
			Level level = Dungeon.newLevel();
			floors++;
			String kind = level.getClass().getSimpleName();

			Map<String, LevelTransition> stairs = new LinkedHashMap<>();
			for (LevelTransition t : level.transitions) stairs.put(t.type + " " + t.destDepth + "/" + t.destBranch, t);
			LevelTransition in = level.getTransition(arrive);
			if (in == null) throw new AssertionError(kind + " has no stairs at all");
			if (arrive != null && in.type != arrive) fault(kind + " has no " + arrive + " for whoever comes down to it", where);
			Dungeon.switchLevel(level, in.cell());
			for (Class<?> one : new Class<?>[]{Rival.class, LostAdventurer.class}){
				if (level.mobs.stream().filter(one::isInstance).count() > 1) fault("more than one " + one.getSimpleName() + " on a floor", where);
			}

			String before = describe(level);
			digest = digest * 31 + before.hashCode();
			if (switching) ForkProfile.values()[floors % ForkProfile.values().length].use();
			Dungeon.loadGame(GamesInProgress.curSlot);
			if (Dungeon.depth != depth || Dungeon.branch != branch) fault("the save is on another floor", where);
			Level loaded = Dungeon.loadLevel(GamesInProgress.curSlot);
			String after = describe(loaded);
			//a profile that turns something on may dig its room into the saved floor: there only what breaks counts
			if (!switching && !before.equals(after)) fault(kind + " changed when saved and loaded", where + "\n    saved  " + before + "\n    loaded " + after);
			Dungeon.switchLevel(loaded, Dungeon.hero.pos);
			reported(where);
			return stairs;
		} catch (Throwable t){
			reported(where);
			fault(trace(t), where);
			return null;
		}
	}

	private static String describe( Level level ){
		Map<String, Integer> mobs = new TreeMap<>();
		for (Mob m : level.mobs) mobs.merge(m.getClass().getSimpleName() + "@" + m.pos, 1, Integer::sum);
		int items = 0;
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap h : level.heaps.valueList()) items += h.items.size();
		return level.getClass().getSimpleName() + " " + level.width() + "x" + level.height() + " map " + Arrays.hashCode(level.map)
				+ ", stairs " + level.transitions.size() + ", heaps " + level.heaps.size + " with " + items + ", traps " + level.traps.size
				+ ", plants " + level.plants.size + ", mobs " + mobs;
	}

	private void reported( String where ){
		for (Throwable t : Headless.reported) fault("caught by the game: " + trace(t), where);
		Headless.reported.clear();
	}

	private void fault( String what, String where ){
		faults.computeIfAbsent(what, k -> new ArrayList<>()).add(where.isEmpty() ? run : where);
	}

	private static String trace( Throwable t ){
		StringWriter out = new StringWriter();
		t.printStackTrace(new PrintWriter(out, true));
		String[] lines = out.toString().split("\n");
		return String.join("\n", Arrays.copyOf(lines, Math.min(lines.length, 14)));
	}

	private void finish(){
		System.out.println(floors + " floors made, saved and loaded; kinds of fault: " + faults.size()
				+ "; sum of the floors " + Long.toHexString(digest)); //the same in every pass over the same code
		if (faults.isEmpty()) return;
		StringBuilder s = new StringBuilder();
		for (Map.Entry<String, List<String>> f : faults.entrySet()){
			s.append("\n\n").append(f.getValue().size()).append("x ").append(f.getKey()).append("\n  first on: ").append(f.getValue().get(0));
		}
		Assert.fail(s.toString());
	}
}
