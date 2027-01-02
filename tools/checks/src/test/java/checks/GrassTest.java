package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings.Quality;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Grass;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

/**
 * Grass that moves (Jose, Jan 1 2027: "Grass that moves as characters or enemies walk through"; Jan 2: "Swaying
 * grass", and Core Keeper as a model): a step pushes the grass away and it springs back, a breeze sways it on High,
 * trampled tall grass throws leaves, and a phone on Low draws blades only while a step moves them.
 */
public class GrassTest extends Check {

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

	//a floor with tall grass the hero sees, and the grass cell nearest the hero
	private static int[] grassy() throws Exception {
		for (long seed = 1; seed < 40; seed++){
			Level l = floor(2, 200 + seed);
			int best = -1;
			for (int i = 0; i < l.length(); i++){
				if (l.map[i] != Terrain.HIGH_GRASS) continue;
				if (best < 0 || l.distance(i, Dungeon.hero.pos) < l.distance(best, Dungeon.hero.pos)) best = i;
			}
			if (best >= 0 && l.distance(best, Dungeon.hero.pos) <= 3){
				for (int i = 0; i < l.length(); i++) l.heroFOV[i] = l.distance(i, Dungeon.hero.pos) <= 8;
				return new int[]{best};
			}
		}
		Assert.fail("no floor with tall grass near the start");
		return null;
	}

	@Test
	public void aStepPushesTheGrassAndItSpringsBack() throws Exception {
		int cell = grassy()[0];
		Level level = Dungeon.level;
		Grass g = new Grass(level);
		Rat rat = new Rat();
		g.moved(rat, cell - 1, cell);
		g.step(0.1f);
		float bent = g.bend(cell);
		Assert.assertTrue("bent away from the step (to the right): " + bent, bent > 5f);
		float most = 0;
		for (int i = 0; i < 20; i++){ g.step(0.05f); most = Math.min(most, g.bend(cell)); }
		Assert.assertTrue("it swings back past upright", most < 0);
		g.step(3f);
		Assert.assertEquals("and settles", 0f, g.bend(cell), 0f);

		//a step the other way bends it the other way
		g.moved(rat, cell + 1, cell);
		g.step(0.1f);
		Assert.assertTrue(g.bend(cell) < -5f);
		g.destroy();
	}

	@Test
	public void whatFliesDoesNotTouchIt() throws Exception {
		int cell = grassy()[0];
		Grass g = new Grass(Dungeon.level);
		g.moved(new Bat(), cell - 1, cell);
		g.step(0.1f);
		Assert.assertEquals(0f, g.bend(cell), 0f);
		g.destroy();
	}

	//a long slow frame doesn't throw the spring off
	@Test
	public void aSlowFrameStaysCalm() throws Exception {
		int cell = grassy()[0];
		Grass g = new Grass(Dungeon.level);
		g.moved(new Rat(), cell - 1, cell);
		g.step(0.5f);
		Assert.assertTrue(Math.abs(g.bend(cell)) <= 60f);
		g.destroy();
	}

	@Test
	public void trampledGrassThrowsLeaves() throws Exception {
		int cell = grassy()[0];
		Grass g = new Grass(Dungeon.level);
		g.cut(cell);
		Assert.assertEquals(5, g.leaves());
		g.destroy();
	}

	//on High the grass near the hero always has blades in the breeze; on Low only while a step moves it
	@Test
	public void lowDrawsBladesOnlyWhileTheyMove() throws Exception {
		int cell = grassy()[0];
		GraphicsSettings.quality(Quality.HIGH);
		Grass g = new Grass(Dungeon.level);
		g.rebuild();
		g.frame();
		int high = g.blades();
		Assert.assertTrue("blades on High: " + high, high >= 4);
		Assert.assertTrue("never past the cap", high <= Grass.MOST_HIGH);
		g.destroy();

		GraphicsSettings.quality(Quality.LOW);
		g = new Grass(Dungeon.level);
		g.rebuild();
		g.frame();
		Assert.assertEquals("still grass on Low: nothing more to draw", 0, g.blades());
		g.moved(new Rat(), cell - 1, cell);
		g.step(0.05f);
		g.frame();
		Assert.assertEquals("the pushed tuft's four blades", 4, g.blades());
		g.step(3f);
		g.frame();
		Assert.assertEquals(0, g.blades());
		g.destroy();
		GraphicsSettings.quality(null);
	}

	//only grass the hero sees gets blades
	@Test
	public void onlyWhatTheHeroSees() throws Exception {
		grassy();
		GraphicsSettings.quality(Quality.HIGH);
		java.util.Arrays.fill(Dungeon.level.heroFOV, false);
		Grass g = new Grass(Dungeon.level);
		g.rebuild();
		g.frame();
		Assert.assertEquals(0, g.blades());
		g.destroy();
		GraphicsSettings.quality(null);
	}

