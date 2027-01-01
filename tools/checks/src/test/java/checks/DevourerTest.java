package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Belly;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.BossPower;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.DevourAbilities;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Remains;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Swallow;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Trait;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.WndSkills;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.watabou.noosa.Group;
import static org.junit.Assert.assertTrue;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The Devourer: remains, several meals of a kind to master a trait, its health, hunger, subclasses, powers and saves. */
public class DevourerTest extends Check {

	private Hero hero;
	private Belly belly;

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	@Before
	public void newRun() throws Exception {
		Arena.open(HeroClass.DEVOURER, 3, 11);
		hero = Arena.hero;
		belly = Belly.of(hero);
		Arena.untilHero(null);
	}

	//dies next to the hero, who steps there and eats. The turns it took, or -1 if there was nothing
	private float kill( Mob mob ) throws Exception {
		int cell = hero.pos == Arena.middle ? Arena.at(1, 0) : Arena.middle;
		Arena.put(mob, cell);
		mob.die(hero);
		if (remains(cell) == null) return -1;
		//what it dropped lies on top
		Heap h = Dungeon.level.heaps.get(cell);
		for (Item i : h.items.toArray(new Item[0])) if (!(i instanceof Remains)) h.remove(i);
		float before = Actor.now();
		if (hero.handle(cell)) hero.next();
		Arena.untilHero(null);
		Assert.assertNull("it wasn't eaten", remains(cell));
		return Actor.now() - before - 1f; //the step
	}

	private static Remains remains( int cell ){
		Heap h = Dungeon.level.heaps.get(cell);
		if (h != null) for (Item i : h.items) if (i instanceof Remains) return (Remains) i;
		return null;
	}

	//the point of the class: one meal teaches nothing, and only several of the same kind master it
	@Test
	public void masteryNeedsSeveralMeals() throws Exception {
		int[] ranks = { 0, 1, 1, 2, 2, 2, 3, 3 };
		for (int i = 0; i < ranks.length; i++){
			kill(new Rat());
			Assert.assertEquals("meals counted", i + 1, belly.meals(Trait.RAT));
			Assert.assertEquals("rank after " + (i + 1) + " meals", ranks[i], belly.rank(Trait.RAT));
		}
		kill(new Crab());
		Assert.assertEquals("another family moved the rat's trait", 8, belly.meals(Trait.RAT));
		Assert.assertEquals("a single crab taught something", 0, belly.rank(Trait.CRAB));
	}

	@Test
	public void healthComesFromFood() throws Exception {
		Assert.assertEquals("starting health", 15, hero.HT);
		Assert.assertEquals("starts hurt", hero.HT, hero.HP);
		kill(new Rat());
		Assert.assertEquals("a new species", 17, hero.HT);
		kill(new Rat());
		kill(new Rat());
		Assert.assertEquals("the same one again gives less: 2 + 1/2 + 1/3", 17, hero.HT);
		kill(new Rat());
		Assert.assertEquals("2 + 1/2 + 1/3 + 1/4", 18, hero.HT);
		kill(new Snake());
		Assert.assertEquals("a second species", 20, hero.HT);
		hero.lvl = 11;
		hero.updateHT(false);
		Assert.assertEquals("levels give 4", 60, hero.HT);
		int before = belly.healthGained();
		kill(new Goo());
		Assert.assertEquals("a boss gives 5", before + 5, belly.healthGained());
	}

	@Test
	public void eatingTakesTwoTurnsAndRotsInTen() throws Exception {
		Assert.assertEquals(2f, kill(new Rat()), 0.01f);
		int far = Arena.at(5, 0);
		Arena.put(new Rat(), far).die(hero);
		for (int i = 0; i < 8; i++){ hero.rest(false); Arena.untilHero(null); }
		Assert.assertNotNull("they rotted too soon", Dungeon.level.heaps.get(far));
		for (int i = 0; i < 4; i++){ hero.rest(false); Arena.untilHero(null); }
		Heap h = Dungeon.level.heaps.get(far);
		if (h != null) for (Item i : h.items) Assert.assertFalse("they never rot", i instanceof Remains);
	}

	@Test
	public void summonedCreaturesGiveNothing() throws Exception {
		Swarm copy = new Swarm();
		copy.EXP = 0;
		Assert.assertEquals("a copy left remains", -1f, kill(copy), 0f);
		Assert.assertEquals(0, belly.speciesEaten());
	}

