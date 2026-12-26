package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.ForkTrinkets;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.TrinketSkill;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.TrinketForge;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/** A trinket at +3 leaves the backpack and works as an ability, also in saves made before. */
public class TrinketSkillsTest extends Check {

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
		Dungeon.depth = 1;
		Dungeon.branch = 0;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
	}

	//Shattered's and the fork's, so that a new one can't be forgotten
	private static Set<Class<?>> kinds(){
		Set<Class<?>> all = new LinkedHashSet<>(Arrays.asList(Generator.Category.TRINKET.classes));
		all.addAll(Arrays.asList(ForkTrinkets.ALL));
		Assert.assertTrue("only " + all.size() + " trinkets", all.size() >= 32);
		return all;
	}

	private static <T extends Trinket> T make( Class<T> cls, int level ) throws Exception {
		T t = cls.getDeclaredConstructor().newInstance();
		t.level(level);
		return t;
	}

	private static TrinketSkill skill( Class<?> cls ){
		for (Skill s : Skills.of(Dungeon.hero)){
			if (s instanceof TrinketSkill && ((TrinketSkill) s).trinket().getClass() == cls) return (TrinketSkill) s;
		}
		return null;
	}

	//every trinket: only at +3, as the right kind, with all its texts, and after two loads
	@Test
	public void allBecomeAbilities() throws Exception {
		for (Class<?> c : kinds()){
			Trinket low = make(c.asSubclass(Trinket.class), 2);
			Assert.assertTrue(low.collect());
			Assert.assertNull("learnt at +2: " + c.getSimpleName(), skill(c));
			Assert.assertTrue(low.info().contains(ForkHooks.trinketHint(low)) && !ForkHooks.trinketHint(low).contains("!!!"));
			low.detachAll(Dungeon.hero.belongings.backpack);

			Assert.assertTrue(make(c.asSubclass(Trinket.class), 3).collect());
		}
		for (int i = 0; i < 3; i++){
			Assert.assertNull("left in the backpack", Dungeon.hero.belongings.getItem(Trinket.class));
			for (Class<?> c : kinds()){
				TrinketSkill s = skill(c);
				Assert.assertNotNull("not learnt: " + c.getSimpleName(), s);
				Skill.Kind kind = c == ForkTrinkets.GemNecklace.class ? Skill.Kind.ACTIVE
						: TrinketForge.hasDrawback(s.trinket()) ? Skill.Kind.TOGGLE : Skill.Kind.PASSIVE;
				Assert.assertEquals(c.getSimpleName(), kind, s.kind());
				Assert.assertSame("doesn't work: " + c.getSimpleName(), s.trinket(), ForkHooks.trinket(c.asSubclass(Trinket.class)));
				Assert.assertEquals("lost its level", 3, s.trinket().buffedLvl());
				Assert.assertEquals("took a quickslot", -1, Dungeon.quickslot.getSlot(s));
				Assert.assertEquals(kind == Skill.Kind.PASSIVE, s.actions(Dungeon.hero).isEmpty());
				for (String text : new String[]{ s.name(), s.title(), s.state(), s.info() }){
					Assert.assertFalse(c.getSimpleName() + ": " + text, text == null || text.isEmpty() || text.contains("!!!"));
				}
				for (String a : s.actions(Dungeon.hero)) Assert.assertFalse(s.actionName(a, Dungeon.hero).contains("!!!"));
			}
			reload();
		}
	}

	//a save from v2.5: a +3 and a +1 trinket in the backpack
	@Test
	public void oldSavesHandThemOver() throws Exception {
		Trinket salt = make(SaltCube.class, 3);
		salt.reforged = true;
		Dungeon.hero.belongings.backpack.items.add(salt);
		Dungeon.hero.belongings.backpack.items.add(make(RatSkull.class, 1));
		reload();
		Assert.assertNull(Dungeon.hero.belongings.getItem(SaltCube.class));
		Assert.assertNotNull("a +1 trinket left the backpack", Dungeon.hero.belongings.getItem(RatSkull.class));
		Assert.assertEquals(Skill.Kind.PASSIVE, skill(SaltCube.class).kind());
		Assert.assertTrue("it is not reforged any more", skill(SaltCube.class).trinket().reforged);
		Assert.assertEquals(1f, SaltCube.healthRegenMultiplier(), 0.001f);
		Assert.assertTrue(SaltCube.hungerGainMultiplier() < 1f);
	}

	//the last upgrade in the alchemy pot
	@Test
	public void theAlchemyPotTeachesIt() throws Exception {
		ArrayList<Item> in = new ArrayList<>();
		in.add(make(MossyClump.class, 2));
		Trinket.UpgradeTrinket recipe = new Trinket.UpgradeTrinket();
		Assert.assertTrue(recipe.testIngredients(in));
		Assert.assertTrue(recipe.brew(in).collect());
		Assert.assertNotNull(skill(MossyClump.class));
		Assert.assertEquals(1f, MossyClump.overrideNormalLevelChance(), 0.001f);
		for (int i = 0; i < 20; i++) Assert.assertNotEquals(Level.Feeling.NONE, MossyClump.getNextFeeling());
	}

	@Test
	public void drawbacksAreTurnedOnAndOff() throws Exception {
		Hero hero = Dungeon.hero;
		make(SaltCube.class, 3).collect();
		make(EyeOfNewt.class, 3).collect();
		TrinketSkill salt = skill(SaltCube.class);
		Assert.assertTrue("it stopped working when it was learnt", salt.isOn());
		Assert.assertTrue(SaltCube.healthRegenMultiplier() < 1f);
		press(salt);
		Assert.assertFalse(salt.isOn());
		Assert.assertEquals(1f, SaltCube.healthRegenMultiplier(), 0.001f);
		Assert.assertEquals(1f, SaltCube.hungerGainMultiplier(), 0.001f);
		press(salt);
		Assert.assertFalse("switched again with no rest", salt.isOn());
		reload();
		hero = Dungeon.hero;
		salt = skill(SaltCube.class);
		Assert.assertFalse("loading turned it on", salt.isOn());
		Assert.assertEquals(TrinketSkill.REST, salt.rest());
		Skills all = hero.buff(Skills.class);
		for (int i = 0; i < TrinketSkill.REST; i++) all.act();
		press(salt);
		Assert.assertTrue(salt.isOn());
		Assert.assertTrue(SaltCube.hungerGainMultiplier() < 1f);
		press(skill(EyeOfNewt.class));
		Assert.assertEquals(1f, EyeOfNewt.visionRangeMultiplier(), 0.001f);
	}

	//the forge takes it, even turned off and resting: from then on it always works
	@Test
	public void theForgeMakesItPassive() throws Exception {
		make(FerretTuft.class, 3).collect();
		TrinketSkill tuft = skill(FerretTuft.class);
		Dungeon.quickslot.setSlot(2, tuft);
		press(tuft);
		Assert.assertTrue(TrinketForge.accepts(tuft.trinket()));
		int before = Dungeon.hero.HT;
		String line = tuft.state();
		TrinketForge.reforge(tuft.trinket());
		Assert.assertFalse(tuft.state().equals(line) || tuft.state().contains("!!!"));
		Assert.assertFalse("the menu still tells its drawback", tuft.state().contains("enemies"));
		Assert.assertTrue(Dungeon.hero.HT < before);
		Assert.assertEquals(Skill.Kind.PASSIVE, tuft.kind());
		Assert.assertTrue(tuft.isOn());
		Assert.assertEquals(0, tuft.rest());
		Assert.assertFalse("a dead button was left", Dungeon.quickslot.contains(tuft));
		Assert.assertFalse(TrinketForge.accepts(tuft.trinket()));
		Assert.assertTrue(FerretTuft.evasionMultiplier() > 1f);
	}

	//two necklaces, each with its ring: one ring stays in, the other goes to the backpack
	@Test
	public void theNecklaceKeepsItsRing() throws Exception {
		Hero hero = Dungeon.hero;
		ForkTrinkets.GemNecklace[] two = { make(ForkTrinkets.GemNecklace.class, 3), make(ForkTrinkets.GemNecklace.class, 3) };
		RingOfHaste haste = new RingOfHaste();
		RingOfMight might = new RingOfMight();
		setRing(two[0], haste);
		setRing(two[1], might);
		two[0].collect();
		two[1].collect();
		Assert.assertEquals(4, ForkTrinkets.ringBonus(hero, RingOfHaste.Haste.class));
		Assert.assertTrue("a ring was lost", hero.belongings.backpack.items.contains(might));
		reload();
		Assert.assertEquals(4, ForkTrinkets.ringBonus(Dungeon.hero, RingOfHaste.Haste.class));
		Assert.assertEquals(1, TrinketSkill.all(Dungeon.hero).size());
	}

	//the rankings keep showing it
	@Test
	public void theRankingsShowIt() throws Exception {
		make(RatSkull.class, 3).collect();
		Rankings.Record rec = new Rankings.Record();
		Rankings.INSTANCE.saveGameData(rec);
		Rankings.INSTANCE.loadGameData(rec);
		Trinket t = ForkHooks.rankedTrinket(Dungeon.hero);
		Assert.assertTrue("the ranking lost the trinket", t instanceof RatSkull && t.level() == 3);
	}

	private static void setRing( ForkTrinkets.GemNecklace necklace, Item ring ) throws Exception {
		java.lang.reflect.Field f = ForkTrinkets.GemNecklace.class.getDeclaredField("ring");
		f.setAccessible(true);
		f.set(necklace, ring);
	}

	//its button, without the screen that Skill.execute needs
	private static void press( TrinketSkill skill ) throws Exception {
		Method m = TrinketSkill.class.getDeclaredMethod("use", Hero.class);
		m.setAccessible(true);
		m.invoke(skill, Dungeon.hero);
	}

	//quits and continues
	private static void reload() throws Exception {
		Mob.holdAllies(Dungeon.level);
		Dungeon.saveAll();
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
	}
}
