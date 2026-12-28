package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Bait that BeastBait's beasts smell like any other, but every bite poisons them. */
public class PoisonedBait extends Item {

	{
		image = ForkItemSprites.FORK_POISONED_BAIT;
		stackable = true;
		defaultAction = AC_THROW;
		usesTargeting = true;
	}

	//BeastBait.step, on each of the bites
	public static void bitten( Mob mob ){
		Buff.affect(mob, Poison.class).extend(1 + Dungeon.scalingDepth() / 8);
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return 10 * quantity;
	}
}