	@Test
	public void otherHeroesSeeNoRemains() throws Exception {
		Arena.open(HeroClass.WARRIOR, 3, 11);
		hero = Arena.hero;
		Rat rat = Arena.put(new Rat(), Arena.at(1, 0));
		rat.die(hero);
		Heap h = Dungeon.level.heaps.get(Arena.at(1, 0));
		if (h != null) for (Item i : h.items) Assert.assertFalse(i instanceof Remains);
		Assert.assertNull("a warrior has a belly", hero.buff(Belly.class));
		Assert.assertEquals(20, hero.HT);
	}

	@Test
	public void hungerAndFood() {
		Hunger hunger = Buff.affect(hero, Hunger.class);
		hunger.affectHunger(-200);
		int before = hunger.hunger();
		hunger.satisfy(100);
		Assert.assertEquals("plain food fills half", before - 50, hunger.hunger());
	}

	@Test
	public void badMealsPoison() throws Exception {
		hero.HP = hero.HT = 200;
		Arena.put(new Spinner(), Arena.at(1, 0)).die(hero);
		int cell = Arena.at(1, 0);
		Remains r = remains(cell);
		Assert.assertNotNull(r);
		Assert.assertTrue("there is no warning", r.desc().contains(Messages.get(r, "bad")));
		r.bite(hero).doPickUp(hero, cell);
		Assert.assertNotNull("a spider doesn't poison", hero.buff(Poison.class));
	}

	//a trait with no room waits for the player's choice, and is not lost
	@Test
	public void fourTraitsAtOnce() throws Exception {
		Mob[][] kinds = { {new Rat(), new Rat()}, {new Snake(), new Snake()}, {new Gnoll(), new Gnoll()}, {new Crab(), new Crab()}, {new Bat(), new Bat()} };
		for (Mob[] two : kinds) for (Mob m : two) kill(m);
		Assert.assertEquals(4, belly.active().size());
		Assert.assertEquals("the fifth is active", 0, belly.rank(Trait.BAT));
		Assert.assertEquals("the fifth was forgotten", 1, belly.learnt(Trait.BAT));
		belly.replace(Trait.RAT, Trait.BAT);
		Assert.assertEquals(1, belly.rank(Trait.BAT));
		Assert.assertEquals(0, belly.rank(Trait.RAT));
		Assert.assertEquals("what it ate was lost", 2, belly.meals(Trait.RAT));

		hero.subClass = HeroSubClass.CHIMERA;
		belly.take(Trait.RAT);
		Assert.assertEquals("a chimera holds more", 5, belly.active().size());
		hero.subClass = HeroSubClass.GLUTTON;
		hero.rest(false);
		Arena.untilHero(null);
		Assert.assertEquals("a glutton holds fewer", 3, belly.active().size());
	}

	//by itself, when a blow leaves it weak enough; then the stomach rests
	@Test
	public void gluttonSwallowsByItself() throws Exception {
		hero.subClass = HeroSubClass.GLUTTON;
		hero.rest(false);
		Arena.untilHero(null);
		Swallow s = Skills.get(hero, Swallow.class);
		Assert.assertNotNull("the glutton can't swallow", s);
		Assert.assertEquals("it has a button", Skill.Kind.PASSIVE, s.kind());
		Brute brute = Arena.put(new Brute(), Arena.at(1, 0));
		blow(brute);
		Assert.assertTrue("a healthy brute went down", brute.isAlive());
		Assert.assertEquals("it was spent for nothing", 0, s.rest());
		brute.HP = brute.HT / 5;
		blow(brute);
		Assert.assertFalse(Dungeon.level.mobs.contains(brute));
		Assert.assertEquals("it wasn't eaten", 1, belly.meals(Trait.BRUTE));
		Assert.assertEquals(2, hero.buff(Belly.Bulk.class).size());
		Assert.assertTrue("no rest", s.rest() > 0);
		Brute second = Arena.put(new Brute(), Arena.at(0, 1));
		second.HP = second.HT / 5;
		blow(second);
		Assert.assertTrue("it swallowed while resting", second.isAlive());

		newRun();
		hero.subClass = HeroSubClass.GLUTTON;
		hero.rest(false);
		Arena.untilHero(null);
		for (Mob m : new Mob[]{ new Goo(), new Spinner() }){
			Arena.put(m, Arena.at(1, 0));
			m.HP = Math.max(1, m.HT / 6);
			blow(m);
			Assert.assertTrue(m + " was swallowed", m.isAlive());
			Dungeon.level.mobs.remove(m);
			com.shatteredpixel.shatteredpixeldungeon.actors.Actor.remove(m);
		}
	}

