package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Glows;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings.Quality;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.LightField;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.LightMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.LightSources;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.SunBeams;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.SunPatch;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.TorchProps;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Water;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.RedLanterns;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonProps;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Stove;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Brazier;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Lava;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Light and shadow (fork/graphics, docs/fork/GRAPHICS.md, Jan 1 2027): which devices start with it, that walls cast
 * their shadows, that the floors' own torches, flames and fire light the cells around them and nothing out of the
 * hero's sight, that the picture is only made again when something changed, and what it costs. After Jose's review the
 * same day: torches hang on walls, everything drawn burning gives light, and rays from each light make things cast
 * shadows away from it, up the walls, moving with flames that flicker.
 */
public class LightsTest extends Check {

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

	@Test
	public void phonesThatStruggleStartWithItOff(){
		long mb = 1024L * 1024;
		Assert.assertEquals("Android 7 phone", Quality.OFF, GraphicsSettings.deviceDefault(true, false, 24, 512 * mb));
		Assert.assertEquals("phone that gives the game 128 MB", Quality.OFF, GraphicsSettings.deviceDefault(true, false, 30, 128 * mb));
		Assert.assertEquals("mid-range phone", Quality.LOW, GraphicsSettings.deviceDefault(true, false, 30, 256 * mb));
		Assert.assertEquals("iPhone", Quality.LOW, GraphicsSettings.deviceDefault(false, false, 0, 256 * mb));
		Assert.assertEquals("computer", Quality.HIGH, GraphicsSettings.deviceDefault(false, true, 0, 256 * mb));
	}

	@Test
	public void automaticComesDownWhenTheGameIsSlow() throws Exception {
		GraphicsSettings.quality(Quality.HIGH);
		slow();
		Assert.assertEquals("a quality the player chose is never changed", Quality.HIGH, GraphicsSettings.quality());

		GraphicsSettings.quality(null);
		Quality before = GraphicsSettings.quality();
		slow();
		Quality after = GraphicsSettings.quality();
		if (before != Quality.OFF) Assert.assertEquals("one step down", before.ordinal() - 1, after.ordinal());
		while (GraphicsSettings.quality() != Quality.OFF) slow();
		slow();
		Assert.assertEquals(Quality.OFF, GraphicsSettings.quality());
		Assert.assertTrue(GraphicsSettings.automaticMode());
		GraphicsSettings.forget();
		Assert.assertEquals("remembered on this device", Quality.OFF, GraphicsSettings.quality());
		//choosing again lifts it
		GraphicsSettings.quality(Quality.LOW);
		Assert.assertEquals(Quality.LOW, GraphicsSettings.quality());
	}

	private static void slow() throws Exception {
		java.lang.reflect.Method m = GraphicsSettings.class.getDeclaredMethod("slow");
		m.setAccessible(true);
		m.invoke(null);
	}

	@Test
	public void wallsCastShadows(){
		//7x5, a wall down the middle, a light on the left
		int w = 7, h = 5;
		boolean[] blocking = new boolean[w * h];
		for (int y = 0; y < h; y++) blocking[y * w + 3] = true;
		LightField field = new LightField(w, h);
		List<LightField.Light> lights = new ArrayList<>();
		lights.add(new LightField.Light(2 * w + 1, 1.5f, 2.5f, 6f, 0xFFFFFF, 1f, false));
		field.compute(blocking, 0xFFFFFF, 0.5f, lights);

		Assert.assertTrue("the light's own cell is lit", field.level(2 * w + 1) > 1.2f);
		Assert.assertTrue("the wall facing it is lit", field.level(2 * w + 3) > 0.6f);
		Assert.assertEquals("behind the wall it is only the ambient light", 0.5f, field.level(2 * w + 5), 0.0001f);
		Assert.assertTrue("light fades with distance", field.level(2 * w + 1) > field.level(2 * w + 2));

		//a door opens: the light goes through
		blocking[2 * w + 3] = false;
		field.compute(blocking, 0xFFFFFF, 0.5f, lights);
		Assert.assertTrue("through the open door", field.level(2 * w + 5) > 0.5f);
	}

