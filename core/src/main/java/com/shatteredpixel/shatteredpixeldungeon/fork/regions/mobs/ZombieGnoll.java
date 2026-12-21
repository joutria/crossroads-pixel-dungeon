package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;

/** Necropolis: a huge rotting gnoll. Its filthy claws leave you weak. Can rise again too. */
public class ZombieGnoll extends Zombie {

	{
		spriteClass = Sprite.class;
		HP = HT = 125;
		defenseSkill = 18;
		acc = 36;
		dmgMin = 22; dmgMax = 34;
		armor = 12;
		EXP = 16;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.prolong(enemy, Weakness.class, 4f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("gnoll_zombie", 12, 15, f(0, 0, 0, 1, 0, 0, 1, 1), 2, f(4, 5, 6, 7), f(2, 3, 0), null, f(8, 9, 10, 11, 12, 13, 14, 15));
		}
	}
}
