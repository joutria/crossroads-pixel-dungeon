package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.WaterOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpear;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/** The well of transmutation: gems, potions and scrolls come back better and never worse. */
public class TransmutationWellTest extends Check {

	//what is left of the old stack, counted as WellWater does
	private int left;

	private Item give( Item item ){
		Item result = WaterOfTransmutation.give(item);
		left = result == null ? item.quantity() : item.quantity() - 1;
		return result;
	}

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

	@Test
	public void gemsGainAGrade() {
		for (Gem.Kind kind : Gem.Kind.values()) {
			for (int grade = 1; grade <= Gem.MAX_GRADE; grade++) {
				Gem gem = (Gem) give(Gem.make(kind, grade).quantity(4));
				Assert.assertEquals(Math.min(Gem.MAX_GRADE, grade + 1), gem.grade);
				Assert.assertEquals("kind of a gem of grade " + grade, grade < Gem.MAX_GRADE, gem.kind() == kind);
				Assert.assertEquals("one gem at a time", 1, gem.quantity());
				Assert.assertEquals(3, left);
			}
		}
	}

	@Test
	public void threeOfAStackBecomeExotic() throws Exception {
		for (int n = 1; n <= 5; n++) {
			Item result = give(new PotionOfHealing().quantity(n));
			Assert.assertEquals(PotionOfShielding.class, result.getClass());
			Assert.assertEquals(Math.min(3, n), result.quantity());
			Assert.assertEquals(n - Math.min(3, n), left);
		}
		for (Class<? extends Potion> c : ExoticPotion.regToExo.keySet()) {
			Assert.assertEquals(ExoticPotion.regToExo.get(c), give(c.getDeclaredConstructor().newInstance()).getClass());
		}
		for (Class<? extends Scroll> c : ExoticScroll.regToExo.keySet()) {
			Assert.assertEquals(ExoticScroll.regToExo.get(c), give(c.getDeclaredConstructor().newInstance()).getClass());
		}
	}

	@Test
	public void exoticOnesStayExotic() throws Exception {
		for (int i = 0; i < 50; i++) {
			for (Class<? extends ExoticPotion> c : ExoticPotion.exoToReg.keySet()) exotic(c.getDeclaredConstructor().newInstance());
			for (Class<? extends ExoticScroll> c : ExoticScroll.exoToReg.keySet()) exotic(c.getDeclaredConstructor().newInstance());
		}
	}

	private void exotic( Item item ){
		Item result = give(item.quantity(2));
		if (item instanceof PotionOfMastery || item instanceof ScrollOfEnchantment) {
			Assert.assertNull("the well took " + item.getClass(), result);
			Assert.assertEquals("a refused item was lost", 2, left);
			return;
		}
		Assert.assertTrue(item instanceof Potion ? result instanceof ExoticPotion : result instanceof ExoticScroll);
		Assert.assertNotEquals(item.getClass(), result.getClass());
		Assert.assertFalse(result instanceof PotionOfMastery || result instanceof ScrollOfEnchantment);
		Assert.assertEquals(2, result.quantity());
		Assert.assertEquals(0, left);
	}

	@Test
	public void biggerItemsChangeAsBefore() {
		Item sword = give(new Sword().upgrade(3));
		Assert.assertNotEquals(Sword.class, sword.getClass());
		Assert.assertEquals(3, sword.level());
		Item spears = give(new ThrowingSpear().quantity(3));
		Assert.assertEquals(3, spears.quantity());
		Assert.assertEquals(0, left);
	}
}
