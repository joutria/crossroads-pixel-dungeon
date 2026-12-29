package com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** A short whip for the first floors. */
public class Chain extends Whip {

	{
		image = ForkItemSprites.FORK_CHAIN;
		tier = 2;
		RCH = 2;    //less than the whip
	}

	@Override
	public int max( int lvl ) {
		return 4 * (tier + 1) + lvl * (tier + 1); //12 base, +3 per level: as a dirk, without its surprise bonus
	}
}
