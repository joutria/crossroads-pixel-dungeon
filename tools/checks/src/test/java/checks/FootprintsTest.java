package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Footprints;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings.Quality;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.LightMap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

/**
 * Footprints (Jose, Jan 1 2027: "mud marks or water marks from your steps, that vanishes as you walk from puddles"),
 * wet as realistic Minecraft shader packs make it (Jose, Jan 2: "look at how hyper realistic Minecraft mods are
 * developed"): a floor's porosity sets how dark, how shiny and how lasting a wet print is, and the shine dries first.
 */
public class FootprintsTest extends Check {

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

	//a water cell, and then dry floor cells the hero sees, in a row to the right
	private static int[] walk( Level level, int dry ){
		int w = level.width();
		for (int i = 0; i < level.length() - dry - 1; i++){
			if (!level.water[i]) continue;
			boolean ok = true;
			for (int k = 1; k <= dry && ok; k++){
				int c = i + k;
				ok = c % w != 0 && !level.water[c] && level.passable[c] && !level.solid[c];
			}
			if (!ok) continue;
			int[] path = new int[dry + 1];
			for (int k = 0; k <= dry; k++){ path[k] = i + k; level.heroFOV[i + k] = true; }
			return path;
		}
		return null;
	}

	private static Level withWalk( int depth, int dry, int[][] out ) throws Exception {
		for (long seed = 1; seed < 40; seed++){
			Level l = floor(depth, depth * 100 + seed);
			int[] p = walk(l, dry);
			if (p != null){ out[0] = p; return l; }
		}
		Assert.fail("no floor " + depth + " with water beside " + dry + " dry cells");
		return null;
	}

	@Test
	public void outOfWaterThePrintsFadeStepByStep() throws Exception {
		int[][] p = new int[1][];
		Level level = withWalk(2, 6, p);
		Footprints f = new Footprints(level);
		f.moved(Dungeon.hero, p[0][1], p[0][0]);
		Assert.assertEquals("wet after walking in water", Footprints.STEPS, f.wet(Dungeon.hero));
		float last = 2f;
		for (int k = 1; k <= Footprints.STEPS; k++){
			f.moved(Dungeon.hero, p[0][k - 1], p[0][k]);
			float s = f.strength(p[0][k]);
			Assert.assertTrue("step " + k + " leaves a print", s > 0);
			Assert.assertTrue("each fainter than the last", s < last);
			last = s;
			Assert.assertEquals("two feet a step", 2 * k, f.count());
		}
		f.moved(Dungeon.hero, p[0][Footprints.STEPS], p[0][Footprints.STEPS + 1]);
		Assert.assertEquals("dry again: no more", 0, f.strength(p[0][Footprints.STEPS + 1]), 0f);
		Assert.assertEquals(0, f.wet(Dungeon.hero));

		//they dry away by themselves
		f.age(1f);
		Assert.assertTrue("still there a second later", f.count() > 0);
		f.age(60f);
		Assert.assertEquals("gone once dry", 0, f.count());
		f.destroy();
	}

	@Test
	public void noPrintsFromWhatFliesOrIsNotSeen() throws Exception {
		int[][] p = new int[1][];
		Level level = withWalk(2, 3, p);
		Footprints f = new Footprints(level);
		Bat bat = new Bat();
		bat.pos = p[0][0];
		f.moved(bat, p[0][1], p[0][0]);
		f.moved(bat, p[0][0], p[0][1]);
		Assert.assertEquals("what flies never touches the water", 0, f.count());

		//an invisible enemy's prints would tell where it is
		Mob rat = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
		rat.invisible = 1;
		f.moved(rat, p[0][1], p[0][0]);
		f.moved(rat, p[0][0], p[0][1]);
		Assert.assertEquals("what can't be seen leaves none", 0, f.count());

		f.moved(Dungeon.hero, p[0][1], p[0][0]);
		level.heroFOV[p[0][1]] = false;
		f.moved(Dungeon.hero, p[0][0], p[0][1]);
		Assert.assertEquals("not where the hero can't see", 0, f.count());
		Assert.assertEquals("but the step still dried the feet", Footprints.STEPS - 1, f.wet(Dungeon.hero));
		f.destroy();
	}

