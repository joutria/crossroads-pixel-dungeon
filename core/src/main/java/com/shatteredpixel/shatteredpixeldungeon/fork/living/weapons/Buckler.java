package com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** A small shield: less of everything than the round shield, but you find it early. */
public class Buckler extends RoundShield {

	{
		image = ForkItemSprites.FORK_BUCKLER;
		tier = 2;
	}

	@Override
	public int DRMax( int lvl ) {
		return 3 + lvl;
	}

	@Override
	public String statsInfo() {
		return isIdentified() ? Messages.get(this, "stats_desc", DRMax()) : Messages.get(this, "typical_stats_desc", 3);
	}
}
