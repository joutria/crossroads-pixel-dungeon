package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** Frozen Ruins: a kobold shaman who throws shards of ice that chill you to the bone. */
public class KoboldIcemancer extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 55;
		defenseSkill = 16;
		acc = 26;
		dmgMin = 8; dmgMax = 14;
		armor = 4;
		EXP = 12;
		maxLvl = 22;
		zapRange = 7;
		zapCooldown = 3f;
		immunities.add(Chill.class);
		immunities.add(Frost.class);
	}

	@Override
	protected void onZap( Char enemy ) {
		int dmg = Random.NormalIntRange(10, 18);
		enemy.damage(dmg, this);
		if (enemy.isAlive()) Buff.affect(enemy, Chill.class, 4f);
		if (enemy == Dungeon.hero && !enemy.isAlive()){
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "kill"));
		}
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.FROST;
			sheet("kobold_icemancer", 12, 15, f(0, 0, 0, 1, 0, 0, 1, 1), 2, f(4, 5, 6, 7), f(2, 3, 0), f(2, 3, 0), f(8, 9, 10));
		}
	}
}
