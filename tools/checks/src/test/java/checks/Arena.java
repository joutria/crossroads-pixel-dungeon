package checks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.utils.PlatformSupport;

import org.junit.Assert;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * One big empty room where turns are really played, for the checks of fights, movement and enemies' choices.
 * The game's own screen is there (GameScene, with its sprites and their animations) but never drawn, and everything
 * runs on the test's thread: the same seed always plays the same turns.
 */
class Arena {

	private static final int FRAMES = 1200; //the longest an animation may keep a turn waiting: a minute of the game's
	private static final int SAME_TIME = 600; //turns that may pass without time moving on

	static Level level;
	static Hero hero;
	static int middle;

	private static final ArrayDeque<String> said = new ArrayDeque<>(); //the last lines of the game's log

	private static Field all, current, now, time, members;
	private static Method runnables, act, priority;
	private static int sameTime;

	static void start() throws Exception {
		Headless.start();
		Game.platform = new NoScreen();
		all = field(Actor.class, "all");
		current = field(Actor.class, "current");
		now = field(Actor.class, "now");
		time = field(Actor.class, "time");
		members = field(Group.class, "members");
		runnables = HeadlessApplication.class.getDeclaredMethod("executeRunnables");
		runnables.setAccessible(true);
		act = Actor.class.getDeclaredMethod("act");
		act.setAccessible(true);
		priority = Actor.class.getDeclaredMethod("actPriority");
		priority.setAccessible(true);
	}

	/** A new run of this hero in an empty room without anyone else in it. */
	static void open( HeroClass cls, int depth, int seed ) throws Exception {
		floor(cls, depth, seed);
		show();
	}

	/** The same without a screen: for checks that only ask, and play no turns. */
	static void floor( HeroClass cls, int depth, int seed ) throws Exception {
		field(GameScene.class, "scene").set(null, null);
		//turns are only played while no scene is being switched
		field(Game.class, "requestedReset").set(Game.instance, false);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = cls;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = 1000 + seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(1000 + seed);
		Dungeon.init();
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
		hero = Dungeon.hero;
		Actor.clear();
		level.mobs.clear();
		level.heaps.clear();
		level.traps.clear();
		level.plants.clear();
		level.blobs.clear();
		level.transitions.clear();
		level.customTiles.clear();
		level.customWalls.clear();
		for (int i = 0; i < level.length(); i++){
			int x = i % level.width(), y = i / level.width();
			boolean edge = x == 0 || y == 0 || x == level.width() - 1 || y == level.height() - 1;
			level.map[i] = edge ? Terrain.WALL : Terrain.EMPTY;
		}
		level.buildFlagMaps();
		level.cleanWalls();
		Arrays.fill(level.visited, true);
		middle = level.width() / 2 + level.height() / 2 * level.width();
		hero.pos = middle;
		Actor.init();
		Dungeon.observe();
		said.clear();
		sameTime = 0;
	}

	static void show(){
		InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
		new GameScene().create();
		GLog.update.add(line -> {
			said.add(line.trim());
			if (said.size() > 8) said.poll();
			return false;
		});
	}

	static String said(){
		return said.toString();
	}

	static int at( int dx, int dy ){
		return middle + dx + dy * level.width();
	}

	static void terrain( int cell, int terrain ){
		Level.set(cell, terrain, level);
	}

	/** Awake and after the hero, as when it has just seen them. */
	static <T extends Mob> T hunting( T mob, int cell ){
		put(mob, cell);
		mob.aggro(hero);
		return mob;
	}

	static <T extends Mob> T put( T mob, int cell ){
		mob.pos = cell;
		if (scene() == null){
			mob.sprite = new CharSprite(); //only so that it can move
			level.mobs.add(mob);
			Actor.add(mob);
		} else {
			GameScene.add(mob);
		}
		look(mob);
		return mob;
	}

	static void look( Char ch ){
		if (ch.fieldOfView == null || ch.fieldOfView.length != level.length()) ch.fieldOfView = new boolean[level.length()];
		level.updateFieldOfView(ch, ch.fieldOfView);
	}

	/** Plays until the hero can choose again. False if they fell to the next floor, which ends the fight. */
	static boolean untilHero( Runnable afterEachTurn ) throws Exception {
		if (!hero.ready) untilItEnds((Actor) current.get(null)); //the hero's own action, like an arrow in the air
		for (int i = 0; i < 20_000; i++){
			if (!hero.isAlive()) throw new AssertionError("the hero died on terrain " + level.map[hero.pos] + ". The log: " + said);
			if (Game.switchingScene()) return false;
			if (hero.ready) return true;
			turn();
			if (afterEachTurn != null) afterEachTurn.run();
		}
		throw new AssertionError("the hero never gets a turn");
	}

