package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.Animal;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.Blessings;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternItems;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternProps;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.Nian;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.NianDen;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.PaperLantern;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.RedLanterns;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.Spirit;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Season;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonItems;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Skins;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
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

import java.lang.reflect.Method;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.Set;

/**
 * Lantern Night (fork/lantern): when it opens and which year it is, that every run has its twelve animals, red lanterns,
 * hearths, envelopes and what makes the hero strong enough within reach, and that each new mechanic does what its
 * text says: the dark and the paper lantern, red light, blessings, cooking, the animal companion, the year's rule and Nian.
 */
public class LanternNightTest extends Check {

	private static final String[] KEPT = { "lantern_spirits", "lantern_wins", "lantern_nights" };
	private static final int RUNS = 10;
	private GregorianCalendar before;

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	@Before
	public void clean(){
		before = Season.today;
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
		ForkSettings.set(ForkSettings.Feature.RUN_LOG, false);
		ForkSettings.set(ForkSettings.Feature.CUTSCENES, false);
		forget();
	}

	@After
	public void forget(){
		for (String key : KEPT) GameSettings.put(key, 0);
		for (HeroClass c : HeroClass.values()) Skins.wear(c, null);
		LanternNight.picked = LanternNight.NOT;
		Workshop.picked = Workshop.NOT;
		Season.choose(null);
		Season.today = before;
	}

	private static void run( long seed, GregorianCalendar day ) throws Exception {
		//no screen: the room checks before may have left one, and floors made with it would draw on it
		Arena.field(com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class, "scene").set(null, null);
		Season.today = day;
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.values()[(int)(seed % HeroClass.values().length)];
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		LanternNight.picked = LanternNight.EXPEDITION;
		Dungeon.init();
	}

	private static GregorianCalendar day( int y, int m, int d ){
		return new GregorianCalendar(y, m - 1, d, 12, 0);
	}

	//--- when, and which year ---

	@Test
	public void openDuringTheFestivalOrOnceEarned(){
		Season.today = day(2027, 5, 10);
		Assert.assertFalse("in May, with nothing beaten", LanternNight.open());
		Season.today = day(2027, 2, 1);
		Assert.assertFalse("the day before", LanternNight.open());
		Season.today = day(2027, 2, 2);
		Assert.assertTrue("four days before New Year, February 6", LanternNight.open());
		Season.today = day(2027, 2, 20);
		Assert.assertTrue("the Lantern Festival", LanternNight.open());
		Season.today = day(2027, 2, 21);
		Assert.assertFalse("the day after the Lantern Festival", LanternNight.open());
		Season.today = day(2028, 1, 22);
		Assert.assertTrue("2028: New Year on January 26", LanternNight.open());
		Season.today = day(2027, 5, 10);
		GameSettings.put("lantern_wins", 1);
		Assert.assertTrue("whoever drove Nian off", LanternNight.open());
		GameSettings.put("lantern_wins", 0);
		Season.choose(Season.LUNAR);
		Assert.assertTrue("Lunar New Year kept on all year", LanternNight.open());
	}

	@Test
	public void theClosedButtonSaysWhenItOpens(){
		Season.today = day(2027, 5, 10);
		String dates = LanternNight.windowDates();
		text(dates);
		Assert.assertTrue("next window after May 2027 is in 2028: " + dates, dates.contains("22") && dates.contains("9"));
		Season.today = day(2026, 12, 28);
		dates = LanternNight.windowDates();
		Assert.assertTrue("from December 2026, the next one is February 2 to 20: " + dates, dates.contains("2") && dates.contains("20"));
		text(Messages.get(LanternNight.class, "shut", dates));
	}

	@Test
	public void eachYearHasItsAnimal(){
		Assert.assertEquals(Animal.GOAT, Animal.ofLunarYear(2027));
		Assert.assertEquals(Animal.MONKEY, Animal.ofLunarYear(2028));
		Assert.assertEquals(Animal.HORSE, Animal.ofLunarYear(2026));
		Assert.assertEquals("before New Year it is still the old year", Animal.HORSE, LanternNight.animalOf(day(2027, 2, 5)));
		Assert.assertEquals(Animal.GOAT, LanternNight.animalOf(day(2027, 2, 6)));
		Assert.assertEquals(Animal.HORSE, Animal.GOAT.previous());
	}

