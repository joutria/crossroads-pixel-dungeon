package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Random;

/** Bowels of Yog: a crawling mouth full of fangs. Its bites leave you bleeding. */
public class YogsTeeth extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 160;
		defenseSkill = 28;
		acc = 50;
		dmgMin = 30; dmgMax = 44;
		armor = 14;
		EXP = 20;
		maxLvl = 36;
		properties.add(Property.DEMONIC);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0) Buff.affect(enemy, Bleeding.class).set(damage / 3f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("yogs_teeth", 20, 18, f(0, 1), 2, f(3, 4, 5, 4), f(1, 2, 3), null, f(6, 7, 8));
		}
	}
}
