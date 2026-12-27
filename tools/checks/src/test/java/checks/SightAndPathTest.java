package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.watabou.utils.PathFinder;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;

/**
 * What every creature asks for on every turn: what it sees, where a shot lands and which way to walk. Each is tried on
 * hundreds of random maps against rules, or against a slower way to work out the same.
 */
public class SightAndPathTest extends Check {

	private static final int W = 41, H = 33;
	private static final int MAPS = 400;

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	// ---- sight ----

	@Test
	public void sightInAnOpenRoomIsACircle(){
		boolean[] walls = room(null, 0), seen = new boolean[W * H];
		int x = W / 2, y = H / 2;
		for (int distance = 1; distance <= 15; distance++){
			ShadowCaster.castShadow(x, y, W, seen, walls, distance);
			for (int cell = 0; cell < seen.length; cell++){
				int dx = Math.abs(cell % W - x), dy = Math.abs(cell / W - y);
				int far = Math.max(dx, dy), side = Math.min(dx, dy);
				//at a distance of 2 the corners are filled in on purpose
				boolean inside = far <= distance && (distance == 2 || far <= ShadowCaster.rounding[distance][far] || side <= ShadowCaster.rounding[distance][far]);
				Assert.assertEquals("at " + dx + "," + dy + " with sight " + distance, inside, seen[cell]);
			}
		}
	}

	@Test
	public void sightFollowsItsRulesOnAnyMap(){
		Random random = new Random(1);
		boolean[] seen = new boolean[W * H], turned = new boolean[W * H];
		for (int map = 0; map < MAPS; map++){
			boolean[] walls = room(random, map % 10 * 0.05f);
			int from = free(random, walls), x = from % W, y = from / W, distance = 1 + random.nextInt(15);
			ShadowCaster.castShadow(x, y, W, seen, walls, distance);
			String where = "map " + map + ", from " + x + "," + y + ", sight " + distance + ": ";
			Assert.assertTrue(where + "doesn't see its own cell", seen[from]);
			for (int cell = 0; cell < seen.length; cell++){
				int dx = Math.abs(cell % W - x), dy = Math.abs(cell / W - y), far = Math.max(dx, dy);
				if (far == 1) Assert.assertTrue(where + "doesn't see the cell beside it", seen[cell]);
				if (!seen[cell] || far <= 1) continue;
				Assert.assertTrue(where + "sees too far", far <= distance);
				//sight reaches a cell through an open one next to it, closer to the eye
				boolean open = false;
				for (int n : around()){
					int c = cell + n;
					if (c < 0 || c >= seen.length || Math.abs(c % W - cell % W) > 1) continue;
					open |= seen[c] && !walls[c] && Math.max(Math.abs(c % W - x), Math.abs(c / W - y)) < far;
				}
				Assert.assertTrue(where + "sees through a wall at " + cell % W + "," + cell / W, open);
			}
			//the same map seen in a mirror shows the same
			boolean[] mirror = new boolean[walls.length];
			for (int cell = 0; cell < walls.length; cell++) mirror[mirrored(cell)] = walls[cell];
			ShadowCaster.castShadow(W - 1 - x, y, W, turned, mirror, distance);
			for (int cell = 0; cell < seen.length; cell++) Assert.assertEquals(where + "one side sees more than the other", seen[cell], turned[mirrored(cell)]);
		}
	}

