package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.SmithSockets;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * The troll blacksmith takes gems out intact for gold (Jose, Dec 2026): 100 gold a rough gem, 200 a polished one,
 * 400 a flawless one, charged per gem. It is a lasting service: it doesn't need his quest done or any favor, and it
 * spends no favor. Taking a gem out yourself is still free and still drops its grade.
 */
public class GemExtractionTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void newRun() throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
		ForkSettings.set(ForkSettings.Feature.GEMS, true);
		ForkSettings.set(ForkSettings.Feature.RUN_LOG, false);
		Messages.setup(Languages.ENGLISH);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = 4242;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(4242);
		Dungeon.init();
		Dungeon.depth = 1;
		Dungeon.branch = 0;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
		//no quest given, no favor: the service doesn't depend on them
		Blacksmith.Quest.reset();
	}

	//a tier 5 axe has three sockets: a rough ruby, a polished sapphire and a flawless emerald
	private static MeleeWeapon axe(){
		MeleeWeapon w = new Greataxe();
		w.identify();
		Sockets.set(w, new Sockets.Slot(Gem.Kind.RUBY, 1), -1);
		Sockets.set(w, new Sockets.Slot(Gem.Kind.SAPPHIRE, 2), -1);
		Sockets.set(w, new Sockets.Slot(Gem.Kind.EMERALD, 3), -1);
		Assert.assertEquals(3, Sockets.used(w));
		Assert.assertTrue(w.collect());
		return w;
	}

	private static int gemsInBag( Gem.Kind kind, int grade ){
		int n = 0;
		for (Item i : Dungeon.hero.belongings){ //bags inside the backpack too
			if (i instanceof Gem && ((Gem) i).kind() == kind && ((Gem) i).grade == grade) n += i.quantity();
		}
		return n;
	}

	@Test
	public void pricesByGrade(){
		Assert.assertEquals(100, SmithSockets.extractCost(1));
		Assert.assertEquals(200, SmithSockets.extractCost(2));
		Assert.assertEquals(400, SmithSockets.extractCost(3));
		MeleeWeapon w = axe();
		Assert.assertEquals(100, SmithSockets.extractCost(w, 0));
		Assert.assertEquals(200, SmithSockets.extractCost(w, 1));
		Assert.assertEquals(400, SmithSockets.extractCost(w, 2));
		Assert.assertEquals("all three, each at its own price", 700, SmithSockets.extractCost(w, -1));
	}

	@Test
	public void oneGemComesBackIntactAndTheGoldIsTaken(){
		MeleeWeapon w = axe();
		Dungeon.gold = 1000;
		Assert.assertEquals(400, SmithSockets.extract(w, 2));
		Assert.assertEquals(600, Dungeon.gold);
		Assert.assertEquals("flawless stays flawless", 1, gemsInBag(Gem.Kind.EMERALD, 3));
		Assert.assertEquals(0, gemsInBag(Gem.Kind.EMERALD, 2));
		Assert.assertEquals(2, Sockets.used(w));
		Assert.assertEquals(Gem.Kind.RUBY, Sockets.gems(w).get(0).kind);
		Assert.assertEquals(Gem.Kind.SAPPHIRE, Sockets.gems(w).get(1).kind);
	}

	@Test
	public void allGemsAtOnceArePaidPerGem(){
		MeleeWeapon w = axe();
		Dungeon.gold = 750;
		Assert.assertEquals(700, SmithSockets.extract(w, -1));
		Assert.assertEquals(50, Dungeon.gold);
		Assert.assertEquals(0, Sockets.used(w));
		Assert.assertEquals("a rough gem doesn't break", 1, gemsInBag(Gem.Kind.RUBY, 1));
		Assert.assertEquals(1, gemsInBag(Gem.Kind.SAPPHIRE, 2));
		Assert.assertEquals(1, gemsInBag(Gem.Kind.EMERALD, 3));
	}

	@Test
	public void tooPoorChangesNothing(){
		MeleeWeapon w = axe();
		Dungeon.gold = 399;
		Assert.assertEquals(0, SmithSockets.extract(w, 2));
		Assert.assertEquals(0, SmithSockets.extract(w, -1));
		Assert.assertEquals(399, Dungeon.gold);
		Assert.assertEquals(3, Sockets.used(w));
		Assert.assertEquals(0, gemsInBag(Gem.Kind.EMERALD, 3));
		//just enough for the rough one
		Dungeon.gold = 100;
		Assert.assertEquals(100, SmithSockets.extract(w, 0));
		Assert.assertEquals(0, Dungeon.gold);
		Assert.assertEquals(1, gemsInBag(Gem.Kind.RUBY, 1));
	}

	@Test
	public void noQuestNoFavorNeededAndNoFavorSpent(){
		Assert.assertFalse("nothing to offer without socketed gems", SmithSockets.hasGemsToExtract(Dungeon.hero));
		MeleeWeapon w = axe();
		Assert.assertEquals(0, Blacksmith.Quest.favor);
		Assert.assertTrue(SmithSockets.hasGemsToExtract(Dungeon.hero));
		Blacksmith.Quest.favor = 500;
		Dungeon.gold = 200;
		Assert.assertEquals(200, SmithSockets.extract(w, 1));
		Assert.assertEquals("gold pays, favor stays", 500, Blacksmith.Quest.favor);
		ForkSettings.set(ForkSettings.Feature.GEMS, false);
		Assert.assertFalse("no offer when gems are switched off", SmithSockets.hasGemsToExtract(Dungeon.hero));
	}

	@Test
	public void badIndexChangesNothing(){
		MeleeWeapon w = axe();
		Dungeon.gold = 5000;
		Assert.assertEquals(0, SmithSockets.extract(w, 3));
		Assert.assertEquals(0, SmithSockets.extract(null, 0));
		Assert.assertEquals(5000, Dungeon.gold);
		Assert.assertEquals(3, Sockets.used(w));
	}

	@Test
	public void textsInBothLanguages(){
		for (Languages l : new Languages[]{Languages.ENGLISH, Languages.SPANISH}){
			Messages.setup(l);
			String b = Messages.get(SmithSockets.class, "extract", 100, 200, 400);
			Assert.assertTrue(l + ": " + b, b.contains("100") && b.contains("200") && b.contains("400"));
			Assert.assertFalse(l + ": " + b, b.startsWith("!!!"));
			Assert.assertFalse(Messages.get(SmithSockets.class, "talk_gems").startsWith("!!!"));
		}
		Messages.setup(Languages.ENGLISH);
	}
}
