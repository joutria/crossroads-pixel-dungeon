package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;

/** Spider Nest: a swollen spider that runs at you and bursts in a spray of venom. */
public class SpiderBomber extends RegionMob {

	{
		spriteClass = Sprite.class;
		immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web.class);
		HP = HT = 8;
		defenseSkill = 6;
		acc = 50;
		dmgMin = 4; dmgMax = 10;
		EXP = 4;
		maxLvl = 12;
		baseSpeed = 2f;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		//it doesn't bite: it bursts
		spend(attackDelay());
		die(this);
		return true;
	}

	@Override
	public void die( Object cause ) {
		int at = pos;
		super.die(cause);
		explode(at, dmgMin, dmgMax);
	}

	@Override
	protected void onBlastHit( Char ch ) {
		Buff.affect(ch, Poison.class).extend(4);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("spider_exploding", 16, 16, f(0, 1, 2), 2, f(3, 4, 5, 6), f(0), null, f(0, 7, 8, 9, 10));
		}
	}
}