	@Test
	public void aRunKeepsTheYearItStartedIn() throws Exception {
		run(4000, day(2027, 2, 3));
		Assert.assertEquals("the festival's first days count for the year that is coming", Animal.GOAT, LanternNight.year());
		Season.today = day(2028, 1, 30);
		Assert.assertEquals("a run doesn't change its year halfway", Animal.GOAT, LanternNight.year());
		Assert.assertEquals(LanternNight.BRANCH, Dungeon.branch);
	}

	//--- what every run has ---

	@Test
	public void nothingIsMissing() throws Exception {
		for (int seed = 4100; seed < 4100 + RUNS; seed++){
			run(seed, day(2027, 2, 6));
			Set<Animal> animals = new HashSet<>();
			int upgrades = 0, strength = 0;
			for (int floor = 1; floor <= LanternNight.FLOORS; floor++){
				String where = "seed " + seed + ", floor " + floor;
				Dungeon.branch = LanternNight.BRANCH;
				Dungeon.depth = floor * 2;
				Level level = Dungeon.level = Dungeon.newLevel();
				Dungeon.hero.pos = level.entrance();
				boolean[] reach = Placement.reachable(level);
				int hearths = 0, envelopes = 0, oil = 0;
				for (Mob m : level.mobs){
					boolean near = false;
					for (int n : com.watabou.utils.PathFinder.NEIGHBOURS9) near |= reach[m.pos + n];
					boolean needed = m instanceof LanternProps.CagedSpirit || m instanceof LanternProps.Hearth;
					Assert.assertTrue(m.getClass().getSimpleName() + " is out of reach, " + where, near || !needed || floor == LanternNight.FLOORS);
					if (m instanceof LanternProps.CagedSpirit){
						Assert.assertTrue("the same animal twice, " + where, animals.add(((LanternProps.CagedSpirit) m).animal));
						Assert.assertEquals("only the year's own is held by Nian, " + where,
								((LanternProps.CagedSpirit) m).animal == LanternNight.year(), ((LanternProps.CagedSpirit) m).held);
					}
					if (m instanceof LanternProps.Hearth) hearths++;
				}
				Assert.assertTrue("no hearth, " + where, hearths >= 1);
				for (Heap h : level.heaps.valueList()) for (Item i : h.items){
					if (i instanceof ScrollOfUpgrade) upgrades += i.quantity();
					if (i instanceof PotionOfStrength) strength += i.quantity();
					if (i instanceof LanternItems.RedEnvelope) envelopes += i.quantity();
					if (i instanceof LanternItems.LampOil) oil += i.quantity();
				}
				Assert.assertTrue("envelopes " + envelopes + ", " + where, envelopes >= 1);
				Assert.assertTrue("lamp oil " + oil + ", " + where, oil >= 2);
				if (floor < LanternNight.FLOORS){
					Assert.assertEquals("red lanterns, " + where, 6, countLanterns(level));
					Assert.assertTrue("no light by the stairs, " + where, RedLanterns.lightAt(level, level.entrance())
							|| nearLit(level, level.entrance(), 6));
				}
			}
			Assert.assertEquals("animals, seed " + seed, 12, animals.size());
			Assert.assertTrue("only " + upgrades + " upgrades, seed " + seed, upgrades >= 7);
			Assert.assertTrue("only " + strength + " strength, seed " + seed, strength >= 4);
		}
	}

	private static int countLanterns( Level level ){
		com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob b = level.blobs.get(RedLanterns.class);
		int n = 0;
		if (b != null) for (int v : b.cur) if (v > 0) n++;
		return n;
	}

	private static boolean nearLit( Level level, int cell, int far ){
		for (int c = 0; c < level.length(); c++) if (RedLanterns.litAt(level, c) && level.distance(c, cell) <= far) return true;
		return false;
	}

	//--- the mechanics, in an empty room ---

	private static void room( HeroClass cls ) throws Exception {
		Season.today = day(2027, 2, 6);
		Arena.open(cls, 4, 1);
		Dungeon.branch = LanternNight.BRANCH;
		ForkQuests.set("lantern_year", Animal.GOAT.ordinal() + 1);
	}

