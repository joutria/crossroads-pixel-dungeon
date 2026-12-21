package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** Bowels of Yog: an eye grown out of the flesh walls. It cannot move, but its gaze burns. */
public class YogsEye extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 120;
		defenseSkill = 20;
		acc = 60;
		dmgMin = 10; dmgMax = 16;
		EXP = 18;
		maxLvl = 36;
		stationary = true;
		zapRange = 8;
		zapCooldown = 2f;
		properties.add(Property.DEMONIC);
		properties.add(Property.IMMOVABLE);
	}

	@Override
	protected void onZap( Char enemy ) {
		int dmg = Random.NormalIntRange(22, 34);
		enemy.damage(dmg, this);
		if (enemy == Dungeon.hero && !enemy.isAlive()){
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "kill"));
		}
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.FIRE;
			sheet("yogs_eye", 20, 30, f(0, 1, 2, 2, 1, 0, 3, 4, 4, 3, 0, 5, 6, 6, 5), 6, f(2, 3, 4, 5, 0), f(10, 11, 12, 13, 10), f(10, 11, 12, 13, 10), f(7, 8, 9));
		}
	}
}
