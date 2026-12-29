package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

/** Necropolis: a cursed skull that flies at you and bursts in a blast of dark fire. */
public class ExplodingSkull extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 20;
		defenseSkill = 20;
		acc = 100;
		dmgMin = 22; dmgMax = 38;
		EXP = 6;
		maxLvl = 27;
		baseSpeed = 1.5f;
		flying = true;
		properties.add(Property.UNDEAD);
		properties.add(Property.INORGANIC);
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		spend(attackDelay());
		die(this);
		return true;
	}

	@Override
	public void die( Object cause ) {
		int at = pos;
		super.die(cause);
		explode(at, dmgMin, dmgMax);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("exploding_skull", 16, 16, f(0, 1, 2, 3), 8, f(0, 1, 2, 3), f(0, 1, 2, 3), null, f(4, 5, 6, 7));
		}
	}
}
