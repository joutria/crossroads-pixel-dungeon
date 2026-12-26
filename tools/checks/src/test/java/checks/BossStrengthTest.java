package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.IceGuardian;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.watabou.utils.Bundle;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/** Bosses grow with their region (RegionStrength), also those waiting on floors saved before they did. */
public class BossStrengthTest extends Check {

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

	private static void goTo( int shown ){
		int[] floor = ForkRegions.fromDisplay(shown);
		Dungeon.depth = floor[0];
		Dungeon.branch = floor[1];
	}

	@Test
	public void bossesGrowFromFloorEleven(){
		goTo(5);
		Assert.assertEquals(1f, AscensionChallenge.statModifier(new Goo()), .001f);
		goTo(25);
		Assert.assertEquals(1.3f, AscensionChallenge.statModifier(new DM300()), .001f);
		goTo(30);
		Assert.assertEquals(1.4f, AscensionChallenge.statModifier(new IceGuardian()), .001f);
		ForkSettings.set(ForkSettings.Feature.REGION_STRENGTH, false);
		Assert.assertEquals("switched off", 1f, AscensionChallenge.statModifier(new IceGuardian()), .001f);
	}

	@Test
	public void theBossRushKeepsItsOwnNumbers(){
		Dungeon.depth = Rush.depth(8);
		Dungeon.branch = Rush.BRANCH;
		Assert.assertEquals(1f, AscensionChallenge.statModifier(new DM300()), .001f);
	}

	@Test
	public void savedBossesGrowOnce(){
		goTo(25);
		DM300 boss = new DM300();
		boss.HP = 150;
		Bundle old = new Bundle();
		boss.storeInBundle(old);
		old.remove("fork_boss_strength"); //as saved before bosses grew

		DM300 loaded = new DM300();
		loaded.restoreFromBundle(old);
		Assert.assertEquals(390, loaded.HT);
		Assert.assertEquals("same share of its health", 195, loaded.HP);

		Bundle again = new Bundle();
		loaded.storeInBundle(again);
		DM300 twice = new DM300();
		twice.restoreFromBundle(again);
		Assert.assertEquals(390, twice.HT);
		Assert.assertEquals(195, twice.HP);
	}
}
