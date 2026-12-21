package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.watabou.utils.Random;

/** Earthen Depths: a red snail from far below. Its shell is very hard and its bite cripples. */
public class DeepSnail extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 40;
		defenseSkill = 4;
		acc = 17;
		dmgMin = 6; dmgMax = 12;
		armor = 14;
		EXP = 7;
		maxLvl = 17;
		baseSpeed = 0.9f;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(4) == 0) Buff.prolong(enemy, Cripple.class, 3f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("snail", 16, 16, f(16, 16, 16, 17), 2, f(18, 19, 20, 21, 22), f(23, 24, 25, 26, 27), null, f(28, 29, 30, 31));
		}
	}
}
