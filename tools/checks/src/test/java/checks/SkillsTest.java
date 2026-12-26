package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.TimeSkills;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.Dragon;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.RoyalCrown;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.CeremonialDagger;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Lantern;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.DragonBond;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.DragonPendant;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bags.TokenPouch;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodRelics;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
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
import java.lang.reflect.Method;

/** What the hero has for good is an ability, not an item: saves made before (v2.2 and v2.3) hand them over when they load. */
public class SkillsTest extends Check {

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
		int before = Skills.of(Dungeon.hero).size();
		Assert.assertTrue(new NodItems.WarCry().collect());
		Assert.assertTrue(new NodItems.WarCry().collect());
		Assert.assertEquals("the shout was learnt twice", before + 1, Skills.of(Dungeon.hero).size());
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

	//a save from v2.3: everything that is an ability since then was in the backpack, and the keepsake in the token pouch
	@Test
	public void itemsOfOldSavesBecomeAbilities() throws Exception {
		Hero hero = Dungeon.hero;
		TokenPouch pouch = hero.belongings.getItem(TokenPouch.class);
		Assert.assertNotNull("no token pouch to test with", pouch);
		Skills.forget(hero, Keepsake.class);
		int before = Skills.of(hero).size();
		pouch.items.add(new Keepsake());
		Skill[] old = {new NodRelics.Rope().whole(), new NodRelics.Cacao().whole(), new NodRelics.Dongfus(), new NodRelics.Ochre(), new NodItems.Cannon(),
				new NodItems.Gfb(), new NodItems.Flask(), new NodItems.ImpostorPass(), new Lantern(), new CeremonialDagger(),
				new RoyalCrown(), new DragonPendant.Five(),
				new TimeSkills.SlowTime(), new TimeSkills.Rewind(), new TimeSkills.SandPouch()};
		for (Skill s : old) hero.belongings.backpack.items.add(s);
		((Lantern) old[8]).lit = true;
		setRest(old[4], 0);
		Dungeon.quickslot.setSlot(1, old[8]);
		for (int i = 0; i < 2; i++){
			reload();
			hero = Dungeon.hero;
			for (Bag bag : hero.belongings.getBags()){
				for (Item item : bag.items) Assert.assertFalse("still in a bag: " + item.getClass().getSimpleName(), item instanceof Skill);
			}
			for (Skill s : old) Assert.assertNotNull("lost on load " + i + ": " + s.getClass().getSimpleName(), Skills.get(hero, s.getClass()));
			Assert.assertNotNull("the keepsake was lost", Keepsake.carried());
			Assert.assertEquals("abilities lost or repeated", before + old.length + 1, Skills.of(hero).size());
			Assert.assertTrue("the lantern went out", Lantern.lit(hero));
			Assert.assertSame("the lantern left its quickslot", Skills.get(hero, Lantern.class), Dungeon.quickslot.getItem(1));
			Assert.assertEquals("the emeralds were not whole", Skill.Kind.ACTIVE, Skills.get(hero, NodRelics.Cacao.class).kind());
		}
		Nods.levelSwitched(hero);
		Assert.assertTrue("the emeralds give no speed", Nods.speedMulti(hero) > 1.1f);
		Assert.assertTrue("the emerald Dongfus gives no health", Nods.healthMulti(hero) > 1.1f);
		Assert.assertTrue("the Trirope doesn't recharge wands", Nods.wandRecharge(hero) > 1.1f);
	}

	//always working means no buttons and no quickslot, and every ability has a name and a line for the menu
	@Test
	public void passivesHaveNoButtons() throws Exception {
		Hero hero = Dungeon.hero;
		Skill[] all = {new NodRelics.Rope().whole(), new NodRelics.Cacao(), new NodRelics.Dongfus(), new NodRelics.Ochre(), new Keepsake(),
				new NodItems.WarCry(), new CommandWhistle(), new Lantern(), new CeremonialDagger(), new RoyalCrown(), new NodItems.Cannon(),
				new NodItems.Gfb(), new NodItems.Flask(), new NodItems.ImpostorPass(), new DragonPendant.Five()};
		for (Skill s : all){
			Skills.learn(hero, s);
			boolean passive = s.kind() == Skill.Kind.PASSIVE;
			Assert.assertEquals(s.name(), passive, s.actions(hero).isEmpty());
			if (passive) Assert.assertNull(s.name() + " took a quickslot", quickslotOf(s));
			for (String text : new String[]{s.name(), s.state(), s.info()}){
				Assert.assertFalse(s.getClass().getSimpleName() + ": " + text, text == null || text.isEmpty() || text.contains("!!!"));
			}
			for (String a : s.actions(hero)) Assert.assertFalse(s.name() + ": " + a, s.actionName(a, hero).contains("!!!"));
		}
	}

