package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

/** Bowels of Yog: a floating spirit that feeds on suffering, healing with every hit. */
public class SpiritOfPain extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 95;
		defenseSkill = 40;
		acc = 50;
		dmgMin = 20; dmgMax = 30;
		EXP = 18;
		maxLvl = 36;
		flying = true;
		properties.add(Property.DEMONIC);
		properties.add(Property.INORGANIC);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		HP = Math.min(HT, HP + damage / 2);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("spiritOfPain", 16, 16, f(0, 1, 2, 3), 6, f(0, 1, 2, 3), f(4, 5), null, f(6, 7));
		}
	}
}