	//what a landed blow sets off, without its damage, and the turn after it
	private void blow( Mob mob ) throws Exception {
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Traits.attack(belly, hero, mob, 0);
		hero.rest(false);
		Arena.untilHero(null);
	}

	@Test
	public void onlyBossesGiveAbilitiesToPress() throws Exception {
		for (HeroSubClass sub : new HeroSubClass[]{ HeroSubClass.CHIMERA, HeroSubClass.GLUTTON }){
			newRun();
			hero.subClass = sub;
			for (Trait t : Trait.values()) for (int i = 0; i < 7; i++) learn(t);
			hero.rest(false);
			Arena.untilHero(null);
			for (Skill s : Skills.of(hero)){
				if (s instanceof Belly.Look || s instanceof BossPower) continue; //the list of traits, and the bosses'
				Assert.assertEquals(sub + ": " + s.getClass(), Skill.Kind.PASSIVE, s.kind());
			}
		}
	}

	private void learn( Trait t ) throws Exception {
		java.lang.reflect.Field f = Belly.class.getDeclaredField("meals");
		f.setAccessible(true);
		@SuppressWarnings("unchecked") java.util.Map<Trait, Integer> meals = (java.util.Map<Trait, Integer>) f.get(belly);
		meals.merge(t, 1, Integer::sum);
		if (!belly.active().contains(t)) belly.take(t);
	}

	//farther with each rank; only steps, only out of sight
	@Test
	public void gnollHearing() throws Exception {
		int[] ranges = { 0, 5, 8, 12 };
		int meals = 0;
		for (int rank = 0; rank <= 3; rank++){
			while (rank > 0 && meals < Trait.MEALS[rank - 1]){ learn(Trait.GNOLL); meals++; }
			Assert.assertEquals(ranges[rank], belly.value(Trait.GNOLL));
		}
		belly.letGo(Trait.GNOLL);
		Assert.assertEquals("no trait, no hearing", 0, steps(new Rat(), 4, true));
		belly.take(Trait.GNOLL);
		Assert.assertEquals("steps close by", 1, steps(new Rat(), 4, true));
		Assert.assertEquals("one in sight", 0, steps(new Rat(), 4, false));
		Assert.assertEquals("a bat makes no steps", 0, steps(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat(), 4, true));
	}

	//it walks one cell, in the dark or in view
	private int steps( Mob mob, int far, boolean dark ) throws Exception {
		Arena.put(mob, Arena.at(far, 0));
		mob.state = mob.PASSIVE;
		belly.act();
		mob.pos = Arena.at(far, 1);
		java.util.Arrays.fill(Dungeon.level.heroFOV, !dark);
		belly.act();
		int heard = belly.hearing.steps().size();
		Dungeon.level.mobs.remove(mob);
		com.shatteredpixel.shatteredpixeldungeon.actors.Actor.remove(mob);
		return heard;
	}

	@Test
	public void theTextAtARankHasOneNumber(){
		for (Trait t : Trait.values()) for (int r = 1; r <= 3; r++) Assert.assertFalse(t + ": " + t.desc(r), t.desc(r).matches("(?s).*\\d%?/\\d.*"));
		assertTrue(Trait.SPIDER.desc(2).contains("25%") && !Trait.SPIDER.desc(2).contains("15%"));
	}

	@Test
	public void fireImmunityFromTheFirstRank() throws Exception {
		Assert.assertFalse(hero.isImmune(Burning.class));
		for (int i = 0; i < 2; i++) kill(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental.FireElemental());
		Assert.assertTrue(hero.isImmune(Burning.class));
	}

