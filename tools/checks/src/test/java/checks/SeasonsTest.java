package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Season;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonItems;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonProps;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.WorldItems;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** The holidays fall on their dates, and each leaves its things within reach, once, on new floors. */
public class SeasonsTest extends Check {

	private static final int FLOORS = 9;
	private GregorianCalendar before;

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void keep(){
		before = Season.today;
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
	}

	@After
	public void putBack(){
		Season.choose(null);
		Season.today = before;
	}

	private static String next( Season s, int year, int month, int day ){
		Season.today = new GregorianCalendar(year, month - 1, day, 23, 30);
		GregorianCalendar[] d = s.next();
		SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
		return f.format(d[0].getTime()) + " " + f.format(d[1].getTime());
	}

	@Test
	public void dates(){
		Assert.assertEquals("2027-01-05 2027-01-11", next(Season.KINGS, 2026, 12, 26));
		Assert.assertEquals("2027-02-06 2027-02-09", next(Season.CARNIVAL, 2026, 12, 26));
		Assert.assertEquals("2028-02-26 2028-02-29", next(Season.CARNIVAL, 2027, 2, 10));
		Assert.assertEquals("2027-07-17 2027-07-20", next(Season.INDEPENDENCE, 2027, 7, 18));
		Assert.assertEquals("2027-09-12 2027-09-18", next(Season.FRIENDSHIP, 2026, 12, 26));
		Assert.assertEquals("2028-09-10 2028-09-16", next(Season.FRIENDSHIP, 2028, 9, 16));
		Assert.assertEquals("2027-12-07 2027-12-08", next(Season.CANDLES, 2026, 12, 26));
		Assert.assertEquals("2026-12-15 2026-12-26", next(Season.CHRISTMAS, 2026, 12, 26));
		Assert.assertEquals("2026-12-27 2027-01-02", next(Season.NEW_YEAR, 2027, 1, 1));
		Assert.assertEquals("2028-02-02 2028-02-04", next(Season.SETSUBUN, 2027, 2, 5));
		Assert.assertEquals("2027-03-09 2027-03-11", next(Season.EID, 2026, 12, 26));
		//twice in the same year
		Assert.assertEquals("2033-01-03 2033-01-05", next(Season.EID, 2032, 12, 26));
		Assert.assertEquals("2033-12-23 2033-12-25", next(Season.EID, 2033, 1, 6));
		Assert.assertEquals("2027-03-19 2027-03-22", next(Season.NOWRUZ, 2026, 12, 26));
		Assert.assertEquals("2027-03-21 2027-03-23", next(Season.HOLI, 2027, 3, 22));
		Assert.assertEquals("2027-04-13 2027-04-15", next(Season.SONGKRAN, 2026, 12, 26));
		Assert.assertEquals("2027-06-25 2027-06-26", next(Season.MIDSUMMER, 2026, 12, 26));
		Assert.assertEquals("2028-06-23 2028-06-24", next(Season.MIDSUMMER, 2028, 1, 1));
		Assert.assertEquals("2027-06-25 2027-06-27", next(Season.MATARIKI, 2026, 12, 26));
		Assert.assertEquals("2027-09-11 2027-09-12", next(Season.ENKUTATASH, 2026, 12, 26));
		Assert.assertEquals("2027-09-14 2027-09-16", next(Season.MID_AUTUMN, 2026, 12, 26));
		Assert.assertEquals("2027-10-27 2027-10-31", next(Season.DIWALI, 2026, 12, 26));
		Assert.assertEquals("2027-11-01 2027-11-02", next(Season.DAY_OF_DEAD, 2026, 12, 26));
		Assert.assertEquals("2027-12-24 2028-01-01", next(Season.HANUKKAH, 2026, 12, 26));
		Assert.assertEquals("2050-12-09 2050-12-17", next(Season.HANUKKAH, 2050, 1, 1));
		//every table goes up to 2050 with no year left out
		for (Season s : Season.values()) for (int year = 2027; year <= 2050; year++){
			Season.today = new GregorianCalendar(year, Calendar.JANUARY, 1, 12, 0);
			boolean found = false;
			for (int d = 0; d < 366 && !found; d++){
				found = s.covers(Season.today);
				Season.today.add(Calendar.DATE, 1);
			}
			Assert.assertTrue(s + " is missing in " + year, found);
		}
		//two at once, and none when switched off
		Season.today = new GregorianCalendar(2027, Calendar.FEBRUARY, 7);
		Assert.assertEquals("[LUNAR, CARNIVAL]", Season.active().toString());
		ForkSettings.set(ForkSettings.Feature.SEASONS, false);
		Assert.assertTrue(Season.active().isEmpty());
		ForkSettings.set(ForkSettings.Feature.SEASONS, true);
		Season.choose(Season.KINGS);
		Assert.assertEquals("[KINGS]", Season.active().toString());
	}

