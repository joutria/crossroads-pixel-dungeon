/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Blocks more often, and each block shields the hero. */
public class RoyalShield extends Shield {
	{
		image = ForkItemSprites.FORK_SHIELD_ROYAL;
	}

	@Override
	public float blockChance( int lvl ){
		return super.blockChance(lvl) + 5;
	}

	@Override
	public float effect( int lvl ){
		return effect(50, 50, lvl);
	}

	@Override
	protected void onBlock( Hero hero, int blocked, Object src ){
		int amount = Math.round(blocked * effect(buffedLvl()) / 100f);
		//capped, so that one huge hit doesn't make the next one harmless
		amount = Math.min(amount, hero.HT / 5);
		if (amount > 0) Buff.affect(hero, Barrier.class).incShield(amount);
	}
}
