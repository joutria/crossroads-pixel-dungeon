package checks;

import com.watabou.noosa.Game;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.BoneMinion;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.CombatStyle;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalBoss;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

/**
 * Every enemy of the developer menu's list fights the hero for a while, turn by turn, on a floor with water, grass,
 * walls and a cloud of gas. Nothing may fail, stay waiting, share a cell or enter a wall.
 */
public class FightTest extends Check {

	private static final int TURNS = 40;
	//more, to look for rare faults: -Pruns=500 -Pseed=1000
	private static final int CROWDS = number("checks.runs", 60);
	private static final int FIRST = number("checks.seed", 0);

	/** How each fight ended, for RecordedFightsTest. */
	static final List<String> played = new ArrayList<>();

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
	}

	@Test
	public void everyEnemyFights() throws Exception {
		List<String> faults = new ArrayList<>();
		HeroClass[] heroes = HeroClass.values();
		int n = 0;
		for (Class<? extends Mob> cls : enemies()){
			String who = cls.getName().replaceAll(".*[.]", "");
			try {
				fight(cls, heroes[n % heroes.length], n);
				played.add(who + " against " + heroes[n % heroes.length] + " = " + Integer.toHexString(Arena.sum()));
			} catch (Throwable t){
				faults.add(fault(who + " against " + heroes[n % heroes.length], t));
			}
			n++;
		}
		Assert.assertTrue("too few enemies: " + n, n > 60);
		Assert.assertEquals(String.join("\n", faults), 0, faults.size());
	}

	private static void fight( Class<? extends Mob> cls, HeroClass hero, int seed ) throws Exception {
		Arena.floor(hero, 7, seed);
		for (int y = -6; y <= 6; y++){
			Arena.terrain(Arena.at(-4, y), y == 0 ? Terrain.DOOR : Terrain.WALL);
			for (int x = 1; x <= 3; x++) Arena.terrain(Arena.at(x, y), Terrain.WATER);
			for (int x = 5; x <= 7; x++) Arena.terrain(Arena.at(x, y), Terrain.GRASS);
		}
		Arena.level.buildFlagMaps();
		Arena.show();
		Mob mob = Arena.hunting(Reflection.newInstance(cls), Arena.at(3, 0));
		Blob.seed(Arena.at(0, 4), 60, ToxicGas.class);
		mob.HT = mob.HP = Math.max(mob.HT, 60);
		for (int turn = 0; turn < TURNS; turn++){
			healthy();
			if (!Arena.untilHero(Arena::checkEveryone)) return;
			Char target = nearest();
			if (turn % 5 == 4 || target == null) Arena.hero.rest(false);
			else if (Arena.hero.handle(target.pos)) Arena.hero.next();
			else Arena.hero.rest(false);
		}
	}

	/** Every subclass with all its talents, using its special attack whenever it can against three enemies at once. */
	@Test
	public void everyHeroFightsWithTheirSpecialAttack() throws Exception {
		List<String> faults = new ArrayList<>();
		int n = 0;
		for (HeroClass cls : HeroClass.values()){
			for (HeroSubClass sub : cls.subClasses()){
				String who = cls + " " + sub;
				n++;
				try {
					Arena.floor(cls, 7, 500 + n);
					Hero hero = Arena.hero;
					hero.subClass = sub;
					hero.lvl = 30;
					Talent.initSubclassTalents(hero);
					for (int tier = 0; tier < hero.talents.size(); tier++){
						for (Talent t : new ArrayList<>(hero.talents.get(tier).keySet())){
							while (hero.pointsInTalent(t) < t.maxPoints()) hero.upgradeTalent(t);
						}
					}
					Arena.show();
					CombatStyle.Style[] styles = CombatStyle.choices(hero);
					int used = 0, before = 0; //some styles get ready again by themselves
					for (int turn = 0; turn < 90; turn++){
						healthy();
						hero.HP -= 100; //some styles heal
						Assert.assertTrue("the hero fell", Arena.untilHero(Arena::checkEveryone));
						while (Arena.level.mobs.size() < 3) enemy(turn + Arena.level.mobs.size());
						int recharge = CombatStyle.cooldown(hero);
						if (recharge > before) used++;
						before = recharge;
						if (recharge == 0 && !CombatStyle.armed(hero)){
							CombatStyle.choose(hero, styles[used % styles.length]);
							if (!CombatStyle.armed(hero)) CombatStyle.toggle(hero);
							if (!hero.ready) continue; //it takes a turn to charge
						}
						Char target = nearest();
						if (CombatStyle.armed(hero)) prepare(hero, target);
						Item shooter = CombatStyle.armed(hero) ? shooter(hero) : null;
						if (target == null) hero.rest(false);
						else if (shooter != null){
							shooter.execute(hero, shooter instanceof SpiritBow ? SpiritBow.AC_SHOOT : MagesStaff.AC_ZAP);
							GameScene.handleCell(target.pos);
							Assert.assertFalse("the shot took no turn", hero.ready);
						}
						else if (hero.handle(target.pos)) hero.next();
						else hero.rest(false);
					}
					Assert.assertTrue("the special attack was hardly used: " + used, used >= 2);
					played.add(who + " = " + Integer.toHexString(Arena.sum()));
				} catch (Throwable t){
					faults.add(fault(who, t));
				}
			}
		}
		Assert.assertEquals(String.join("\n", faults), 0, faults.size());
	}

	//some special attacks need something to work on
	private static void prepare( Hero hero, Char target ){
		if (target == null) return;
		switch (CombatStyle.style(hero)){
			case VENOM:
				Buff.affect(target, Poison.class).set(5);
				break;
			case BONE:
				for (Mob m : Arena.level.mobs) if (m instanceof BoneMinion) return;
				ally(new BoneMinion(), hero.pos);
				break;
			case COMMAND:
				ally(new Crab(), target.pos);
				break;
			case SWEEP:
				for (Mob m : Arena.level.mobs) if (m != target && m.alignment == Char.Alignment.ENEMY) move(m, beside(hero.pos));
				break;
			case OVERLOAD:
				((MagesStaff) hero.belongings.weapon).gainCharge(5);
				break;
			case TWIN_SHOT: case PIERCE:
				move((Mob) target, hero.pos + 2);
				int cell = hero.pos + 3;
				for (Mob m : Arena.level.mobs) if (m != target && m.alignment == Char.Alignment.ENEMY) move(m, cell++);
				break;
		}
	}

	private static Item shooter( Hero hero ){
		switch (CombatStyle.style(hero)){
			case OVERLOAD:                return hero.belongings.weapon;
			case TWIN_SHOT: case PIERCE:  return hero.belongings.getItem(SpiritBow.class);
			default:                      return null;
		}
	}

	private static void ally( Mob m, int near ){
		int cell = beside(near);
		if (cell == -1) return;
		m.alignment = Char.Alignment.ALLY;
		m.HT = m.HP = 60;
		Arena.hunting(m, cell);
	}

	private static int beside( int cell ){
		for (int n : PathFinder.NEIGHBOURS8) if (Actor.findChar(cell + n) == null && Arena.level.passable[cell + n]) return cell + n;
		return -1;
	}

	private static void move( Mob m, int cell ){
		if (cell == -1 || Actor.findChar(cell) != null || !Arena.level.passable[cell]) return;
		m.pos = cell;
		m.sprite.place(cell);
	}

	private static void enemy( int n ){
		Mob mob = n % 3 == 0 ? new Gnoll() : n % 3 == 1 ? new Skeleton() : new Crab();
		for (int i = 0; ; i++){
			int cell = Arena.at(Random.IntRange(-3, 3), Random.IntRange(-3, 3));
			if (Actor.findChar(cell) != null) continue;
			mob.HT = mob.HP = 60;
			Arena.hunting(mob, cell);
			return;
		}
	}

	/** Leaving the workshop or the tutorial in the middle of a turn: the hero is there until the floor is closed (v2.7.27). */
	@Test
	public void leavingWaitsForTheTurn() throws Exception {
		for (Class<?> place : new Class<?>[]{ Workshop.class, Tutorial.class }){
			Arena.open(HeroClass.WARRIOR, 3, 5);
			Method leave = place.getDeclaredMethod("leave");
			leave.setAccessible(true);
			leave.invoke(null);
			Assert.assertTrue("nothing changes the screen", Game.switchingScene());
			Assert.assertSame("the hero is gone while the floor is still open: " + place.getSimpleName(), Arena.hero, Dungeon.hero);
		}
	}

	/** An ascension slow enough for the whole floor to be called every turn. */
	private static void slow( AscensionChallenge ascension ){
		try {
			Arena.field(AscensionChallenge.class, "stacks").setFloat(ascension, 3);
		} catch (ReflectiveOperationException e){
			throw new AssertionError(e);
		}
	}

	/** An alarm wakes everyone, and a rival that notices calls its helpers in the middle of it: the game closed (v2.7.27). */
	@Test
	public void rivalsCanBeWokenByAnAlarm() throws Exception {
		Runnable[] alarms = {
				() -> new AlarmTrap().set(Arena.middle).activate(),
				() -> new GuardianTrap().set(Arena.middle).activate(),
				() -> new CursedWand.Alarm().effect(null, Arena.hero, null, false),
				() -> {
					slow(Buff.affect(Arena.hero, AscensionChallenge.class));
					AscensionChallenge.beckonEnemies();
				}
		};
		int helpers = 0;
		for (Runnable alarm : alarms){
			for (Class<? extends Mob> cls : enemies()){
				if (!RivalBoss.class.isAssignableFrom(cls)) continue;
				Arena.open(HeroClass.WARRIOR, 7, 3);
				for (int i = 0; i < 4; i++) Arena.put(new Gnoll(), Arena.at(-9, i));
				Mob rival = Arena.put(Reflection.newInstance(cls), Arena.at(9, 0));
				rival.state = rival.SLEEPING;
				for (int i = 0; i < 4; i++) Arena.put(new Gnoll(), Arena.at(-9, -1 - i));
				int before = Arena.level.mobs.size();
				alarm.run();
				if (Arena.level.mobs.size() > before) helpers++;
			}
		}
		Assert.assertTrue("no rival called anyone", helpers >= alarms.length);
	}

	/** Eight creatures of any kind and side at once, with random states, gases and terrain, between them and the hero. */
	@Test
	public void crowdsFight() throws Exception {
		List<String> faults = new ArrayList<>();
		List<Class<? extends Mob>> all = enemies();
		int total = 0;
		for (int seed = FIRST; seed < FIRST + CROWDS; seed++){
			StringBuilder who = new StringBuilder("crowd " + seed + ":");
			try {
				crowd(seed, all, who);
				total = 31 * total + Arena.sum();
				played.add("crowd " + seed + " = " + Integer.toHexString(Arena.sum()));
			} catch (Throwable t){
				faults.add(fault(who.toString(), t));
			}
		}
		System.out.println(CROWDS + " crowds, sum of the fights " + Integer.toHexString(total));
		Assert.assertEquals(String.join("\n", faults), 0, faults.size());
	}

	@SuppressWarnings("unchecked")
	private static final Class<? extends Buff>[] STATES = new Class[]{ Amok.class, Terror.class, Charm.class, Vertigo.class, Paralysis.class,
			Blindness.class, Slow.class, Haste.class, Invisibility.class, Weakness.class, Vulnerable.class, Hex.class, Levitation.class,
			Cripple.class, Roots.class, Burning.class, Poison.class, Bleeding.class, Ooze.class, Barrier.class, Frost.class, Sleep.class };

	@SuppressWarnings("unchecked")
	private static final Class<? extends Blob>[] CLOUDS = new Class[]{ Fire.class, ToxicGas.class, ConfusionGas.class, ParalyticGas.class,
			CorrosiveGas.class, Electricity.class, Freezing.class, SmokeScreen.class, Web.class, StenchGas.class };

	private static final int[] FLOORS = { Terrain.WATER, Terrain.GRASS, Terrain.HIGH_GRASS, Terrain.WALL, Terrain.CHASM, Terrain.DOOR, Terrain.EMBERS };

	private static void crowd( int seed, List<Class<? extends Mob>> all, StringBuilder who ) throws Exception {
		Arena.floor(HeroClass.values()[seed % HeroClass.values().length], 1 + seed % 25 / 5 * 5 + seed % 4, 900 + seed); //not the bosses' floors
		for (int i = 0; i < 60; i++) Arena.terrain(near(9), Terrain.EMPTY);
		for (int i = 0; i < 60; i++) Arena.terrain(near(9), FLOORS[Random.Int(FLOORS.length)]);
		Arena.terrain(Arena.middle, Terrain.EMPTY);
		Arena.level.buildFlagMaps();
		Arena.show();
		for (int turn = 0; turn < TURNS; turn++){
			healthy();
			if (!Arena.untilHero(Arena::checkEveryone)) return;
			if (turn % 4 == 0 && Arena.level.mobs.size() < 8){
				Class<? extends Mob> cls = Random.element(all);
				int cell = near(6);
				if (Actor.findChar(cell) == null && Arena.level.passable[cell]){
					who.append(' ').append(cls.getSimpleName());
					Mob m = Arena.hunting(Reflection.newInstance(cls), cell);
					if (Random.Int(3) == 0 && !Char.hasProp(m, Char.Property.BOSS)) m.alignment = Char.Alignment.ALLY;
				}
			}
			if (turn % 3 == 1){
				Mob m = Random.element(Arena.level.mobs);
				if (m != null){
					Class<? extends Buff> state = STATES[Random.Int(STATES.length)];
					if (!m.isImmune(state)){
						Buff b = Buff.affect(m, state);
						if (b instanceof FlavourBuff) Buff.prolong(m, (Class<? extends FlavourBuff>) state, 5f);
						if (b instanceof Terror) ((Terror) b).object = Arena.hero.id();
						if (b instanceof Charm) ((Charm) b).object = Arena.hero.id();
						if (b instanceof Burning) ((Burning) b).reignite(m);
						if (b instanceof Poison) ((Poison) b).set(5);
						if (b instanceof Bleeding) ((Bleeding) b).set(5);
						if (b instanceof Ooze) ((Ooze) b).set(5);
						if (b instanceof Barrier) ((Barrier) b).setShield(10);
					}
				}
			}
			if (turn % 5 == 2) GameScene.add(Blob.seed(near(6), 20, CLOUDS[Random.Int(CLOUDS.length)]));
			Char target = nearest();
			if (turn % 5 == 4 || target == null || !Arena.hero.handle(target.pos)) Arena.hero.rest(false);
			else Arena.hero.next();
		}
	}

	//a level gained works out the health again, so it can't just be set
	private static void healthy(){
		Arena.hero.HTBoost = 5000;
		Arena.hero.updateHT(false);
		Arena.hero.HP = Arena.hero.HT;
	}

	private static int number( String property, int normal ){
		String s = System.getProperty(property, "");
		return s.isEmpty() ? normal : Integer.parseInt(s);
	}

	private static int near( int range ){
		return Arena.at(Random.IntRange(-range, range), Random.IntRange(-range, range));
	}

	private static String fault( String who, Throwable t ){
		while (t instanceof InvocationTargetException) t = t.getCause();
		StringBuilder s = new StringBuilder(who + ": " + t);
		for (int i = 0; i < Math.min(8, t.getStackTrace().length); i++) s.append("\n      ").append(t.getStackTrace()[i]);
		return s.toString();
	}

	private static Char nearest(){
		Char best = null;
		for (Mob m : Arena.level.mobs){
			if (m.alignment != Char.Alignment.ENEMY || !Arena.level.heroFOV[m.pos]) continue;
			if (best == null || Arena.level.distance(m.pos, Arena.hero.pos) < Arena.level.distance(best.pos, Arena.hero.pos)) best = m;
		}
		return best;
	}

	@SuppressWarnings("unchecked")
	static List<Class<? extends Mob>> enemies() throws Exception {
		Class<?> list = Class.forName("com.shatteredpixel.shatteredpixeldungeon.fork.dev.WndDevMobs");
		List<Class<? extends Mob>> out = new ArrayList<>();
		for (Class<? extends Mob>[] group : (Class<? extends Mob>[][]) Arena.field(list, "GROUPS").get(null)){
			for (Class<? extends Mob> c : group) out.add(c);
		}
		return out;
	}
}
