package com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/**
 * What ZoneGates hands out when the bombs or the fire for an alternate path's gate were spent elsewhere.
 * It opens gates like any bomb, but hurts nobody and is worth nothing, so there is no point in collecting them.
 */
public class GateCharge extends Bomb {

	private static final ItemSprite.Glowing DUST = new ItemSprite.Glowing( 0xC0A070 );

	{
		image = ForkItemSprites.FORK_BOMB_DEMOLITION;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	public void explode( int cell ) {
		super.explode(cell);
		if (Dungeon.level.heroFOV[cell]) CellEmitter.center(cell).burst(BlastParticle.FACTORY, 15);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return fuse != null ? super.glowing() : DUST;
	}

	@Override
	public int value() {
		return 0;
	}
}