	@Test
	public void theDarkAndThePaperLantern() throws Exception {
		room(HeroClass.WARRIOR);
		Assert.assertEquals("no lantern: 2 cells", LanternNight.DARK, LanternNight.sight(Arena.hero));
		PaperLantern l = new PaperLantern();
		l.collect(Arena.hero.belongings.backpack);
		Assert.assertEquals("lantern lit: 4 cells", LanternNight.LANTERN, LanternNight.sight(Arena.hero));
		Blessings.grant(Arena.hero, Blessings.Kind.WARM_LIGHT);
		Assert.assertEquals("warm light: one more", LanternNight.LANTERN + 1, LanternNight.sight(Arena.hero));
		l.lit = false;
		Assert.assertEquals(LanternNight.DARK, LanternNight.sight(Arena.hero));
		RedLanterns.put(Arena.level, Arena.at(2, 0), true);
		Assert.assertTrue("next to a lit red lantern you see", LanternNight.sight(Arena.hero) >= LanternNight.LANTERN);
		//it burns oil only while lit, and the Rabbit's year halves it
		l.lit = true;
		float oil = l.oil;
		Buff.affect(Arena.hero, PaperLantern.Flame.class);
		Arena.hero.spend(1f);
		Arena.untilHero(null);
		Assert.assertTrue("it burns oil", l.oil < oil);
		Assert.assertEquals(1f, PaperLantern.rate(Arena.hero), 0.001f);
		ForkQuests.set("lantern_year", Animal.RABBIT.ordinal() + 1);
		Assert.assertEquals(0.5f, PaperLantern.rate(Arena.hero), 0.001f);
	}

	@Test
	public void aRedLanternLightsWhenYouBringTheFlame() throws Exception {
		room(HeroClass.MAGE);
		new PaperLantern().collect(Arena.hero.belongings.backpack);
		int cell = Arena.at(1, 0);
		RedLanterns.put(Arena.level, cell, false);
		Assert.assertFalse(RedLanterns.litAt(Arena.level, cell));
		Arena.level.blobs.get(RedLanterns.class).act();
		Assert.assertTrue("the hero is next to it with the lantern burning", RedLanterns.litAt(Arena.level, cell));
		Assert.assertEquals(1, RedLanterns.lit(Arena.level));
	}

	@Test
	public void blessingsStayAndDoWhatTheySay() throws Exception {
		room(HeroClass.ROGUE);
		int ht = Arena.hero.HT;
		Blessings.grant(Arena.hero, Blessings.Kind.LONG_LIFE);
		Assert.assertEquals("long life", ht + 10, Arena.hero.HT);
		Blessings.grant(Arena.hero, Blessings.Kind.IRON_SKIN);
		Assert.assertEquals(0.9f, Blessings.damageMulti(Arena.hero, null), 0.001f);
		Blessings.grant(Arena.hero, Blessings.Kind.IRON_SKIN);
		Assert.assertEquals("twice", 0.81f, Blessings.damageMulti(Arena.hero, null), 0.001f);
		Mob rat = Arena.put(new LanternMobs.Dumpling(), Arena.at(1, 0));
		Blessings.grant(Arena.hero, Blessings.Kind.STRONG_ARM);
		Assert.assertEquals(1.1f, Blessings.damageMulti(rat, Arena.hero), 0.001f);
		Dungeon.branch = 0;
		Assert.assertEquals("only on Lantern Night", 1f, Blessings.damageMulti(Arena.hero, null), 0.001f);
	}

