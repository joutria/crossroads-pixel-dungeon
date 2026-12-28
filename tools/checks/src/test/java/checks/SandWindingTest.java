package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Hours;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.MinuteHand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * The Time Shifter winds the Minute Hand with sand whenever he has enough: no level to wait for (up to v2.7.29 it was
 * once every 8 levels, and most runs got 0 by floor 5 and 2 by floor 20), and each winding costs 4 more than the last.
 */
public class SandWindingTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void newRun() throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.TIME_SHIFTER;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = 1000;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(1000);
		Dungeon.init();
		Dungeon.depth = 1;
		Dungeon.branch = 0;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
	}

	private static Hours hours(){
		return Hours.of(Dungeon.hero);
	}

	private static MinuteHand hand(){
		MinuteHand hand = Dungeon.hero.belongings.getItem(MinuteHand.class);
		Assert.assertNotNull("the Time Shifter has no Minute Hand to test with", hand);
		return hand;
	}

	//a level 1 hero can wind as many times as his sand pays for, at 8, 12, 16, 20 and 24 sand
	@Test
	public void noLevelToWaitFor(){
		Hero hero = Dungeon.hero;
		Assert.assertEquals("the run doesn't start at level 1", 1, hero.lvl);
		Hours h = hours();
		int start = hand().level();
		int[] costs = {8, 12, 16, 20, 24};
		for (int i = 0; i < costs.length; i++){
			Assert.assertEquals("winding " + (i + 1) + " has the wrong price", costs[i], h.windingCost());
			h.addSand(costs[i] - 1);
			Assert.assertFalse("winding " + (i + 1) + " is possible with one grain short", h.canWind());
			h.addSand(1);
			Assert.assertTrue("winding " + (i + 1) + " waits for something other than sand", h.canWind());
			h.wind();
			Assert.assertEquals("winding " + (i + 1) + " left sand over", 0, h.sand());
			Assert.assertEquals("winding " + (i + 1) + " didn't give +1", start + i + 1, hand().level());
		}
		Assert.assertEquals("the hero's level changed", 1, hero.lvl);
		Assert.assertEquals(costs.length, h.windings());
	}

	//without the Minute Hand the sand stays in the pouch
	@Test
	public void needsTheMinuteHand(){
		Hours h = hours();
		hand().detachAll(Dungeon.hero.belongings.backpack);
		if (Dungeon.hero.belongings.weapon instanceof MinuteHand) Dungeon.hero.belongings.weapon = null;
		h.addSand(50);
		Assert.assertFalse("it can be wound without being carried", h.canWind());
		h.wind();
		Assert.assertEquals("sand was spent with no Minute Hand", 50, h.sand());
		Assert.assertEquals(0, h.windings());
	}

	//the price keeps rising after a save, and the Minute Hand keeps its levels
	@Test
	public void thePriceSurvivesASave() throws Exception {
		Hours h = hours();
		int start = hand().level();
		h.addSand(8 + 12);
		h.wind();
		h.wind();
		Mob.holdAllies(Dungeon.level);
		Dungeon.saveAll();
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
		Assert.assertEquals("the windings were forgotten", 2, hours().windings());
		Assert.assertEquals("the price went back down", 16, hours().windingCost());
		Assert.assertEquals("the Minute Hand lost its windings", start + 2, hand().level());
	}
}
