package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.IlsaCompass;
import com.shatteredpixel.shatteredpixeldungeon.fork.lore.Expedition;
import com.shatteredpixel.shatteredpixeldungeon.fork.lore.ExpeditionPage;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameSettings;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/** The surveyor's log: where its pages appear, that they are kept across runs, and runs begun before it existed. */
public class ExpeditionTest extends Check {

	private static final String FOUND = "fork_lore_expedition";

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void newRun() throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
		GameSettings.put(FOUND, "");
		run(1000);
	}

	@After
	public void forget(){
		GameSettings.put(FOUND, "");
	}

	private static void run( long seed ) throws Exception {
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
		Assert.assertTrue("the run has no new regions", ForkRegions.on());
	}

	private static void enter( Region r, int floor ){
		Dungeon.branch = ForkRegions.branchOf(r.index);
		Dungeon.depth = ForkRegions.firstDepth(r.index) + floor - 1;
		Dungeon.level = Dungeon.newLevel();
		Dungeon.hero.pos = Dungeon.level.entrance();
	}

	//the page on this floor, or null; there must never be two, nor one out of reach
	private static String page(){
		String found = null;
		boolean[] reach = Placement.reachable(Dungeon.level);
		for (Heap h : Dungeon.level.heaps.valueList()){
			for (Item i : h.items){
				if (!(i instanceof ExpeditionPage)) continue;
				Assert.assertNull("two pages on one floor", found);
				found = ((ExpeditionPage) i).page;
				Assert.assertTrue(found + " is out of reach", reach[h.pos]);
			}
		}
		return found;
	}

	private static void pickUp( String page ){
		ForkQuests.set("lore_got_" + page, 1);
		String all = GameSettings.getString(FOUND, "");
		GameSettings.put(FOUND, all.isEmpty() ? page : all + "," + page);
	}

	//five runs: the first three find the three pages of every region in order, the last two find nothing left
	@Test
	public void onePagePerRegionAndRun() throws Exception {
		for (int i = 0; i < 5; i++){
			run(1000 + i);
			for (Region r : Region.values()){
				String got = null;
				for (int floor = 1; floor <= 4; floor++){
					enter(r, floor);
					Expedition.levelSwitched(); //what the game does next must not add a second one
					String p = page();
					if (p == null) continue;
					Assert.assertNull(r.id + " has two pages in one run", got);
					got = p;
					Assert.assertTrue(p + " came too early, on floor " + floor, floor > i);
					pickUp(p);
				}
				Assert.assertEquals("run " + i, i < 3 ? r.id + "_" + (i + 1) : null, got);
			}
		}
		Assert.assertTrue(Expedition.complete());
	}

	//a floor made before the log existed gets its page when the hero is on it, once
	@Test
	public void runsInProgress(){
		for (Region r : Region.values()){
			ForkSettings.set(ForkSettings.Feature.EXPEDITION_PAGES, false);
			enter(r, 4);
			Expedition.levelSwitched();
			Assert.assertNull("a page with the switch off", page());

			ForkSettings.set(ForkSettings.Feature.EXPEDITION_PAGES, true);
			Expedition.levelSwitched();
			Expedition.levelSwitched();
			Assert.assertEquals(r.id + "_1", page());
		}
	}

	//the Cartographer reads each page once; a page keeps which one it is in the save
	@Test
	public void readOnceAndSaved(){
		Assert.assertNull(Expedition.unread());
		pickUp("ice_1");
		pickUp("spiders_1");
		Assert.assertEquals("spiders_1", Expedition.unread());
		Expedition.read("spiders_1");
		Assert.assertEquals("ice_1", Expedition.unread());
		Expedition.read("ice_1");
		Assert.assertNull(Expedition.unread());
		Assert.assertEquals(Region.ICE, Expedition.deepestFound());

		Bundle b = new Bundle();
		new ExpeditionPage("guts_3").storeInBundle(b);
		ExpeditionPage loaded = new ExpeditionPage();
		loaded.restoreFromBundle(b);
		Assert.assertEquals("guts_3", loaded.page);
		Assert.assertEquals(Expedition.image("guts_3"), loaded.image);
	}

	//Ilsa's compass says it points to pages: these too
	@Test
	public void compassFindsThePage(){
		enter(Region.EARTH, 1);
		Assert.assertEquals("earth_1", page());
		//only this page is left on the floor: the needle goes to the nearest one, of any kind
		int at = -1;
		for (Heap h : Dungeon.level.heaps.valueList()){
			if (h.peek() instanceof ExpeditionPage) at = h.pos;
			else Dungeon.level.heaps.remove(h.pos);
		}
		Dungeon.level.mapped[at] = false;
		Dungeon.hero.belongings.backpack.items.add(new IlsaCompass());
		IlsaCompass.point(Dungeon.hero);
		Assert.assertTrue("the compass doesn't show the way to the page", Dungeon.level.mapped[at]);
	}
}