	@Test
	public void theHearthCooksAndDishesWork() throws Exception {
		room(HeroClass.HUNTRESS);
		new LanternItems.Flour().collect(Arena.hero.belongings.backpack);
		LanternItems.Filling greens = new LanternItems.Filling().kind(LanternItems.Filling.Kind.GREENS);
		greens.collect(Arena.hero.belongings.backpack);
		Assert.assertTrue(LanternItems.cook(Arena.hero, greens));
		Assert.assertNull("the flour is used", Arena.hero.belongings.getItem(LanternItems.Flour.class));
		LanternItems.Dish dish = Arena.hero.belongings.getItem(LanternItems.Dish.class);
		Assert.assertNotNull(dish);
		Arena.hero.HP = 1;
		Arena.hero.ready = true;
		dish.execute(Arena.hero, LanternItems.Dish.AC_EAT);
		//the Goat's year doubles it: 60% of the health
		Assert.assertTrue("healed " + Arena.hero.HP + " of " + Arena.hero.HT, Arena.hero.HP >= 1 + Math.round(Arena.hero.HT * 0.6f) - 1);
		Assert.assertFalse("nothing to cook without flour", LanternItems.cook(Arena.hero, new LanternItems.Filling()));
	}

	@Test
	public void anAnimalWalksWithYouOneAtATime() throws Exception {
		room(HeroClass.WARRIOR);
		LanternProps.CagedSpirit rat = Arena.put(new LanternProps.CagedSpirit(), Arena.at(2, 0));
		rat.animal = Animal.RAT;
		LanternProps.CagedSpirit ox = Arena.put(new LanternProps.CagedSpirit(), Arena.at(-2, 0));
		ox.animal = Animal.OX;
		rat.open(true);
		Spirit s = Spirit.with(Arena.hero);
		Assert.assertNotNull("the rat walks with you", s);
		Assert.assertEquals(Animal.RAT, s.animal);
		Assert.assertTrue(LanternNight.freed(Animal.RAT));
		Assert.assertEquals(1, LanternNight.spirits());
		ox.open(true);
		//the ox asks to take its place: the window is on the screen; one walks with you either way
		int spirits = 0;
		for (Mob m : Arena.level.mobs) if (m instanceof Spirit) spirits++;
		Assert.assertEquals("one at a time", 1, spirits);
		Assert.assertEquals(2, LanternNight.spirits());
	}

	@Test
	public void theLionDancerAndTheRobe(){
		Skins.wear(HeroClass.WARRIOR, Skins.Skin.LION_DANCER);
		Assert.assertNull(Skins.worn(HeroClass.WARRIOR));
		GameSettings.put("lantern_spirits", 0x7FF);
		Assert.assertNull("eleven is not twelve", Skins.worn(HeroClass.WARRIOR));
		GameSettings.put("lantern_spirits", 0xFFF);
		Assert.assertEquals(Skins.Skin.LION_DANCER, Skins.worn(HeroClass.WARRIOR));
		Skins.wear(HeroClass.MAGE, Skins.Skin.NEW_YEAR);
		Assert.assertNull(Skins.worn(HeroClass.MAGE));
		GameSettings.put("lantern_wins", 1);
		Assert.assertEquals(Skins.Skin.NEW_YEAR, Skins.worn(HeroClass.MAGE));
	}

	//--- Nian ---

	@Test
	public void niansHideAndWhatFrightensIt() throws Exception {
		room(HeroClass.WARRIOR);
		Nian nian = Arena.put(new Nian(), Arena.at(2, 0));
		int hp = nian.HP;
		nian.damage(20, Arena.hero);
		Assert.assertEquals("its hide takes half", hp - 10, nian.HP);
		LanternNight.bang(nian.pos);
		Assert.assertTrue("a firecracker close by frightens it", nian.afraid());
		hp = nian.HP;
		nian.damage(20, Arena.hero);
		Assert.assertEquals("afraid, it takes half again", hp - 30, nian.HP);
		Buff.detach(nian, LanternMobs.Afraid.class);
		Buff.affect(nian, Burning.class).reignite(nian, 3f);
		Assert.assertTrue("fire frightens it", nian.afraid());
		Buff.detach(nian, Burning.class);
		Assert.assertFalse(nian.afraid());
		//firecrackers thrown in the event reach it through their noise
		new SeasonItems.Firecrackers().collect(Arena.hero.belongings.backpack);
	}

