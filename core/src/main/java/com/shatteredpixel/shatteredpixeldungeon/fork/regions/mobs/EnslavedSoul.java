package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;

/** Necropolis: a soul bound to the tombs. It floats through the halls and its touch hexes you. */
public class EnslavedSoul extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 60;
		defenseSkill = 30;
		acc = 38;
		dmgMin = 14; dmgMax = 22;
		EXP = 12;
		maxLvl = 27;
		baseSpeed = 1.2f;
		flying = true;
		properties.add(Property.UNDEAD);
		properties.add(Property.INORGANIC);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.prolong(enemy, Hex.class, 4f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("enslavedsoul", 16, 16, f(0, 1, 2), 6, f(0, 1, 2), f(3, 4, 5, 6), null, f(7, 8, 9, 10, 11));
		}
	}
}
