package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Who an enemy goes after (Mob.chooseEnemy) and how it gets there (Mob.getCloser): asked on every turn of every creature. */
public class EnemyChoiceTest extends Check {

	private static Method choose, closer;

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
		choose = Mob.class.getDeclaredMethod("chooseEnemy");
		choose.setAccessible(true);
		closer = Mob.class.getDeclaredMethod("getCloser", int.class);
		closer.setAccessible(true);
	}

	@Before
	public void room() throws Exception {
		Arena.floor(HeroClass.WARRIOR, 1, 5);
	}

	//the closest one, whatever the order they are looked at
	@Test
	public void theClosestIsChosen() throws Exception {
		Random random = new Random(7);
		List<String> wrong = new ArrayList<>();
		int tries = 400;
		for (int i = 0; i < tries; i++){
			clear();
			Rat rat = Arena.put(new Rat(), Arena.middle);
			Arena.hero.pos = Arena.at(0, 9); //out of its sight
			List<Rat> allies = new ArrayList<>();
			while (allies.size() < 5){
				int cell = Arena.at(random.nextInt(13) - 6, random.nextInt(13) - 6);
				if (Arena.level.distance(cell, rat.pos) < 2 || Actor.findChar(cell) != null) continue;
				allies.add(ally(cell));
			}
			Arena.look(rat);
			int closest = 99;
			for (Rat a : allies) if (rat.fieldOfView[a.pos]) closest = Math.min(closest, Arena.level.distance(a.pos, rat.pos));
			Char chosen = choice(rat);
			if (Arena.level.distance(chosen.pos, rat.pos) != closest) wrong.add(Arena.level.distance(chosen.pos, rat.pos) + " instead of " + closest);
		}
		Assert.assertEquals("times it went for one farther away, of " + tries + ": " + wrong, 0, wrong.size());
	}

	@Test
	public void theHeroComesFirstAtTheSameDistance() throws Exception {
		for (int distance = 1; distance <= 4; distance++){
			for (int i = 0; i < 20; i++){
				clear();
				Rat rat = Arena.put(new Rat(), Arena.middle);
				Arena.hero.pos = Arena.at(distance, 0);
				for (int[] at : new int[][]{ {-distance, 0}, {0, distance}, {0, -distance} }) ally(Arena.at(at[0], at[1]));
				Arena.look(rat);
				Assert.assertSame("at " + distance + " cells", Arena.hero, choice(rat));
			}
		}
	}

	//whoever can be hit now goes before the hero when the hero can't be
	@Test
	public void whoCanBeReachedGoesFirst() throws Exception {
		for (int i = 0; i < 20; i++){
			clear();
			Rat rat = Arena.put(new Rat(), Arena.middle);
			Arena.hero.pos = Arena.at(3, 0);
			ally(Arena.at(0, 3));
			Rat beside = ally(Arena.at(-1, 0));
			Arena.look(rat);
			Assert.assertSame(beside, choice(rat));
		}
	}

	@Test
	public void whatChangesTheChoice() throws Exception {
		Rat rat = Arena.put(new Rat(), Arena.middle);
		Arena.hero.pos = Arena.at(2, 0);
		Arena.look(rat);
		Assert.assertSame(Arena.hero, choice(rat));

		//nobody goes after who can't be seen
		Buff.affect(Arena.hero, Invisibility.class, 10f);
		Assert.assertNull("an invisible hero was seen", choice(rat));
		Buff.detach(Arena.hero, Invisibility.class);

		//amok: other enemies before the hero
		Rat other = Arena.put(new Rat(), Arena.at(0, 4));
		Arena.look(rat);
		Assert.assertSame("enemies don't fight each other", Arena.hero, choice(rat));
		Buff.affect(rat, Amok.class, 10f);
		Assert.assertSame("amok", other, choice(rat));
		Buff.detach(rat, Amok.class);

		//who scares it is who it runs from
		Buff.affect(rat, Terror.class, 10f).object = other.id();
		Assert.assertSame("terror", other, choice(rat));
		Buff.detach(rat, Terror.class);

		//charmed: anybody else, if there is someone
		Rat ally = ally(Arena.at(0, -5));
		Arena.look(rat);
		Buff.affect(rat, Charm.class, 10f).object = Arena.hero.id();
		Assert.assertSame("charm", ally, choice(rat));
		Buff.detach(rat, Charm.class);

		//aggression calls everyone
		rat.state = rat.HUNTING;
		Buff.affect(ally, StoneOfAggression.Aggression.class, 10f);
		Assert.assertSame("aggression", ally, choice(rat));

		//allies leave their own side alone, and those asleep if they are clever
		Buff.detach(ally, StoneOfAggression.Aggression.class);
		Arena.look(ally);
		rat.state = rat.HUNTING;
		other.state = other.PASSIVE;
		Assert.assertSame("an ally's enemy", rat, choice(ally));
		rat.state = rat.PASSIVE;
		Assert.assertNull("an ally woke up who does nothing", choice(ally));
	}

	//a maze of walls: it arrives in as many steps as the shortest path has, and never through a wall
	@Test
	public void theyArriveByTheShortestWay() throws Exception {
		Random random = new Random(11);
		int walked = 0;
		for (int map = 0; map < 60; map++){
			clear();
			for (int cell = 0; cell < Arena.level.length(); cell++){
				if (Arena.level.insideMap(cell)) Arena.level.map[cell] = random.nextInt(100) < 30 ? Terrain.WALL : Terrain.EMPTY;
			}
			Arena.level.buildFlagMaps();
			int from = free(random), to = free(random);
			Arena.hero.pos = Arena.level.width() + 1;
			Rat rat = Arena.put(new Rat(), from);
			rat.state = rat.WANDERING;
			com.watabou.utils.PathFinder.buildDistanceMap(to, Arena.level.passable);
			int distance = com.watabou.utils.PathFinder.distance[from];
			if (from == to || from == Arena.hero.pos || to == Arena.hero.pos) continue;
			for (int step = 0; step < distance && distance < 999; step++){
				int before = rat.pos;
				Assert.assertTrue("map " + map + ": stopped on the way", (Boolean) closer.invoke(rat, to));
				Assert.assertTrue("map " + map + ": it jumped or walked into a wall", Arena.level.adjacent(before, rat.pos) && Arena.level.passable[rat.pos]);
			}
			if (distance == Integer.MAX_VALUE){
				Assert.assertFalse("map " + map + ": walks where there is no way", (Boolean) closer.invoke(rat, to));
			} else {
				walked++;
				Assert.assertEquals("map " + map + ": not by the shortest way", to, rat.pos);
			}
		}
		Assert.assertTrue("too few maps with a way: " + walked, walked > 20);
	}

	private static int free( Random random ){
		while (true){
			int cell = random.nextInt(Arena.level.length());
			if (Arena.level.insideMap(cell) && Arena.level.passable[cell]) return cell;
		}
	}

	private static Rat ally( int cell ){
		Rat a = new Rat();
		a.alignment = Char.Alignment.ALLY;
		return Arena.put(a, cell);
	}

	private static Char choice( Mob m ) throws Exception {
		return (Char) choose.invoke(m);
	}

	private static void clear(){
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) Actor.remove(m);
		Dungeon.level.mobs.clear();
	}
}