	/** One turn of whoever comes next, in the order of Actor.process, up to the end of its animations. */
	@SuppressWarnings("unchecked")
	static void turn() throws Exception {
		Actor next = null;
		float earliest = Float.MAX_VALUE;
		for (Actor a : (Iterable<Actor>) all.get(null)){
			float t = time.getFloat(a);
			if (t < earliest || t == earliest && (next == null || priority(a) > priority(next))){
				earliest = t;
				next = a;
			}
		}
		Assert.assertNotNull("nobody is left to act", next);
		float last = now.getFloat(null); //saving the run starts the count again from 0, for everyone
		Assert.assertTrue("time went back from " + last + " to " + earliest + " with " + name(next), earliest >= last);
		sameTime = earliest == last ? sameTime + 1 : 0;
		Assert.assertTrue("time doesn't move on: " + name(next), sameTime < SAME_TIME);

		now.setFloat(null, earliest);
		//in the game the turns wait for whoever is still walking on the screen, and some effects wait for everyone
		for (Char ch : Actor.chars().toArray(new Char[0])){
			for (int i = 0; ch.sprite != null && ch.sprite.isMoving && i < FRAMES; i++) frame();
			Assert.assertFalse("the sprite never arrives: " + state(ch), ch.sprite != null && ch.sprite.isMoving);
		}
		int health = hero.HP;
		current.set(null, next);
		if ((Boolean) act.invoke(next)) current.set(null, null);
		else untilItEnds(next);
		if (hero.HP < health - 500) said.add("[" + name(next) + " took " + (health - hero.HP) + " health]");
	}

	private static void untilItEnds( Actor whose ) throws Exception {
		for (int i = 0; current.get(null) != null && !hero.ready && hero.isAlive() && !Game.switchingScene() && i < FRAMES; i++) frame();
		Assert.assertTrue("the turn never ends: " + state(whose) + ". The log: " + said, Game.switchingScene() || current.get(null) == null || hero.ready || !hero.isAlive());
	}

	/** One frame of the screen: animations go on and what waited for the screen runs. */
	@SuppressWarnings("unchecked")
	static void frame() throws Exception {
		Game.elapsed = 0.05f;
		runnables.invoke(Gdx.app);
		//not GameScene.update, which would play the turns on a thread of its own
		for (Gizmo g : new ArrayList<>((ArrayList<Gizmo>) members.get(scene()))){
			if (g != null && g.exists && g.active) g.update();
		}
	}

	/** What must always be true, whatever happened in a turn. */
	static void checkEveryone(){
		Map<Integer, Char> cells = new HashMap<>();
		for (Char ch : new ArrayList<>(Actor.chars())){
			Assert.assertTrue(name(ch) + " has " + ch.HP + " health", ch.HP >= 0);
			Assert.assertTrue(name(ch) + " is out of the floor, at " + ch.pos, level.insideMap(ch.pos));
			if (!ch.isAlive()) continue;
			int shield = 0;
			for (ShieldBuff s : ch.buffs(ShieldBuff.class)) shield += s.shielding();
			Assert.assertEquals(name(ch) + "'s shield is not the sum of its shields", shield, ch.shielding());
			Assert.assertFalse(name(ch) + " is inside a wall", level.solid[ch.pos] && !level.passable[ch.pos]);
			Char other = cells.put(ch.pos, ch);
			Assert.assertNull(name(ch) + " and " + name(other) + " are on the same cell", other);
		}
		for (Mob m : level.mobs) Assert.assertTrue(name(m) + " is on the floor but never acts", !m.isAlive() || Actor.chars().contains(m));
	}

	/** The same number whenever a fight ends the same way. */
	static int sum(){
		int sum = hero.HP * 31 + hero.pos;
		for (Mob m : level.mobs.toArray(new Mob[0])) sum += (m.HP * 31 + m.pos) * 31 + name(m).hashCode();
		return sum;
	}

	static String name( Object o ){
		return o == null ? "nobody" : o.getClass().getName().replaceAll(".*[.]", "");
	}

	private static String state( Actor a ){
		if (!(a instanceof Char)) return name(a);
		Char ch = (Char) a;
		StringBuilder s = new StringBuilder(name(ch) + " at " + ch.pos + " with " + ch.HP + " health, " + ch.buffs());
		if (ch instanceof Mob) s.append(", ").append(name(((Mob) ch).state)).append(" after ").append(name(((Mob) ch).forkEnemy()));
		if (ch.sprite != null) s.append(", sprite ").append(ch.sprite.visible ? "seen" : "hidden").append(ch.sprite.active ? "" : " inactive")
				.append(ch.sprite.exists ? "" : " gone").append(ch.sprite.parent == null ? " without parent" : "").append(ch.sprite.paused ? " paused" : "");
		return s.toString();
	}

	private static int priority( Actor a ) throws Exception {
		return (Integer) priority.invoke(a);
	}

	private static Object scene(){
		try {
			return field(GameScene.class, "scene").get(null);
		} catch (ReflectiveOperationException e){
			throw new AssertionError(e);
		}
	}

	static Field field( Class<?> cls, String name ) throws ReflectiveOperationException {
		Field f = cls.getDeclaredField(name);
		f.setAccessible(true);
		return f;
	}

	/** Texts are laid out as if they had no size: nothing here is ever drawn. */
	private static class NoScreen extends PlatformSupport {
		@Override public void updateDisplaySize(){}
		@Override public void updateSystemUI(){}
		@Override public boolean connectedToUnmeteredNetwork(){ return false; }
		@Override public boolean supportsVibration(){ return false; }
		@Override public void setupFontGenerators( int pageSize, boolean systemFont ){}
		@Override protected FreeTypeFontGenerator getGeneratorForString( String input ){ return null; }
		@Override public String[] splitforTextBlock( String text, boolean multiline ){ return new String[]{ text }; }
	}
}
