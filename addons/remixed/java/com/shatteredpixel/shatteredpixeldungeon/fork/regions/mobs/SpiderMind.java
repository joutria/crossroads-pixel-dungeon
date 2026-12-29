package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;

/** Spider Nest: a pale spider that spits sticky webs from afar, rooting and weakening you. */
public class SpiderMind extends RegionMob {

	{
		spriteClass = Sprite.class;
		immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web.class);
		HP = HT = 16;
		defenseSkill = 10;
		acc = 14;
		dmgMin = 1; dmgMax = 5;
		EXP = 6;
		maxLvl = 12;
		zapRange = 6;
		zapCooldown = 5f;
	}

	@Override
	protected void onZap( Char enemy ) {
		Buff.prolong(enemy, Roots.class, 3f);
		Buff.prolong(enemy, Weakness.class, 4f);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.FOLIAGE;
			sheet("spider_mind", 16, 16, f(0, 1, 2), 2, f(3, 4, 5, 6), f(0, 7, 8, 9, 10), null, f(0, 11, 12, 13, 14));
		}
	}
}
