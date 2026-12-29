package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.watabou.utils.Random;

/** Necropolis, mid-tier: a shadow that hunts fast and strikes twice as often. Its touch saps your strength. */
public class Shade extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 140;
		defenseSkill = 30;
		acc = 42;
		dmgMin = 14; dmgMax = 22;
		EXP = 24;
		maxLvl = 28;
		baseSpeed = 2f;
		properties.add(Property.UNDEAD);
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 0.5f;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0) Buff.prolong(enemy, Weakness.class, 5f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("shadow", 14, 15, f(0, 1), 5, f(0, 1), f(0, 2, 3), null, f(0, 4, 5, 6, 7));
		}
	}
}
