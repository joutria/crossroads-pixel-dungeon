package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;

/** Frozen Ruins: a kobold raider wrapped in furs, armed with an icy spear. */
public class FrostKobold extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 68;
		defenseSkill = 18;
		acc = 28;
		dmgMin = 12; dmgMax = 22;
		armor = 6;
		EXP = 10;
		maxLvl = 22;
		immunities.add(Chill.class);
		immunities.add(Frost.class);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.affect(enemy, Chill.class, 2f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("kobold", 12, 15, f(0, 0, 0, 1, 0, 0, 1, 1), 2, f(4, 5, 6, 7), f(2, 3, 0), null, f(8, 9, 10));
		}
	}
}