	//the busiest case, the cap full of blades, costs little each frame
	@Test
	public void itCostsLittle() throws Exception {
		grassy();
		GraphicsSettings.quality(Quality.HIGH);
		Level level = Dungeon.level;
		for (int i = 0; i < level.length(); i++) if (level.passable[i] && !level.solid[i] && level.map[i] == Terrain.EMPTY) level.map[i] = Terrain.HIGH_GRASS;
		Grass g = new Grass(level);
		g.rebuild();
		g.frame();
		Assert.assertTrue(g.blades() > Grass.MOST_HIGH - 4);
		long t0 = System.nanoTime();
		for (int i = 0; i < 300; i++){ g.step(1 / 60f); g.frame(); }
		double ms = (System.nanoTime() - t0) / 300 / 1e6;
		System.out.printf("grass: %d blades, %.3f ms a frame%n", g.blades(), ms);
		Assert.assertTrue(ms + " ms a frame", ms < 0.5);
		g.destroy();
		GraphicsSettings.quality(null);
	}

	//the blades take each floor's own plants' colours, and what is mushrooms, polyps or embers grows none
	@Test
	public void eachRegionItsOwnPlants() throws Exception {
		java.lang.reflect.Method colors = Grass.class.getDeclaredMethod("colors", com.watabou.gltextures.SmartTexture.class, int.class);
		java.lang.reflect.Method blades = Grass.class.getDeclaredMethod("hasBlades", String.class);
		colors.setAccessible(true);
		blades.setAccessible(true);
		int seen = 0;
		for (String dir : new String[]{"environment", "custom", "custom/borders", "custom/lantern", "custom/workshop", "custom/mods"}){
			for (File f : new File(dir).listFiles()){
				String name = f.getName();
				if (!name.endsWith(".png") || !(name.startsWith("tiles_") || dir.endsWith("borders") && !name.contains("_"))) continue;
				com.watabou.gltextures.SmartTexture sheet = com.watabou.gltextures.TextureCache.get(dir + "/" + name);
				if (sheet.width != 256 || sheet.height < 256) continue;
				seen++;
				int[] c = (int[]) colors.invoke(null, sheet, com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet.RAISED_HIGH_GRASS);
				Assert.assertNotNull(name + " has plants", c);
				int r = c[1] >> 16 & 0xFF, g = c[1] >> 8 & 0xFF, b = c[1] & 0xFF;
				if (name.equals("tiles_sewers.png")) Assert.assertTrue("green in the sewers", g > r && g > b);
				if (name.equals("ice.png")) Assert.assertTrue("not the sewers' green in the ice", b * 10 > g * 8);
				if (name.equals("guts.png")) Assert.assertTrue("red in the guts", r > g && r > b);
			}
		}
		Assert.assertTrue("every region's sheet: " + seen, seen > 25);
		for (String s : new String[]{"environment/tiles_halls.png", "custom/borders/guts.png", "custom/borders/abyss.png"}) Assert.assertEquals(s, false, blades.invoke(null, s));
		for (String s : new String[]{"environment/tiles_sewers.png", "custom/borders/ice.png", "custom/borders/spiders.png"}) Assert.assertEquals(s, true, blades.invoke(null, s));
	}

	//an invisible enemy's steps would tell where it is
	@Test
	public void whatIsInvisibleDoesNotGiveItselfAway() throws Exception {
		int cell = grassy()[0];
		Grass g = new Grass(Dungeon.level);
		Rat rat = new Rat();
		rat.invisible = 1;
		g.moved(rat, cell - 1, cell);
		g.step(0.1f);
		Assert.assertEquals(0f, g.bend(cell), 0f);
		g.destroy();
	}

	//tall: over Shattered's tall grass, under the walls and the light; short: on the floor, under items and creatures
	@Test
	public void eachInItsLayer() throws Exception {
		String scene = new String(Files.readAllBytes(new File("../java/com/shatteredpixel/shatteredpixeldungeon/scenes/GameScene.java").toPath()), "UTF-8");
		int tall = scene.indexOf("add( ForkUi.grass() );");
		Assert.assertTrue(tall > scene.indexOf("add( raisedTerrain );") && tall < scene.indexOf("walls = new DungeonWallsTilemap();"));
		Assert.assertTrue(tall < scene.indexOf("ForkUi.lights()"));
		String ui = new String(Files.readAllBytes(new File("../../../../crossroads/java/com/shatteredpixel/shatteredpixeldungeon/fork/ForkUi.java").toPath()), "UTF-8");
		String floor = ui.substring(ui.indexOf("Group sunlight()"), ui.indexOf("Group grass()"));
		Assert.assertTrue(floor.contains("graphics.Grass(Dungeon.level).low"));
	}
}
