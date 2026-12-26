package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.Books;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.BorrowedSpells;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.SpellBook;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.DwarfVault;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletVoice;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.CupOfSuffering;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.BrokenShackle;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Prisoner;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.ElderEyes;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyesOfElder;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.GoldPlatedStatue;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandOfElder;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandOfMidas;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.MidasSet;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.IlsaCompass;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Bundle;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Arrays;

/** Items that join (v2.3 and after): the links between items, what they cost, and that they save and load. */
public class ItemLinksTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void newRun() throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = 1000;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(1000);
		Dungeon.init();
	}

	private static <T extends Item> T carry( T item ){
		item.identify();
		Dungeon.hero.belongings.backpack.items.add(item);
		return item;
	}

	private static <T extends Item> T reload( T item ) throws Exception {
		Bundle b = new Bundle();
		item.storeInBundle(b);
		@SuppressWarnings("unchecked")
		T loaded = (T) item.getClass().getDeclaredConstructor().newInstance();
		loaded.restoreFromBundle(b);
		return loaded;
	}

	//1: two pieces link the set; the hand's gold goes into the statue, which is spent before the purse
	@Test
	public void midasSetLinksAndSpendsTheStatueFirst() throws Exception {
		Hero hero = Dungeon.hero;
		carry(new HandOfMidas());
		Assert.assertFalse("one piece alone is linked", MidasSet.linked(hero));
		GoldPlatedStatue statue = carry(new GoldPlatedStatue());
		Assert.assertTrue("hand and statue are not linked", MidasSet.linked(hero));

		Dungeon.gold = 10;
		MidasSet.handGold(hero, 50);
		Assert.assertEquals("the hand's gold went to the purse", 10, Dungeon.gold);
		Assert.assertEquals("the hand's gold is not in the statue", 50, statue.hoard());
		Assert.assertEquals(60, MidasSet.wealth(hero));

		Assert.assertTrue(MidasSet.pay(hero, 55));
		Assert.assertEquals("the statue's gold was not spent first", 0, statue.hoard());
		Assert.assertEquals(5, Dungeon.gold);
		Assert.assertFalse("paid more than there is", MidasSet.pay(hero, 6));
		Assert.assertEquals("a refused payment took gold", 5, Dungeon.gold);

		statue.cursed = true;
		Assert.assertFalse("a cursed piece still links", MidasSet.linked(hero));
	}

	@Test
	public void statueGoldSavesAndOldStatuesLoad() throws Exception {
		Hero hero = Dungeon.hero;
		carry(new HandOfMidas());
		GoldPlatedStatue statue = carry(new GoldPlatedStatue());
		MidasSet.handGold(hero, 30);
		Assert.assertEquals("the statue forgot its gold", 30, reload(statue).hoard());
		Assert.assertEquals("a statue saved before v2.3 holds gold", 0, reload(new GoldPlatedStatue()).hoard());
	}

	@Test
	public void foodTurnsToGold(){
		Food food = new Food();
		food.quantity(2);
		Gold gold = MidasSet.foodToGold(food);
		Assert.assertTrue("food turned into too little gold", gold.quantity() >= 10);
	}

	//2: the hand and the eyes work as one only when both are carried
	@Test
	public void theElderIsWholeWithBoth(){
		Hero hero = Dungeon.hero;
		carry(new HandOfElder());
		Assert.assertFalse("the hand alone is the whole Elder", ElderEyes.whole(hero));
		carry(new EyesOfElder());
		Assert.assertTrue("hand and eyes are not the whole Elder", ElderEyes.whole(hero));
	}

	//3: the compass saves, and a floor counts as finished only once almost all of it is known
	@Test
	public void ilsaCompassCountsFinishedFloors() throws Exception {
		Dungeon.level = Dungeon.newLevel();
		Level level = Dungeon.level;
		Assert.assertTrue("a new floor already counts as finished", IlsaCompass.explored(level) < IlsaCompass.FINISHED);
		Arrays.fill(level.visited, true);
		Assert.assertTrue("a floor seen whole doesn't count as finished", IlsaCompass.explored(level) >= IlsaCompass.FINISHED);

		Assert.assertFalse(IlsaCompass.carried(Dungeon.hero));
		carry(new IlsaCompass());
		Assert.assertTrue(IlsaCompass.carried(Dungeon.hero));
		Assert.assertNotNull("the compass doesn't load", reload(new IlsaCompass()));
	}

	//4: a relic laid to rest gives a little max health, up to the cap
	@Test
	public void relicsLaidToRest(){
		Hero hero = Dungeon.hero;
		Relic relics = carry(new Relic());
		relics.quantity(SisterAsh.MAX_HEALTH_FROM_REST + 2);
		int boost = hero.HTBoost;
		SisterAsh.restOne(hero);
		Assert.assertEquals("no relic was taken", SisterAsh.MAX_HEALTH_FROM_REST + 1, Relic.carried(hero));
		Assert.assertEquals("no max health", boost + 1, hero.HTBoost);
		Assert.assertEquals(1, SisterAsh.rested());
		for (int i = 0; i < SisterAsh.MAX_HEALTH_FROM_REST + 1; i++) SisterAsh.restOne(hero);
		Assert.assertEquals("more max health than the cap", boost + SisterAsh.MAX_HEALTH_FROM_REST, hero.HTBoost);
		Assert.assertEquals("not every relic was counted", SisterAsh.MAX_HEALTH_FROM_REST + 2, SisterAsh.rested());
	}

	//6: the cup's blood pays the chalice's upgrade, and the chalice stays on for good, also after loading
	@Test
	public void cupPoursIntoTheChalice() throws Exception {
		Hero hero = Dungeon.hero;
		hero.HT = hero.HP = 200;
		CupOfSuffering cup = new CupOfSuffering();
		cup.identify();
		ChaliceOfBlood chalice = new ChaliceOfBlood();
		chalice.identify();
		hero.belongings.artifact = cup;
		hero.belongings.misc = chalice;
		cup.charge(hero, 50f);
		Assert.assertTrue("the cup didn't pour", cup.pour(hero));
		Assert.assertEquals("the chalice didn't level", 1, chalice.level());
		Assert.assertEquals("the hero paid with health although the cup had the blood", 200, hero.HP);
		Assert.assertTrue("the chalice isn't bound", CupOfSuffering.bound(chalice));
		Assert.assertTrue("the bound chalice comes off", CupOfSuffering.staysOn(hero, chalice));
		Assert.assertTrue("the bond is lost on loading", CupOfSuffering.bound(reload(chalice)));
		Assert.assertFalse("a new chalice is bound", CupOfSuffering.bound(new ChaliceOfBlood()));
		Bundle b = new Bundle();
		cup.storeInBundle(b);
		Assert.assertTrue("the cup forgot it was poured", b.getBoolean("poured"));
	}

	//7: the shackle forges into the chains: friends are pulled for free, the hero isn't dragged any more
	@Test
	public void shackleForgesIntoTheChains() throws Exception {
		EtherealChains chains = carry(new EtherealChains());
		carry(new BrokenShackle()).forge(Dungeon.hero);
		Assert.assertTrue("the shackle isn't in the chains", BrokenShackle.shackled(chains));
		Assert.assertNull("the shackle is still in the backpack", Dungeon.hero.belongings.getItem(BrokenShackle.class));
		Assert.assertTrue("the shackle is lost on loading", BrokenShackle.shackled(reload(chains)));
		Assert.assertEquals("a friend still costs charge", 0, BrokenShackle.pullCost(chains, new Prisoner.Ally(), 3));
		Assert.assertEquals("an enemy is pulled for free", 3, BrokenShackle.pullCost(chains, new Rat(), 3));
		Assert.assertTrue("the chains still drag the hero", BrokenShackle.holdsHeroBack(chains));
		Assert.assertFalse("plain chains hold the hero back", BrokenShackle.holdsHeroBack(new EtherealChains()));
	}

	//8: the hourglass turns the sky to dusk by day and to dawn by night, and the run keeps the new hour
	@Test
	public void hourglassTurnsTheSky(){
		Statistics.duration = 100;
		Assert.assertEquals(DayNight.Phase.DAY, DayNight.phase());
		DayNight.turnSky(Dungeon.hero);
		Assert.assertNotEquals("dusk didn't fall", DayNight.Phase.DAY, DayNight.phase());
		DayNight.turnSky(Dungeon.hero);
		Assert.assertEquals("dawn didn't break", DayNight.Phase.DAY, DayNight.phase());
		Statistics.duration += 10;
		Assert.assertEquals("the new hour didn't last", DayNight.Phase.DAY, DayNight.phase());
	}

	//9: a spellbook fed to the unstable spellbook is used up, its spell is kept, and it can come out instead of a scroll
	@Test
	public void spellbookStealsSpells() throws Exception {
		Hero hero = Dungeon.hero;
		UnstableSpellbook book = new UnstableSpellbook();
		book.identify();
		Books.OfFire fire = carry(new Books.OfFire());
		Assert.assertFalse("a spellbook can be fed with no unstable spellbook worn", BorrowedSpells.canFeed(hero, fire));
		hero.belongings.artifact = book;
		Assert.assertTrue(BorrowedSpells.canFeed(hero, fire));
		Assert.assertTrue(BorrowedSpells.feed(hero, fire));
		Assert.assertNull("the fed spellbook wasn't used up", hero.belongings.getItem(Books.OfFire.class));
		Assert.assertFalse("the same kind can be fed twice", BorrowedSpells.canFeed(hero, new Books.OfFire()));
		Assert.assertEquals(0.1f, BorrowedSpells.chance(book), 0.001f);
		Assert.assertEquals("the stolen spell is lost on loading", 1, BorrowedSpells.stolen(reload(book)).size());
		Assert.assertTrue("an unstable spellbook saved before v2.3.2 has stolen spells", BorrowedSpells.stolen(reload(new UnstableSpellbook())).isEmpty());

		boolean cast = false;
		for (int i = 0; i < 300 && !cast; i++) cast = BorrowedSpells.castStolen(book, hero);
		Assert.assertTrue("a stolen spell never came out", cast);
		SpellBook.Rest rest = hero.buff(SpellBook.Rest.class);
		Assert.assertNotNull("no rest after a stolen spell", rest);
		Assert.assertTrue("the rest after a stolen spell isn't longer", rest.cooldown() > SpellBook.COOLDOWN);
	}

	//10: the dwarves' vault holds a good ring, and the exile remembers how far it still walks with you
	@Test
	public void dwarfVaultAndExile() throws Exception {
		Item treasure = DwarfVault.treasure();
		Assert.assertFalse("the vault's treasure is cursed", treasure.cursed);
		Assert.assertEquals("the vault's treasure isn't +2", 2, treasure.level());
		DwarfVault.Exile exile = new DwarfVault.Exile();
		Assert.assertEquals(DwarfVault.FLOORS, exile.floorsLeft());
		Bundle b = new Bundle();
		exile.storeInBundle(b);
		DwarfVault.Exile loaded = new DwarfVault.Exile();
		loaded.restoreFromBundle(b);
		Assert.assertEquals("the exile forgot how far it walks", DwarfVault.FLOORS, loaded.floorsLeft());
	}

	//11: each two glimpses bring the Amulet's voice one floor nearer, up to its limit
	@Test
	public void glimpsesBringTheVoiceNearer(){
		Assert.assertEquals(0, AmuletVoice.nearer());
		AmuletVoice.drawNearer();
		Assert.assertEquals("one glimpse already moved the voice", 0, AmuletVoice.nearer());
		AmuletVoice.drawNearer();
		Assert.assertEquals(1, AmuletVoice.nearer());
		for (int i = 0; i < 40; i++) AmuletVoice.drawNearer();
		Assert.assertEquals("the voice came nearer than its limit", AmuletVoice.MAX_NEARER, AmuletVoice.nearer());
	}
}
