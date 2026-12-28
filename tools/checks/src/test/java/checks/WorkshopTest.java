package checks;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Season;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Belts;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Skins;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Stove;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopProps;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.GameSettings;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.GregorianCalendar;
import java.util.Set;
import java.util.TreeSet;

/** Santa's workshop: everything that unlocks a look can be reached in any run, and each look opens when it should. */
public class WorkshopTest extends Check {

	private static final String[] KEPT = { "workshop_elves", "workshop_caught", "workshop_wins", "workshop_nights" };
	private static final int RUNS = 12;
	private GregorianCalendar before;

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void clean(){
		before = Season.today;
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
		forget();
	}

	@After
	public void forget(){
		for (String key : KEPT) GameSettings.put(key, 0);
		for (HeroClass c : HeroClass.values()) Skins.wear(c, null);
		Workshop.picked = Workshop.NOT;
		Season.choose(null);
		if (before != null) Season.today = before;
	}

	private static void run( long seed ) throws Exception {
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.values()[(int)(seed % HeroClass.values().length)];
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Workshop.picked = Workshop.EXPEDITION;
		Dungeon.init();
	}

	//every run has the six elves, a Grumbler on each floor, the letters, the belts and what makes the hero strong enough
	@Test
	public void nothingIsMissing() throws Exception {
		for (int seed = 3000; seed < 3000 + RUNS; seed++){
			run(seed);
			Set<String> elves = new TreeSet<>();
			int upgrades = 0, strength = 0;
			for (int floor = 1; floor <= Workshop.FLOORS; floor++){
				String where = "seed " + seed + ", floor " + floor;
				Dungeon.branch = Workshop.BRANCH;
				Dungeon.depth = floor * 2;
				Level level = Dungeon.level = Dungeon.newLevel();
				Dungeon.hero.pos = level.entrance();
				boolean[] reach = Placement.reachable(level);

				int grumblers = 0, letters = 0, santas = 0;
				for (Mob m : level.mobs){
					boolean near = false;
					for (int n : com.watabou.utils.PathFinder.NEIGHBOURS9) near |= reach[m.pos + n];
					//an ordinary enemy may be behind a secret door
					boolean needed = m instanceof WorkshopProps.CagedElf || m instanceof WorkshopProps.Letters
							|| m instanceof WorkshopProps.Santa || m instanceof WorkshopMobs.Grumbler;
					Assert.assertTrue(m.getClass().getSimpleName() + " is out of reach, " + where, near || !needed);
					if (m instanceof WorkshopProps.CagedElf) elves.add(m.name());
					if (m instanceof WorkshopProps.Letters) letters++;
					if (m instanceof WorkshopProps.Santa) santas++;
					if (m instanceof WorkshopMobs.Grumbler) grumblers++;
				}
				Assert.assertEquals("Grumblers, " + where, floor < Workshop.FLOORS ? 1 : 0, grumblers);
				Assert.assertEquals("letters, " + where, floor == 2 ? 5 : 0, letters);
				Assert.assertEquals("Santa, " + where, floor == Workshop.FLOORS ? 1 : 0, santas);
				Assert.assertEquals("belts, " + where, floor == 3, level.blobs.get(Belts.class) != null);

				if (floor == 4){
					boolean light = false;
					for (int c = 0; c < level.length(); c++) light |= level.distance(c, level.entrance()) <= 3
							&& com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.volumeAt(c, Stove.class) == Stove.LIT;
					Assert.assertTrue("no light by the stairs, " + where, light);
				}

				for (Heap h : level.heaps.valueList()) for (Item i : h.items){
					if (i instanceof ScrollOfUpgrade) upgrades += i.quantity();
					if (i instanceof PotionOfStrength) strength += i.quantity();
				}
			}
			Assert.assertEquals("elves, seed " + seed, Workshop.ELVES, elves.size());
			Assert.assertTrue("only " + upgrades + " upgrades, seed " + seed, upgrades >= 7);
			Assert.assertTrue("only " + strength + " strength, seed " + seed, strength >= 4);
		}
	}

	@Test
	public void looks(){
		Skins.wear(HeroClass.ELF, Skins.Skin.ELF);
		Assert.assertNull("the elf look before the elves are free", Skins.worn(HeroClass.ELF));
		GameSettings.put("workshop_elves", 0b11111);
		Assert.assertNull(Skins.worn(HeroClass.ELF));
		GameSettings.put("workshop_elves", 0b111111);
		Assert.assertEquals(Skins.Skin.ELF, Skins.worn(HeroClass.ELF));
		Assert.assertNull("a look on somebody else's hero", Skins.worn(HeroClass.ROGUE));

		GameSettings.put("workshop_caught", Workshop.CATCHES);
		Assert.assertNull("nobody put it on", Skins.worn(HeroClass.ROGUE));
		Skins.wear(HeroClass.ROGUE, Skins.Skin.GRUMBLER);
		Assert.assertEquals(Skins.Skin.GRUMBLER, Skins.worn(HeroClass.ROGUE));
		Skins.wear(HeroClass.ROGUE, null);
		Assert.assertNull(Skins.worn(HeroClass.ROGUE));

		for (Skins.Skin s : Skins.Skin.values()) for (String t : new String[]{ s.title(), s.desc(), s.goal() }) text(t);
	}

