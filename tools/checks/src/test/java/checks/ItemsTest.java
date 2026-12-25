package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyeOfElderLeft;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyeOfElderRight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyesOfElder;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bags.TokenPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.watabou.utils.Bundle;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Artifact levels and bag sizes. */
public class ItemsTest {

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

	//region boss prizes give artifacts +1 or +2: the level shown must stay a level, also for those that can't level
	@Test
	public void artifactLevelsShowSensibly() throws Exception {
		List<Class<?>> classes = new ArrayList<>(Arrays.asList(Generator.Category.ARTIFACT.classes));
		classes.add(EyeOfElderLeft.class);
		classes.add(EyeOfElderRight.class);
		classes.add(EyesOfElder.class);
		for (Class<?> c : classes){
			Artifact a = (Artifact) c.getDeclaredConstructor().newInstance();
			a.identify();
			a.level(2);
			int shown = a.visiblyUpgraded();
			Assert.assertTrue(c.getSimpleName() + " shows +" + shown + " at level 2", shown >= 0 && shown <= 20);
			if (a.levelCap() <= 0){
				Assert.assertEquals(c.getSimpleName() + " can't level but took one", 0, a.level());
			}
		}
	}

	//saves made before the fix can hold a right eye with a level: it comes back at +0
	@Test
	public void leveledRightEyeLoadsAtZero() throws Exception {
		EyeOfElderRight eye = new EyeOfElderRight();
		eye.identify();
		Bundle b = new Bundle();
		eye.storeInBundle(b);
		b.put("level", 2);
		EyeOfElderRight loaded = new EyeOfElderRight();
		loaded.restoreFromBundle(b);
		Assert.assertEquals("an old leveled right eye kept its level", 0, loaded.level());
		Assert.assertEquals("an old leveled right eye shows a level", 0, loaded.visiblyUpgraded());
		loaded.upgrade();
		Assert.assertEquals("the right eye took an upgrade", 0, loaded.level());
	}

	//with the bigger backpack every bag has its 40 slots (its own one included), like the backpack
	@Test
	public void bagsAreAsBigAsTheBackpack() throws Exception {
		Bag[] bags = { new PotionBandolier(), new ScrollHolder(), new VelvetPouch(), new MagicalHolster(), new TokenPouch() };
		for (Bag bag : bags){
			Assert.assertEquals(bag.getClass().getSimpleName() + " with the bigger backpack", 39, bag.capacity());
		}
		ForkSettings.set(ForkSettings.Feature.BIG_BACKPACK, false);
		for (Bag bag : bags){
			int expected = bag instanceof TokenPouch ? 20 : 19;
			Assert.assertEquals(bag.getClass().getSimpleName() + " without the bigger backpack", expected, bag.capacity());
		}
	}

	@Test
	public void fullBagSavesAndLoads() throws Exception {
		MagicalHolster holster = new MagicalHolster();
		for (int i = 0; i < holster.capacity(); i++){
			Assert.assertTrue("the holster refused wand " + (i + 1), holster.canHold(new WandOfMagicMissile()));
			holster.items.add(new WandOfMagicMissile());
		}
		Assert.assertFalse("the holster took more than its slots", holster.canHold(new WandOfMagicMissile()));
		Bundle b = new Bundle();
		holster.storeInBundle(b);
		MagicalHolster loaded = new MagicalHolster();
		loaded.restoreFromBundle(b);
		Assert.assertEquals("wands lost on loading", 39, loaded.items.size());
	}
}
