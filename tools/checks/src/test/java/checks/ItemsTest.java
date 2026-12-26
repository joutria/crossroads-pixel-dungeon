package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyeOfElderLeft;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyeOfElderRight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyesOfElder;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HandleOfAbyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HollowRose;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.RoseEnding;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bags.TokenPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.watabou.utils.Bundle;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Artifact levels and bag sizes. */
public class ItemsTest extends Check {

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
		classes.add(HollowRose.class);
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

	//the dried rose and the handle of abyss fuse into the hollow rose: the rose's gear, petals and level stay,
	//the handle's level counts if it is higher, both are gone, and the new rose saves and loads
	@Test
	public void roseAndHandleFuseWithoutLosingAnything() throws Exception {
		Hero hero = Dungeon.hero;
		DriedRose rose = new DriedRose();
		rose.identify();
		Bundle b = new Bundle();
		rose.storeInBundle(b);
		b.put("weapon", new Sword());
		b.put("armor", new LeatherArmor());
		b.put("petals", 3);
		rose.restoreFromBundle(b);
		rose.upgrade(); rose.upgrade();
		HandleOfAbyss handle = new HandleOfAbyss();
		handle.identify();
		for (int i = 0; i < 5; i++) handle.upgrade();
		Assert.assertTrue(rose.collect(hero.belongings.backpack));
		Assert.assertTrue(handle.collect(hero.belongings.backpack));

		Assert.assertFalse("offered before the ghost's quest", HollowRose.canOffer(hero));
		completeGhostQuest();
		Assert.assertTrue("not offered with both and the quest done", HollowRose.canOffer(hero));

		HollowRose hollow = HollowRose.fuse(hero);
		Assert.assertNotNull("the two didn't fuse", hollow);
		Assert.assertNull("the dried rose is still there", findExact(hero, DriedRose.class));
		Assert.assertNull("the handle is still there", hero.belongings.getItem(HandleOfAbyss.class));
		Assert.assertSame("the hollow rose isn't in the backpack", hollow, hero.belongings.getItem(HollowRose.class));
		Assert.assertEquals("the handle's higher level was lost", 5, hollow.level());
		Assert.assertTrue("the ghost's weapon was lost", hollow.ghostWeapon() instanceof Sword);
		Assert.assertTrue("the ghost's armor was lost", hollow.ghostArmor() instanceof LeatherArmor);
		Assert.assertTrue("the petals were lost", hollow.droppedPetals >= 3);
		Assert.assertFalse("offered again after fusing", HollowRose.canOffer(hero));
		Assert.assertEquals("the fused rose's ending", Arrays.asList(RoseEnding.FUSED), endingOf(false));

		Bundle saved = new Bundle();
		saved.put("item", hollow);
		Object loaded = saved.get("item");
		Assert.assertTrue("came back as " + loaded.getClass().getSimpleName(), loaded instanceof HollowRose);
		HollowRose back = (HollowRose) loaded;
		Assert.assertEquals("level lost on loading", 5, back.level());
		Assert.assertTrue("weapon lost on loading", back.ghostWeapon() instanceof Sword);
		Assert.assertTrue("armor lost on loading", back.ghostArmor() instanceof LeatherArmor);
	}

	//the dried rose's endings: carried out, left in the dungeon, or none without the ghost's quest
	@Test
	public void roseEndingFollowsTheRose() throws Exception {
		Hero hero = Dungeon.hero;
		DriedRose rose = new DriedRose();
		rose.identify();
		Assert.assertTrue(rose.collect(hero.belongings.backpack));
		Assert.assertTrue("an ending without the ghost's quest", endingOf(true).isEmpty() && endingOf(false).isEmpty());
		completeGhostQuest();
		Assert.assertEquals("the carried rose's ending", Arrays.asList(RoseEnding.CARRIED), endingOf(true));
		Assert.assertTrue(endingOf(false).isEmpty());
		rose.detach(hero.belongings.backpack);
		Assert.assertEquals("the left rose's ending", Arrays.asList(RoseEnding.LEFT), endingOf(false));
		Assert.assertTrue(endingOf(true).isEmpty());
		Assert.assertTrue("the rose counts as a person", RoseEnding.people(endingOf(false)).isEmpty());
	}

	private static void completeGhostQuest(){
		Bundle quest = new Bundle(), node = new Bundle();
		node.put("spawned", true);
		node.put("processed", true);
		quest.put("sadGhost", node);
		Ghost.Quest.restoreFromBundle(quest);
	}

	//those who come out (true) or stay below (false) because of the rose
	private static List<String> endingOf( boolean out ){
		List<String> helped = new ArrayList<>(), left = new ArrayList<>();
		RoseEnding.addTo(helped, left);
		return out ? helped : left;
	}

	private static Object findExact( Hero hero, Class<?> cls ){
		for (com.shatteredpixel.shatteredpixeldungeon.items.Item i : hero.belongings) if (i.getClass() == cls) return i;
		return null;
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
