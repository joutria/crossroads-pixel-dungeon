package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkProfile;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * The Eel Mother of the Flooded Cisterns lives in the water, like SPD's piranhas: she is always put in water, her own
 * moves never take her out of it, and if something drags or throws her onto dry ground (Ethereal Chains, a blast,
 * a teleport) she dies there, as a piranha does. A player saw her alive on dry ground after pulling her with chains
 * (Dec 2026), and the boss rush put her on a dry cell of its arena.
 *
 * More floors: ./gradlew -p tools/checks test --tests '*EelMotherTest*' -Pruns=400 -Pseed=9000
 */
public class EelMotherTest extends Check {

	private static final long SEED = Long.parseLong(property("checks.seed", "6100"));
	private static final int RUNS = Integer.parseInt(property("checks.runs", "120"));

	private static String property( String key, String otherwise ){
		String value = System.getProperty(key, "");
		return value.isEmpty() ? otherwise : value;
	}

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	private static void features( Boolean on ){
		for (Feature f : Feature.values()) ForkSettings.set(f, on == null ? f.defaultOn : on);
		ForkSettings.set(Feature.RUN_LOG, false);
		ForkSettings.set(Feature.ZONE_CISTERNS, true);
	}

	private static void newRun( long seed ) throws Exception {
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.values()[(int)(seed % HeroClass.values().length)];
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
	}

