package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.HazardAI;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.TerrainTactics;
import com.shatteredpixel.shatteredpixeldungeon.fork.dev.DevCunning;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ExplosiveBarrel;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.LootBearer;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Lava;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.LavaWalk;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.PathFinder;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/** The fork's questions to every enemy on every turn: use the terrain, zap a wand it found, get out of fire, gas or lava. */
public class TacticsTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
	}

	@Before
	public void room() throws Exception {
		Arena.open(HeroClass.WARRIOR, 7, 21);
	}

	//it is up to luck on each turn
	private static boolean acts( Mob mob ){
		for (int i = 0; i < 60; i++){
			Arena.look(mob);
			if (TerrainTactics.tryAct(mob)) return true;
		}
		return false;
	}

	private static int blob( Class<? extends Blob> type, int cell ){
		Blob b = Arena.level.blobs.get(type);
		return b == null || b.cur == null ? 0 : b.cur[cell];
	}

	@Test
	public void barrelsAreShotFromAfar(){
		Shaman.RedShaman shaman = Arena.hunting(new Shaman.RedShaman(), Arena.at(5, 0));
		Assert.assertFalse("no barrel, nothing to do", acts(shaman));
		ExplosiveBarrel barrel = Arena.put(new ExplosiveBarrel(), Arena.at(-1, 0));

		//not with one of its own beside
		Gnoll friend = Arena.put(new Gnoll(), Arena.at(-2, 0));
		Assert.assertFalse("it blew up one of its own", acts(shaman));
		friend.destroy();

		Assert.assertTrue("the barrel was left alone", acts(shaman));
		Assert.assertFalse(barrel.isAlive());
		Assert.assertTrue("the barrel left no fire", blob(Fire.class, Arena.middle) > 0);
		Assert.assertFalse("it doesn't rest between tricks", acts(shaman));
	}

	@Test
	public void beastsNeverUseTheTerrain(){
		Rat rat = Arena.hunting(new Rat(), Arena.at(5, 0));
		Buff.affect(rat, DevCunning.class);
		Arena.put(new ExplosiveBarrel(), Arena.at(-1, 0));
		Assert.assertFalse(acts(rat));
	}

	@Test
	public void theShockIsAnnouncedAndCanBeAvoided(){
		for (boolean stay : new boolean[]{ true, false }){
			for (int n : PathFinder.NEIGHBOURS9) Arena.terrain(Arena.middle + n, Terrain.WATER);
			Arena.level.buildFlagMaps();
			DM100 robot = Arena.hunting(new DM100(), Arena.at(5, 0));
			Buff.affect(robot, DevCunning.class);
			Assert.assertTrue("it never charges", acts(robot));
			Assert.assertNotNull(robot.buff(TerrainTactics.Charging.class));
			Assert.assertEquals("it shocks without a warning", 0, blob(Electricity.class, Arena.middle));
			if (!stay) Arena.hero.pos = Arena.at(0, 3);
			Arena.look(robot);
			Assert.assertEquals("the shock", stay, TerrainTactics.tryAct(robot));
			Assert.assertEquals(stay, blob(Electricity.class, Arena.middle) > 0);
			Assert.assertNull("still charging", robot.buff(TerrainTactics.Charging.class));
			Assert.assertFalse("it doesn't rest", acts(robot));
			robot.destroy();
			if (Arena.level.blobs.get(Electricity.class) != null) Arena.level.blobs.get(Electricity.class).fullyClear();
		}
	}

	@Test
	public void grassIsLitOnlyFromOutside(){
		Arena.terrain(Arena.middle, Terrain.GRASS);
		Arena.terrain(Arena.at(5, 0), Terrain.GRASS);
		Arena.level.buildFlagMaps();
		Elemental.FireElemental fire = Arena.hunting(new Elemental.FireElemental(), Arena.at(5, 0));
		Assert.assertFalse("it lit the grass it stands on", acts(fire));
		Arena.terrain(Arena.at(5, 0), Terrain.EMPTY);
		Arena.level.buildFlagMaps();
		Assert.assertTrue("it left the grass alone", acts(fire));
		Assert.assertTrue(blob(Fire.class, Arena.middle) > 0);
	}

	@Test
	public void cleverOnesGetOutOfTrouble(){
		Gnoll gnoll = Arena.hunting(new Gnoll(), Arena.at(5, 0));
		Buff.affect(gnoll, DevCunning.class);
		Assert.assertEquals("nothing to run from", -1, HazardAI.escapeStep(gnoll));

		//burning: to the water, by the shortest way
		Arena.terrain(Arena.at(8, 0), Terrain.WATER);
		Arena.level.buildFlagMaps();
		Buff.affect(gnoll, Burning.class).reignite(gnoll);
		for (int left = 2; left >= 0; left--){
			int step = HazardAI.escapeStep(gnoll);
			Assert.assertEquals("not towards the water", left, Arena.level.distance(step, Arena.at(8, 0)));
			gnoll.pos = step;
		}
		Assert.assertEquals("it leaves the water", -1, HazardAI.escapeStep(gnoll));
		Buff.detach(gnoll, Burning.class);

		//in a cloud of gas: out of it
		gnoll.pos = Arena.at(5, 5);
		for (int y = 3; y <= 7; y++) for (int x = 3; x <= 7; x++) Blob.seed(Arena.at(x, y), 20, ToxicGas.class);
		for (int i = 0; i < 3; i++){
			int step = HazardAI.escapeStep(gnoll);
			Assert.assertTrue("step " + i + " stays in the gas", step != -1 && Arena.level.adjacent(gnoll.pos, step));
			gnoll.pos = step;
		}
		Assert.assertEquals("still in the gas", 0, blob(ToxicGas.class, gnoll.pos));

		//and it doesn't walk back in to reach the hero
		gnoll.pos = Arena.at(8, 5);
		Arena.look(gnoll);
		boolean[] way = Dungeon.findPassable(gnoll, Arena.level.passable, gnoll.fieldOfView, true);
		for (int cell = 0; cell < way.length; cell++) Assert.assertFalse("it walks through gas", way[cell] && blob(ToxicGas.class, cell) > 0);
	}

	@Test
	public void aFoundWandIsZapped(){
		Gnoll gnoll = Arena.hunting(new Gnoll(), Arena.at(5, 0));
		Arena.look(gnoll);
		Assert.assertFalse("it has no wand", LootBearer.tryZap(gnoll));
		LootBearer.give(gnoll, new WandOfMagicMissile());
		gnoll.aggro(Arena.hero);
		gnoll.state = gnoll.HUNTING;

		int zaps = 0, hurt = 0;
		for (int turn = 0; turn < 60; turn++){
			Arena.hero.HTBoost = 500;
			Arena.hero.updateHT(false);
			Arena.hero.HP = Arena.hero.HT;
			if (!LootBearer.tryZap(gnoll)) continue;
			zaps++;
			if (Arena.hero.HP < Arena.hero.HT) hurt++;
		}
		Assert.assertTrue("zaps in 60 turns: " + zaps, zaps > 5 && zaps < 40);
		Assert.assertTrue("none of the " + zaps + " zaps hurt", hurt > 0);

		Buff.affect(Arena.hero, Invisibility.class, 50f);
		for (int turn = 0; turn < 60; turn++) Assert.assertFalse("it zaps who it can't see", LootBearer.tryZap(gnoll));
	}

	@Test
	public void alliesLeaveTheLava(){
		for (int y = -2; y <= 2; y++) for (int x = 3; x <= 7; x++) Blob.seed(Arena.at(x, y), 5, Lava.class);
		Gnoll ally = Arena.put(new Gnoll(), Arena.at(5, 0));
		Assert.assertEquals("enemies aren't helped", -1, LavaWalk.escapeStep(ally));
		ally.alignment = Char.Alignment.ALLY;
		for (int i = 0; i < 3; i++){
			int step = LavaWalk.escapeStep(ally);
			Assert.assertTrue("it stays in the lava", step != -1 && Arena.level.adjacent(ally.pos, step) && Actor.findChar(step) == null);
			ally.pos = step;
		}
		Assert.assertEquals("still in the lava", 0, blob(Lava.class, ally.pos));
		Assert.assertEquals("dry already", -1, LavaWalk.escapeStep(ally));
	}
}
