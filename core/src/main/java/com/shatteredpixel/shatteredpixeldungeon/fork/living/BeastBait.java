package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GuardDog;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Leech;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MinerMole;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.BurrowWorm;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.SpiderElite;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.SpiderGuard;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.SpiderServant;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.AshBat;
import com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.PoisonedBait;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Salamander;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/**
 * Throwing meat or fish calls the meat-eating beasts that smell it: they walk to it and stop to eat.
 * Hurting one ends it. Uses the normal throw, so there is no new button.
 */
public class BeastBait {

	public static final int SMELL = 10;
	public static final int BITES = 5;
	private static final int PATIENCE = 40;

	//answers of step(), besides a cell to walk to
	public static final int NONE = -1, EATING = -2;

	private static final Class<?>[] BEASTS = {
			Rat.class, Crab.class, Snake.class, Bat.class, Spinner.class, GuardDog.class, Leech.class,
			MinerMole.class, AshBat.class, Salamander.class, SpiderServant.class, SpiderGuard.class,
			SpiderElite.class, BurrowWorm.class
	};

	private static final Class<?>[] BAIT = {
			MysteryMeat.class, ChargrilledMeat.class, StewedMeat.class, FrozenCarpaccio.class,
			PhantomMeat.class, MeatPie.class, Fish.class, Pasty.FishLeftover.class,
			PoisonedBait.class
	};

	private static boolean isOne( Class<?>[] list, Object o ){
		for (Class<?> c : list) if (c.isInstance(o)) return true;
		return false;
	}

	public static boolean isBeast( Mob m ){
		return isOne(BEASTS, m) && !Char.hasProp(m, Char.Property.BOSS) && !Char.hasProp(m, Char.Property.MINIBOSS)
				&& !Char.hasProp(m, Char.Property.IMMOVABLE);
	}

	public static boolean isBait( Item i ){
		return isOne(BAIT, i);
	}

	public static void thrown( Item item, int cell ){
		if (!ForkSettings.on(ForkSettings.Feature.BEAST_BAIT) || !isBait(item) || baitAt(cell) == null) return;
		PathFinder.buildDistanceMap(cell, Dungeon.level.passable, SMELL);
		int[] smell = PathFinder.distance.clone();
		boolean seen = false;
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment != Char.Alignment.ENEMY || !isBeast(m) || smell[m.pos] == Integer.MAX_VALUE) continue;
			if (m.state == m.SLEEPING) m.state = m.WANDERING;
			Buff.affect(m, Lured.class).set(cell);
			if (Dungeon.level.heroFOV[m.pos] && m.sprite != null){
				m.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(BeastBait.class, "sniff"));
				seen = true;
			}
		}
		if (seen) GLog.i(Messages.get(BeastBait.class, "lured"));
	}

	private static Item baitAt( int cell ){
		Heap h = Dungeon.level.heaps.get(cell);
		if (h == null || h.type != Heap.Type.HEAP) return null;
		for (Item i : h.items) if (isBait(i)) return i;
		return null;
	}

	//Mob.act: where a lured beast goes this turn
	public static int step( Mob mob ){
		Lured l = mob.buff(Lured.class);
		if (l == null) return NONE;
		Item bait = baitAt(l.cell);
		if (bait == null || l.left-- <= 0 || mob.alignment != Char.Alignment.ENEMY || mob.rooted
				|| mob.state == mob.FLEEING || mob.fieldOfView == null){
			l.detach();
			return NONE;
		}
		if (mob.pos == l.cell || Dungeon.level.adjacent(mob.pos, l.cell) && Actor.findChar(l.cell) != null){
			if (bait instanceof PoisonedBait){
				l.poisoned = true;
				PoisonedBait.bitten(mob);
			}
			if (++l.bites >= BITES){
				Heap h = Dungeon.level.heaps.get(l.cell);
				if (bait.quantity() > 1) bait.quantity(bait.quantity() - 1);
				else h.remove(bait);
				l.detach();
			}
			return EATING;
		}
		int step = Dungeon.findStep(mob, l.cell, Dungeon.level.passable, mob.fieldOfView, true);
		if (step == -1 || Actor.findChar(step) != null){
			l.detach();
			return NONE;
		}
		return step;
	}

	/** Smelled the bait: walks to it and eats. */
	public static class Lured extends Buff {

		int cell = -1, bites = 0, left = PATIENCE;
		//it has tasted poisoned bait: the poison doesn't put it off
		boolean poisoned = false;

		void set( int cell ){
			this.cell = cell;
			bites = 0;
			left = PATIENCE;
		}

		@Override
		public boolean act() {
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle( Bundle b ) {
			super.storeInBundle(b);
			b.put("cell", cell);
			b.put("bites", bites);
			b.put("left_turns", left);
			b.put("poisoned", poisoned);
		}

		@Override
		public void restoreFromBundle( Bundle b ) {
			super.restoreFromBundle(b);
			cell = b.getInt("cell");
			bites = b.getInt("bites");
			left = b.getInt("left_turns");
			poisoned = b.getBoolean("poisoned");
		}
	}
}
