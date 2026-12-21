package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.watabou.utils.Random;

/** Bowels of Yog: a knight lost in the god's flesh. Its strikes break your guard. */
public class DreadKnight extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 150;
		defenseSkill = 34;
		acc = 52;
		dmgMin = 30; dmgMax = 42;
		armor = 16;
		EXP = 22;
		maxLvl = 36;
		properties.add(Property.UNDEAD);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0) Buff.prolong(enemy, Vulnerable.class, 3f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("dread_knight", 12, 16, f(0, 0, 0, 1, 1), 2, f(2, 3, 4, 5, 6, 7), f(8, 9, 10), null, f(11, 12, 13, 14, 15, 16, 17));
		}
	}
}
