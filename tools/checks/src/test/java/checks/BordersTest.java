package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.borders.AbyssVoid;
import com.shatteredpixel.shatteredpixeldungeon.fork.borders.Borders;
import com.shatteredpixel.shatteredpixeldungeon.fork.borders.Borders.Look;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Method;

/**
 * What holds each floor in (fork/borders, docs/fork/BORDERS.md, Jan 2 2027): which floors get a look of their own and which stay
 * Shattered's, that every look has all its pictures, that the guts' walls don't repeat a body close to itself (Jose: "gut walls
 * have many repetitive pattern"), that a hidden door is called what the wall round it is, and that the Abyss's void looks the same
 * over a room the hero hasn't found as over a wall.
 */
public class BordersTest extends Check {

	private static final int[][] FLOORS = { //depth, branch, look (-1: as Shattered draws it)
			{2, 0, Look.SEWERS.ordinal()}, {5, 0, -1}, {8, 0, -1}, {12, 0, Look.CAVES.ordinal()}, {15, 0, -1}, {17, 0, Look.CITY.ordinal()},
			{20, 0, -1}, {23, 0, -1}, {7, 11, Look.SPIDERS.ordinal()}, {10, 11, Look.SPIDERS.ordinal()}, {12, 12, Look.EARTH.ordinal()},
			{18, 13, Look.ICE.ordinal()}, {22, 14, Look.NECRO.ordinal()}, {27, 15, Look.GUTS.ordinal()}, {29, 20, Look.ABYSS.ordinal()} };

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
		Messages.setup(Languages.ENGLISH);
	}

	private static Level floor( int depth, int branch, long seed ) throws Exception {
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
		Dungeon.branch = branch;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
		DungeonTileSheet.setupVariance(level.length(), Dungeon.seedCurDepth());
		return level;
	}

	@Test
	public void eachFloorHasItsLook() throws Exception {
		for (int[] f : FLOORS){
			Level l = floor(f[0], f[1], 7);
			Look expected = f[2] < 0 ? null : Look.values()[f[2]];
			Assert.assertEquals("depth " + f[0] + " branch " + f[1] + " " + l.getClass().getSimpleName(), expected, Borders.of(l));
			if (expected == null) Assert.assertEquals(l.tilesTex(), Borders.tiles());
		}
		Assert.assertNull(Borders.of(null));
		Assert.assertNull("the flooded cisterns keep today's look", Borders.of(new com.shatteredpixel.shatteredpixeldungeon.fork.zones.CisternLevel()));
		Assert.assertNull("the mines have their own", Borders.of(new com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel()));
		Assert.assertNull("the imp's vault too", Borders.of(new com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel()));
		Assert.assertEquals(Look.VOLCANIC, Borders.of(new com.shatteredpixel.shatteredpixeldungeon.fork.zones.VolcanicLevel()));
		Assert.assertEquals(Look.COLD, Borders.of(new com.shatteredpixel.shatteredpixeldungeon.fork.zones.ColdLevel()));
	}

	private static BufferedImage picture( String file, int w, int h ) throws Exception {
		File f = new File(file);
		Assert.assertTrue("missing " + file, f.exists());
		BufferedImage b = ImageIO.read(f);
		Assert.assertEquals(file, w, b.getWidth());
		if (h > 0) Assert.assertEquals(file, h, b.getHeight());
		return b;
	}

	private static boolean empty( BufferedImage b, int cell ){
		for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++)
			if (b.getRGB(cell % 16 * 16 + x, cell / 16 * 16 + y) >>> 24 != 0) return false;
		return true;
	}

	@Test
	public void everyLookHasItsPictures() throws Exception {
		String[] shattered = { "environment/tiles_sewers.png", "custom/tiles_region_spiders.png", "custom/tiles_region_earth.png", "environment/tiles_caves.png",
				"environment/tiles_city.png", "custom/tiles_region_ice.png", "custom/tiles_region_necro.png", "custom/tiles_region_guts.png", "environment/tiles_caves.png",
				"environment/tiles_city.png", null };
		for (Look l : Look.values()){
			boolean more = l == Look.GUTS || l == Look.SPIDERS;
			BufferedImage sheet = picture(l.file(""), 256, more ? 512 : 256);
			String from = shattered[l.ordinal()];
			if (from != null){ //the Abyss leaves its walls out on purpose
				BufferedImage base = picture(from, 256, 256);
				for (int c = 0; c < 256; c++) Assert.assertFalse(l + " has nothing in cell " + c, !empty(base, c) && empty(sheet, c));
			}
			if (l.water) picture(l.file("_water"), 32, 32);
			if (l.things >= 0) picture(l.file("_things"), 256, 32);
		}
		BufferedImage guts = picture(Look.GUTS.file(""), 256, 512), nest = picture(Look.SPIDERS.file(""), 256, 512);
		for (int i = 0; i < Borders.GUTS_BRICKS; i++) Assert.assertFalse(empty(guts, Borders.GUTS_BRICK + i));
		for (int i = 0; i < Borders.GUTS_BODIES + Borders.GUTS_BARS; i++) Assert.assertFalse(empty(guts, Borders.GUTS_NICHE + i));
		for (int i = 0; i < Borders.NEST_ROOTS_KINDS; i++) Assert.assertFalse(empty(nest, Borders.NEST_ROOTS + i));
		picture(Look.ABYSS.file("_void"), 256, 256);
		picture(Look.ABYSS.file("_rim"), 256, 256);
		picture(Look.COLD.file("_carpet"), 256, 0);
	}

	private static int face( Level l, int c ){
		int w = l.width();
		return c + w >= l.length() || c % w == 0 || c % w == w - 1 ? -1 : Borders.face(l.map[c], c, l.map[c + 1], l.map[c + w], l.map[c - 1]);
	}

	@Test
	public void gutsDontRepeatABodyCloseToItself() throws Exception {
		int faces = 0, bodies = 0;
		for (long seed = 1; seed <= 6; seed++){
			Level l = floor(27, 15, seed);
			int w = l.width();
			int[] v = new int[l.length()];
			for (int c = 0; c < v.length; c++) v[c] = face(l, c);
			for (int c = 0; c < v.length; c++){
				if (v[c] >= Borders.GUTS_BRICK) faces++;
				if (v[c] < Borders.GUTS_NICHE) continue;
				if (v[c] >= Borders.GUTS_NICHE + Borders.GUTS_BODIES) continue;
				bodies++;
				for (int dy = -3; dy <= 3; dy++) for (int dx = -3; dx <= 3; dx++){
					int o = c + dx + dy * w;
					if (o == c || o < 0 || o >= v.length || Math.abs(o % w - c % w) > 3) continue;
					if (dx * dx + dy * dy < 10) Assert.assertNotEquals("the same body twice, seed " + seed + " cells " + c + " and " + o, v[c], v[o]);
					if (dy == 0 && Math.abs(dx) <= 2) Assert.assertFalse("two bodies side by side, seed " + seed + " cell " + c, v[o] >= Borders.GUTS_NICHE && v[o] < Borders.GUTS_NICHE + Borders.GUTS_BODIES);
				}
			}
		}
		float share = bodies / (float) faces;
		System.out.println("guts: " + bodies + " bodies in " + faces + " walls");
		Assert.assertTrue("bodies in " + share + " of " + faces + " walls", share > 0.08f && share < 0.33f);
	}

	@Test
	public void hiddenDoorsAreCalledWhatTheWallIs() throws Exception {
		for (int[] f : FLOORS){
			Level l = floor(f[0], f[1], 11);
			int wall = -1;
			for (int c = l.width() + 1; c < l.length() - l.width() && wall < 0; c++) if (l.map[c] == Terrain.WALL) wall = c;
			if (wall < 0) continue;
			String name = Borders.name(wall), desc = Borders.desc(wall);
			int face = face(l, wall);
			l.map[wall] = Terrain.SECRET_DOOR;
			Assert.assertEquals(name, Borders.name(wall));
			if (Borders.of(l) != null) Assert.assertEquals(desc, Borders.desc(wall));
			Assert.assertEquals(face, face(l, wall));
			Assert.assertFalse(name, name.contains("!!!"));
		}
	}

	@Test
	public void theVoidTellsNothing() throws Exception {
		Level l = floor(29, 20, 5);
		Method smokes = AbyssVoid.class.getDeclaredMethod("smokes", Level.class, int.class), rim = AbyssVoid.class.getDeclaredMethod("rim", int[].class, int.class, int.class);
		smokes.setAccessible(true);
		rim.setAccessible(true);
		java.util.Arrays.fill(l.visited, false);
		java.util.Arrays.fill(l.mapped, false);
		java.util.Arrays.fill(l.heroFOV, false);
		for (int c = 0; c < l.length(); c++) Assert.assertTrue("unknown cell " + c, (Boolean) smokes.invoke(null, l, c));
		java.util.Arrays.fill(l.visited, true);
		int floor = 0;
		for (int c = 0; c < l.length(); c++){
			boolean wall = l.map[c] == Terrain.WALL || l.map[c] == Terrain.WALL_DECO || l.map[c] == Terrain.SECRET_DOOR;
			Assert.assertEquals("known cell " + c, wall, smokes.invoke(null, l, c));
			int r = (Integer) rim.invoke(null, l.map, l.width(), c);
			Assert.assertEquals(wall, r >= 0);
			Assert.assertTrue(r < 256);
			if (!wall) floor++;
		}
		Assert.assertTrue(floor > 100);
	}
}
