package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

/** Necropolis: a small flying shade born of the crypts. Weak alone, it comes in numbers. */
public class Deathling extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 30;
		defenseSkill = 26;
		acc = 34;
		dmgMin = 8; dmgMax = 14;
		EXP = 6;
		maxLvl = 27;
		flying = true;
		baseSpeed = 1.5f;
		properties.add(Property.UNDEAD);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("deathling", 16, 16, f(0, 1, 2), 6, f(0, 1, 2), f(3, 4, 5, 6), null, f(7, 8, 9, 10, 11));
		}
	}
}
