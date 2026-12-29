package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** The Lich's phylactery. While it stands, the Lich cannot truly die. It never fights back. */
public class JarOfSouls extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 140;
		defenseSkill = 0;
		acc = 1;
		EXP = 0;
		stationary = true;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);
		properties.add(Property.MINIBOSS);
		state = PASSIVE;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	@Override
	protected boolean act() {
		spend(TICK);
		return true;
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		GLog.p(Messages.get(this, "broken"));
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("jar_of_souls", 16, 16, f(0, 0, 0, 0, 1, 1), 3, f(0), f(0), f(0, 1, 2, 3, 4, 5), f(6, 7));
		}
	}
}