	//the halls' "water" is fire
	@Test
	public void noneInTheHalls() throws Exception {
		int[][] p = new int[1][];
		Level level = withWalk(22, 2, p);
		Footprints f = new Footprints(level);
		f.moved(Dungeon.hero, p[0][1], p[0][0]);
		f.moved(Dungeon.hero, p[0][0], p[0][1]);
		Assert.assertEquals(0, f.count());
		f.destroy();
	}

	//LabPBR's porosity: a porous floor darkens more, shines less and stays wet longer
	@Test
	public void eachFloorDrinksTheWaterItsWay() throws Exception {
		Footprints caves = new Footprints(floor(12, 1201)), city = new Footprints(floor(17, 1701));
		Footprints sewers = new Footprints(floor(2, 201));
		Assert.assertTrue(caves.porosity() > sewers.porosity() && sewers.porosity() > city.porosity());
		Assert.assertTrue("porous: darker", Footprints.darkness(caves.porosity()) > Footprints.darkness(city.porosity()));
		Assert.assertTrue("smooth: shinier", Footprints.gloss(city.porosity()) > Footprints.gloss(caves.porosity()));
		Assert.assertTrue("porous: wet longer", Footprints.life(caves.porosity()) > Footprints.life(city.porosity()));
		Assert.assertEquals("sewers' water is muddy", Footprints.MUD, sewers.color());
		Assert.assertEquals("caves' too", Footprints.MUD, caves.color());
		Assert.assertEquals("the city's prints are wet, not mud", Footprints.WET, city.color());
		caves.destroy(); city.destroy(); sewers.destroy();
	}

	//on High a wet print catches the light that reaches it, and that shine dries before the mark does
	@Test
	public void theShineDriesFirst() throws Exception {
		int[][] p = new int[1][];
		Level level = withWalk(2, 2, p);
		GraphicsSettings.quality(Quality.HIGH);
		Dungeon.hero.pos = p[0][1];
		level.heroFOV[p[0][1]] = true;
		LightMap map = new LightMap(level);
		map.refresh();
		Footprints f = new Footprints(level);
		f.moved(Dungeon.hero, p[0][1], p[0][0]);
		f.moved(Dungeon.hero, p[0][0], p[0][1]);
		Assert.assertTrue("the hero's own light shines on the fresh print", f.shineOf(p[0][1]) > 0);
		f.age(Footprints.life(f.porosity()) * 0.5f);
		Assert.assertEquals("half its life on, the shine is gone", 0f, f.shineOf(p[0][1]), 0f);
		Assert.assertTrue("the mark is still there", f.strength(p[0][1]) > 0);
		f.destroy();
		map.destroy();

		//on Low: the mark, no shine
		GraphicsSettings.quality(Quality.LOW);
		map = new LightMap(level);
		map.refresh();
		f = new Footprints(level);
		f.moved(Dungeon.hero, p[0][1], p[0][0]);
		f.moved(Dungeon.hero, p[0][0], p[0][1]);
		Assert.assertTrue(f.strength(p[0][1]) > 0);
		Assert.assertEquals(0f, f.shineOf(p[0][1]), 0f);
		f.destroy();
		map.destroy();
		GraphicsSettings.quality(null);
	}

	//no Shattered file changes: it goes with the sunlight, which GameScene draws under items (LightsTest)
	@Test
	public void hookedInTheForksOwnFile() throws Exception {
		String ui = new String(Files.readAllBytes(new File("../../../../crossroads/java/com/shatteredpixel/shatteredpixeldungeon/fork/ForkUi.java").toPath()), "UTF-8");
		String floor = ui.substring(ui.indexOf("Group sunlight()"), ui.indexOf("Group sunlit()"));
		Assert.assertTrue(floor.contains("new com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Footprints(Dungeon.level)"));
	}
}
