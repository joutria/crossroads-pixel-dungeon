package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.MinuteHand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Jose, 2026-12-29: the Minute Hand's tier doesn't grow with the hero's level any more; the player gives up upgrades
 * for it: +2 for tier 2, +3 for tier 3, +4 for tier 4 and +5 for tier 5 (v2.7.42 asked one
 * less for each; Jose asked for one more the same day). Up to v2.7.41 it was tier 2 at level 6 and
 * tier 3 at level 12 for free. A Minute Hand saved before that keeps the tier it had, and pays from the next step on.
 */
public class MinuteHandTierTest extends Check {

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

	private static MinuteHand hand(){
		MinuteHand hand = Dungeon.hero.belongings.getItem(MinuteHand.class);
		Assert.assertNotNull("the Time Shifter has no Minute Hand to test with", hand);
		return hand;
	}

	//level 30 gives it nothing: only upgrades given up raise it
	@Test
	public void levelsDontRaiseTheTier(){
		Hero hero = Dungeon.hero;
		for (int lvl : new int[]{1, 6, 12, 30}){
			hero.lvl = lvl;
			Assert.assertEquals("a level " + lvl + " hero raised its tier", 1, hand().tier());
			Assert.assertEquals("its damage follows the hero's level", 1 + hand().level(), hand().min());
		}
	}

	//+14 pays for every tier: 2, 3, 4 and 5, and nothing is left
	@Test
	public void eachTierCostsMoreThanTheLast(){
		MinuteHand hand = hand();
		hand.level(14);
		int[] costs = {2, 3, 4, 5};
		int left = 14;
		for (int i = 0; i < costs.length; i++){
			Assert.assertEquals("tier " + (i + 2) + " has the wrong price", costs[i], hand.advanceCost());
			Assert.assertNull("it can't move on with " + left + " upgrades", hand.whyNotAdvance());
			Assert.assertTrue(hand.advance());
			left -= costs[i];
			Assert.assertEquals("moving on didn't raise the tier", i + 2, hand.tier());
			Assert.assertEquals("moving on took the wrong number of upgrades", left, hand.level());
		}
		Assert.assertEquals(MinuteHand.MAX_TIER, hand.tier());
		Assert.assertEquals(0, hand.advanceCost());
		hand.level(20);
		Assert.assertFalse("it went past the top tier", hand.advance());
		Assert.assertEquals(MinuteHand.MAX_TIER, hand.tier());
		Assert.assertEquals("a refused step took upgrades", 20, hand.level());
		Assert.assertFalse("the top tier still offers to move on",
				hand.actions(Dungeon.hero).contains(MinuteHand.AC_ADVANCE));
		Assert.assertNotNull("the top tier doesn't say why it can't move on", hand.whyNotAdvance());
	}

	//with too few upgrades nothing happens, and it says what it needs
	@Test
	public void tooFewUpgradesSaysWhy(){
		MinuteHand hand = hand();
		hand.level(1);
		Assert.assertFalse("tier 2 was bought with +1", hand.advance());
		Assert.assertEquals(1, hand.tier());
		hand.level(2);
		Assert.assertTrue(hand.advance());
		Assert.assertEquals(0, hand.level());
		hand.level(2);
		Assert.assertFalse("tier 3 was bought with +2", hand.advance());
		Assert.assertEquals(2, hand.tier());
		Assert.assertEquals("a refused step took upgrades", 2, hand.level());
		String why = hand.whyNotAdvance();
		Assert.assertNotNull("it can't move on and doesn't say why", why);
		Assert.assertTrue("the reason doesn't name the price: " + why, why.contains("3"));
		Assert.assertTrue("the action is gone before the top tier",
				hand.actions(Dungeon.hero).contains(MinuteHand.AC_ADVANCE));
	}

	//it keeps its enchantment, and its damage is that of the new tier with the upgrades left
	@Test
	public void keepsItsEnchantment(){
		MinuteHand hand = hand();
		hand.level(5);
		hand.enchant(new Blazing());
		hand.advance();
		hand.advance();
		Assert.assertEquals(3, hand.tier());
		Assert.assertEquals(0, hand.level());
		Assert.assertTrue("moving on washed its enchantment away", hand.enchantment instanceof Blazing);
		Assert.assertEquals("a tier 3 +0 weapon hits 3-20", 3, hand.min());
		Assert.assertEquals("a tier 3 +0 weapon hits 3-20", 20, hand.max());
		Assert.assertEquals("it asks for more strength at a higher tier", MinuteHand.STRENGTH, hand.STRReq());
	}