	@Test
	public void eachLeavesItsThings() throws Exception {
		for (Season s : Season.values()){
			for (int seed = 3000; seed < 3003; seed++){
				Season.choose(s);
				Map<Class<?>, Integer> n = walk(seed, s);
				String where = s + " " + seed + " " + n;
				switch (s){
					//nine floors, eight of them without a boss
					case CHRISTMAS:    expect(where, n, SeasonItems.WrappedPresent.class, 8); break;
					case CANDLES:      expect(where, n, SeasonItems.Candle.class, 10); break;
					case NEW_YEAR:     expect(where, n, SeasonItems.OldYearDoll.class, 2); break;
					case LUNAR:        expect(where, n, SeasonItems.Firecrackers.class, 6); break;
					case HALLOWEEN:    expect(where, n, SeasonItems.Mask.class, 2); break;
					case EASTER:       expect(where, n, SeasonItems.PaintedEgg.class, 6); break;
					case FRIENDSHIP:   expect(where, n, SeasonItems.Sweet.class, 8); break;
					case KINGS:        expect(where, n, SeasonProps.King.class, 3); break;
					case CARNIVAL:     expect(where, n, SeasonItems.Cornstarch.class, 4);
						Assert.assertTrue(where, n.getOrDefault(SeasonProps.Dancer.class, 0) >= 3); break;
					case INDEPENDENCE: expect(where, n, SeasonProps.Board.class, 2); break;
					case APRIL_FOOLS:  Assert.assertTrue(where, n.getOrDefault(Pasty.class, 0) >= 1); break;
					case SETSUBUN:     expect(where, n, WorldItems.Beans.class, 6); break;
					case EID:          expect(where, n, WorldItems.Cookies.class, 4); break;
					case NOWRUZ:       expect(where, n, WorldItems.Sprouts.class, 2); break;
					case HOLI:         expect(where, n, WorldItems.Powder.class, 4); break;
					case SONGKRAN:     expect(where, n, WorldItems.Water.class, 4); break;
					case MIDSUMMER:    expect(where, n, WorldItems.Flowers.class, 2); break;
					case MATARIKI:     expect(where, n, WorldItems.Kite.class, 2); break;
					case ENKUTATASH:   expect(where, n, WorldItems.Daisies.class, 4); break;
					case MID_AUTUMN:   expect(where, n, WorldItems.Mooncake.class, 4); break;
					case DIWALI:       expect(where, n, WorldItems.Lamp.class, 4); break;
					case DAY_OF_DEAD:  expect(where, n, WorldItems.Petals.class, 4); break;
					case HANUKKAH:     expect(where, n, WorldItems.Top.class, 6); break;
					default:           Assert.assertTrue(where, n.isEmpty() || n.keySet().equals(java.util.Collections.singleton(Pasty.class)));
				}
			}
		}
	}

	private static void expect( String where, Map<Class<?>, Integer> n, Class<?> cls, int count ){
		Assert.assertEquals(where + " " + cls.getSimpleName(), count, (int) n.getOrDefault(cls, 0));
	}

	//how many of each festive thing there are down to a floor, checking that the hero can get to all of them
	private static Map<Class<?>, Integer> walk( int seed, Season s ) throws Exception {
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
		Map<Class<?>, Integer> found = new HashMap<>();
		for (int depth = 1; depth <= FLOORS; depth++){
			Dungeon.depth = depth;
			Dungeon.branch = 0;
			Level level = Dungeon.newLevel();
			Dungeon.switchLevel(level, level.entrance());
			//as the player would leave it and come back
			Dungeon.saveAll();
			Dungeon.loadGame(GamesInProgress.curSlot);
			level = Dungeon.loadLevel(GamesInProgress.curSlot);
			Dungeon.switchLevel(level, Dungeon.hero.pos);
			boolean[] reach = Placement.reachable(level);
			for (Heap h : level.heaps.valueList()) for (Item i : h.items){
				boolean festive = i.getClass().getName().contains(".seasons.");
				if (!festive && !(i instanceof Pasty)) continue;
				if (festive) Assert.assertTrue(s + " " + seed + ": out of reach on floor " + depth + ": " + i, reach[h.pos]);
				found.merge(i.getClass(), i.quantity(), Integer::sum);
			}
			for (Mob m : level.mobs){
				if (!m.getClass().getName().contains(".seasons.")) continue;
				int at = m instanceof SeasonProps.Board ? m.pos + level.width() : m.pos;
				Assert.assertTrue(s + " " + seed + ": out of reach on floor " + depth + ": " + m, reach[at] || QuestNPC.freeNeighbour(level, at) >= 0);
				found.merge(m.getClass(), 1, Integer::sum);
			}
		}
		Assert.assertTrue("" + Headless.reported, Headless.reported.isEmpty());
		return found;
	}
}
