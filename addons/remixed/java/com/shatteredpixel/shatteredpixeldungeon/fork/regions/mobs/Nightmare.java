package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.watabou.utils.Random;

/** Bowels of Yog: a living bad dream. Now and then its blow fills you with terror. */
public class Nightmare extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 135;
		defenseSkill = 32;
		acc = 48;
		dmgMin = 26; dmgMax = 38;
		armor = 8;
		EXP = 20;
		maxLvl = 36;
		properties.add(Property.DEMONIC);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(5) == 0){
			Terror t = Buff.affect(enemy, Terror.class, 3f);
			t.object = id();
		}
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("nightmare", 16, 18, f(0, 1, 0, 0, 1), 2, f(2, 3, 4, 3), f(5, 5, 6, 7, 8, 5, 5), null, f(9, 9, 9, 10, 11));
		}
	}
}
