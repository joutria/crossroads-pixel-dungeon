package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

/** Necropolis: an undead knight in black armour. Part of every wound it deals heals it. */
public class DeathKnight extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 105;
		defenseSkill = 24;
		acc = 40;
		dmgMin = 22; dmgMax = 32;
		armor = 10;
		EXP = 16;
		maxLvl = 27;
		properties.add(Property.UNDEAD);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		HP = Math.min(HT, HP + damage / 3);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("death_knight", 12, 16, f(0, 0, 0, 1, 1), 2, f(2, 3, 4, 5, 6, 7), f(8, 9, 10), null, f(11, 12, 13, 14, 15, 16, 17));
		}
	}
}