	//the tier it bought survives a save
	@Test
	public void theTierSurvivesASave() throws Exception {
		hand().level(5);
		hand().advance();
		hand().advance();
		Mob.holdAllies(Dungeon.level);
		Dungeon.saveAll();
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
		Assert.assertEquals("the tier was lost on loading", 3, hand().tier());
		Assert.assertEquals(0, hand().level());
		Assert.assertEquals("the next price went back down", 4, hand().advanceCost());
	}

	//a Minute Hand saved before this keeps the tier its hero's level gave it, and pays from the next step on
	@Test
	public void oldSavesKeepTheirTier(){
		Hero hero = Dungeon.hero;
		int[][] cases = {{5, 1}, {6, 2}, {11, 2}, {12, 3}, {25, 3}};
		for (int[] c : cases){
			MinuteHand old = oldSave(4);
			hero.lvl = c[0];
			//still loading, not carried yet: it waits rather than settle on the wrong hero
			Assert.assertEquals("an old Minute Hand settled before reaching its hero", 1, old.tier());
			Bundle again = new Bundle();
			old.storeInBundle(again);
			Assert.assertFalse("an unsettled old Minute Hand was saved with a tier", again.contains("minute_tier"));

			Assert.assertTrue(old.collect(hero.belongings.backpack));
			Assert.assertEquals("a level " + c[0] + " hero's old Minute Hand got the wrong tier", c[1], old.tier());
			Assert.assertEquals("an old Minute Hand lost upgrades", 4, old.level());
			if (c[1] < MinuteHand.MAX_TIER){
				Assert.assertEquals("an old tier " + c[1] + " got the wrong next price", MinuteHand.TIER_COST[c[1] - 1], old.advanceCost());
			}
			//from now on the hero's level changes nothing
			hero.lvl = 30;
			Assert.assertEquals("an old Minute Hand still grows with levels", c[1], old.tier());
			old.detachAll(hero.belongings.backpack);
			hero.lvl = 1;
		}
	}

	//a tier bought at v2.7.42's lower prices (1, 2, 3, 4) stays: only the next step costs the new price
	@Test
	public void tiersBoughtAtOldPricesStay(){
		MinuteHand made = new MinuteHand();
		made.level(1);
		made.identify(false);
		Bundle b = new Bundle();
		made.storeInBundle(b);
		b.put("minute_tier", 3); //+1 then +2, as v2.7.42 charged
		MinuteHand loaded = new MinuteHand();
		loaded.restoreFromBundle(b);
		Assert.assertEquals("a tier bought at the old prices was taken away", 3, loaded.tier());
		Assert.assertEquals("its upgrades changed on loading", 1, loaded.level());
		Assert.assertEquals("the next step doesn't cost the new price", 4, loaded.advanceCost());
	}

	//what a save from v2.7.41 or before has: no tier
	private static MinuteHand oldSave( int level ){
		MinuteHand made = new MinuteHand();
		made.level(level);
		made.identify(false);
		Bundle b = new Bundle();
		made.storeInBundle(b);
		Assert.assertTrue("a new Minute Hand saved no tier", b.remove("minute_tier"));
		MinuteHand loaded = new MinuteHand();
		loaded.restoreFromBundle(b);
		return loaded;
	}

	//the description gives every price and the next one, in both languages
	@Test
	public void theDescriptionGivesThePrices(){
		MinuteHand hand = hand();
		hand.level(1);
		String info = hand.statsInfo();
		Assert.assertFalse("a value is missing from the description: " + info, info.matches("(?s).*%(\\d\\$)?[ds].*"));
		Assert.assertTrue("the description doesn't give the next tier: " + info, info.contains("2"));
		Assert.assertFalse("the description still says it grows with levels: " + info, info.contains("level 6"));
		Assert.assertNotEquals(Messages.NO_TEXT_FOUND, Messages.get(MinuteHand.class, "advance_text", 1, 2, 3, 4, 5, 6));
	}
}
