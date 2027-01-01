package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.challenges.MoreChallenges;
import com.shatteredpixel.shatteredpixeldungeon.fork.challenges.MoreChallenges.Chal;
import com.shatteredpixel.shatteredpixeldungeon.fork.challenges.WndMoreChallenges;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Jose, Dec 29 2026: "For the run mutators, make sure to compare them to the existent challenges, and the ones that
 * differ add them along as additional challenges." These are the 23 that differ from Shattered's nine, our oaths and the
 * boss rush (ideas from Too Cruel Pixel Dungeon Trials, our own code). Each check turns one on and looks for its effect;
 * with none chosen nothing changes (ConsistencyTest and RecordedFightsTest keep the rest of the game as it was).
 */
public class MoreChallengesTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	@Before
	public void clean() throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
		MoreChallenges.clearChosen();
	}

	@After
	public void off() throws Exception {
		MoreChallenges.clearChosen();
		MoreChallenges.reset();
	}

	private static void choose( Chal... chals ){
		MoreChallenges.clearChosen();
		for (Chal c : chals) MoreChallenges.choose(c, true);
	}

	//a whole floor as the game makes it, with what is chosen now
	private static Level madeFloor( int depth, int seed ) throws Exception {
		//no game screen left by a check before: floors are made without one
		Arena.field(com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class, "scene").set(null, null);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		return Dungeon.newLevel();
	}

	private static int count( Level level, int terrain ){
		int n = 0;
		for (int t : level.map) if (t == terrain) n++;
		return n;
	}

	// ---- choosing and keeping them ----

	@Test
	public void noneUnlessChosen() throws Exception {
		madeFloor(2, 4000);
		Assert.assertEquals(0, MoreChallenges.count());
		Assert.assertEquals(1f, MoreChallenges.scoreMulti(), 0.0001f);
		for (Chal c : Chal.values()) Assert.assertFalse(c + " is on without being chosen", MoreChallenges.on(c));
	}

	@Test
	public void chosenOnesGoIntoTheRunAndItsSave() throws Exception {
		choose(Chal.HORDE, Chal.DROUGHT);
		madeFloor(2, 4001);
		Assert.assertTrue(MoreChallenges.on(Chal.HORDE));
		Assert.assertTrue(MoreChallenges.on(Chal.DROUGHT));
		Assert.assertEquals(2, MoreChallenges.count());
		Assert.assertEquals(1.21f, MoreChallenges.scoreMulti(), 0.0001f);
		Assert.assertEquals("the in-game number counts ours with Shattered's", 2, ForkHooks.challengeCount());

		Bundle quests = new Bundle();
		ForkHooks.storeQuests(quests);
		MoreChallenges.clearChosen();
		ForkHooks.resetQuests();
		Assert.assertEquals(0, MoreChallenges.count());
		ForkHooks.restoreQuests(quests);
		Assert.assertTrue("a saved run lost its challenges", MoreChallenges.on(Chal.HORDE) && MoreChallenges.on(Chal.DROUGHT));

		//a run saved before they existed has none
		ForkHooks.resetQuests();
		ForkHooks.restoreQuests(new Bundle());
		Assert.assertEquals(0, MoreChallenges.count());

		//a new run with nothing chosen leaves the last run's behind
		madeFloor(2, 4001);
		Assert.assertEquals(0, MoreChallenges.count());
	}

	@Test
	public void everyChallengeHasItsTexts() throws Exception {
		for (Chal c : Chal.values()){
			String name = Messages.get(MoreChallenges.class, c.key());
			String desc = Messages.get(MoreChallenges.class, c.key() + "_desc");
			Assert.assertFalse(c + " has no name", name.startsWith("!!!") || name.isEmpty());
			Assert.assertFalse(c + " has no description", desc.startsWith("!!!") || desc.isEmpty());
		}
		for (MoreChallenges.Group g : MoreChallenges.Group.values()){
			Assert.assertFalse(Messages.get(WndMoreChallenges.class, g.key()).startsWith("!!!"));
		}
	}

	// ---- enemies ----

	@Test
	public void hordeDoublesTheEnemies() throws Exception {
		int usual = 0, horde = 0;
		for (int seed = 4010; seed < 4016; seed++) usual += madeFloor(3, seed).mobs.size();
		choose(Chal.HORDE);
		for (int seed = 4010; seed < 4016; seed++) horde += madeFloor(3, seed).mobs.size();
		Assert.assertEquals(16, MoreChallenges.mobLimit(8));
		Assert.assertTrue("enemies " + horde + " against " + usual, 2 * horde >= 3 * usual);
	}

	@Test
	public void colosseumMakesEveryEnemyAChampion() throws Exception {
		choose(Chal.COLOSSEUM);
		Level level = madeFloor(3, 4011);
		int enemies = 0;
		for (Mob m : level.mobs){
			if (m.alignment != Mob.Alignment.ENEMY || m instanceof Mimic) continue;
			enemies++;
			Assert.assertEquals(m.getClass().getSimpleName() + " should be one champion", 1, m.buffs(ChampionEnemy.class).size());
		}
		Assert.assertTrue("the floor had no enemies to look at", enemies > 0);
	}

	@Test
	public void migrationBringsEnemiesFromBelow() throws Exception {
		List<Class<?>> prison = Arrays.asList(Skeleton.class, Thief.class, DM100.class, Guard.class, Necromancer.class);
		madeFloor(1, 4012);
		for (Class<?> c : MobSpawner.getMobRotation(1)) Assert.assertFalse(prison.contains(c));
		choose(Chal.GREAT_MIGRATION);
		madeFloor(1, 4012);
		boolean any = false;
		for (Class<?> c : MobSpawner.getMobRotation(1)) any |= prison.contains(c) || c.getSuperclass() != null && prison.contains(c.getSuperclass());
		Assert.assertTrue("floor 1 has no prison enemies with the great migration", any);
		//never past the halls
		Assert.assertFalse(MobSpawner.getMobRotation(24).isEmpty());
	}

	@Test
	public void invasionShiftsTwoFloors() throws Exception {
		choose(Chal.INVASION);
		madeFloor(1, 4013);
		boolean gnolls = false;
		for (int i = 0; i < 20; i++) for (Class<?> c : MobSpawner.getMobRotation(1)) gnolls |= c == Gnoll.class || Gnoll.class.isAssignableFrom(c);
		Assert.assertTrue("floor 1 doesn't get floor 3's gnolls", gnolls);
	}

	@Test
	public void mutagenMakesRareKindsCommon() throws Exception {
		choose(Chal.MUTAGEN);
		madeFloor(1, 4014);
		int rats = 0, rare = 0;
		for (int i = 0; i < 50; i++){
			for (Class<?> c : MobSpawner.getMobRotation(1)){
				if (c == Rat.class) rats++;
				if (c == MobSpawner.RARE_ALTS.get(Rat.class)) rare++;
			}
		}
		Assert.assertTrue("albino rats are still rare: " + rare + " of " + (rats + rare), rare * 4 > rats + rare);
	}

	@Test
	public void insomniaLeavesNobodyAsleep() throws Exception {
		choose(Chal.INSOMNIA);
		for (int seed = 4020; seed < 4025; seed++){
			for (Mob m : madeFloor(4, seed).mobs){
				if (m.alignment == Mob.Alignment.ENEMY) Assert.assertNotSame(m.getClass().getSimpleName() + " sleeps", m.SLEEPING, m.state);
			}
		}
	}

	@Test
	public void enemiesWaitAtTheStairs() throws Exception {
		choose(Chal.IN_YOUR_FACE);
		Level level = madeFloor(3, 4026);
		int beside = 0;
		for (Mob m : level.mobs) if (level.adjacent(m.pos, level.entrance()) && m.alignment == Mob.Alignment.ENEMY) beside++;
		Assert.assertTrue("no enemy waits beside the stairs", beside >= 1);
	}

	@Test
	public void repopulationIsFasterOnEmptyFloors() throws Exception {
		choose(Chal.REPOPULATION);
		Arena.floor(HeroClass.WARRIOR, 3, 30);
		Level level = Arena.level;
		Assert.assertEquals("an empty floor fills at once", 1f, ForkHooks.respawnCooldown(level, 50f), 0.0001f);
		for (int i = 0; i < level.mobLimit(); i++) Arena.put(new Rat(), Arena.at(i % 5 - 2, i / 5 + 1));
		float full = level.mobCount() / (float)level.mobLimit();
		Assert.assertTrue("the rats didn't fill the floor", full >= 0.8f);
		Assert.assertEquals("a full floor keeps about the usual pace", 50f * (full - 0.1f) / 0.9f, ForkHooks.respawnCooldown(level, 50f), 0.01f);
	}

	@Test
	public void hydraGrowsTwoHeads() throws Exception {
		choose(Chal.HYDRA);
		Arena.open(HeroClass.WARRIOR, 3, 31);
		//a real floor's spawn cells: the arena is one big room
		Rat rat = Arena.put(new Rat(), Arena.at(1, 0));
		int before = Arena.level.mobCount();
		rat.die(Dungeon.hero);
		Assert.assertEquals("a kill should bring two new enemies", before + 1, Arena.level.mobCount());
	}

	// ---- combat ----

	@Test
	public void noSurprisesWhenPrepared() throws Exception {
		Arena.floor(HeroClass.WARRIOR, 3, 32);
		Rat rat = Arena.put(new Rat(), Arena.at(1, 0));
		rat.state = rat.SLEEPING;
		Assert.assertTrue("a sleeping rat should be surprised", rat.surprisedBy(Dungeon.hero));
		choose(Chal.PREPARED_ENEMIES);
		Arena.floor(HeroClass.WARRIOR, 3, 32);
		rat = Arena.put(new Rat(), Arena.at(1, 0));
		rat.state = rat.SLEEPING;
		Assert.assertFalse("prepared enemies can't be surprised", rat.surprisedBy(Dungeon.hero));
	}

	@Test
	public void revengeEnragesWhoSawIt() throws Exception {
		choose(Chal.REVENGE_FURY);
		Arena.open(HeroClass.WARRIOR, 3, 33);
		Rat dying = Arena.put(new Rat(), Arena.at(1, 0));
		Rat witness = Arena.put(new Rat(), Arena.at(3, 0));
		Arena.look(witness);
		dying.die(Dungeon.hero);
		Assert.assertNotNull("the rat that saw it isn't enraged", witness.buff(MoreChallenges.RevengeFury.class));
		Assert.assertEquals(20f, MoreChallenges.attackDamage(witness, 10f), 0.0001f);
		Assert.assertEquals(12, MoreChallenges.charDamaged(witness, 10));
	}

	@Test
	public void rottenLuckNeverRollsHigher() throws Exception {
		choose(Chal.ROTTEN_LUCK);
		Arena.floor(HeroClass.WARRIOR, 3, 34);
		Sword sword = new Sword();
		int sum = 0;
		for (int i = 0; i < 400; i++){
			int d = MoreChallenges.weaponRolled(Dungeon.hero, sword, sword.max());
			Assert.assertTrue(d <= sword.max());
			sum += d;
		}
		Assert.assertTrue("rolls don't come out lower", sum < 400 * sword.max());
	}

	@Test
	public void bloodbagTurnsWoundsIntoBleeding() throws Exception {
		choose(Chal.BLOODBAG);
		Arena.open(HeroClass.WARRIOR, 3, 35);
		int hp = Dungeon.hero.HP;
		Dungeon.hero.damage(10, new Rat());
		Assert.assertEquals("the hit hurt at once", hp, Dungeon.hero.HP);
		Bleeding b = Dungeon.hero.buff(Bleeding.class);
		Assert.assertNotNull("no bleeding", b);
		//half of what was left of the hit once the other defenses took their part
		Assert.assertTrue("bleeding " + b.level(), b.level() > 0f && b.level() <= 5f);
	}

	@Test
	public void arrowheadStacksOnKills() throws Exception {
		choose(Chal.ARROWHEAD);
		Arena.open(HeroClass.WARRIOR, 3, 36);
		Arena.put(new Rat(), Arena.at(1, 0)).die(Dungeon.hero);
		Arena.put(new Rat(), Arena.at(2, 0)).die(Dungeon.hero);
		MoreChallenges.Arrowhead a = Dungeon.hero.buff(MoreChallenges.Arrowhead.class);
		Assert.assertNotNull(a);
		Assert.assertEquals(2, a.stacks);
		Assert.assertEquals(12f, MoreChallenges.attackDamage(Dungeon.hero, 10f), 0.0001f);
		Assert.assertEquals(16, MoreChallenges.heroDamaged(Dungeon.hero, 10, new Rat()));
	}

	@Test
	public void onlyStraightLinesHurt() throws Exception {
		choose(Chal.CARDINAL);
		Arena.floor(HeroClass.WARRIOR, 3, 37);
		Rat straight = Arena.put(new Rat(), Arena.at(0, 3));
		Rat diagonal = Arena.put(new Rat(), Arena.at(2, 3));
		Assert.assertEquals(5, MoreChallenges.charDamaged(straight, 5));
		Assert.assertEquals(0, MoreChallenges.charDamaged(diagonal, 5));
		int hp = diagonal.HP;
		diagonal.damage(3, Dungeon.hero);
		Assert.assertEquals("a rat off the lines was hurt", hp, diagonal.HP);
	}

	// ---- items ----

	@Test
	public void upgradesStopAtThree() throws Exception {
		Arena.floor(HeroClass.WARRIOR, 3, 38);
		Sword sword = new Sword();
		sword.level(3);
		Assert.assertTrue(ForkHooks.canUpgrade(sword));
		choose(Chal.UPGRADE_CAP);
		Arena.floor(HeroClass.WARRIOR, 3, 38);
		Assert.assertFalse("+3 can still be upgraded", ForkHooks.canUpgrade(sword));
		sword.level(2);
		Assert.assertTrue("+2 can't be upgraded", ForkHooks.canUpgrade(sword));
	}

	@Test
	public void gearOnTheFloorsIsCursed() throws Exception {
		choose(Chal.CURSED_LOOT);
		int gear = 0;
		for (int seed = 4040; seed < 4046; seed++){
			Level level = madeFloor(3 + seed % 4, seed);
			for (Heap h : level.heaps.valueList()){
				if (h.type == Heap.Type.FOR_SALE) continue;
				for (Item i : h.items){
					if (i.unique) continue;
					if (i instanceof Weapon || i instanceof Armor || i instanceof Ring || i instanceof Wand || i instanceof Artifact){
						gear++;
						Assert.assertTrue(i.getClass().getSimpleName() + " on the floor isn't cursed", i.cursed);
					}
				}
			}
		}
		Assert.assertTrue("no gear was found to look at", gear > 0);
	}

	@Test
	public void plainChestsAreMimics() throws Exception {
		int chests = 0, mimics = 0;
		for (int seed = 4050; seed < 4070; seed++){
			for (Heap h : madeFloor(4, seed).heaps.valueList()) if (h.type == Heap.Type.CHEST) chests++;
		}
		choose(Chal.MIMIC_CHESTS);
		for (int seed = 4050; seed < 4070; seed++){
			Level level = madeFloor(4, seed);
			for (Heap h : level.heaps.valueList()) Assert.assertNotEquals("a plain chest is left", Heap.Type.CHEST, h.type);
			for (Mob m : level.mobs) if (m instanceof Mimic) mimics++;
		}
		Assert.assertTrue("there were no chests to look at", chests > 0);
		Assert.assertTrue("no mimics where the chests were", mimics >= chests);
	}

	// ---- floors ----

	@Test
	public void droughtDriesTheFloors() throws Exception {
		int water = 0, dry = 0, grass = 0, dryGrass = 0;
		for (int seed = 4100; seed < 4106; seed++){
			Level l = madeFloor(2, seed);
			water += count(l, Terrain.WATER);
			grass += count(l, Terrain.GRASS) + count(l, Terrain.HIGH_GRASS);
		}
		choose(Chal.DROUGHT);
		for (int seed = 4100; seed < 4106; seed++){
			Level l = madeFloor(2, seed);
			dry += count(l, Terrain.WATER);
			dryGrass += count(l, Terrain.GRASS) + count(l, Terrain.HIGH_GRASS);
		}
		//what the painter pours goes; rooms built around water (pipes, basins, bridges) keep theirs
		Assert.assertEquals(0.03f, ForkHooks.waterOrGrass(0.3f), 0.0001f);
		Assert.assertTrue("water " + dry + " of " + water, dry * 3 < water * 2);
		Assert.assertTrue("grass " + dryGrass + " of " + grass, dryGrass * 2 < grass);
	}

	@Test
	public void minefieldHasMoreTraps() throws Exception {
		int usual = 0, more = 0;
		for (int seed = 4110; seed < 4116; seed++) usual += madeFloor(3, seed).traps.valueList().size();
		choose(Chal.MORE_TRAPS);
		for (int seed = 4110; seed < 4116; seed++) more += madeFloor(3, seed).traps.valueList().size();
		//four times as many asked for, as many as the floor has room for
		Assert.assertEquals(12, ForkHooks.traps(3));
		Assert.assertTrue("traps " + more + " against " + usual, 2 * more >= 3 * usual);
	}

	@Test
	public void trapsGoOffAgain() throws Exception {
		Arena.floor(HeroClass.WARRIOR, 3, 39);
		int cell = Arena.at(3, 3);
		Arena.terrain(cell, Terrain.TRAP);
		Trap t = Arena.level.setTrap(new WornDartTrap().reveal(), cell);
		t.trigger();
		Assert.assertFalse("Shattered's traps go off once", t.active);

		choose(Chal.REPEATER);
		Arena.floor(HeroClass.WARRIOR, 3, 39);
		Arena.terrain(cell, Terrain.TRAP);
		t = Arena.level.setTrap(new WornDartTrap().reveal(), cell);
		t.trigger();
		t.trigger();
		Assert.assertTrue("the trap went quiet", t.active);
	}

	@Test
	public void theDeadLeaveTrapsAndBombs() throws Exception {
		choose(Chal.BODY_TRAPS, Chal.BOMBERMOB);
		Arena.open(HeroClass.WARRIOR, 3, 40);
		int cell = Arena.at(2, 2);
		Arena.put(new Rat(), cell).die(Dungeon.hero);
		Assert.assertNotNull("no trap where it died", Arena.level.traps.get(cell));
		Assert.assertEquals(Terrain.TRAP, Arena.level.map[cell]);
		Heap h = Arena.level.heaps.get(cell);
		Assert.assertNotNull("no bomb where it died", h);
		Assert.assertTrue(h.peek() instanceof Bomb);
		Assert.assertNotNull("the bomb isn't lit", ((Bomb) h.peek()).fuse);
		Actor.remove(((Bomb) h.peek()).fuse);
	}

	// ---- the window ----

	@Test
	public void theWindowsShowEveryChallenge() throws Exception {
		Arena.open(HeroClass.WARRIOR, 3, 41);
		new WndMoreChallenges(true);
		new WndMoreChallenges(false);
		int shown = 0;
		for (MoreChallenges.Group g : MoreChallenges.Group.values()){
			new WndMoreChallenges(true, g);
			for (Chal c : Chal.values()) if (c.group == g) shown++;
		}
		Assert.assertEquals(Chal.values().length, shown);
		ArrayList<String> keys = new ArrayList<>();
		for (Chal c : Chal.values()) keys.add(c.key());
		Assert.assertEquals("two challenges share a name", keys.size(), new java.util.HashSet<>(keys).size());
	}
}
