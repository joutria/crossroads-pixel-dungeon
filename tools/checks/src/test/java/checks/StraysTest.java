package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** Who comes down the stairs with the hero, and the rivals that piled up in saves made up to v2.0. */
public class StraysTest extends Check {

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
		Dungeon.level = null; //nobody comes along from the run before
		Dungeon.seed = 1000;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(1000);
		Dungeon.init();
	}

	@Test
	public void onlyTheHiredFollow() throws Exception {
		int home = toRivalFloor(1);
		LostAdventurer lost = new LostAdventurer();
		add(lost);
		Rival rival = rivals().get(0);
		goTo(home + 1);
		Assert.assertEquals("a rival nobody hired followed the hero", 0, rivals().size());
		Assert.assertFalse("a lost adventurer nobody escorts followed the hero", Dungeon.level.mobs.contains(lost));

		goBackTo(home);
		Assert.assertEquals("the rival did not wait on their floor", 1, rivals().size());
		rival = rivals().get(0);
		rival.alignment = Char.Alignment.ENEMY;
		goTo(home + 1);
		Assert.assertEquals("a rival turned enemy followed the hero", 0, rivals().size());

		goBackTo(home);
		rival = rivals().get(0);
		rival.alignment = Char.Alignment.ALLY;
		goTo(home + 1);
		Assert.assertTrue("a hired rival stayed behind", Dungeon.level.mobs.contains(rival));
	}

	@Test
	public void olderSavesLoseTheRepeated() throws Exception {
		int first = toRivalFloor(1);
		int second = toRivalFloor(first + 1);
		int health = rivals().get(0).HT;
		set(rivals().get(0), "home", 0);
		addOld(first);
		addOld(first);
		reload();
		Assert.assertEquals("the repeated rivals are still there", 1, rivals().size());
		Assert.assertEquals("the one who stayed is not this floor's", health, rivals().get(0).HT);
		reload();
		Assert.assertEquals("this floor's own rival left", 1, rivals().size());

		goTo(second + 1);
		addOld(first);
		addOld(second);
		reload();
		Assert.assertEquals("rivals of other floors are still there", 0, rivals().size());
	}

	@Test
	public void nobodyIsLeftOnceTheRivalIsDead() throws Exception {
		toRivalFloor(1);
		set(rivals().get(0), "home", 0);
		ForkQuests.set("rival", Rival.DEAD);
		reload();
		Assert.assertEquals("a dead rival is still there", 0, rivals().size());
	}

	private static int toRivalFloor( int from ) throws Exception {
		for (int d = from; d < 20; d++){
			goTo(d);
			if (!rivals().isEmpty()) return d;
		}
		throw new AssertionError("no rival from floor " + from);
	}

	private static List<Rival> rivals(){
		List<Rival> all = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs) if (m instanceof Rival) all.add((Rival) m);
		return all;
	}

	//as they were made up to v2.0 on another floor
	private static void addOld( int depth ) throws Exception {
		Rival r = new Rival();
		r.setup();
		r.HP = r.HT = 25 + 8 * depth;
		set(r, "home", 0);
		add(r);
	}

	private static void add( Mob m ){
		m.pos = Dungeon.level.randomRespawnCell(m);
		Dungeon.level.mobs.add(m);
	}

	private static void set( Rival r, String field, int value ) throws Exception {
		Field f = Rival.class.getDeclaredField(field);
		f.setAccessible(true);
		f.setInt(r, value);
	}

	private static void leave() throws Exception {
		if (Dungeon.level == null) return;
		Mob.holdAllies(Dungeon.level);
		Dungeon.saveAll();
	}

	private static void goTo( int depth ) throws Exception {
		if (Dungeon.levelHasBeenGenerated(depth, 0)){
			goBackTo(depth);
			return;
		}
		leave();
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
	}

	private static void goBackTo( int depth ) throws Exception {
		leave();
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		Level level = Dungeon.loadLevel(GamesInProgress.curSlot);
		Dungeon.switchLevel(level, level.entrance());
	}

	//quits and continues
	private static void reload() throws Exception {
		Dungeon.saveAll();
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
	}
}