	//a light near the edge of a map with no wall around it: the edge closes it, nothing reads past the map
	@Test
	public void theEdgeOfTheMapStopsLight(){
		LightField field = new LightField(4, 4);
		List<LightField.Light> lights = new ArrayList<>();
		lights.add(new LightField.Light(5, 1.5f, 1.5f, 8f, 0xFFFFFF, 1f, false));
		field.compute(new boolean[16], 0xFFFFFF, 0.5f, lights);
		Assert.assertTrue(field.level(5) > 1f);
	}

	@Test
	public void brightLightIsToneMapped(){
		Assert.assertEquals("as Shattered draws it", 128, LightField.toByte(1f));
		Assert.assertTrue(LightField.toByte(0.5f) == 64);
		Assert.assertTrue("brighter than Shattered", LightField.toByte(1.3f) > 128);
		Assert.assertTrue("never burns white", LightField.toByte(10f) < 255);
		Assert.assertTrue("keeps rising", LightField.toByte(2f) > LightField.toByte(1.5f));
	}

	@Test
	public void theFloorsOwnLightsShine() throws Exception {
		//the prison's wall torches
		Level level = null;
		for (long seed = 1; seed < 20 && level == null; seed++){
			Level l = floor(7, 7000 + seed);
			for (int i = 0; i < l.length(); i++) if (l.map[i] == Terrain.WALL_DECO && i + l.width() < l.length() && !l.losBlocking[i + l.width()]){
				level = l;
				break;
			}
		}
		Assert.assertNotNull("no prison floor with a wall torch", level);
		GraphicsSettings.quality(Quality.LOW);
		LightMap map = new LightMap(level);
		Assert.assertTrue("made the first time", map.refresh());
		Assert.assertFalse("not again while nothing changes", map.refresh());

		List<LightField.Light> lights = new ArrayList<>();
		LightSources.collect(level, Dungeon.hero, lights, false, 0);
		float ambient = LightSources.ambientLevel(level);
		int torches = 0;
		for (LightField.Light l : lights){
			if (l.from == Dungeon.hero.pos) continue;
			if (l.height >= 3f) continue; //sunlight in a garden, from above: weaker beside a wall on purpose
			torches++;
			Assert.assertFalse("a torch shines from the floor in front of its wall", level.losBlocking[l.from]);
			Assert.assertFalse("a prison torch already has Shattered's halo: no glow of ours on top", l.glow);
			Assert.assertTrue("a wall torch hangs above a person's head", l.height > 1.2f);
			Assert.assertTrue("the floor under a torch is lit", map.field().level(l.from) > ambient + 0.2f);
		}
		Assert.assertTrue(torches > 0);

		//the picture: 128 is as Shattered draws it
		LightField.Light t = lights.get(0);
		int px = map.field().px;
		int x = (t.from % level.width()) * px + px / 2, y = (t.from / level.width()) * px + px / 2;
		Assert.assertTrue("brighter than Shattered next to a torch", map.red(x, y) > 128);

		//fire out of the hero's sight gives no light; in sight it does
		int far = -1;
		for (int i = 0; i < level.length(); i++) if (!level.heroFOV[i] && !level.losBlocking[i] && level.passable[i]){ far = i; break; }
		Assert.assertTrue(far >= 0);
		Blob fire = Blob.seed(far, 5, Fire.class, level);
		level.blobs.put(Fire.class, fire);
		int before = count(level);
		level.heroFOV[far] = true;
		Assert.assertEquals("fire in sight lights", before + 1, count(level));
		level.heroFOV[far] = false;
		level.blobs.remove(Fire.class);
		map.destroy();
	}

	private static int count( Level level ){
		List<LightField.Light> lights = new ArrayList<>();
		LightSources.collect(level, Dungeon.hero, lights, false, 0);
		return lights.size();
	}

