package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** Earthen Deep: a crystal grown into the floor. It never moves, and shoots bolts of force. */
public class CrystalSentry extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 22;
		defenseSkill = 4;
		acc = 20;
		dmgMin = 4; dmgMax = 9;
		EXP = 7;
		maxLvl = 17;
		stationary = true;
		zapRange = 7;
		zapCooldown = 2f;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);
	}

	@Override
	protected void onZap( Char enemy ) {
		int dmg = Random.NormalIntRange(5, 11);
		enemy.damage(dmg, this);
		if (enemy == Dungeon.hero && !enemy.isAlive()){
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "kill"));
		}
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.FORCE;
			sheet("crystal", 16, 16, f(0, 1, 2, 0, 1), 4, f(0, 1, 2, 0, 1), f(2, 3, 4), f(2, 3, 4), f(1, 0, 5, 6, 7, 8));
		}
	}
}