	//a second piece joins the first one
	//the emeralds had a button before all seven were found
	@Test
	public void passivesLeaveTheQuickslots() throws Exception {
		NodRelics.Cacao cacao = new NodRelics.Cacao();
		Skills.learn(Dungeon.hero, cacao);
		Dungeon.quickslot.setSlot(3, cacao);
		reload();
		cacao = Skills.get(Dungeon.hero, NodRelics.Cacao.class);
		Assert.assertNotNull(cacao);
		Assert.assertFalse("a dead button was left", Dungeon.quickslot.contains(cacao));
	}

	@Test
	public void piecesJoin() throws Exception {
		Hero hero = Dungeon.hero;
		Skills.learn(hero, new NodRelics.Cacao());
		Assert.assertEquals(Skill.Kind.PASSIVE, Skills.get(hero, NodRelics.Cacao.class).kind());
		Skills.learn(hero, new NodRelics.Cacao().whole());
		Assert.assertEquals(Skill.Kind.ACTIVE, Skills.get(hero, NodRelics.Cacao.class).kind());
	}

	//the five pendants leave the backpack; the dragon comes, goes, and comes back by itself after a fall
	@Test
	public void theFiveHeadsAreTurnedOnAndOff() throws Exception {
		Hero hero = Dungeon.hero;
		for (Class<?> c : DragonPendant.ALL) hero.belongings.backpack.items.add((Item) c.getDeclaredConstructor().newInstance());
		DragonPendant.Five five = DragonPendant.fuse(hero);
		Assert.assertSame(five, Skills.get(hero, DragonPendant.Five.class));
		Assert.assertNull("a pendant was left", hero.belongings.getItem(DragonPendant.class));
		Assert.assertFalse(five.isOn());
		press(five, hero);
		Assert.assertTrue(five.isOn());
		Assert.assertNotNull("the dragon didn't come", DragonBond.out());

		reload();
		hero = Dungeon.hero;
		five = Skills.get(hero, DragonPendant.Five.class);
		Assert.assertTrue("it was turned off by loading", five.isOn());
		Skills all = hero.buff(Skills.class);
		if (DragonBond.out() == null) all.act();
		Dragon d = DragonBond.out();
		Assert.assertNotNull("the dragon was lost by loading", d);
		//what Dragon.die does, without the sprite it needs
		DragonBond.of(hero, Dragon.Kind.FIVE).fallen(d);
		d.leave();
		Assert.assertEquals(DragonBond.REST, five.rest());
		for (int i = 0; i < DragonBond.REST - 1; i++) all.act();
		Assert.assertNull("it came back too early", DragonBond.out());
		all.act();
		Assert.assertNotNull("it didn't come back", DragonBond.out());

		press(five, hero);
		Assert.assertFalse(five.isOn());
		Assert.assertNull("it didn't leave", DragonBond.out());
		for (int i = 0; i < 20; i++) all.act();
		Assert.assertNull("it came back while turned off", DragonBond.out());
	}

	private static void checkKnown( Hero hero ){
		for (Item i : hero.belongings.backpack.items){
			Assert.assertFalse("an ability stayed in the backpack: " + i.getClass().getSimpleName(), i instanceof Skill);
		}
		Assert.assertNotNull("the shout was not learnt", Skills.get(hero, NodItems.WarCry.class));
		Assert.assertNotNull("the orders were not learnt", Skills.get(hero, CommandWhistle.class));
		int known = 0;
		for (Skill s : Skills.of(hero)) if (s instanceof NodItems.WarCry || s instanceof CommandWhistle) known++;
		Assert.assertEquals("abilities learnt twice", 2, known);
	}

	private static Integer quickslotOf( Item item ){
		int slot = Dungeon.quickslot.getSlot(item);
		return slot < 0 ? null : slot;
	}

	//its button, without the screen that Skill.execute needs
	private static void press( Skill skill, Hero hero ) throws Exception {
		Method m = skill.getClass().getDeclaredMethod("use", Hero.class);
		m.setAccessible(true);
		m.invoke(skill, hero);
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
