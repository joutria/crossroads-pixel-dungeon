package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;

/** Frozen Ruins: a drifting spirit of cold. Fast, flies over anything, and its touch chills. */
public class ColdSpirit extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 50;
		defenseSkill = 24;
		acc = 30;
		dmgMin = 10; dmgMax = 17;
		EXP = 11;
		maxLvl = 22;
		baseSpeed = 1.3f;
		flying = true;
		properties.add(Property.INORGANIC);
		immunities.add(Chill.class);
		immunities.add(Frost.class);
		immunities.add(Freezing.class);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.affect(enemy, Chill.class, 3f);
		return damage;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//fire tears it apart
		if (src instanceof Burning) dmg *= 2;
		super.damage(dmg, src);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("cold_spirit", 16, 16, f(0, 1, 2), 6, f(0, 1, 2), f(3, 2, 1), null, f(4, 5, 6, 7, 8, 9));
		}
	}
}
