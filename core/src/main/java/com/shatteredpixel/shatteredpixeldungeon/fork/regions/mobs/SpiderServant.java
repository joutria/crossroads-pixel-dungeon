package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.watabou.utils.Random;

/** Spider Nest: the common spider. Quick, and its bite can poison. */
public class SpiderServant extends RegionMob {

	{
		spriteClass = Sprite.class;
		immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web.class);
		HP = HT = 24;
		defenseSkill = 8;
		acc = 12;
		dmgMin = 3; dmgMax = 9;
		armor = 3;
		EXP = 5;
		maxLvl = 12;
		baseSpeed = 1.2f;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0) Buff.affect(enemy, Poison.class).extend(3);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("spider_servant", 16, 16, f(0, 1, 2), 2, f(3, 4, 5, 6), f(0, 7, 8, 9), null, f(0, 10, 11, 12, 13));
		}
	}
}