	@Test
	public void nianRoarsOutTheLanternsAndCallsItsCubs() throws Exception {
		room(HeroClass.WARRIOR);
		RedLanterns.put(Arena.level, Arena.at(-4, -4), true);
		RedLanterns.put(Arena.level, Arena.at(4, 4), true);
		Nian nian = Arena.hunting(new Nian(), Arena.at(3, 0));
		nian.HP = nian.HT * 2 / 3;
		Arena.hero.spend(1f);
		Arena.untilHero(null);
		Assert.assertEquals("every red lantern goes out", 0, RedLanterns.lit(Arena.level));
		int cubs = 0;
		for (Mob m : Arena.level.mobs) if (m instanceof LanternMobs.Cub) cubs++;
		Assert.assertEquals("two cubs", 2, cubs);
	}

	@Test
	public void drivingNianOffCountsAndFreesTheYearsAnimal() throws Exception {
		run(4200, day(2027, 2, 6));
		Dungeon.branch = LanternNight.BRANCH;
		Dungeon.depth = 10;
		Level level = Dungeon.level = Dungeon.newLevel();
		Assert.assertTrue(level instanceof NianDen);
		Method won = NianDen.class.getDeclaredMethod("won");
		won.setAccessible(true);
		Dungeon.hero.pos = level.entrance();
		won.invoke(level);
		Assert.assertEquals(1, LanternNight.wins());
		Assert.assertTrue("the Goat is free", LanternNight.freed(Animal.GOAT));
		Assert.assertTrue(Skins.Skin.NEW_YEAR.unlocked());
		Assert.assertEquals("Nian Night is not counted", 0, LanternNight.nights());
	}

	//--- texts put together while playing, and the scenes ---

	@Test
	public void lines(){
		for (int i = 1; i <= LanternNight.FLOORS; i++) text(Messages.get(LanternNight.class, "floor" + i));
		for (Animal a : Animal.values()) for (String t : new String[]{ a.title(), a.power(), a.rule() }) text(t);
		for (Blessings.Kind k : Blessings.Kind.values()){ text(k.title()); text(k.desc()); }
		for (LanternItems.Filling.Kind k : LanternItems.Filling.Kind.values()){
			LanternItems.Filling f = new LanternItems.Filling().kind(k);
			text(f.name()); text(f.desc());
			LanternItems.Dish d = new LanternItems.Dish().kind(LanternItems.Dish.of(k));
			text(d.name()); text(d.desc());
		}
		for (Skins.Skin s : new Skins.Skin[]{ Skins.Skin.LION_DANCER, Skins.Skin.NEW_YEAR }) for (String t : new String[]{ s.title(), s.desc(), s.goal() }) text(t);
		for (StoryScene s : new StoryScene[]{ StoryScene.LANTERN_OPENING, StoryScene.LANTERN_KITCHEN, StoryScene.LANTERN_GATES, StoryScene.LANTERN_ENDING }){
			text(s.title()); text(s.about());
		}
	}

	/** Spanish says "al Buey" and "del Mono", never "a el" or "de el", wherever an animal's name goes into a text. */
	@Test
	public void spanishJoinsTheArticle() throws Exception {
		com.shatteredpixel.shatteredpixeldungeon.messages.Languages before = Messages.lang();
		try {
			Messages.setup(com.shatteredpixel.shatteredpixeldungeon.messages.Languages.matchCode("es"));
			Method rule = LanternNight.class.getDeclaredMethod("yearRule", Animal.class);
			rule.setAccessible(true);
			Method txt = LanternProps.CagedSpirit.class.getDeclaredMethod("txt", String.class, Object[].class);
			txt.setAccessible(true);
			Class<?> scenes = com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.LanternScene.class;
			java.lang.reflect.Constructor<?> make = Class.forName(scenes.getName() + "$Lines").getDeclaredConstructor();
			make.setAccessible(true);
			Object lines = make.newInstance();
			Method say = lines.getClass().getDeclaredMethod("txt", String.class, Object[].class);
			say.setAccessible(true);
			for (Animal a : Animal.values()){
				LanternProps.CagedSpirit s = new LanternProps.CagedSpirit();
				s.animal = a;
				joined((String) rule.invoke(null, a));
				joined(s.name());
				for (String key : CAGED) joined((String) txt.invoke(s, key, new Object[]{ a.title(), 1, 12 }));
				for (String key : SCENES)
					joined((String) say.invoke(lines, key, new Object[]{ a.title(), a.title() }));
			}
			Assert.assertEquals("el farol del Buey", Animal.join("el farol de el Buey"));
			Assert.assertEquals("para el Mono", Animal.join("para el Mono"));
		} finally {
			Messages.setup(before);
		}
	}

