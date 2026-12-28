package com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** A heavy crossbow for the last floors. */
public class Arbalest extends Crossbow {

	{
		image = ForkItemSprites.FORK_ARBALEST;
		tier = 5;
	}

	@Override
	public int dartMin( int lvl ) {
		return 5 + lvl;
	}

	@Override
	public int dartMax( int lvl ) {
		return 15 + 4 * lvl;
	}
}
