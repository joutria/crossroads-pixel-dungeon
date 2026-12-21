package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * Boss of the Spider Nest. Venomous bite, webs from afar, and every few turns she lays
 * an egg sac next to her (up to four at a time).
 */
public class SpiderQueen extends RegionBoss {

	{
		spriteClass = Sprite.class;
		immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web.class);
		HP = HT = 240;
		defenseSkill = 14;
		acc = 18;
		dmgMin = 6; dmgMax = 14;
		armor = 6;
		EXP = 40;
		zapRange = 5;
		zapCooldown = 6f;
		specialCooldown = 8f;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.affect(enemy, Poison.class).extend(4);
		return damage;
	}

	@Override
	protected void onZap( Char enemy ) {
		Buff.prolong(enemy, Roots.class, 3f);
	}

	@Override
	protected boolean special( Char enemy ) {
		if (count(SpiderEgg.class) >= 4) return false;
		if (summon(SpiderEgg.class, pos) != null){
			yell(Messages.get(this, "eggs"));
			spend(TICK);
			return true;
		}
		return false;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.FOLIAGE;
			sheet("spider_queen", 16, 16, f(0, 1, 2), 2, f(3, 4, 5, 6), f(0, 7, 8, 9), null, f(0, 10, 11, 12, 13));
			scale.set(1.5f);
		}
	}
}
