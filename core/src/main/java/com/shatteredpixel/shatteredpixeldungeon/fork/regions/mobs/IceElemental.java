package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.watabou.utils.Random;

/** Frozen Ruins: a hulking body of ice. It hits hard and may freeze you solid. */
public class IceElemental extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 95;
		defenseSkill = 14;
		acc = 28;
		dmgMin = 16; dmgMax = 26;
		armor = 10;
		EXP = 14;
		maxLvl = 22;
		properties.add(Property.INORGANIC);
		immunities.add(Chill.class);
		immunities.add(Frost.class);
		immunities.add(Freezing.class);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(6) == 0) Buff.affect(enemy, Frost.class, 2f);
		else Buff.affect(enemy, Chill.class, 3f);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("ice_elemental", 16, 16, f(0, 1), 2, f(2, 3, 4, 5), f(2, 6, 7, 8), null, f(2, 9, 10, 11, 12, 13));
		}
	}
}