	//each one works on enemies around, and isn't spent when there is nobody
	@Test
	public void everyBossPower() throws Exception {
		List<String> faults = new ArrayList<>();
		for (BossPower.Boss b : BossPower.Boss.values()){
			try {
				newRun();
				hero.lvl = 20;
				hero.updateHT(true);
				hero.HP = hero.HT / 2;
				BossPower p = BossPower.of(b);
				Skills.learn(hero, p);
				if (b == BossPower.Boss.GOO) Assert.assertFalse("spent with nobody near", p.unleash(hero, hero.pos));
				Brute[] foes = new Brute[3];
				for (int i = 0; i < 3; i++){
					foes[i] = Arena.hunting(new Brute(), Arena.at(i == 2 ? 2 : 1, i == 0 ? 0 : i == 1 ? 1 : 0));
					foes[i].HP = foes[i].HT = 500;
				}
				Dungeon.observe();
				int cell = b == BossPower.Boss.TENGU ? Arena.at(-4, 0) : b == BossPower.Boss.CERBERUS ? Arena.at(1, 0) : Arena.at(1, 1);
				Assert.assertTrue("it did nothing", p.unleash(hero, cell));
				Assert.assertTrue("no rest", p.rest() > 0);
				for (int i = 0; i < 4; i++){
					Arena.untilHero(Arena::checkEveryone);
					hero.HP = hero.HT;
					hero.rest(false);
				}
				Skills.learn(hero, BossPower.of(b));
				int known = 0;
				for (Skill s : Skills.of(hero)) if (s instanceof BossPower) known++;
				Assert.assertEquals("learnt twice", 1, known);
			} catch (Throwable t){
				faults.add(b + ": " + t);
			}
		}
		Assert.assertEquals(String.join("\n", faults), 0, faults.size());
	}

	@Test
	public void everyArmorAbility() throws Exception {
		for (HeroSubClass sub : new HeroSubClass[]{ HeroSubClass.CHIMERA, HeroSubClass.GLUTTON }){
			for (int n = 0; n < 3; n++){
				newRun();
				hero.subClass = sub;
				hero.lvl = 25;
				hero.updateHT(true);
				ClassArmor armor = ClassArmor.upgrade(hero, hero.belongings.armor());
				hero.belongings.armor = armor;
				armor.charge = 100;
				hero.armorAbility = HeroClass.DEVOURER.armorAbilities()[n];
				hero.armorAbility.getClass();
				Brute foe = Arena.hunting(new Brute(), Arena.at(3, 0));
				foe.HP = foe.HT = 400;
				Dungeon.observe();
				hero.armorAbility.use(armor, hero);
				if (hero.armorAbility.targetingPrompt() != null) com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.handleCell(foe.pos);
				Assert.assertTrue(sub + " " + hero.armorAbility.name() + " wasn't used: " + Arena.said(), armor.charge < 100);
				if (hero.armorAbility instanceof DevourAbilities.LongTongue) Assert.assertEquals("not pulled", Arena.at(1, 0), foe.pos);
				else if (hero.armorAbility instanceof DevourAbilities.Spew) Assert.assertTrue("not hurt", foe.HP < 400);
				else {
					Arena.untilHero(null);
					Arena.put(new Rat(), Arena.at(0, 1)).die(hero);
					Assert.assertEquals("not eaten during the frenzy", 1, belly.meals(Trait.RAT));
				}
				Arena.untilHero(Arena::checkEveryone);
			}
		}
	}

	//a fight with every trait mastered, so that each one runs
	@Test
	public void everyTraitInAFight() throws Exception {
		hero.subClass = HeroSubClass.CHIMERA;
		hero.lvl = 20;
		java.lang.reflect.Field active = Belly.class.getDeclaredField("active"), meals = Belly.class.getDeclaredField("meals");
		active.setAccessible(true);
		meals.setAccessible(true);
		for (Trait t : Trait.values()){
			((java.util.Map<Trait, Integer>) meals.get(belly)).put(t, 9);
		}
		int n = Trait.values().length;
		for (int turn = 0; turn < 150; turn++){
			//six at a time, going round
			if (turn % 10 == 0){
				((List<Trait>) active.get(belly)).clear();
				for (int i = 0; i < 6; i++) belly.take(Trait.values()[(turn/10*2 + i) % n]);
			}
			hero.HT = 400;
			hero.HP = 130;
			Arena.untilHero(Arena::checkEveryone);
			if (Arena.level.mobs.isEmpty()) Arena.hunting(turn % 2 == 0 ? new Brute() : new Thief(), Arena.at(1, 0));
			Mob m = Arena.level.mobs.iterator().next();
			if (hero.handle(m.pos)) hero.next();
			else hero.rest(false);
		}
	}

