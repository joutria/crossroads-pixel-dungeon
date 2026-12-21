package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

/** Necropolis: an old soldier, bones held together by spite. Hard to put down. */
public class SkeletonWarrior extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 80;
		defenseSkill = 18;
		acc = 36;
		dmgMin = 16; dmgMax = 26;
		armor = 10;
		EXP = 13;
		maxLvl = 27;
		properties.add(Property.UNDEAD);
		properties.add(Property.INORGANIC);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("undead", 12, 16, f(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2), 12, f(4, 5, 6, 7, 8, 9), f(14, 15, 16), null, f(10, 11, 12, 13));
		}
	}
}