	@Test
	public void whatChangesSight() throws Exception {
		Arena.floor(HeroClass.HUNTRESS, 1, 1);
		int far = Arena.at(5, 0);
		Arena.terrain(Arena.at(3, -1), Terrain.HIGH_GRASS);
		Arena.terrain(Arena.at(3, 0), Terrain.HIGH_GRASS);
		Arena.terrain(Arena.at(3, 1), Terrain.HIGH_GRASS);
		Arena.level.buildFlagMaps();
		Rat rat = Arena.put(new Rat(), far);
		Arena.look(Arena.hero);
		Assert.assertFalse("high grass hides nothing", Arena.hero.fieldOfView[far]);
		Arena.hero.subClass = HeroSubClass.WARDEN;
		Arena.look(Arena.hero);
		Assert.assertTrue("a warden sees through high grass", Arena.hero.fieldOfView[far]);
		Arena.look(rat);
		Assert.assertFalse("a rat doesn't", rat.fieldOfView[Arena.hero.pos]);
		Arena.hero.subClass = HeroSubClass.NONE;

		//mind vision shows who is there, and the cells around them, but not as sight
		Buff.affect(Arena.hero, MindVision.class, 5f);
		Arena.look(Arena.hero);
		Assert.assertTrue("mind vision doesn't show the rat", Arena.hero.fieldOfView[far]);
		Assert.assertTrue(Arena.hero.mindVisionEnemies.contains(rat));
		Buff.detach(Arena.hero, MindVision.class);

		//smoke stops enemies, not the hero
		for (int y = -1; y <= 1; y++) Arena.terrain(Arena.at(3, y), Terrain.EMPTY);
		Arena.level.buildFlagMaps();
		Arena.look(rat);
		Assert.assertTrue(rat.fieldOfView[Arena.hero.pos]);
		for (int y = -2; y <= 2; y++) Blob.seed(Arena.at(3, y), 50, SmokeScreen.class, Arena.level);
		SmokeScreen smoke = (SmokeScreen) Arena.level.blobs.get(SmokeScreen.class);
		Actor.add(smoke);
		smoke.act();
		Arena.look(rat);
		Assert.assertFalse("the rat sees through smoke", rat.fieldOfView[Arena.hero.pos]);
		Arena.look(Arena.hero);
		Assert.assertTrue("the hero doesn't see through their own smoke", Arena.hero.fieldOfView[far]);

		//blind: only the cells beside, also in a corner of the floor
		Buff.affect(Arena.hero, Blindness.class, 5f);
		for (int corner : new int[]{ Arena.middle, Arena.level.width() + 1, Arena.level.length() - Arena.level.width() - 2 }){
			Arena.hero.pos = corner;
			Arena.look(Arena.hero);
			for (int cell = 0; cell < Arena.level.length(); cell++){
				if (Arena.level.distance(cell, corner) > 1) Assert.assertFalse("a blind hero sees far away", Arena.hero.fieldOfView[cell]);
				else if (Arena.level.insideMap(cell)) Assert.assertTrue("a blind hero doesn't feel what is beside", Arena.hero.fieldOfView[cell]);
			}
		}
	}

	// ---- shots ----

	@Test
	public void shotsStopWhereTheyShould() throws Exception {
		Arena.floor(HeroClass.WARRIOR, 1, 2);
		Random random = new Random(2);
		int w = Arena.level.width(), size = Arena.level.length();
		int[] kinds = { Terrain.WALL, Terrain.DOOR, Terrain.CHASM, Terrain.HIGH_GRASS, Terrain.WATER };
		for (int map = 0; map < 40; map++){
			for (int cell = 0; cell < size; cell++){
				if (Arena.level.insideMap(cell)) Arena.level.map[cell] = random.nextInt(8) == 0 ? kinds[random.nextInt(kinds.length)] : Terrain.EMPTY;
			}
			Arena.level.buildFlagMaps();
			for (Actor a : Actor.chars().toArray(new Actor[0])) if (a != Arena.hero) Actor.remove(a);
			Arena.level.mobs.clear();
			for (int i = 0; i < 15; i++){
				int cell = open(random);
				if (Actor.findChar(cell) == null) Arena.put(new Rat(), cell);
			}
			for (int shot = 0; shot < 100; shot++){
				int from = open(random), to = open(random);
				if (from == to) continue;
				for (int how : new int[]{ Ballistica.PROJECTILE, Ballistica.MAGIC_BOLT, Ballistica.WONT_STOP, Ballistica.STOP_TARGET, Ballistica.STOP_SOLID,
						Ballistica.PROJECTILE | Ballistica.IGNORE_SOFT_SOLID }) shot(from, to, how, w);
			}
		}
	}

	private static void shot( int from, int to, int how, int w ){
		String what = "shot from " + from + " to " + to + ", kind " + how + ": ";
		Ballistica b = new Ballistica(from, to, how);
		Assert.assertEquals(what + "starts somewhere else", from, (int) b.path.get(0));
		Assert.assertTrue(what + "misses its target", b.path.contains(to));
		for (int i = 1; i < b.path.size(); i++) Assert.assertTrue(what + "jumps", Arena.level.adjacent(b.path.get(i - 1), b.path.get(i)));
		Assert.assertEquals(what + "lands out of its path", b.collisionPos, b.path.get(b.dist));

		//the first cell of the path that stops it
		int stop = b.path.size() - 1;
		for (int i = 1; i < b.path.size(); i++){
			int cell = b.path.get(i);
			boolean someone = Actor.findChar(cell) != null;
			boolean walkable = Arena.level.passable[cell] || Arena.level.avoid[cell];
			if ((how & Ballistica.STOP_SOLID) != 0 && !walkable && !someone){ stop = i - 1; break; }
			if ((how & Ballistica.STOP_SOLID) != 0 && Arena.level.solid[cell] && !((how & Ballistica.IGNORE_SOFT_SOLID) != 0 && walkable)){ stop = i; break; }
			if ((how & Ballistica.STOP_CHARS) != 0 && someone){ stop = i; break; }
			if ((how & Ballistica.STOP_TARGET) != 0 && cell == to){ stop = i; break; }
		}
		Assert.assertEquals(what + "lands in the wrong cell of " + b.path, stop, (int) b.dist);
	}