	@Test
	public void openAtChristmasOrOnceEarned(){
		Assert.assertFalse("in May, with nothing beaten", Workshop.open());
		Season.today = new GregorianCalendar(2026, 11, 15, 12, 0);
		Assert.assertTrue("the first day", Workshop.open());
		Season.today = new GregorianCalendar(2026, 11, 26, 12, 0);
		Assert.assertTrue("at Christmas", Workshop.open());
		//Jose, 2026-12-28: open to everybody until the 31st
		Season.today = new GregorianCalendar(2026, 11, 28, 12, 0);
		Assert.assertTrue("after Christmas", Workshop.open());
		Season.today = new GregorianCalendar(2026, 11, 31, 23, 59);
		Assert.assertTrue("the last minute of the 31st", Workshop.open());
		Season.today = new GregorianCalendar(2027, 0, 1, 0, 0);
		Assert.assertFalse("the new year", Workshop.open());
		Season.today = new GregorianCalendar(2026, 11, 14, 23, 59);
		Assert.assertFalse("the day before", Workshop.open());

		//another holiday kept on all year, or the holidays switched off, don't shut it at Christmas
		Season.today = new GregorianCalendar(2026, 11, 20, 12, 0);
		Season.choose(Season.HALLOWEEN);
		Assert.assertTrue("Halloween kept on", Workshop.open());
		Season.choose(null);
		ForkSettings.set(ForkSettings.Feature.SEASONS, false);
		Assert.assertTrue("holidays switched off", Workshop.open());
		ForkSettings.set(ForkSettings.Feature.SEASONS, true);

		//Christmas kept on all year opens it in May
		Season.today = new GregorianCalendar(2026, 4, 20, 12, 0);
		Season.choose(Season.CHRISTMAS);
		Assert.assertTrue("Christmas kept on", Workshop.open());
		Season.choose(null);

		GameSettings.put("workshop_wins", 1);
		Assert.assertTrue("whoever beat Krampus", Workshop.open());
	}

	//shut, it says so, until when, and what opens it, in both languages
	@Test
	public void shutSaysWhy(){
		String why = Workshop.whyShut();
		text(why);
		Assert.assertTrue(why, why.contains(String.valueOf(Workshop.OPEN_FROM)) && why.contains(String.valueOf(Workshop.OPEN_TO)));
		Assert.assertTrue("the calendar is named while the holidays are on", why.contains(Messages.get(Workshop.class, "shut_calendar")));
		ForkSettings.set(ForkSettings.Feature.SEASONS, false);
		Assert.assertFalse("no calendar to point to", Workshop.whyShut().contains(Messages.get(Workshop.class, "shut_calendar")));
		ForkSettings.set(ForkSettings.Feature.SEASONS, true);
	}

	//Dec 28 2026: once the tutorial was completed, the farewell took every new run, the workshop's too, so picking the
	//workshop led to the hero's farewell without a word. A run that another start sends elsewhere stays there
	@Test
	public void expeditionStartsThereAfterTheTutorial() throws Exception {
		Badges.loadGlobal();
		boolean had = Badges.isUnlocked(Badges.Badge.TUTORIAL);
		Badges.unlock(Badges.Badge.TUTORIAL);
		try {
			for (HeroClass c : HeroClass.values()){
				GamesInProgress.selectedClass = c;
				run(4000 + c.ordinal());
				Assert.assertEquals("workshop picked with " + Dungeon.hero.heroClass + ": branch", Workshop.BRANCH, Dungeon.branch);
				Assert.assertEquals("workshop picked with " + Dungeon.hero.heroClass + ": depth", 2, Dungeon.depth);
			}
			//and a plain new run still starts at the farewell
			GamesInProgress.selectedClass = HeroClass.WARRIOR;
			Dungeon.hero = null;
			Dungeon.level = null;
			Workshop.picked = Workshop.NOT;
			Dungeon.init();
			Assert.assertEquals("a plain run", com.shatteredpixel.shatteredpixeldungeon.fork.farewell.Farewell.BRANCH, Dungeon.branch);
		} finally {
			if (!had) Badges.disown(Badges.Badge.TUTORIAL);
		}
	}

	//lines put together while playing
	@Test
	public void lines(){
		for (int i = 1; i <= Workshop.FLOORS; i++) text(Messages.get(Workshop.class, "floor" + i));
		for (int i = 0; i < Workshop.ELVES; i++){
			text(Messages.get(WorkshopProps.CagedElf.class, "name_" + i));
			text(Messages.get(WorkshopProps.CagedElf.class, "bye_" + i));
		}
		for (String s : new String[]{ "soldier", "windup", "imp", "helper", "krampus" }) text(Messages.get(WorkshopProps.Letters.class, "about_" + s));
		for (int i = 1; i <= 3; i++) text(Messages.get(WorkshopMobs.Grumbler.class, "caught" + i));
	}

	private static void text( String t ){
		Assert.assertFalse("no text: " + t, t == null || t.isEmpty() || t.contains(Messages.NO_TEXT_FOUND));
	}
}