	//a halls floor has the most lights (every stream of fire): making its picture must stay far below a frame
	@Test
	public void itCostsLittle() throws Exception {
		Level level = floor(22, 2200);
		List<LightField.Light> lights = new ArrayList<>();
		LightSources.collect(level, Dungeon.hero, lights, true, 0);
		for (LightField.Light l : lights) l.casting();
		//30 things that cast shadows, around the hero
		List<LightField.Occluder> things = new ArrayList<>();
		for (int i = 0; i < level.length() && things.size() < 30; i++){
			if (level.passable[i] && level.distance(i, Dungeon.hero.pos) < 8) things.add(new LightField.Occluder(i % level.width() + 0.5f, i / level.width() + 0.6f, 0.3f, 0.75f));
		}
		for (int px : new int[]{2, 4}){
			List<Long> times = new ArrayList<>();
			for (int i = 0; i < 15; i++){
				LightField field = new LightField(level.width(), level.height(), px); //nothing kept: a new floor
				long t0 = System.nanoTime();
				field.compute(level.losBlocking, LightSources.ambientColor(level), LightSources.ambientLevel(level), lights, things);
				times.add(System.nanoTime() - t0);
			}
			LightField kept = new LightField(level.width(), level.height(), px);
			kept.compute(level.losBlocking, 0xFFFFFF, 0.6f, lights, things);
			long t0 = System.nanoTime();
			for (int i = 0; i < 30; i++) kept.compute(level.losBlocking, 0xFFFFFF, 0.6f, lights, things);
			double flicker = (System.nanoTime() - t0) / 30 / 1e6;
			Collections.sort(times);
			double median = times.get(times.size() / 2) / 1e6;
			System.out.printf("halls floor %dx%d, %d lights, %d things, %d texels a cell: new floor %.2f ms, each change %.2f ms%n",
					level.width(), level.height(), lights.size(), things.size(), px, median, flicker);
			//a mid-range phone is about 10 times slower than a CI machine; each change comes at most 10 times a second
			Assert.assertTrue("a new floor's light takes " + median + " ms", median < (px == 2 ? 8 : 25));
			Assert.assertTrue("each change takes " + flicker + " ms", flicker < (px == 2 ? 2 : 6));
		}
	}

	//Jose, Jan 1 2027: "torches should be torches on the wall, not just glowing spots on the floor"
	@Test
	public void torchesHangOnWalls() throws Exception {
		int onWalls = 0, standing = 0;
		for (int depth = 2; depth <= 14; depth += 3) for (long seed = 1; seed <= 4; seed++){
			Level level = floor(depth, 3000 + depth * 10 + seed);
			Blob torches = level.blobs.get(LightSpots.Torch.class);
			if (torches == null || torches.cur == null) continue;
			for (int i = 0; i < torches.cur.length; i++){
				if (torches.cur[i] <= 0) continue;
				Assert.assertEquals("a torch is where a wall torch goes, or where none can", i, LightSpots.onWall(level, i));
				if (LightSources.onWall(level, i)) onWalls++; else standing++;
			}
		}
		System.out.println("torches on walls " + onWalls + ", standing " + standing);
		Assert.assertTrue("torches were placed", onWalls + standing > 5);
		Assert.assertTrue("most hang on walls", onWalls > 3 * standing);
		Assert.assertTrue("their picture is there", new File(TorchProps.SHEET).exists());
	}

	//everything drawn burning gives light, and only where the hero sees it
	@Test
	public void everyFlameGivesLight() throws Exception {
		Level level = floor(3, 4242);
		int cell = -1;
		for (int i = 0; i < level.length(); i++) if (level.heroFOV[i] && level.passable[i] && !level.losBlocking[i] && i != Dungeon.hero.pos){ cell = i; break; }
		Assert.assertTrue(cell >= 0);
		int before = count(level);
		for (Class<? extends Blob> type : new Class[]{Fire.class, Inferno.class, SacrificialFire.class, Lava.class, Brazier.Lit.class, SeasonProps.CandleLight.class, Stove.class, RedLanterns.class}){
			level.blobs.put(type, Blob.seed(cell, 5, type, level));
			Assert.assertEquals(type.getSimpleName() + " gives light", before + 1, count(level));
			level.blobs.remove(type);
		}
		for (Class<? extends Blob> type : new Class[]{Stove.class, RedLanterns.class}){
			level.blobs.put(type, Blob.seed(cell, 1, type, level));
			Assert.assertEquals("a cold " + type.getSimpleName() + " gives none", before, count(level));
			level.blobs.remove(type);
		}
		SeasonProps.BurningDoll doll = new SeasonProps.BurningDoll();
		doll.pos = cell;
		level.mobs.add(doll);
		Assert.assertEquals("the burning doll gives light", before + 1, count(level));
		level.mobs.remove(doll);
		Rat rat = new Rat();
		rat.pos = cell;
		level.mobs.add(rat);
		Assert.assertEquals("a rat gives no light", before, count(level));
		Buff.affect(rat, Burning.class);
		Assert.assertEquals("a burning rat does", before + 1, count(level));
		level.heroFOV[cell] = false;
		Assert.assertEquals("not out of sight", before, count(level));
		level.heroFOV[cell] = true;
		level.mobs.remove(rat);
	}

