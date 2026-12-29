package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;

/** Guts of Yog, mid-tier: a rotting fist of Yog. Heals itself fast and covers you in caustic ooze. */
public class RottingFist extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 260;
		defenseSkill = 22;
		acc = 50;
		dmgMin = 30; dmgMax = 42;
		armor = 14;
		EXP = 35;
		maxLvl = 38;
		baseSpeed = 0.8f;
		properties.add(Property.DEMONIC);
		immunities.add(ToxicGas.class);
	}

	@Override
	protected boolean act() {
		if (isAlive() && HP < HT) HP = Math.min(HT, HP + 3);
		return super.act();
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
		return damage;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("rotting_fist", 24, 17, f(0, 0, 1), 2, f(0, 1), f(0, 1, 0), null, f(0, 2, 3, 4));
		}
	}
}
