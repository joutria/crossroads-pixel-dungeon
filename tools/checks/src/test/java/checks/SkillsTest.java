package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.CommandWhistle;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodItems;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;

/** The shout and the orders are abilities, not items: saves made before (v2.2 and older) hand them over when they load. */
public class SkillsTest {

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

	//a save from v2.2 or older: the shout and the whistle are in the backpack, the shout resting and in a quickslot
	@Test
	public void oldSavesTurnThemIntoAbilities() throws Exception {
		Hero hero = Dungeon.hero;
		NodItems.WarCry shout = new NodItems.WarCry();
		setRest(shout, 30);
		hero.belongings.backpack.items.add(shout);
		hero.belongings.backpack.items.add(new CommandWhistle());
		Dungeon.quickslot.setSlot(2, shout);

		reload();
		hero = Dungeon.hero;
		checkKnown(hero);
		NodItems.WarCry known = Skills.get(hero, NodItems.WarCry.class);
		Assert.assertEquals("the shout lost its rest", 30, known.rest());
		Assert.assertSame("the shout left its quickslot", known, Dungeon.quickslot.getItem(2));

		//and once more, now that they are saved as abilities
		reload();
		hero = Dungeon.hero;
		checkKnown(hero);
		known = Skills.get(hero, NodItems.WarCry.class);
		Assert.assertEquals("the shout lost its rest on the second load", 30, known.rest());
		Assert.assertSame("the shout left its quickslot on the second load", known, Dungeon.quickslot.getItem(2));
		Assert.assertTrue("a known ability doesn't count as the hero's", hero.belongings.contains(known));
	}

	//picking one up, or getting it twice, teaches it once
	@Test
	public void learningTwiceKeepsOne() throws Exception {
		Assert.assertTrue(new NodItems.WarCry().collect());
		Assert.assertTrue(new NodItems.WarCry().collect());
		Assert.assertEquals("the shout was learnt twice", 1, Skills.of(Dungeon.hero).size());
		for (Item i : Dungeon.hero.belongings.backpack.items){
			Assert.assertFalse("an ability went into the backpack", i instanceof Skill);
		}
		Assert.assertNotNull("a new ability got no quickslot", quickslotOf(Skills.get(Dungeon.hero, NodItems.WarCry.class)));
	}

	//the third word wall teaches the shout: nothing falls on the floor
	@Test
	public void theWordWallsTeachTheShout() throws Exception {
		int heaps = Dungeon.level.heaps.valueList().size();
		Nods.win(Nods.Nod.SHOUT, Dungeon.hero.pos);
		Assert.assertNotNull("the shout was not learnt", Skills.get(Dungeon.hero, NodItems.WarCry.class));
		Assert.assertEquals("the shout fell on the floor", heaps, Dungeon.level.heaps.valueList().size());
		for (Heap h : Dungeon.level.heaps.valueList()){
			for (Item i : h.items) Assert.assertFalse("an ability lies on the floor", i instanceof Skill);
		}
	}

	private static void checkKnown( Hero hero ){
		for (Item i : hero.belongings.backpack.items){
			Assert.assertFalse("an ability stayed in the backpack: " + i.getClass().getSimpleName(), i instanceof Skill);
		}
		Assert.assertNotNull("the shout was not learnt", Skills.get(hero, NodItems.WarCry.class));
		Assert.assertNotNull("the orders were not learnt", Skills.get(hero, CommandWhistle.class));
		Assert.assertEquals("abilities learnt twice", 2, Skills.of(hero).size());
	}

	private static Integer quickslotOf( Item item ){
		int slot = Dungeon.quickslot.getSlot(item);
		return slot < 0 ? null : slot;
	}

	private static void setRest( Skill skill, int rest ) throws Exception {
		Field f = Skill.class.getDeclaredField("rest");
		f.setAccessible(true);
		f.setInt(skill, rest);
	}

	//quits and continues
	private static void reload() throws Exception {
		Mob.holdAllies(Dungeon.level);
		Dungeon.saveAll();
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
	}
}
