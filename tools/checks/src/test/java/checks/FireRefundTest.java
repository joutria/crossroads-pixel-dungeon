package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.FireRefund;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.StorageRoom;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PathFinder;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs from before the fire potion fix get potions of liquid flame back, once: one for each wooden barricade next to
 * water still standing on the floors they have been to (Jose's pick: standing ones only). New runs get none.
 */
public class FireRefundTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void features(){
		for (Feature f : Feature.values()) ForkSettings.set(f, f.defaultOn);
		ForkSettings.set(Feature.RUN_LOG, false);
	}

	private static void newRun( long seed ) throws Exception {
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
	}

	private static Bundle bundleOf( Level level ){
		Bundle b = new Bundle();
		level.storeInBundle(b);
		return b;
	}

	private static boolean dry( Level l, int cell ){
		for (int n : PathFinder.NEIGHBOURS8){
			int c = cell + n;
			if (l.insideMap(c) && l.water[c]) return false;
		}
		return true;
	}

	//a wall tile with open floor beside it and no water around: made into a barricade, with or without a water tile
	//put on that floor
	private static int addBarricade( Level l, boolean water, List<Integer> used ){
		for (int c = l.width() * 2; c < l.length() - l.width() * 2; c++){
			if (l.map[c] != Terrain.WALL || !dry(l, c)) continue;
			boolean near = false;
			for (int u : used) if (l.distance(u, c) < 4) near = true;
			if (near) continue;
			for (int n : PathFinder.NEIGHBOURS4){
				int f = c + n;
				if (l.map[f] != Terrain.EMPTY || l.heaps.get(f) != null) continue;
				l.map[c] = Terrain.BARRICADE;
				if (water) l.map[f] = Terrain.WATER;
				l.buildFlagMaps();
				used.add(c);
				return c;
			}
		}
		Assert.fail("no wall to put a barricade in");
		return -1;
	}

	private static int potions(){
		PotionOfLiquidFlame p = Dungeon.hero.belongings.getItem(PotionOfLiquidFlame.class);
		return p == null ? 0 : p.quantity();
	}

	//floors 1 and 2 with barricades added: 2 + 1 by water, 1 away from it. Returns how many a refund should count
	private static int floorsWithBarricades() throws Exception {
		int expected = 0;
		for (int d = 1; d <= 2; d++){
			Dungeon.depth = d;
			Dungeon.branch = 0;
			Level l = Dungeon.newLevel();
			Dungeon.switchLevel(l, l.entrance());
			int before = FireRefund.count(bundleOf(l), d, 0);
			List<Integer> used = new ArrayList<>();
			addBarricade(l, true, used);
			if (d == 1){
				addBarricade(l, true, used);
				addBarricade(l, false, used);
			}
			int after = FireRefund.count(bundleOf(l), d, 0);
			Assert.assertEquals("floor " + d + ": the barricades added by water are counted, the dry one isn't",
					d == 1 ? 2 : 1, after - before);
			expected += after;
			Dungeon.saveAll();
		}
		return expected;
	}

	private static void saveAndLoad() throws Exception {
		Dungeon.saveAll();
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
	}

	@Test
	public void anOlderRunGetsThemBackOnce() throws Exception {
		newRun(7100);
		int expected = floorsWithBarricades();
		new PotionOfLiquidFlame().identify();
		ForkQuests.set(FireRefund.DONE, 0); //as an older save has it
		int had = potions();
		saveAndLoad();
		Assert.assertEquals("one potion per barricade by water on the floors visited", had + expected, potions());
		saveAndLoad();
		saveAndLoad();
		Assert.assertEquals("and only once", had + expected, potions());
		System.out.println("Older run: " + expected + " barricades by water on 2 floors, " + expected + " potions back, once");
	}

	//a missing, damaged or half-empty floor file gives nothing back, but the run still opens and the other floors count
	@Test
	public void aFloorFileThatCantBeReadDoesNotStopTheLoad() throws Exception {
		String[] contents = { null, "", "not a saved floor", "{}", "{\"level\":{\"map\":[1,99999,13],\"width\":3}}" };
		for (String content : contents){
			newRun(7100);
			floorsWithBarricades();
			new PotionOfLiquidFlame().identify();
			int second = FireRefund.count(bundleOf(Dungeon.level), 2, 0);
			ForkQuests.set(FireRefund.DONE, 0);
			int had = potions();
			Dungeon.saveAll();
			com.badlogic.gdx.files.FileHandle first = FileUtils.getFileHandle(GamesInProgress.depthFile(GamesInProgress.curSlot, 1, 0));
			Assert.assertTrue("floor 1 has a file", first.exists());
			if (content == null) first.delete();
			else first.writeString(content, false);
			Dungeon.loadGame(GamesInProgress.curSlot);
			Headless.reported.clear(); //the damaged file is reported, as it should be
			Assert.assertNotNull("the run opens with floor 1 as: " + content, Dungeon.hero);
			Assert.assertEquals("floor 2 still counts with floor 1 as: " + content, had + second, potions());
		}
	}

	@Test
	public void aNewRunGetsNone() throws Exception {
		newRun(7200);
		floorsWithBarricades();
		new PotionOfLiquidFlame().identify();
		int had = potions();
		saveAndLoad();
		Assert.assertEquals("a run that started with the fix lost nothing", had, potions());
	}

	//an older run that hasn't identified the fire potion yet keeps what it's owed until it does: then it gets the potions
	//at once, without waiting for another load, and only once (Pixel dungeon found v2.7.34 dropped them for good)
	@Test
	public void itWaitsUntilThePotionIsKnown() throws Exception {
		newRun(7300);
		int expected = floorsWithBarricades();
		ForkQuests.set(FireRefund.DONE, 0);
		Assert.assertFalse("the run must not know the potion yet", new PotionOfLiquidFlame().isKnown());
		saveAndLoad();
		Assert.assertEquals("not known yet: nothing given yet", 0, potions());
		saveAndLoad();
		Assert.assertEquals("still not known: still owed, nothing given", 0, potions());
		new PotionOfLiquidFlame().identify();
		Assert.assertEquals("identified: the potions come at once", expected, potions());
		saveAndLoad();
		saveAndLoad();
		Assert.assertEquals("and only once", expected, potions());
		System.out.println("Unknown at first: " + expected + " owed, given when identified, once");
	}

	//winning identifies the whole backpack while going through it: nothing may be added to it then
	@Test
	public void winningWithPotionsStillOwedAddsNothing() throws Exception {
		newRun(7300);
		floorsWithBarricades();
		ForkQuests.set(FireRefund.DONE, 0);
		saveAndLoad();
		//first in the backpack, with something after it
		Dungeon.hero.belongings.backpack.items.add(0, new PotionOfLiquidFlame());
		Assert.assertTrue("potions are owed", ForkQuests.noted(FireRefund.OWED) > 0);
		com.shatteredpixel.shatteredpixeldungeon.Statistics.gameWon = true; //as Dungeon.win does
		try {
			Dungeon.hero.belongings.identify();
		} finally {
			com.shatteredpixel.shatteredpixeldungeon.Statistics.gameWon = false;
		}
		Assert.assertTrue(new PotionOfLiquidFlame().isKnown());
		Assert.assertEquals("nothing added at the end of the run", 1, potions());
	}

	//the shown message must keep starting as FireRefund looks for it, in the language the player had
	@Test
	public void aRunPaidInTheOtherLanguageIsRecognised() throws Exception {
		com.shatteredpixel.shatteredpixeldungeon.messages.Languages before = com.shatteredpixel.shatteredpixeldungeon.messages.Messages.lang();
		for (String code : new String[]{ "en", "es" }){
			try {
				newRun(7360);
				floorsWithBarricades();
				new PotionOfLiquidFlame().identify();
				com.shatteredpixel.shatteredpixeldungeon.messages.Messages.setup(
						com.shatteredpixel.shatteredpixeldungeon.messages.Languages.matchCode(code));
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(
						com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(FireRefund.class, "given", 3));
				com.shatteredpixel.shatteredpixeldungeon.messages.Messages.setup(
						com.shatteredpixel.shatteredpixeldungeon.messages.Languages.matchCode(code.equals("en") ? "es" : "en"));
				ForkQuests.set(FireRefund.DONE, 1);
				int had = potions();
				saveAndLoad();
				Assert.assertEquals("paid in " + code + ", then changed language: nothing more", had, potions());
			} finally {
				com.shatteredpixel.shatteredpixeldungeon.messages.Messages.setup(before);
			}
		}
	}

	//runs that v2.7.34 or v2.7.35 marked as handled while the potion was unknown get counted again
	@Test
	public void runsMarkedBeforeTheFixAreRepaired() throws Exception {
		newRun(7350);
		int expected = floorsWithBarricades();
		ForkQuests.set(FireRefund.DONE, 1); //what v2.7.34 left after a first load with the potion unknown
		saveAndLoad();
		Assert.assertEquals("not known yet: nothing given yet", 0, potions());
		new PotionOfLiquidFlame().identify();
		Assert.assertEquals("identified: the potions come", expected, potions());
		saveAndLoad();
		Assert.assertEquals("and only once", expected, potions());
	}

	//a run v2.7.34 or v2.7.35 already paid (its message history shows it) gets nothing more
	@Test
	public void runsAlreadyPaidGetNothingMore() throws Exception {
		newRun(7360);
		floorsWithBarricades();
		new PotionOfLiquidFlame().identify();
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(
				com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(FireRefund.class, "given", 3));
		ForkQuests.set(FireRefund.DONE, 1);
		int had = potions();
		saveAndLoad();
		Assert.assertEquals("paid before: nothing more", had, potions());
	}

	@Test
	public void noneWithTheWaterRuleOff() throws Exception {
		ForkSettings.set(Feature.WATER_POTIONS, false);
		newRun(7400);
		floorsWithBarricades();
		new PotionOfLiquidFlame().identify();
		ForkQuests.set(FireRefund.DONE, 0);
		int had = potions();
		saveAndLoad();
		Assert.assertEquals("fire was never put out by water: nothing back", had, potions());
	}

	//only barricades still standing count: a burnt one by water (a storage room's way in, a zone's barricade) doesn't
	@Test
	public void onlyStandingOnesCount() throws Exception {
		newRun(7500);
		Dungeon.depth = 3;
		Dungeon.branch = 0;
		Level l = Dungeon.newLevel();
		Dungeon.switchLevel(l, l.entrance());
		Assert.assertTrue(l instanceof RegularLevel);
		int before = FireRefund.count(bundleOf(l), 3, 0);

		//a storage room in a corner of the map whose burnt way in has water in front
		StorageRoom room = new StorageRoom();
		int door = -1, front = -1;
		search:
		for (int y = 3; y < l.height() - 6; y++){
			for (int x = 3; x < l.width() - 6; x++){
				boolean walls = true;
				for (int dx = 0; dx < 4 && walls; dx++) for (int dy = 0; dy < 4; dy++){
					if (l.map[x + dx + (y + dy) * l.width()] != Terrain.WALL){ walls = false; break; }
				}
				int below = x + 1 + (y + 4) * l.width();
				if (walls && l.map[below] == Terrain.EMPTY && dry(l, below - l.width())){
					room.set(x, y, x + 3, y + 3);
					door = x + 1 + (y + 3) * l.width();
					front = below;
					break search;
				}
			}
		}
		Assert.assertTrue("a solid block of wall above open floor", door >= 0);
		//rooms() hands out a copy: the room goes into the floor's own list
		java.lang.reflect.Field rooms = RegularLevel.class.getDeclaredField("rooms");
		rooms.setAccessible(true);
		@SuppressWarnings("unchecked") List<Object> list = (List<Object>) rooms.get(l);
		list.add(room);
		l.map[door] = Terrain.EMBERS;
		Assert.assertEquals("a burnt storage room door with no water by it", before, FireRefund.count(bundleOf(l), 3, 0));
		l.map[front] = Terrain.WATER;
		Assert.assertEquals("a burnt storage room door by water", before, FireRefund.count(bundleOf(l), 3, 0));
		l.map[door] = Terrain.BARRICADE;
		Assert.assertEquals("the same door still standing", before + 1, FireRefund.count(bundleOf(l), 3, 0));
		l.map[door] = Terrain.EMBERS;

		//a zone's burnt barricade: its way in is open now
		ForkZones.Zone zone = null;
		for (ForkZones.Zone z : ForkZones.Zone.values()) if (z.lock == ForkZones.Lock.BURN) zone = z;
		Assert.assertNotNull("a zone opened by fire", zone);
		int lock = -1;
		for (int c = l.width() * 2; c < l.length() - l.width() * 2 && lock < 0; c++){
			if (l.map[c] == Terrain.WALL && dry(l, c) && l.map[c + l.width()] == Terrain.EMPTY && l.distance(c, door) > 3) lock = c;
		}
		l.map[lock] = Terrain.UNLOCKED_EXIT;
		l.map[lock + l.width()] = Terrain.WATER;
		ForkQuests.set(zone.id + "_door", 3);
		ForkQuests.set(zone.id + "_lock", lock);
		Assert.assertEquals("a zone's opened barricade by water", before, FireRefund.count(bundleOf(l), 3, 0));
		l.map[lock] = Terrain.BARRICADE;
		Assert.assertEquals("the zone's barricade still standing by water", before + 1, FireRefund.count(bundleOf(l), 3, 0));
	}
}