	//the texts that put an animal's name after "a" or "de", each filled in by code that goes through Animal.join
	private static final String[] CAGED = { "freed", "again" }, SCENES = { "o_lin_5", "g_dark", "g_old", "g_old_missing", "e_hand", "e_lin_2" };

	/** A new Spanish line of the event that says "a %s" or "de %s" has to join the list above, or it would say "a el Buey". */
	@Test
	public void noOtherLineNeedsJoining() throws Exception {
		Set<String> known = new HashSet<>();
		known.add("fork.lantern.lanternnight.year_rule");
		known.add("fork.lantern.lanternprops$cagedspirit.name");
		for (String key : CAGED) known.add("fork.lantern.lanternprops$cagedspirit." + key);
		for (String key : SCENES) known.add("fork.cutscene.lanternscene." + key);
		java.util.Properties es = new java.util.Properties();
		try (java.io.Reader in = new java.io.InputStreamReader(new java.io.FileInputStream("messages/custom/custom_es.properties"), "UTF-8")){
			es.load(in);
		}
		int seen = 0;
		for (String key : es.stringPropertyNames()){
			if (!key.startsWith("fork.lantern.") && !key.startsWith("fork.cutscene.lanternscene.")) continue;
			seen++;
			String t = es.getProperty(key);
			Assert.assertFalse(key + ": " + t, t.matches("(?s).*\\b([Aa]|[Dd]e) el .*"));
			if (t.matches("(?s).*\\b([Aa]|[Dd]e) _?%(\\d\\$)?s.*")) Assert.assertTrue(key + " needs Animal.join, and a place in the list: " + t, known.contains(key));
		}
		Assert.assertTrue("only " + seen + " texts read", seen > 200);
	}

	private static void joined( String t ){
		text(t);
		Assert.assertFalse(t, t.matches("(?s).*\\b([Aa]|[Dd]e) el .*"));
	}

	/** The loading screens show the lantern street, not SPD's regions, before the run and between its floors. */
	@Test
	public void itsOwnLoadingPicture() throws Exception {
		Dungeon.hero = null;
		LanternNight.picked = LanternNight.EXPEDITION;
		String art = com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks.loadingArt();
		Assert.assertNotNull("starting", art);
		Assert.assertTrue(art, new java.io.File(art).exists());
		run(4400, day(2027, 2, 6));
		Assert.assertEquals("between floors", art, com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks.loadingArt());
		Dungeon.depth = 2 * LanternNight.YARD;
		String later = com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks.loadingArt();
		Assert.assertNotEquals("another one further down", art, later);
		Assert.assertTrue(later, new java.io.File(later).exists());
		Dungeon.branch = 0;
		Assert.assertNull("only there", com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks.loadingArt());
	}

	/** The four scenes can be made for every hero, and every line they say is there in both languages. */
	@Test
	public void scenes() throws Exception {
		run(4300, day(2027, 2, 6));
		Method script = StoryScene.class.getDeclaredMethod("script");
		script.setAccessible(true);
		for (StoryScene s : new StoryScene[]{ StoryScene.LANTERN_OPENING, StoryScene.LANTERN_KITCHEN, StoryScene.LANTERN_GATES, StoryScene.LANTERN_ENDING }){
			Assert.assertNotNull(s + " has no script", script.invoke(s));
		}
		Class<?> texts = com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.LanternScene.class;
		for (String key : new String[]{ "lin", "nian", "o_intro", "o_lin_1", "o_wind", "o_breath", "o_lin_2", "o_lin_3", "o_lin_4",
				"o_lin_5", "k_intro", "k_table", "k_lin", "k_hearth", "g_intro", "g_dark", "g_old", "g_old_missing", "e_intro",
				"e_flees", "e_hand", "e_lin_1", "e_lin_2", "e_lin_night" }){
			text(Messages.get(texts, key, "x", "y"));
		}
	}

	private static void text( String t ){
		Assert.assertFalse("no text: " + t, t == null || t.isEmpty() || t.contains(Messages.NO_TEXT_FOUND));
	}
}
