package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.SpiderEgg;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/** The plague's nest: never moves nor fights, but keeps breeding while it stands. */
public class PlagueNest extends RegionMob {

	public static final int MAX_BROOD = 5;
	private static final int EVERY = 18;

	private Class<?> pest = Rat.class;
	private int timer = 8;

	{
		spriteClass = SpiderEgg.Sprite.class;
		stationary = true;
		properties.add(Property.IMMOVABLE);
		EXP = 0;
		maxLvl = -2;
		defenseSkill = 0;
		state = PASSIVE;
	}

	public void setup( Class<?> pest ){
		this.pest = pest;
		HP = HT = 20 + 8 * Dungeon.scalingDepth();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected boolean act() {
		if (--timer <= 0){
			timer = EVERY;
			int brood = 0;
			for (Mob m : Dungeon.level.mobs) if (m.buff(FloorEvents.Brood.class) != null) brood++;
			if (brood < MAX_BROOD){
				Mob m = summon((Class<? extends Mob>) pest, pos);
				if (m != null){
					Buff.affect(m, FloorEvents.Brood.class);
					m.state = m.WANDERING;
				}
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		GLog.p(Messages.get(this, "destroyed"));
		Dungeon.level.drop(new Gold().random(), pos);
		Item prize = Generator.random(Dungeon.depth % 2 == 0 ? Generator.Category.POTION : Generator.Category.SCROLL);
		if (prize != null) Dungeon.level.drop(prize, pos);
	}

	@Override
	public void storeInBundle( Bundle b ) {
		super.storeInBundle(b);
		b.put("pest", pest);
		b.put("breed", timer);
	}

	@Override
	public void restoreFromBundle( Bundle b ) {
		super.restoreFromBundle(b);
		Class<?> c = b.getClass("pest");
		if (c != null) pest = c;
		timer = b.getInt("breed");
	}
}
