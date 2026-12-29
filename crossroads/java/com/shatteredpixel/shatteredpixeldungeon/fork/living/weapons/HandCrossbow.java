package com.shatteredpixel.shatteredpixeldungeon.fork.living.weapons;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** A light crossbow: weaker darts, but sooner. */
public class HandCrossbow extends Crossbow {

	{
		image = ForkItemSprites.FORK_HAND_CROSSBOW;
		tier = 3;
	}

	@Override
	public int dartMin( int lvl ) {
		return 3 + lvl;
	}

	@Override
	public int dartMax( int lvl ) {
		return 9 + 2 * lvl;
	}
}
