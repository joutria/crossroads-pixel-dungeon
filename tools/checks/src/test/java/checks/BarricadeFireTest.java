package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorWeather;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.StorageRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.utils.PathFinder;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A potion of liquid flame opens a wooden barricade, wherever the hero stands. With the water rule on (a fire potion
 * on a water tile only makes steam), a player standing in water beside a barricade could neither drink nor throw one
 * to burn it (Dec 2026): drinking puts the fire on the hero's own tile, and a potion thrown at a barricade lands on
 * the tile before it, which is the hero's own tile when they stand next to it. The water itself still never burns.
 *
 * More floors: ./gradlew -p tools/checks test --tests '*BarricadeFireTest*' -Pruns=60 -Pseed=9000
 */
public class BarricadeFireTest extends Check {

	private static final long SEED = Long.parseLong(property("checks.seed", "4200"));
	private static final int RUNS = Integer.parseInt(property("checks.runs", "16"));
	private static final int DEEPEST = 24;

	private static String property( String key, String otherwise ){
		String value = System.getProperty(key, "");
		return value.isEmpty() ? otherwise : value;
	}

	private Level level;
	private Hero hero;
	private int wallX, row;

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
		Camera.reset();
	}

	private static void features( boolean water ){
		for (Feature f : Feature.values()) ForkSettings.set(f, f.defaultOn);
		ForkSettings.set(Feature.RUN_LOG, false);
		ForkSettings.set(Feature.WATER_POTIONS, water);
	}

	private static void newRun( long seed ) throws Exception {
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.values()[(int)(seed % HeroClass.values().length)];
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = seed;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(seed);
		Dungeon.init();
	}

	//an empty floor split by a wall with a wooden barricade in it, the hero on the left
	@Before
	public void barricadeRoom() throws Exception {
		features(true);
		newRun(1000);
		Dungeon.depth = 1;
		Dungeon.branch = 0;
		level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
		hero = Dungeon.hero;
		hero.sprite = new HeroSprite();
		new Group().add(hero.sprite);
		hero.HT = hero.HP = 10_000;

		for (Mob m : level.mobs.toArray(new Mob[0])) Actor.remove(m);
		for (Actor a : Actor.all().toArray(new Actor[0])) if (a instanceof Blob) Actor.remove(a);
		level.mobs.clear();
		level.heaps.clear();
		level.traps.clear();
		level.plants.clear();
		level.blobs.clear();
		level.transitions.clear();
		wallX = level.width() / 2;
		row = level.height() / 2;
		for (int i = 0; i < level.length(); i++){
			int x = i % level.width(), y = i / level.width();
			boolean edge = x == 0 || y == 0 || x == level.width() - 1 || y == level.height() - 1;
			level.map[i] = edge || x == wallX ? Terrain.WALL : Terrain.EMPTY;
		}
		level.map[barricade()] = Terrain.BARRICADE;
		level.buildFlagMaps();
		Arrays.fill(level.visited, true);
	}

	private int at( int x, int y ){
		return x + y * level.width();
	}

	private int barricade(){
		return at(wallX, row);
	}

	private void water( int... cells ){
		for (int c : cells) level.map[c] = Terrain.WATER;
		level.buildFlagMaps();
	}

	//every blob on the floor takes this many turns
	private void turns( int n ){
		for (int t = 0; t < n; t++){
			for (Blob b : level.blobs.values().toArray(new Blob[0])) b.act();
		}
	}

	private boolean burnt(){
		return level.map[barricade()] != Terrain.BARRICADE;
	}

	//the hero steps well away before the fire burns: a check has no screen to show the hero getting hurt
	private void away(){
		hero.pos = at(2, 2);
	}

	private void drinkAt( int cell ){
		hero.pos = cell;
		new PotionOfLiquidFlame().apply(hero);
		away();
		turns(10);
	}

	private void throwFrom( int from, int target ){
		hero.pos = from;
		int lands = new PotionOfLiquidFlame().throwPos(hero, target);
		new PotionOfLiquidFlame().shatter(lands);
		away();
		turns(10);
	}

	@Test
	public void onDryGroundItBurns(){
		drinkAt(at(wallX - 1, row));
		Assert.assertTrue("drunk next to the barricade on dry ground", burnt());
	}

	@Test
	public void drunkStandingInWaterItBurns(){
		water(at(wallX - 1, row));
		drinkAt(at(wallX - 1, row));
		Assert.assertTrue("drunk standing in water next to the barricade: it should burn", burnt());
	}

	@Test
	public void drunkStandingInWaterDiagonallyItBurns(){
		water(at(wallX - 1, row + 1));
		drinkAt(at(wallX - 1, row + 1));
		Assert.assertTrue("drunk standing in water diagonally next to the barricade: it should burn", burnt());
	}

	@Test
	public void thrownStandingInWaterItBurns(){
		int from = at(wallX - 1, row);
		water(from);
		hero.pos = from;
		Assert.assertEquals("a potion thrown at the barricade lands on the hero's own tile",
				from, new PotionOfLiquidFlame().throwPos(hero, barricade()));
		throwFrom(from, barricade());
		Assert.assertTrue("thrown at the barricade standing in water next to it: it should burn", burnt());
	}

	@Test
	public void thrownIntoWaterInFrontItBurns(){
		water(at(wallX - 1, row));
		throwFrom(at(wallX - 4, row), barricade());
		Assert.assertTrue("thrown from dry ground, landing in the water in front of it: it should burn", burnt());
	}

	@Test
	public void landingOnDryGroundBesideWaterItBurns(){
		water(at(wallX - 2, row), at(wallX - 1, row - 1), at(wallX - 1, row + 1));
		throwFrom(at(wallX - 4, row), barricade());
		Assert.assertTrue("landing on dry ground with water all round: it should burn", burnt());
	}

	@Test
	public void deepWaterRoundTheBarricadeItBurns(){
		for (int dy = -1; dy <= 1; dy++) water(at(wallX - 1, row + dy), at(wallX - 2, row + dy));
		throwFrom(at(wallX - 5, row), barricade());
		Assert.assertTrue("every tile in front of it is water: it should still burn", burnt());
	}

	@Test
	public void waterItselfStillDoesNotBurn(){
		int middle = at(wallX / 2, row);
		for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) water(at(wallX / 2 + dx, row + dy));
		new PotionOfLiquidFlame().shatter(middle);
		away();
		Blob fire = level.blobs.get(Fire.class);
		int burning = 0;
		if (fire != null) for (int i = 0; i < level.length(); i++) if (fire.cur[i] > 0) burning++;
		Assert.assertEquals("a fire potion in open water makes only steam", 0, burning);
		turns(10);
		Assert.assertFalse("and nothing out of reach caught fire", burnt());
	}

	//humid weather puts out a third of the flames every turn: from the water it must still burn every time
	@Test
	public void inHumidWeatherItStillBurns(){
		Assert.assertTrue("humid weather could be brewed", FloorWeather.brew(FloorWeather.Weather.HUMID));
		water(at(wallX - 1, row));
		int failed = 0;
		for (int i = 0; i < 40; i++){
			level.map[barricade()] = Terrain.BARRICADE;
			level.buildFlagMaps();
			for (Actor a : Actor.all().toArray(new Actor[0])) if (a instanceof Blob) Actor.remove(a);
			level.blobs.clear();
			drinkAt(at(wallX - 1, row));
			if (!burnt()) failed++;
		}
		Assert.assertEquals("drunk in water beside it in humid weather, times it didn't burn of 40", 0, failed);
	}

	@Test
	public void withTheWaterRuleOffItBurnsAsInShattered(){
		features(false);
		water(at(wallX - 1, row));
		drinkAt(at(wallX - 1, row));
		Assert.assertTrue("water rule off: burns as in Shattered", burnt());
	}

	//--- generated floors ---

	private static final class Seen {
		int barricades, reachable, byWater, onlyWay, byWaterOnlyWay, failsSomewhere, failsEverywhere, failCells, cells, asInShattered;
		final Map<String, Integer> byWaterFrom = new LinkedHashMap<>();
		final List<String> faults = new ArrayList<>();
	}

	//the tiles the hero can reach from the stairs without crossing any barricade or locked door
	private static boolean[] reachable( Level l ){
		boolean[] seen = new boolean[l.length()];
		int start = l.entrance();
		if (start < 0) return seen;
		ArrayDeque<Integer> todo = new ArrayDeque<>();
		todo.add(start);
		seen[start] = true;
		while (!todo.isEmpty()){
			int c = todo.poll();
			for (int n : PathFinder.NEIGHBOURS8){
				int d = c + n;
				if (!l.insideMap(d) || seen[d]) continue;
				if (!l.passable[d] && !l.avoid[d]) continue;
				seen[d] = true;
				todo.add(d);
			}
		}
		return seen;
	}

	private static String origin( Level l, int cell ){
		for (Zone z : Zone.values()){
			if (ForkQuests.noted(z.id + "_lock") == cell && ForkQuests.noted(z.id + "_door") == Dungeon.depth) return "zone gate";
		}
		if (l instanceof RegularLevel){
			for (Room r : ((RegularLevel) l).rooms()){
				if (!r.inside(l.cellToPoint(cell)) && r.left <= cell % l.width() && cell % l.width() <= r.right
						&& r.top <= cell / l.width() && cell / l.width() <= r.bottom){
					if (r instanceof StorageRoom) return "storage room";
					if (r instanceof MassGraveRoom) return "mass grave";
				}
			}
		}
		return "other";
	}

	private static boolean burnsFrom( Level l, int b, int landing ){
		//the hero waits far from the fire
		int far = -1;
		for (int c = 0; c < l.length() && far < 0; c++) if (l.passable[c] && l.distance(c, landing) > 6) far = c;
		Dungeon.hero.pos = far;
		int[] map = l.map.clone();
		for (Actor a : Actor.all().toArray(new Actor[0])) if (a instanceof Blob) Actor.remove(a);
		l.blobs.clear();
		new PotionOfLiquidFlame().shatter(landing);
		for (int t = 0; t < 10; t++) for (Blob x : l.blobs.values().toArray(new Blob[0])) x.act();
		boolean burnt = l.map[b] != Terrain.BARRICADE;
		for (Actor a : Actor.all().toArray(new Actor[0])) if (a instanceof Blob) Actor.remove(a);
		l.blobs.clear();
		System.arraycopy(map, 0, l.map, 0, map.length);
		l.buildFlagMaps();
		return burnt;
	}

	private static void look( Level l, long seed, Seen s ){
		boolean[] reach = reachable(l);
		for (int b = 0; b < l.length(); b++){
			if (l.map[b] != Terrain.BARRICADE) continue;
			s.barricades++;
			List<Integer> landings = new ArrayList<>();
			boolean water = false, behind = false;
			for (int n : PathFinder.NEIGHBOURS8){
				int c = b + n;
				if (!l.insideMap(c)) continue;
				if (l.water[c]) water = true;
				if (reach[c] && (l.passable[c] || l.avoid[c])) landings.add(c);
			}
			for (int n : PathFinder.NEIGHBOURS4){
				int c = b + n;
				if (l.insideMap(c) && !reach[c] && (l.passable[c] || l.avoid[c])) behind = true;
			}
			if (landings.isEmpty()) continue;
			s.reachable++;
			if (behind) s.onlyWay++;
			if (!water) continue;
			s.byWater++;
			if (behind) s.byWaterOnlyWay++;
			s.byWaterFrom.merge(origin(l, b), 1, Integer::sum);
			int fails = 0, cornerHere = 0;
			StringBuilder where = new StringBuilder();
			for (int c : landings){
				s.cells++;
				if (!burnsFrom(l, b, c)){
					//across a wall corner a potion can't reach the barricade in Shattered either, water or not
					ForkSettings.set(Feature.WATER_POTIONS, false);
					boolean shattered = !burnsFrom(l, b, c);
					ForkSettings.set(Feature.WATER_POTIONS, true);
					if (shattered){
						s.asInShattered++;
						cornerHere++;
						continue;
					}
					fails++;
					where.append(" from ").append(c).append(l.water[c] ? " (water)" : " (dry)");
				}
			}
			if (fails > 0 && fails + cornerHere < landings.size()){
				s.faults.add("seed " + seed + " depth " + Dungeon.depth + " cell " + b + " (" + origin(l, b) + "), fails" + where);
			}
			s.failCells += fails;
			if (fails > 0) s.failsSomewhere++;
			if (fails > 0 && fails + cornerHere == landings.size()){
				s.failsEverywhere++;
				s.faults.add("seed " + seed + " depth " + Dungeon.depth + " cell " + b + " (" + origin(l, b) + ")");
			}
		}
	}

	//every main-path floor of many runs: where barricades stand by water, and can a fire potion burn them from every
	//tile a potion can land on (drunk there, or thrown at the barricade)?
	@Test
	public void everyBarricadeByWaterOnTheFloorsBurns() throws Exception {
		Seen s = new Seen();
		int floors = 0;
		for (int i = 0; i < RUNS; i++){
			long seed = SEED + i;
			features(true);
			newRun(seed);
			for (int d = 1; d <= DEEPEST; d++){
				Dungeon.depth = d;
				Dungeon.branch = 0;
				Headless.seedRandom(seed * 101 + d);
				Level l = Dungeon.newLevel();
				Dungeon.level = l;
				floors++;
				look(l, seed, s);
				Actor.clear();
			}
		}
		System.out.println("Floors: " + floors + ", barricades: " + s.barricades + ", reachable: " + s.reachable
				+ ", only way into what's behind: " + s.onlyWay);
		System.out.println("Next to water: " + s.byWater + " (only way in: " + s.byWaterOnlyWay + ") " + s.byWaterFrom);
		System.out.println("Fire potion fails from some landing tile: " + s.failsSomewhere + " barricades ("
				+ s.failCells + " of " + s.cells + " tiles); from every tile: " + s.failsEverywhere
				+ "; tiles that fail in Shattered too (across a wall corner): " + s.asInShattered);
		for (String f : s.faults) System.out.println("  " + f);
		Assert.assertEquals("barricades by water a fire potion can't burn from some tile, " + s.failCells + " tiles",
				0, s.failsSomewhere);
	}
}
