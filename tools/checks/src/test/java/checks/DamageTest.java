package checks;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/** The sums behind every blow (Char.hit, Char.attack and Char.damage), with the fork's additions turned off. */
public class DamageTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, false);
	}

	private Dummy one, other;

	@Before
	public void room() throws Exception {
		Arena.open(HeroClass.WARRIOR, 1, 9);
		one = Arena.put(new Dummy(), Arena.middle + 2);
		other = Arena.put(new Dummy(), Arena.middle + 3);
	}

	//a rat whose numbers are all known
	public static class Dummy extends Rat {
		int accuracy = 10, evasion = 10, blow = 10, armor = 0;
		boolean untouchable;
		{
			HP = HT = 100;
		}
		@Override public int attackSkill( Char target ){ return accuracy; }
		@Override public int defenseSkill( Char enemy ){ return evasion; }
		@Override public int damageRoll(){ return blow; }
		@Override public int drRoll(){ return armor; }
		@Override public boolean isInvulnerable( Class effect ){ return untouchable; }
	}

	@Test
	public void howOftenABlowLands(){
		int tries = 40_000;
		for (int[] a : new int[][]{ {10, 10}, {20, 10}, {10, 20}, {30, 5}, {5, 30} }){
			one.accuracy = a[0];
			other.evasion = a[1];
			int hits = 0;
			for (int i = 0; i < tries; i++) if (Char.hit(one, other, 1f, false)) hits++;
			//both roll from 0 to their number and the higher one wins
			double expected = a[0] >= a[1] ? 1 - a[1] / (2.0 * a[0]) : a[0] / (2.0 * a[1]);
			Assert.assertEquals("accuracy " + a[0] + " against evasion " + a[1], expected, hits / (double) tries, 0.015);
		}
		one.accuracy = Char.INFINITE_ACCURACY;
		for (int i = 0; i < 200; i++) Assert.assertTrue("a sure blow missed", Char.hit(one, other, 1f, false));
		other.evasion = Char.INFINITE_EVASION;
		for (int i = 0; i < 200; i++) Assert.assertFalse("nothing hits who always dodges", Char.hit(one, other, 1f, false));
	}

	@Test
	public void whatABlowTakes(){
		one.accuracy = Char.INFINITE_ACCURACY;
		Assert.assertEquals("a plain blow", 10, blow(1f, 0));
		other.armor = 4;
		Assert.assertEquals("with armor", 6, blow(1f, 0));
		Assert.assertEquals("twice as hard and 3 more, before the armor", 19, blow(2f, 3));
		other.armor = 50;
		Assert.assertEquals("armor never heals", 0, blow(1f, 0));
		other.armor = 0;
		Buff.affect(one, Weakness.class, 100f);
		Assert.assertEquals("weak", 7, blow(1f, 0));
		Buff.detach(one, Weakness.class);
		Buff.affect(other, Vulnerable.class, 100f);
		Assert.assertEquals("vulnerable", 13, blow(1f, 0));
		Buff.detach(other, Vulnerable.class);
		other.untouchable = true;
		Assert.assertEquals("invulnerable", 0, blow(1f, 0));
		Assert.assertFalse("a blow at nobody", one.attack(null));
	}

	private int blow( float multi, float bonus ){
		other.HP = other.HT;
		one.attack(other, multi, bonus, 1f);
		return other.HT - other.HP;
	}

	@Test
	public void shieldsGoFirst(){
		Buff.affect(other, Barrier.class).setShield(15);
		other.damage(10, one);
		Assert.assertEquals(100, other.HP);
		Assert.assertEquals(5, other.shielding());
		other.damage(10, one);
		Assert.assertEquals("the rest of the blow", 95, other.HP);
		Assert.assertEquals(0, other.shielding());

		//hunger goes through them
		Buff.affect(Arena.hero, Barrier.class).setShield(15);
		int health = Arena.hero.HP;
		Arena.hero.damage(3, new Hunger());
		Assert.assertEquals("hunger", health - 3, Arena.hero.HP);
		Assert.assertEquals(15, Arena.hero.shielding());
	}

	@Test
	public void theLimitsOfDamage(){
		other.damage(-5, one);
		Assert.assertEquals("negative damage", 100, other.HP);
		other.damage(0, one);
		Assert.assertEquals(100, other.HP);
		other.damage(1_000_000, one);
		Assert.assertEquals("health below zero", 0, other.HP);
		Assert.assertFalse(other.isAlive());
		Assert.assertFalse("the dead still act", Actor.chars().contains(other));
		Assert.assertFalse("the dead stay on the floor", Arena.level.mobs.contains(other));
		other.damage(10, one); //nothing happens twice
		Assert.assertEquals(0, other.HP);
	}

	@Test
	public void linkedLivesShareTheDamage(){
		Dummy third = Arena.put(new Dummy(), Arena.middle + 5);
		Buff.affect(one, LifeLink.class, 50f).object = other.id();
		Buff.affect(other, LifeLink.class, 50f).object = one.id();
		one.damage(21, third);
		Assert.assertEquals(89, one.HP);
		Assert.assertEquals(89, other.HP);

		//both can die of the same blow
		one.damage(1000, third);
		Assert.assertFalse(one.isAlive() || other.isAlive());

		//a link with someone who is gone shares nothing
		Dummy alone = Arena.put(new Dummy(), Arena.middle + 6);
		Buff.affect(alone, LifeLink.class, 50f).object = other.id();
		alone.damage(20, third);
		Assert.assertEquals(80, alone.HP);
		Assert.assertNull("the link stays", alone.buff(LifeLink.class));
	}
}
