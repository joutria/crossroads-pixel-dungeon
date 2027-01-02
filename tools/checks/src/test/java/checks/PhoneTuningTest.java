package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings.Quality;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.LightField;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.LightMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.LightSources;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.PhoneBudget;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Game;
import com.watabou.utils.GameSettings;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Phone tuning of light and shadow (Jose, Jan 1 2027, picked "Phone tuning" after round 3; docs/fork/GRAPHICS.md):
 * the light map's bytes are the same as before but made faster, only the rows that changed go to the graphics card,
 * only the screen's lights are worked out, a slow phone gets fewer pictures a second instead of less light, and
 * automatic picks its quality from a speed test on the phone, once per version of the game.
 */
public class PhoneTuningTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
		Messages.setup(Languages.ENGLISH);
	}

	private static Level floor( int depth, long seed ) throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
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
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
		return level;
	}

	//the faster bytes are exactly the old ones: the picture doesn't change at all
	@Test
	public void theSamePictureFaster(){
		for (float v = -0.5f; v < 6f; v += 0.0001f){
			Assert.assertEquals("at " + v, LightField.toByte(v), LightField.fastByte(v));
		}
	}

	@Test
	public void aSlowPhoneGetsFewerPicturesNotLessLight(){
		float high = 1f / 30f;
		Assert.assertEquals("a picture that costs little keeps the quality's own pace", high, PhoneBudget.step(high, 0.0005f), 1e-6f);
		//6 ms a picture: 10 a second, so 6% of the time
		Assert.assertEquals(0.1f, PhoneBudget.step(high, 0.006f), 1e-4f);
		Assert.assertEquals("never less than twice a second", 0.5f, PhoneBudget.step(high, 1f), 1e-6f);
		Assert.assertEquals("nothing measured yet", high, PhoneBudget.step(high, 0), 1e-6f);
		float a = PhoneBudget.average(0, 0.004f);
		Assert.assertEquals("the first picture is the average", 0.004f, a, 1e-6f);
		Assert.assertTrue("one slow picture moves it a little", PhoneBudget.average(a, 0.02f) < 0.01f);
	}

	@Test
	public void theSpeedTestPicksTheQuality(){
		Assert.assertEquals(Quality.HIGH, PhoneBudget.tier(1f));
		Assert.assertEquals(Quality.LOW, PhoneBudget.tier(5f));
		Assert.assertEquals(Quality.OFF, PhoneBudget.tier(20f));
		//a machine like this one reads High, far under Low's limit
		List<Float> t = new ArrayList<>();
		for (int i = 0; i < 5; i++) t.add(PhoneBudget.probeMs());
		Collections.sort(t);
		System.out.printf("speed test: %.2f ms%n", t.get(2));
		Assert.assertTrue("speed test " + t.get(2) + " ms", t.get(2) < PhoneBudget.LOW_MS);
	}

	//a game just installed runs its first moments interpreted, many times slower: that must not turn a good phone's graphics off
	@Test
	public void theSpeedTestWaitsForTheGameToWarmUp() throws Exception {
		final long start = System.nanoTime();
		java.lang.reflect.Method best = PhoneBudget.class.getDeclaredMethod("best", Runnable.class);
		best.setAccessible(true);
		float ms = (Float) best.invoke(null, (Runnable) () -> {
			if (System.nanoTime() - start < 100_000_000L) try { Thread.sleep(20); } catch (InterruptedException e) { throw new RuntimeException(e); }
		});
		Assert.assertEquals(Quality.HIGH, PhoneBudget.tier(ms));
		//and a slow one is still told apart, without going on for long
		long t0 = System.nanoTime();
		ms = (Float) best.invoke(null, (Runnable) () -> {
			try { Thread.sleep(20); } catch (InterruptedException e) { throw new RuntimeException(e); }
		});
		Assert.assertEquals(Quality.OFF, PhoneBudget.tier(ms));
		Assert.assertTrue("ends", (System.nanoTime() - t0) / 1e9 < 2);
	}

	@Test
	public void oncePerVersion(){
		int was = Game.versionCode;
		try {
			Quality first = PhoneBudget.measured();
			//what automatic learned from slow frames stays with this version
			GameSettings.put("fork_gfx_auto_cap", Quality.OFF.ordinal());
			Assert.assertEquals("kept: no speed test again", first, PhoneBudget.measured());
			Assert.assertEquals(Quality.OFF.ordinal(), GameSettings.getInt("fork_gfx_auto_cap", -1));
			//a new version measures again, and forgets the slow frames of the old one
			Game.versionCode = was + 1;
			PhoneBudget.measured();
			Assert.assertEquals(Quality.HIGH.ordinal(), GameSettings.getInt("fork_gfx_auto_cap", -1));
		} finally {
			Game.versionCode = was;
		}
	}

	//the player's own choice is never touched by the speed test
	@Test
	public void aChoiceIsKept(){
		GraphicsSettings.quality(Quality.LOW);
		Assert.assertEquals(Quality.LOW, GraphicsSettings.quality());
		GraphicsSettings.quality(Quality.OFF);
		Assert.assertEquals(Quality.OFF, GraphicsSettings.quality());
		GraphicsSettings.quality(null);
		Assert.assertTrue(GraphicsSettings.automaticMode());
	}

	//lights far from the screen are left for when it gets there; on the screen, the light is exactly as before
	@Test
	public void onlyTheScreensLights() throws Exception {
		Level level = floor(7, 7001);
		List<LightField.Light> lights = new ArrayList<>();
		List<LightField.Occluder> things = new ArrayList<>();
		LightSources.collect(level, Dungeon.hero, lights, false, 0);
		LightSources.occluders(level, Dungeon.hero, things, true);
		int w = level.width(), hx = Dungeon.hero.pos % w, hy = Dungeon.hero.pos / w;
		int x0 = hx - 8, y0 = hy - 12, x1 = hx + 8, y1 = hy + 12;

		LightField all = new LightField(w, level.height(), 4), screen = new LightField(w, level.height(), 4);
		int ambient = LightSources.ambientColor(level);
		float ambientLevel = LightSources.ambientLevel(level);
		all.compute(level.losBlocking, ambient, ambientLevel, lights, things);
		screen.view(x0, y0, x1, y1);
		screen.compute(level.losBlocking, ambient, ambientLevel, lights, things);

		int skipped = 0;
		for (LightField.Light l : lights){
			boolean seen = l.x + l.radius >= x0 && l.x - l.radius <= x1 && l.y + l.radius >= y0 && l.y - l.radius <= y1;
			if (!seen) skipped++;
		}
		for (int y = Math.max(0, y0); y <= Math.min(level.height() - 1, y1); y++){
			for (int x = Math.max(0, x0); x <= Math.min(w - 1, x1); x++){
				Assert.assertEquals("cell " + x + "," + y, all.level(x + y * w), screen.level(x + y * w), 1e-5f);
			}
		}
		System.out.println("prison floor: " + skipped + " of " + lights.size() + " lights left for later");
		Assert.assertTrue("a prison floor has torches off the screen", skipped > 0);
		Assert.assertTrue(screen.rowFrom() <= Math.max(0, y0) * 4 && screen.rowTo() >= Math.min(level.height() - 1, y1) * 4);
	}

	//a flame that flickers sends a few rows of the texture, not the whole floor
	@Test
	public void onlyChangedRowsGoToTheGraphicsCard() throws Exception {
		Level level = floor(7, 7002);
		GraphicsSettings.quality(Quality.HIGH);
		LightMap map = new LightMap(level);
		Assert.assertTrue(map.refresh());
		int whole = map.field().texH;
		Assert.assertEquals("the first picture goes whole", whole, map.rowsSent());
		Assert.assertFalse("nothing again while nothing changes", map.refresh());

		//the hero takes a step: the rows around the hero's light change, not the far end of the floor
		int from = Dungeon.hero.pos;
		for (int step : com.watabou.utils.PathFinder.NEIGHBOURS4){
			int to = from + step;
			if (to < 0 || to >= level.length() || !level.passable[to] || level.solid[to]) continue;
			Dungeon.hero.pos = to;
			break;
		}
		Assert.assertNotEquals("the hero moved", from, Dungeon.hero.pos);
		Assert.assertTrue(map.refresh());
		System.out.println("a step sends " + map.rowsSent() + " of " + whole + " rows");
		Assert.assertTrue("a step sends " + map.rowsSent() + " of " + whole + " rows", map.rowsSent() > 0 && map.rowsSent() < whole * 0.6f);
		Dungeon.hero.pos = from;
		map.destroy();
		GraphicsSettings.quality(null);
	}
}
