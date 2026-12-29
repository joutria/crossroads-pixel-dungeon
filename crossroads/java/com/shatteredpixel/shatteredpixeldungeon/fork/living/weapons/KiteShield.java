package com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Between the round shield and the greatshield. */
public class KiteShield extends RoundShield {

	{
		image = ForkItemSprites.FORK_KITE_SHIELD;
		tier = 4;
	}

	@Override
	public int max( int lvl ) {
		return 3 * (tier + 1) + lvl * (tier - 1); //15 base, +3 per level
	}

	@Override
	public int DRMax( int lvl ) {
		return 5 + Math.round(1.5f * lvl);
	}

	@Override
	public String statsInfo() {
		return isIdentified() ? Messages.get(this, "stats_desc", DRMax()) : Messages.get(this, "typical_stats_desc", 5);
	}
}
