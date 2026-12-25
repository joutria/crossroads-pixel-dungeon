package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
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
public class ItemLinksTest {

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
}