	//the light must not tell a mimic from a chest
	@Test
	public void aHidingMimicCastsAChestsShadow() throws Exception {
		Level level = floor(3, 4242);
		int cell = -1;
		for (int i = 0; i < level.length(); i++) if (level.heroFOV[i] && level.passable[i] && level.heaps.get(i) == null && level.findMob(i) == null && i != Dungeon.hero.pos){ cell = i; break; }
		Assert.assertTrue(cell >= 0);
		level.drop(new Gold(1), cell).type = Heap.Type.CHEST;
		LightField.Occluder chest = shadowAt(level, cell);
		level.heaps.remove(cell);
		Mimic mimic = new Mimic();
		mimic.pos = cell;
		level.mobs.add(mimic);
		LightField.Occluder hiding = shadowAt(level, cell);
		Assert.assertEquals(chest.x, hiding.x, 0f);
		Assert.assertEquals(chest.y, hiding.y, 0f);
		Assert.assertEquals(chest.radius, hiding.radius, 0f);
		Assert.assertEquals(chest.strength, hiding.strength, 0f);
		Assert.assertEquals(chest.height, hiding.height, 0f);
		Assert.assertTrue("and a chest's faint reflection", Water.faint(mimic) < Water.faint(new Rat()));
	}

	private static LightField.Occluder shadowAt( Level level, int cell ){
		List<LightField.Occluder> things = new ArrayList<>();
		LightSources.occluders(level, Dungeon.hero, things, false);
		int w = level.width();
		for (LightField.Occluder o : things) if ((int) o.x == cell % w && (int) o.y == cell / w) return o;
		throw new AssertionError("nothing casts a shadow there");
	}

	//Jose: "shadows should be casted away from the objects to the walls", "You may need to implement ray casting tech"
	@Test
	public void thingsCastShadowsAwayFromTheLight(){
		int w = 16, h = 9;
		boolean[] blocking = new boolean[w * h];
		for (int y = 0; y < h; y++) blocking[y * w + 12] = true; //a wall down the east side
		List<LightField.Light> lights = new ArrayList<>();
		lights.add(new LightField.Light(4 * w + 3, 3.5f, 4.5f, 11f, 0xFFFFFF, 1f, false).casting());
		List<LightField.Occluder> thing = new ArrayList<>();
		thing.add(new LightField.Occluder(6.5f, 4.5f, 0.3f, 0.75f));

		LightField open = new LightField(w, h, 4), shaded = new LightField(w, h, 4);
		open.compute(blocking, 0xFFFFFF, 0.5f, lights);
		shaded.compute(blocking, 0xFFFFFF, 0.5f, lights, thing);

		Assert.assertTrue("behind it, away from the light: darker", shaded.at(9.5f, 4.5f) < open.at(9.5f, 4.5f) - 0.03f);
		Assert.assertTrue("up the wall behind it", shaded.at(12.2f, 4.5f) < open.at(12.2f, 4.5f) - 0.01f);
		Assert.assertEquals("between it and the light: as lit", open.at(5f, 4.5f), shaded.at(5f, 4.5f), 0.0001f);
		Assert.assertEquals("beside it: as lit", open.at(9.5f, 1.5f), shaded.at(9.5f, 1.5f), 0.0001f);
		Assert.assertEquals("on the light's far side: as lit", open.at(1.5f, 4.5f), shaded.at(1.5f, 4.5f), 0.0001f);

		//another light still reaches into the shadow
		List<LightField.Light> two = new ArrayList<>(lights);
		two.add(new LightField.Light(1 * w + 9, 9.5f, 1.5f, 6f, 0xFFFFFF, 1f, false));
		LightField both = new LightField(w, h, 4);
		both.compute(blocking, 0xFFFFFF, 0.5f, two, thing);
		Assert.assertTrue("lit by the other light", both.at(9.5f, 4.5f) > shaded.at(9.5f, 4.5f));

		//a flame that flickers moves: so does the shadow
		float sum1 = 0, sum2 = 0;
		LightField.Light moving = new LightField.Light(4 * w + 3, 3.5f, 4.5f, 11f, 0xFFFFFF, 1f, true).casting();
		List<LightField.Light> one = new ArrayList<>();
		one.add(moving);
		LightField f = new LightField(w, h, 4);
		f.compute(blocking, 0xFFFFFF, 0.5f, one, thing);
		for (int i = 0; i < f.r.length; i++) sum1 += f.r[i] * (i % 7);
		moving.y = 4.56f;
		f.compute(blocking, 0xFFFFFF, 0.5f, one, thing);
		for (int i = 0; i < f.r.length; i++) sum2 += f.r[i] * (i % 7);
		Assert.assertNotEquals("the shadow moved", sum1, sum2, 0.01f);
	}

