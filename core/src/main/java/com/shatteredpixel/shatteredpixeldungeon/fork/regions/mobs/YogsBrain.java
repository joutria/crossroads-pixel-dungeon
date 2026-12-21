package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** Bowels of Yog: a floating lump of the god's mind. Its psychic blasts leave you reeling. */
public class YogsBrain extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 110;
		defenseSkill = 30;
		acc = 46;
		dmgMin = 14; dmgMax = 22;
		EXP = 22;
		maxLvl = 36;
		flying = true;
		zapRange = 7;
		zapCooldown = 3f;
		properties.add(Property.DEMONIC);
	}

	@Override
	protected void onZap( Char enemy ) {
		int dmg = Random.NormalIntRange(20, 30);
		enemy.damage(dmg, this);
		if (enemy.isAlive()) Buff.prolong(enemy, Vertigo.class, 3f);
		if (enemy == Dungeon.hero && !enemy.isAlive()){
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "kill"));
		}
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.SHAMAN_PURPLE;
			sheet("yogs_brain", 20, 20, f(0, 1, 2), 4, f(0, 1, 2), f(3, 4), f(3, 4), f(5, 6, 7));
		}
	}
}
