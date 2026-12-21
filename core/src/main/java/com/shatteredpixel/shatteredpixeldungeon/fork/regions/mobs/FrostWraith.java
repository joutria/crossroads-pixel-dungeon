package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.watabou.utils.Random;

/** Frozen Ruins, mid-tier: the ghost of someone who froze here. Its touch chills, and sometimes freezes you solid. */
public class FrostWraith extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 150;
		defenseSkill = 24;
		acc = 32;
		dmgMin = 16; dmgMax = 26;
		armor = 8;
		EXP = 25;
		maxLvl = 24;
		flying = true;
		immunities.add(Chill.class);
		immunities.add(Frost.class);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(5) == 0) Buff.affect(enemy, Frost.class, 2f);
		else Buff.affect(enemy, Chill.class, 3f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("treacherous_spirit", 20, 19, f(0, 1, 2), 5, f(3, 4, 5, 6), f(7, 8, 9, 10), null, f(11, 12, 13, 14, 15, 16, 17, 18, 19));
		}
	}
}
