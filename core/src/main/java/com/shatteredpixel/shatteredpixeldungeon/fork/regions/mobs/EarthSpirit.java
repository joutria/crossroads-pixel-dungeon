package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.watabou.utils.Random;

/** Earthen Deep: a walking heap of living rock. Its blows can cripple you. */
public class EarthSpirit extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 42;
		defenseSkill = 12;
		acc = 18;
		dmgMin = 6; dmgMax = 15;
		armor = 6;
		EXP = 8;
		maxLvl = 17;
		properties.add(Property.INORGANIC);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0) Buff.prolong(enemy, Cripple.class, 3f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("earth_elemental", 16, 16, f(0, 1), 2, f(2, 3, 4, 5), f(2, 6, 7, 8), null, f(2, 9, 10, 11, 12, 13));
		}
	}
}
