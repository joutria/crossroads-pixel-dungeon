package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkProfile;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodProps;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodRelics;
import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.OathAltar;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.CapturedShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Quest givers, altars and props that never move must not stand where they get in the way: not in a corridor,
 * not right in front of a door of any kind (locked, crystal or secret ones too: they open later), and never where
 * they cut off part of the floor. Makes whole runs by their stairs, with every feature on and as shipped, and looks
 * at each fork character that can't be pushed aside once the hero has arrived (after Placement.onSwitch).
 *
 * More floors: ./gradlew -p tools/checks test --tests '*PlacementTest*' -Pruns=40 -Pseed=7000
 */
public class PlacementTest extends Check {

	private static final long SEED = Long.parseLong(property("checks.seed", "3000"));
	private static final int RUNS = Integer.parseInt(property("checks.runs", "" + HeroClass.values().length));

	@Rule
	public final Timeout limit = Timeout.seconds(300 + 30L * RUNS);

	//kind of fault -> class of the character -> where
	private final Map<String, Map<String, List<String>>> faults = new TreeMap<>();
	private final Map<String, Integer> checked = new TreeMap<>();
	private String run;
	private int floors;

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
		for (int i = 0; i < RUNS; i++) walk("everything on", i, true);
		finish();
	}

	@Test
	public void asShippedAndProfiles() throws Exception {
		for (int i = 0; i < 3; i++) walk("as shipped", i, null);
		for (ForkProfile p : ForkProfile.values()){
			features(false);
			ForkSettings.set(Feature.RUN_LOG, false);
			p.use();
			newRun("profile " + p, p.ordinal() + 50);
			stairs();
		}
		finish();
	}

	//the rule itself, on every doorway of real floors: in front of a door, locked, crystal and secret ones included,
	//no cell is good for something that stays put (the oath altar of the report stood before a locked door)
	@Test
	public void doorwaysAreNeverGood() throws Exception {
		features(true);
		ForkSettings.set(Feature.RUN_LOG, false);
		int doorways = 0;
		for (int i = 0; i < 3; i++){
			newRun("doorways", i);
			for (int depth = 1; depth <= 24; depth++){
				if (depth % 5 == 0) continue;
				Headless.seedRandom(Dungeon.seed * 31 + depth);
				Dungeon.depth = depth;
				Dungeon.branch = 0;
				Level level = Dungeon.newLevel();
				floors++;
				Dungeon.switchLevel(level, level.getTransition(null).cell());
				int w = level.width();
				for (int door = 0; door < level.length(); door++){
					if (!way(level, door)) continue;
					for (int n : new int[]{-1, 1, -w, w}){
						int c = door + n;
						if (c < 0 || c >= level.length() || !walkable(level, c) || way(level, c)) continue;
						doorways++;
						if (Placement.good(level, c)) fault("Placement.good in front of a door (" + level.map[door] + ")",
								level.getClass().getSimpleName(), run + ", floor " + depth + " cell " + c);
					}
				}
			}
		}
		System.out.println(doorways + " cells in front of a door looked at");
		finish();
	}

	//floors made before the rule: whatever stood in front of a door makes way when the hero comes in, props, gate altars
	//and the captive shopkeeper too; what belongs to a wall, a room or a race under way stays
	@Test
	public void savedFloorsMakeWay() throws Exception {
		features(true);
		ForkSettings.set(Feature.RUN_LOG, false);
		newRun("saved floors", 0);
		int moved = 0;
		for (int depth = 1; depth <= 24; depth++){
			if (depth % 5 == 0) continue;
			Headless.seedRandom(Dungeon.seed * 31 + depth);
			Dungeon.depth = depth;
			Dungeon.branch = 0;
			Level level = Dungeon.newLevel();
			floors++;
			Dungeon.switchLevel(level, level.getTransition(null).cell());
			int spot = doorway(level);
			if (spot < 0) continue;
			for (Mob m : new Mob[]{ new NodProps.ColaMachine(), new NodProps.Bonfire(), new NodProps.Hourglass(), new NodProps.Seal(),
					new ZoneGates.BloodAltar(), new ZoneGates.OfferingAltar(), new CapturedShopkeeper(), new OathAltar() }){
				settle(level, m, spot);
				String name = m.getClass().getSimpleName();
				if (m.pos == spot || !Placement.good(level, m.pos)) fault("still in the way", name, run + ", floor " + depth + " cell " + m.pos);
				moved++;
			}
			settle(level, new NodProps.QuestionBlock(), spot);
			if (level.findMob(spot) == null) fault("moved, but it belongs where it is", "QuestionBlock", run + ", floor " + depth);
			level.mobs.remove(level.findMob(spot));
			NodRelics.Race race = new NodRelics.Race();
			race.attachTo(Dungeon.hero);
			NodProps.Hourglass glass = new NodProps.Hourglass();
			settle(level, glass, spot);
			race.detach();
			if (glass.pos != spot) fault("moved in the middle of its race", "Hourglass", run + ", floor " + depth);
		}
		Assert.assertTrue("no doorway to try", moved > 0);
		finish();
	}

	private static void settle( Level level, Mob m, int cell ){
		m.pos = cell;
		level.mobs.add(m);
		Placement.onSwitch(level);
		//gone before the next one is tried, unless it stayed: a wall's block is looked for afterwards
		if (!(m instanceof NodProps.QuestionBlock)) level.mobs.remove(m);
	}

	//a free cell right in front of a door that the hero can walk to
	private static int doorway( Level level ){
		int w = level.width();
		for (int door = 0; door < level.length(); door++){
			if (!way(level, door)) continue;
			for (int n : new int[]{-1, 1, -w, w}){
				int c = door + n;
				if (Placement.reachable(level)[c] && !way(level, c) && level.findMob(c) == null && c != Dungeon.hero.pos) return c;
			}
		}
		return -1;
	}

	//------------------------------------------------------------------
	// what counts

	//characters of the fork that stay where they were put: talking to them is all they do, nobody can push or kill them
	static boolean staysPut( Mob m ){
		if (!m.getClass().getName().contains(".fork.")) return false;
		return m instanceof NPC && Char.hasProp(m, Char.Property.IMMOVABLE);
	}

	//parts of a room built around them, not put wherever there was space: the temple's sentries on their posts, and what
	//stands in a room the fork digs for it (the block puzzle, the sword in the stone, the gas panel), which can lie
	//inside the outline of a corridor of SPD's. They are still checked for doors and cuts
	static boolean laidOut( Mob m ){
		String name = m.getClass().getName();
		return m instanceof com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleSentry
				|| name.endsWith("NodProps$PieceBlock") || name.endsWith("NodProps$SwordStone") || name.endsWith("zones.GasPanel");
	}

	//every way through that is closed now but opens later: keys, crystal keys, secret doors, burning
	static boolean way( Level level, int cell ){
		switch (level.map[cell]){
			case Terrain.DOOR: case Terrain.OPEN_DOOR: case Terrain.LOCKED_DOOR: case Terrain.HERO_LKD_DR:
			case Terrain.CRYSTAL_DOOR: case Terrain.SECRET_DOOR: case Terrain.BARRICADE:
				return true;
			default:
				return false;
		}
	}

	static boolean walkable( Level level, int cell ){
		return (level.passable[cell] || level.avoid[cell]) && !level.pit[cell] || way(level, cell);
	}

	//every cell that can ever be walked to from the stairs up, keys and searching included, without the blocked ones
	static boolean[] flood( Level level, boolean[] blocked ){
		boolean[] reach = new boolean[level.length()];
		int start = level.getTransition(null).cell();
		if (blocked[start]) return reach;
		java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
		reach[start] = true;
		queue.add(start);
		int w = level.width();
		while (!queue.isEmpty()){
			int cell = queue.poll();
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (c < 0 || c >= reach.length || reach[c] || blocked[c] || !walkable(level, c)) continue;
				if (Math.abs(n) != 1 && Math.abs(n) != w && (way(level, c) || way(level, cell))) continue;
				reach[c] = true;
				queue.add(c);
			}
		}
		return reach;
	}

	//a passage between rooms; where the floor has no rooms (or the fork dug its own), a cell between two walls
	static boolean corridor( Level level, int cell ){
		if (level instanceof RegularLevel && ((RegularLevel) level).rooms() != null){
			Room r = ((RegularLevel) level).room(cell);
			if (r != null) return r instanceof ConnectionRoom;
		}
		int w = level.width();
		return wall(level, cell - 1) && wall(level, cell + 1) || wall(level, cell - w) && wall(level, cell + w);
	}

	private static boolean wall( Level level, int cell ){
		return cell < 0 || cell >= level.length() || !walkable(level, cell);
	}

	private static String roomOf( Level level, int cell ){
		if (!(level instanceof RegularLevel)) return "";
		Room r = ((RegularLevel) level).room(cell);
		return r == null ? "outside any room" : r.getClass().getSimpleName();
	}

	private void look( Level level, String where ){
		List<Mob> still = new ArrayList<>();
		for (Mob m : level.mobs) if (staysPut(m) && m.pos >= 0) still.add(m);
		if (still.isEmpty()) return;
		boolean[] none = new boolean[level.length()];
		boolean[] all = flood(level, none);
		int w = level.width();
		for (Mob m : still){
			String name = m.getClass().getName().replaceAll(".*\\.fork\\.", "");
			checked.merge(name, 1, Integer::sum);
			String at = where + " " + level.getClass().getSimpleName() + " cell " + m.pos + " (" + m.pos % w + "," + m.pos / w + ")";
			//props in a wall (cracked walls, veins, blocks to hit from below) are in nobody's way
			if (!walkable(level, m.pos)) continue;
			if (!laidOut(m) && corridor(level, m.pos)) fault("in a corridor", name, at + " " + roomOf(level, m.pos));
			for (int n : new int[]{-1, 1, -w, w}){
				int c = m.pos + n;
				if (c >= 0 && c < level.length() && way(level, c)){
					fault("right in front of a door", name, at);
					break;
				}
			}
			if (!all[m.pos]) continue; //only where nobody ever goes anyway
			boolean[] one = new boolean[level.length()];
			one[m.pos] = true;
			boolean[] without = flood(level, one);
			int lost = 0;
			for (int c = 0; c < all.length; c++) if (all[c] && !without[c] && c != m.pos) lost++;
			if (lost > 0) fault("cuts off part of the floor", name, at + ", " + lost + " cells");
		}
		//all of them together
		boolean[] blocked = new boolean[level.length()];
		for (Mob m : still) blocked[m.pos] = true;
		boolean[] without = flood(level, blocked);
		int lost = 0;
		for (int c = 0; c < all.length; c++) if (all[c] && !without[c] && !blocked[c]) lost++;
		if (lost > 0) fault("together they cut off part of the floor", "floor", where + ", " + lost + " cells");
	}

	private void fault( String what, String who, String where ){
		faults.computeIfAbsent(what, k -> new TreeMap<>()).computeIfAbsent(who, k -> new ArrayList<>()).add(where);
	}

	//------------------------------------------------------------------
	// runs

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
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
	}

	private void walk( String name, int i, Boolean on ) throws Exception {
		features(on);
		ForkSettings.set(Feature.RUN_LOG, false);
		newRun(name, i);
		stairs();
	}

	//down the main path to the end, side areas and alternate paths on the way
	private void stairs() throws Exception {
		int[] floor = {1, 0};
		Type arrive = null;
		int main = 0;
		while (floor != null && main++ < 60){
			Map<String, LevelTransition> stairs = make(floor[0], floor[1], arrive);
			if (stairs == null) break;
			for (Zone z : Zone.values()){
				if (floor[1] == 0 && floor[0] == z.doorDepth && z.entryDepth() > 0){
					make(z.entryDepth(), z.branch, null);
					make(z.entryDepth() + 1, z.branch, null);
				}
			}
			LevelTransition down = null;
			for (LevelTransition t : stairs.values()){
				if (t.type == Type.REGULAR_EXIT) down = t;
				else if (t.type == Type.BRANCH_EXIT && !Dungeon.levelHasBeenGenerated(t.destDepth, t.destBranch)){
					int last = Abyss.is(t.destBranch) ? 6 : 1;
					for (int f = 0; f < last; f++) make(t.destDepth + f, t.destBranch, f == 0 ? t.destType : null);
				}
			}
			if (down == null && floor[0] % 5 == 0){
				Dungeon.depth = floor[0];
				Dungeon.branch = floor[1];
				down = new LevelTransition(Dungeon.level, 0, Type.REGULAR_EXIT);
			}
			floor = down == null || floor[0] >= 26 && floor[1] == 0 ? null : new int[]{down.destDepth, down.destBranch};
			arrive = down == null ? null : down.destType;
		}
	}

	private Map<String, LevelTransition> make( int depth, int branch, Type arrive ) throws Exception {
		String where = run + ", floor " + depth + "/" + branch;
		Headless.seedRandom(Dungeon.seed * 31 + depth + 1000L * branch);
		if (Dungeon.level != null) Mob.holdAllies(Dungeon.level);
		Dungeon.depth = depth;
		Dungeon.branch = branch;
		Level level = Dungeon.newLevel();
		floors++;
		Map<String, LevelTransition> stairs = new java.util.LinkedHashMap<>();
		for (LevelTransition t : level.transitions) stairs.put(t.type + " " + t.destDepth + "/" + t.destBranch, t);
		LevelTransition in = level.getTransition(arrive);
		if (in == null) return null;
		Dungeon.switchLevel(level, in.cell());
		look(level, where);
		return stairs;
	}

	private void finish(){
		int total = 0;
		for (int n : checked.values()) total += n;
		StringBuilder s = new StringBuilder();
		int bad = 0;
		for (Map.Entry<String, Map<String, List<String>>> f : faults.entrySet()){
			int n = 0;
			for (List<String> l : f.getValue().values()) n += l.size();
			bad += n;
			s.append("\n\n").append(n).append("x ").append(f.getKey()).append(':');
			for (Map.Entry<String, List<String>> who : f.getValue().entrySet()){
				s.append("\n  ").append(who.getValue().size()).append("x ").append(who.getKey())
						.append(", first on: ").append(who.getValue().get(0));
			}
		}
		System.out.println(floors + " floors, " + total + " characters that stay put " + checked + "; faults: " + bad + s);
		if (bad > 0) Assert.fail(bad + " in the way of " + total + " checked:" + s);
	}
}