	//the zone's second floor, where she waits by the way out, the way the game makes it when the hero comes down
	private static EelMother cisternBossFloor( long seed ) throws Exception {
		newRun(seed);
		Zone z = Zone.CISTERNS;
		ForkQuests.set(z.id + "_door", z.doorDepth);
		ForkQuests.set(z.id + "_depth", z.doorDepth + 1);
		ForkQuests.set(z.id, 1);
		Headless.seedRandom(seed * 31 + 7);
		Dungeon.depth = z.entryDepth() + 1;
		Dungeon.branch = z.branch;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.getTransition(null).cell());
		return find(EelMother.class);
	}

	private static <T extends Mob> T find( Class<T> what ){
		for (Mob m : Dungeon.level.mobs) if (what.isInstance(m)) return what.cast(m);
		return null;
	}

	private static String where( Mob m ){
		return "cell " + m.pos + " (terrain " + Dungeon.level.map[m.pos] + ")";
	}

	//where she is put: the cisterns, as made and once saved and loaded, with the switches on, as shipped and in every profile
	@Test
	public void sheIsAlwaysPutInWater() throws Exception {
		List<String> faults = new ArrayList<>();
		int floors = 0;
		for (int i = 0; i < RUNS; i++){
			long seed = SEED + i;
			if (i % 3 == 0) features(true);
			else if (i % 3 == 1) features(null);
			else {
				features(false);
				ForkProfile p = ForkProfile.values()[i % ForkProfile.values().length];
				p.use();
				ForkSettings.set(Feature.RUN_LOG, false);
				ForkSettings.set(Feature.ZONE_CISTERNS, true);
			}
			EelMother eel = cisternBossFloor(seed);
			floors++;
			if (eel == null){
				faults.add("seed " + seed + ": no Eel Mother on the floor");
				continue;
			}
			if (!Dungeon.level.water[eel.pos]) faults.add("seed " + seed + ", as made: " + where(eel));
			Dungeon.saveAll();
			Dungeon.loadGame(GamesInProgress.curSlot);
			Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
			eel = find(EelMother.class);
			if (eel != null && !Dungeon.level.water[eel.pos]) faults.add("seed " + seed + ", saved and loaded: " + where(eel));
		}
		System.out.println("Eel Mother on dry ground: " + faults.size() + " of " + floors + " cistern floors");
		for (String f : faults) System.out.println("  " + f);
		Assert.assertTrue(faults.size() + " of " + floors + " floors put her on dry ground, first: " + faults, faults.isEmpty());
	}

	//the boss rush puts her in its arena when the hero steps through the door
	@Test
	public void theRushPutsHerInWater() throws Exception {
		Method newBoss = Rush.class.getDeclaredMethod("newBoss", int.class);
		newBoss.setAccessible(true);
		int stage = 0;
		for (int s = 1; s <= Rush.COUNT; s++) if (newBoss.invoke(null, s) instanceof EelMother) stage = s;
		Assert.assertTrue("no Eel Mother in the boss rush", stage > 0);
		int dry = 0, tries = 10;
		for (int i = 0; i < tries; i++){
			features(true);
			GamesInProgress.curSlot = 1;
			GamesInProgress.selectedClass = HeroClass.WARRIOR;
			Dungeon.hero = null;
			Dungeon.level = null;
			Dungeon.seed = 2000 + i;
			Dungeon.customSeedText = "";
			Mob.clearHeldAllies();
			Headless.seedRandom(2000 + i);
			Rush.picked = true;
			Dungeon.init();
			Dungeon.depth = Rush.depth(stage);
			Dungeon.switchLevel(Dungeon.newLevel(), -1);
			Dungeon.hero.pos = Dungeon.level.width()/2 + 22*Dungeon.level.width();
			try {
				Dungeon.level.occupyCell(Dungeon.hero);
			} catch (NullPointerException noSprite){
				//bosses are drawn when they notice the hero, which needs a screen; by then they are on the floor
			}
			EelMother eel = find(EelMother.class);
			Assert.assertNotNull("the rush's fight has no Eel Mother", eel);
			if (!Dungeon.level.water[eel.pos]){
				dry++;
				System.out.println("  rush, seed " + Dungeon.seed + ": " + where(eel));
			}
			//and has room to swim
			if (Dungeon.level.water[eel.pos]) Assert.assertTrue("her pool is a single cell", pool(eel.pos) > 1);
		}
		Rush.picked = false;
		System.out.println("Eel Mother on dry ground in the rush: " + dry + " of " + tries);
		Assert.assertEquals("fights of the rush with her on dry ground", 0, dry);
	}

	private static int pool( int from ){
		boolean[] seen = new boolean[Dungeon.level.length()];
		List<Integer> todo = new ArrayList<>();
		todo.add(from);
		seen[from] = true;
		int n = 0;
		while (!todo.isEmpty()){
			int c = todo.remove(todo.size() - 1);
			n++;
			for (int d : PathFinder.NEIGHBOURS8){
				int nc = c + d;
				if (nc < 0 || nc >= seen.length || seen[nc] || !Dungeon.level.water[nc] || !Dungeon.level.passable[nc]) continue;
				seen[nc] = true;
				todo.add(nc);
			}
		}
		return n;
	}

	//her own moves, hunting and fleeing, toward and away from cells all over the floor, never leave the water
	@Test
	public void herMovesStayInWater() throws Exception {
		features(true);
		Method closer = EelMother.class.getDeclaredMethod("getCloser", int.class);
		Method further = EelMother.class.getDeclaredMethod("getFurther", int.class);
		closer.setAccessible(true);
		further.setAccessible(true);
		int moves = 0, out = 0;
		for (int i = 0; i < 6; i++){
			EelMother eel = cisternBossFloor(SEED + 500 + i);
			Assert.assertNotNull(eel);
			quiet(eel);
			for (int step = 0; step < 300 && eel.isAlive(); step++){
				Dungeon.level.updateFieldOfView(eel, eel.fieldOfView);
				int target = Random.Int(Dungeon.level.length());
				if ((Boolean) (step % 4 == 0 ? further : closer).invoke(eel, target)) moves++;
				if (!Dungeon.level.water[eel.pos]) out++;
			}
		}
		System.out.println("Eel Mother moves: " + moves + ", out of the water after one: " + out);
		Assert.assertEquals("moves that left the water", 0, out);
	}

	//dragged onto dry ground, as Ethereal Chains do (they put her down and the floor is told she arrived), she dies
	@Test
	public void draggedOutSheDies() throws Exception {
		features(true);
		int tries = 0, alive = 0;
		for (int i = 0; i < 10; i++){
			EelMother eel = cisternBossFloor(SEED + 700 + i);
			Assert.assertNotNull(eel);
			int dry = dryCellNear(eel.pos);
			if (dry < 0) continue;
			quiet(eel);
			drawnHeap(dry);
			eel.pos = dry;
			Dungeon.level.occupyCell(eel);
			tries++;
			if (eel.isAlive()){
				alive++;
				System.out.println("  alive on dry ground after a pull, seed " + (SEED + 700 + i) + ": " + where(eel));
			} else {
				Assert.assertTrue("killed, but the quest doesn't count her as beaten", Zone.CISTERNS.bossBeaten());
			}
		}
		System.out.println("Eel Mother alive after being pulled onto dry ground: " + alive + " of " + tries);
		Assert.assertTrue("no pull tried", tries > 0);
		Assert.assertEquals("pulls onto dry ground she survived", 0, alive);
	}

	//levitating, she is out of the water too: like a piranha, she dies when her turn comes
	@Test
	public void flyingSheDies() throws Exception {
		features(true);
		EelMother eel = cisternBossFloor(SEED + 800);
		Assert.assertNotNull(eel);
		quiet(eel);
		drawnHeap(eel.pos);
		eel.flying = true;
		act(eel);
		Assert.assertFalse("alive while levitating out of the water", eel.isAlive());
	}

	//put on dry ground by the game itself (a floor saved by an older version, or water gone from under her) she
	//isn't punished for it: when her turn comes she goes back to the closest water
	@Test
	public void leftOnDryGroundSheGoesBack() throws Exception {
		features(true);
		int tries = 0;
		for (int i = 0; i < 10; i++){
			EelMother eel = cisternBossFloor(SEED + 900 + i);
			Assert.assertNotNull(eel);
			int dry = dryCellNear(eel.pos);
			if (dry < 0) continue;
			quiet(eel);
			eel.pos = dry; //no occupyCell: nothing dragged her
			act(eel);
			tries++;
			Assert.assertTrue("died on dry ground she didn't choose, seed " + (SEED + 900 + i), eel.isAlive());
			Assert.assertTrue("still on dry ground after her turn, " + where(eel), Dungeon.level.water[eel.pos]);
		}
		Assert.assertTrue("no floor tried", tries > 0);
	}

	private static void act( EelMother eel ) throws Exception {
		Method act = EelMother.class.getDeclaredMethod("act");
		act.setAccessible(true);
		Dungeon.level.updateFieldOfView(eel, eel.fieldOfView);
		act.invoke(eel);
	}

	//a free, walkable cell next to her pool
	private static int dryCellNear( int from ){
		Level l = Dungeon.level;
		int best = -1;
		for (int c = 0; c < l.length(); c++){
			if (l.water[c] || !l.passable[c] || l.solid[c] || l.pit[c] || l.avoid[c] || l.findMob(c) != null) continue;
			if (c == Dungeon.hero.pos || l.traps.get(c) != null) continue;
			if (best < 0 || l.distance(c, from) < l.distance(best, from)) best = c;
		}
		return best;
	}

	//no screen: her sprite and the heap of her drop draw nothing
	private static void quiet( Mob ch ){
		ch.EXP = 0;
		if (ch.fieldOfView == null || ch.fieldOfView.length != Dungeon.level.length()) ch.fieldOfView = new boolean[Dungeon.level.length()];
		ch.sprite = new CharSprite(){
			@Override
			public void die(){}
			@Override
			public void place( int cell ){}
			@Override
			public void move( int from, int to ){}
		};
	}

	private static void drawnHeap( int cell ){
		Heap h = Dungeon.level.heaps.get(cell);
		if (h == null){
			h = new Heap();
			h.pos = cell;
			Dungeon.level.heaps.put(cell, h);
		}
		h.sprite = new ItemSprite(){
			@Override
			public void drop(){}
			@Override
			public void place( int cell ){}
		};
	}
}
