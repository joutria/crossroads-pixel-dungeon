package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** Guts of Yog, mid-tier: a burning fist of Yog. Hurls fire from afar and burns to the touch. */
public class BurningFist extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 220;
		defenseSkill = 24;
		acc = 50;
		dmgMin = 26; dmgMax = 38;
		armor = 12;
		EXP = 35;
		maxLvl = 38;
		zapRange = 6;
		zapCooldown = 3f;
		properties.add(Property.DEMONIC);
		immunities.add(Burning.class);
		immunities.add(Fire.class);
	}

	@Override
	protected void onZap( Char enemy ) {
		enemy.damage(Random.NormalIntRange(18, 30), this);
		if (enemy.isAlive() && !Dungeon.level.water[enemy.pos]) Buff.affect(enemy, Burning.class).reignite(enemy);
		if (enemy == Dungeon.hero && !enemy.isAlive()){
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "kill"));
		}
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.FIRE;
			sheet("burning_fist", 24, 17, f(0, 0, 1), 2, f(0, 1), f(0, 5, 6), f(0, 5, 6), f(0, 2, 3, 4));
		}
	}
}