	//rays never slip between two walls that meet at a corner
	@Test
	public void noLightThroughCorners(){
		int w = 6, h = 6;
		boolean[] blocking = new boolean[w * h];
		blocking[1 * w + 2] = true;
		blocking[2 * w + 1] = true;
		List<LightField.Light> lights = new ArrayList<>();
		lights.add(new LightField.Light(1 * w + 1, 1.5f, 1.5f, 6f, 0xFFFFFF, 1f, false));
		LightField field = new LightField(w, h, 2);
		field.compute(blocking, 0xFFFFFF, 0.5f, lights);
		Assert.assertEquals("the cell past the corner stays dark", 0.5f, field.level(2 * w + 2), 0.0001f);
	}

	//Jose: "sunshine still looks weird as vertical lines. Diagonal is the way"
	@Test
	public void sunlightComesDownSlanted() throws Exception {
		Level level = floor(3, 4242);
		int w = level.width(), middle = w * (level.height() / 2) + w / 2;
		//a sunbeam is 3x3: one group of shafts, in its middle
		Blob sun = new LightSpots.Sunbeam();
		for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) sun.seed(level, middle + x + y * w, 1);
		Assert.assertEquals(Collections.singletonList(middle), SunBeams.spots(level, sun));
		//a garden gets several, apart, all on its own cells
		Blob garden = new Foliage();
		for (int y = -3; y <= 3; y++) for (int x = -5; x <= 5; x++) garden.seed(level, middle + x + y * w, 1);
		List<Integer> spots = SunBeams.spots(level, garden);
		Assert.assertTrue("more than one in a garden: " + spots, spots.size() > 2);
		for (int a : spots){
			Assert.assertTrue(garden.cur[a] > 0);
			for (int b : spots) Assert.assertTrue(a == b || level.distance(a, b) >= 3);
		}
		Assert.assertTrue(SunBeams.spots(level, null).isEmpty());
		//the upright lines are gone from both, in the game as it runs
		for (String f : new String[]{"../../../build/redirected/java/com/shatteredpixel/shatteredpixeldungeon/actors/blobs/Foliage.java",
				"../../../../crossroads/java/com/shatteredpixel/shatteredpixeldungeon/fork/living/LightSpots.java"}){
			String code = new String(Files.readAllBytes(new File(f).toPath()), "UTF-8");
			Assert.assertFalse(f, code.contains("ShaftParticle.FACTORY"));
			Assert.assertTrue(f, code.contains("SunBeams.Dust.FACTORY"));
		}
	}

	//round 3 (Jose, Jan 1: "Both" and "Not only the reflection but movement and effects"): things have a height, so a
	//chest's shadow is short and a statue's long, and a light as high as a thing throws its shadow to the light's reach
	@Test
	public void tallThingsCastLongerShadows(){
		int w = 20, h = 9;
		boolean[] blocking = new boolean[w * h];
		List<LightField.Light> lights = new ArrayList<>();
		lights.add(new LightField.Light(4 * w + 3, 3.5f, 4.5f, 14f, 0xFFFFFF, 1f, false).casting().high(1.35f));
		List<LightField.Occluder> low = new ArrayList<>(), tall = new ArrayList<>();
		low.add(new LightField.Occluder(6.5f, 4.5f, 0.3f, 0.9f, 0.3f));
		tall.add(new LightField.Occluder(6.5f, 4.5f, 0.3f, 0.9f, 1.2f));

		LightField open = new LightField(w, h, 4), a = new LightField(w, h, 4), b = new LightField(w, h, 4);
		open.compute(blocking, 0xFFFFFF, 0.5f, lights);
		a.compute(blocking, 0xFFFFFF, 0.5f, lights, low);
		b.compute(blocking, 0xFFFFFF, 0.5f, lights, tall);

		Assert.assertTrue("right behind a low thing: shade", a.at(7.2f, 4.5f) < open.at(7.2f, 4.5f) - 0.02f);
		Assert.assertEquals("three cells behind a low thing: lit again", open.at(9.5f, 4.5f), a.at(9.5f, 4.5f), 0.0001f);
		Assert.assertTrue("three cells behind a tall thing: still shade", b.at(9.5f, 4.5f) < open.at(9.5f, 4.5f) - 0.02f);
	}

	//flames, fire, lava and whatever burns get a soft glow on High; wall torches already have Shattered's halo
	@Test
	public void flamesGlow() throws Exception {
		Level level = floor(3, 4242);
		int cell = -1;
		for (int i = 0; i < level.length(); i++) if (level.heroFOV[i] && level.passable[i] && !level.losBlocking[i] && i != Dungeon.hero.pos){ cell = i; break; }
		Assert.assertTrue(cell >= 0);
		for (Class<? extends Blob> type : new Class[]{Fire.class, Inferno.class, Lava.class, Brazier.Lit.class, SeasonProps.CandleLight.class, Stove.class, RedLanterns.class}){
			level.blobs.put(type, Blob.seed(cell, 5, type, level));
			List<LightField.Light> lights = new ArrayList<>();
			LightSources.collect(level, Dungeon.hero, lights, false, 0);
			boolean glows = false;
			for (LightField.Light l : lights) if (l.from == cell) glows = l.glow;
			Assert.assertTrue(type.getSimpleName() + " glows", glows);
			level.blobs.remove(type);
		}
		//a field of fire gets a few glows, not a sheet of them: one for each 3x3 block
		Assert.assertEquals(Glows.block(0, 0), Glows.block(2, 2));
		Assert.assertNotEquals(Glows.block(2, 2), Glows.block(3, 2));
		Assert.assertNotEquals(Glows.block(2, 2), Glows.block(2, 3));
	}

	//the halls' burning water: one light for each 3x3 block of it, so a big pool keeps its look instead of a flat red
	@Test
	public void aPoolOfFireIsNotAFlatSheet() throws Exception {
		Level level = floor(22, 2222);
		int wide = 0;
		java.util.HashMap<Integer, Integer> centers = new java.util.HashMap<>();
		java.util.HashSet<Integer> wet = new java.util.HashSet<>();
		for (int i = 0; i < level.length(); i++){
			if (level.map[i] != Terrain.WATER) continue;
			int x = i % level.width(), y = i / level.width();
			int block = (y / 3) * 4096 + x / 3;
			wet.add(block);
			wide++;
			if (LightSources.poolCenter(level, i)) centers.merge(block, 1, Integer::sum);
		}
		Assert.assertTrue("a halls floor with burning water", wide > 9);
		Assert.assertEquals("every block of it gives light", wet.size(), centers.size());
		for (int n : centers.values()) Assert.assertEquals("once", 1, n);
	}

	//what stands in water, or at its edge, shows in it; glints come about four a second on a brightly lit cell
	@Test
	public void waterReflectsAndShimmers() throws Exception {
		Level level = floor(3, 3131);
		int wet = -1, edge = -1, dry = -1, w = level.width();
		for (int i = w; i < level.length() - w; i++){
			if (level.water[i] && wet < 0) wet = i;
			if (!level.water[i] && level.water[i + w] && edge < 0) edge = i;
			if (!level.water[i] && !level.water[i + w] && dry < 0) dry = i;
		}
		Assert.assertTrue("a sewer floor with water", wet >= 0 && edge >= 0 && dry >= 0);
		Assert.assertTrue("standing in water", Water.reflects(level, wet));
		Assert.assertTrue("at its edge, water below", Water.reflects(level, edge));
		Assert.assertFalse("on dry floor", Water.reflects(level, dry));

		Assert.assertEquals("no light, no glint", 0f, Water.glintChance(0f, 1f, 50, 12), 0.0001f);
		//looking at 12 of 50 wet cells each frame, for one second, on fully lit water: about 4 glints on each cell
		float perCell = Water.glintChance(1f, 1f / 60, 50, 12) * 12 * 60 / 50;
		Assert.assertEquals(4f, perCell, 0.01f);
		Assert.assertTrue("brighter light, more glints", Water.glintChance(0.8f, 0.1f, 20, 12) > Water.glintChance(0.2f, 0.1f, 20, 12));
	}

	//Jose, Jan 2: "it still has to take into account the walls, view and depth"
	@Test
	public void sunlightKnowsWallsSightAndDepth(){
		//a room 7 wide and 6 high, floor from (2, 3) to (8, 8), with other rooms' floor all around it past one wall
		int w = 12, h = 12;
		boolean[] solid = new boolean[w * h];
		for (int x = 1; x <= 9; x++) solid[2 * w + x] = solid[9 * w + x] = true;
		for (int y = 2; y <= 9; y++) solid[y * w + 1] = solid[y * w + 9] = true;
		boolean[] pit = new boolean[w * h];
		LightField rays = new LightField(w, h, 1);
		rays.compute(solid, 0, 0, new ArrayList<LightField.Light>());

		//walls: by the back left corner and by the right wall, nothing gets to the rooms past them
		for (int cell : new int[]{3 * w + 2, 4 * w + 3, 5 * w + 8, 8 * w + 8}){
			SunPatch sun = new SunPatch(w, h, cell);
			sun.walls(rays, solid, pit);
			Assert.assertTrue("lit where it lands", sun.raw(cell % w + 0.5f, cell / w + 0.5f) > 0.1f);
			for (float y = 0.03f; y < h; y += 0.0625f) for (float x = 0.03f; x < w; x += 0.0625f){
				boolean room = x >= 1 && x < 10 && y >= 2 && y < 10;
				if (!room) Assert.assertEquals("past the walls at " + x + "," + y, 0f, sun.raw(x, y), 0f);
			}
		}

		int cell = 6 * w + 5;
		SunPatch sun = new SunPatch(w, h, cell);
		sun.walls(rays, solid, pit);

		//weaker the closer it is to a wall: beside it, one cell off, two cells off
		float[] near = new float[3];
		for (int i = 0; i < 3; i++){
			SunPatch s = new SunPatch(w, h, 6 * w + 2 + i);
			s.walls(rays, solid, pit);
			near[i] = s.raw(2.5f + i, 6.5f);
		}
		Assert.assertTrue("beside a wall " + near[0] + " < " + near[1], near[0] < near[1] * 0.75f);
		Assert.assertTrue("one cell off " + near[1] + " < " + near[2], near[1] < near[2]);

		//sight: what the hero doesn't see isn't lit
		float[] seen = new float[w * h], out = new float[SunPatch.SIZE * SunPatch.SIZE];
		sun.light(seen, new ArrayList<LightField.Occluder>(), out);
		for (float a : out) Assert.assertEquals(0f, a, 0f);
		java.util.Arrays.fill(seen, 1);
		sun.light(seen, new ArrayList<LightField.Occluder>(), out);
		float open = sum(out);
		Assert.assertTrue(open > 0);

		//a creature in the sun takes some of it away, a taller one more
		List<LightField.Occluder> low = new ArrayList<>(), tall = new ArrayList<>();
		low.add(new LightField.Occluder(5.3f, 6.3f, 0.3f, 0.9f, 0.3f));
		tall.add(new LightField.Occluder(5.3f, 6.3f, 0.3f, 0.9f, 1.2f));
		sun.light(seen, low, out);
		float small = sum(out);
		sun.light(seen, tall, out);
		Assert.assertTrue("a shadow", small < open);
		Assert.assertTrue("a longer one", sum(out) < small);

		//a chasm where it would land: nothing lies there
		pit[cell] = true;
		sun.walls(rays, solid, pit);
		Assert.assertEquals("over a chasm", 0f, sun.raw(5.5f, 6.9f), 0f);
		pit[cell] = false;
		sun.walls(rays, solid, pit);

		//what it costs when someone moves near it, and when a door opens
		long t0 = System.nanoTime();
		for (int i = 0; i < 50; i++) sun.light(seen, tall, out);
		long t1 = System.nanoTime();
		for (int i = 0; i < 50; i++) sun.walls(rays, solid, pit);
		System.out.printf("sunlight: picture %.2f ms, walls %.2f ms%n", (t1 - t0) / 5e7, (System.nanoTime() - t1) / 5e7);

		//depth: the shaft that passes at one place of the screen is in front of who stands further back, and behind who stands closer
		float x = 5.5f * 16 - 10, y = 6.5f * 16 - 20;
		Assert.assertTrue("in front of those behind it", sun.on(x, y, y + 8) > 0.1f);
		Assert.assertEquals("behind those in front", 0f, sun.on(x, y, y + 60), 0f);
	}

	private static float sum( float[] a ){
		float s = 0;
		for (float v : a) s += v;
		return s;
	}

	//walls are seen from the front: a light behind a wall doesn't light the face the player sees
	@Test
	public void wallsAreLitFromTheFront(){
		int w = 9, h = 9;
		boolean[] blocking = new boolean[w * h];
		for (int x = 0; x < w; x++) blocking[4 * w + x] = true;
		List<LightField.Light> behind = new ArrayList<>(), front = new ArrayList<>();
		behind.add(new LightField.Light(2 * w + 4, 4.5f, 2.5f, 5f, 0xFFFFFF, 1f, false));
		front.add(new LightField.Light(6 * w + 4, 4.5f, 6.5f, 5f, 0xFFFFFF, 1f, false));
		LightField field = new LightField(w, h, 4);
		field.compute(blocking, 0xFFFFFF, 0.5f, behind);
		Assert.assertEquals("from behind", 0.5f, field.level(4 * w + 4), 0.0001f);
		Assert.assertTrue("its own side is lit", field.level(3 * w + 4) > 0.6f);
		field.compute(blocking, 0xFFFFFF, 0.5f, front);
		Assert.assertTrue("from the front", field.level(4 * w + 4) > 0.6f);
	}

	//Shattered's GameScene calls it in one place, under the flames and the fog
	@Test
	public void hookedInOnePlace() throws Exception {
		String scene = new String(Files.readAllBytes(new File("../java/com/shatteredpixel/shatteredpixeldungeon/scenes/GameScene.java").toPath()), "UTF-8");
		int at = scene.indexOf("ForkUi.lights()");
		Assert.assertTrue(at > 0);
		Assert.assertEquals("once", at, scene.lastIndexOf("ForkUi.lights()"));
		Assert.assertTrue("over the walls", at > scene.indexOf("add( levelWallVisuals );"));
		Assert.assertTrue("under the flames and sparks", at < scene.indexOf("add( emitters );"));
		Assert.assertTrue("under the fog", at < scene.indexOf("add( fog );"));

		//round 3: the water's waves, reflections and glints, in the terrain over Shattered's water, under its ripples
		int water = scene.indexOf("terrain.add( ForkUi.water() );");
		Assert.assertTrue(water > 0);
		Assert.assertEquals("once", scene.indexOf("ForkUi.water()"), scene.lastIndexOf("ForkUi.water()"));
		Assert.assertTrue("over Shattered's water", water > scene.indexOf("terrain.add( water );"));
		Assert.assertTrue("under the ripples", water < scene.indexOf("terrain.add( ripples );"));

		//sunlight, under whoever stands in front of it, and its light on them, under the walls
		int sun = scene.indexOf("add( ForkUi.sunlight() );"), lit = scene.indexOf("add( ForkUi.sunlit() );");
		Assert.assertTrue(sun > 0 && sun < scene.indexOf("add( heaps );"));
		Assert.assertTrue(lit > scene.indexOf("add( mobs );") && lit < scene.indexOf("add( raisedTerrain );"));

	}
}