	@Test
	public void everyNameAndTextExists() throws Exception {
		List<String> faults = new ArrayList<>();
		Set<String> classes = new HashSet<>();
		for (Class<?> c : ConsistencyTest.all(Mob.class)) classes.add(c.getSimpleName());
		List<String> texts = new ArrayList<>();
		for (Trait t : Trait.values()){
			for (String s : t.species()) if (!classes.contains(s)) faults.add(t + ": there is no enemy called " + s);
			texts.add(t.title());
			texts.add(t.desc());
		}
		for (Trait.Blend b : Trait.Blend.values()){
			texts.add(b.title());
			texts.add(b.desc());
		}
		for (BossPower.Boss b : BossPower.Boss.values()){
			for (String s : b.species()) if (!classes.contains(s)) faults.add(b + ": there is no boss called " + s);
			texts.add(BossPower.of(b).name());
			texts.add(BossPower.of(b).info());
		}
		for (String s : texts) if (s.contains(Messages.NO_TEXT_FOUND)) faults.add("missing text");
		Assert.assertEquals(String.join("\n", faults), 0, faults.size());
	}

	//with every boss's power the list scrolls, and a scrolling pane takes the touches meant for the buttons in it
	@Test
	public void theLongListOfAbilitiesCanBePressed() throws Exception {
		for (BossPower.Boss b : BossPower.Boss.values()) Skills.learn(hero, BossPower.of(b));
		hero.HP = 1;
		int tall = PixelScene.uiCamera.height;
		PixelScene.uiCamera.height = 240; //a small phone
		WndSkills wnd = new WndSkills();
		PixelScene.uiCamera.height = tall;
		ScrollPane pane = null;
		for (Object o : (List<?>) Arena.field(Group.class, "members").get(wnd)) if (o instanceof ScrollPane) pane = (ScrollPane) o;
		Assert.assertNotNull("it doesn't scroll", pane);
		Assert.assertTrue(pane.content().height() > pane.height());
		//down the column of the buttons until the heart's own is pressed
		BossPower heart = null;
		for (Skill s : Skills.of(hero)) if (s instanceof BossPower && ((BossPower) s).boss() == BossPower.Boss.HEART) heart = (BossPower) s;
		for (float y = 0; y < pane.content().height() && heart.rest() == 0; y += 10){
			pane.onClick(pane.width() - 10, y);
			Arena.untilHero(null);
		}
		Assert.assertTrue("its button does nothing", heart.rest() > 0);
	}

	@Test
	public void survivesASave() throws Exception {
		for (int i = 0; i < 4; i++) kill(new Rat());
		kill(new Goo());
		int health = hero.HT;
		Arena.put(new Crab(), Arena.at(3, 3)).die(hero);
		Mob.holdAllies(Dungeon.level);
		Dungeon.saveAll();
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
		hero = Dungeon.hero;
		belly = Belly.of(hero);
		Assert.assertEquals(4, belly.meals(Trait.RAT));
		Assert.assertEquals(2, belly.rank(Trait.RAT));
		Assert.assertEquals(health, hero.HT);
		hero.updateHT(false);
		Assert.assertEquals("the health was lost", health, hero.HT);
		BossPower p = Skills.get(hero, BossPower.class);
		Assert.assertNotNull("the boss's power was lost", p);
		Assert.assertEquals(BossPower.Boss.GOO, p.boss());
		boolean left = false;
		for (Heap h : Dungeon.level.heaps.valueList()) for (Item i : h.items) if (i instanceof Remains) left |= i.name().contains(Messages.get(Crab.class, "name"));
		Assert.assertTrue("the remains on the floor were lost", left);
	}

	@Test
	public void theLevelUpMessageSaysTheHealthGained(){
		com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.heroClass = com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.DEVOURER;
		assertTrue(com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks.levelUp(com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero).contains("+4"));
		com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.heroClass = com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.WARRIOR;
		assertTrue(com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks.levelUp(com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero).contains("+5"));
	}
}