	// ---- paths ----

	@Test
	public void pathsAreTheShortest(){
		Random random = new Random(3);
		PathFinder.setMapSize(W, H);
		try {
			int found = 0, none = 0;
			for (int map = 0; map < MAPS; map++){
				boolean[] walls = room(random, map % 10 * 0.07f), way = new boolean[walls.length];
				for (int i = 0; i < way.length; i++) way[i] = !walls[i];
				int from = free(random, walls), to = free(random, walls);
				int[] steps = steps(to, way);
				String where = "map " + map + ", from " + from + " to " + to + ": ";

				PathFinder.buildDistanceMap(to, way);
				Assert.assertArrayEquals(where + "wrong distances", steps, PathFinder.distance);
				int limit = 1 + random.nextInt(12);
				PathFinder.buildDistanceMap(to, way, limit);
				for (int c = 0; c < steps.length; c++){
					Assert.assertEquals(where + "wrong distances up to " + limit, steps[c] <= limit ? steps[c] : Integer.MAX_VALUE, PathFinder.distance[c]);
				}

				if (from == to) continue;
				PathFinder.Path path = PathFinder.find(from, to, way);
				int step = PathFinder.getStep(from, to, way);
				if (steps[from] == Integer.MAX_VALUE){
					none++;
					Assert.assertNull(where + "a path where there is none", path);
					Assert.assertEquals(where + "a step where there is no path", -1, step);
					continue;
				}
				found++;
				Assert.assertEquals(where + "not the shortest path", steps[from], path.size());
				Assert.assertEquals(where + "the first step is not on the way", steps[from] - 1, steps[step]);
				int last = from;
				for (int cell : path){
					Assert.assertTrue(where + "the path jumps or crosses a wall", way[cell] && beside(last, cell));
					last = cell;
				}
				Assert.assertEquals(where + "the path ends somewhere else", to, last);

				//running away: one step, free, and not towards the danger unless that is the way out of a corner
				int away = PathFinder.getStepBack(from, to, 8, way.clone(), false);
				if (away == -1 || away == from) continue;
				Assert.assertTrue(where + "flees into a wall", way[away] && beside(from, away));
				Assert.assertTrue(where + "flees towards the danger", steps[away] >= steps[from]);
			}
			Assert.assertTrue("the maps try too little: " + found + " paths, " + none + " without one", found > 100 && none > 10);
		} finally {
			if (Dungeon.level != null) PathFinder.setMapSize(Dungeon.level.width(), Dungeon.level.height());
		}
	}

	// ---- the maps ----

	//true is a wall. The edge always is, as in the game
	private static boolean[] room( Random random, float walls ){
		boolean[] out = new boolean[W * H];
		for (int i = 0; i < out.length; i++){
			int x = i % W, y = i / W;
			out[i] = x == 0 || y == 0 || x == W - 1 || y == H - 1 || random != null && random.nextFloat() < walls;
		}
		return out;
	}

	private static int free( Random random, boolean[] walls ){
		while (true){
			int cell = random.nextInt(walls.length);
			if (!walls[cell]) return cell;
		}
	}

	private static int open( Random random ){
		while (true){
			int cell = random.nextInt(Arena.level.length());
			if (Arena.level.insideMap(cell) && Arena.level.passable[cell]) return cell;
		}
	}

	private static int mirrored( int cell ){
		return cell / W * W + W - 1 - cell % W;
	}

	private static int[] around(){
		return new int[]{ -W - 1, -W, -W + 1, -1, 1, W - 1, W, W + 1 };
	}

	private static boolean beside( int a, int b ){
		return a != b && Math.abs(a % W - b % W) <= 1 && Math.abs(a / W - b / W) <= 1;
	}

	private static int[] steps( int to, boolean[] way ){
		int[] out = new int[way.length];
		Arrays.fill(out, Integer.MAX_VALUE);
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		out[to] = 0;
		queue.add(to);
		while (!queue.isEmpty()){
			int cell = queue.poll();
			for (int n : around()){
				int c = cell + n;
				if (c < 0 || c >= way.length || !beside(cell, c) || !way[c] || out[c] != Integer.MAX_VALUE) continue;
				out[c] = out[cell] + 1;
				queue.add(c);
			}
		}
		return out;
	}
}
