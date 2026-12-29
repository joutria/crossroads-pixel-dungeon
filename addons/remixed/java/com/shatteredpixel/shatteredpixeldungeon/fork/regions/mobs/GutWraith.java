package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

/** Guts of Yog: a wraith of someone Yog swallowed. Very hard to hit. */
public class GutWraith extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 70;
		defenseSkill = 44;
		acc = 48;
		dmgMin = 18; dmgMax = 26;
		EXP = 12;
		maxLvl = 36;
		flying = true;
		properties.add(Property.UNDEAD);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("wraith", 14, 15, f(0, 1), 5, f(0, 1), f(0, 2, 3), null, f(0, 4, 5, 6, 7));
		}
	}
}
