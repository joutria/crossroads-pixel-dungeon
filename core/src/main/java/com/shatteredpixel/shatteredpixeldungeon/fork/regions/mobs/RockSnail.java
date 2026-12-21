package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

/** Earthen Deep: a slow snail in a shell of stone. Very hard to hurt, easy to outrun. */
public class RockSnail extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 34;
		defenseSkill = 6;
		acc = 16;
		dmgMin = 5; dmgMax = 12;
		armor = 12;
		EXP = 7;
		maxLvl = 17;
		baseSpeed = 0.5f;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("snail", 16, 16, f(16, 16, 16, 17), 2, f(18, 19, 20, 21, 22), f(23, 24, 25, 26, 27), null, f(28, 29, 30, 31));
		}
	}
}
