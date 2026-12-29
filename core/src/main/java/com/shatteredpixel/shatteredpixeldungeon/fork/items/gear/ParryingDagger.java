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
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** From Cursed Pixel Dungeon: hardly any armor, but it parries more often and answers harder. */
public class ParryingDagger extends Shield {
	{ image = ForkItemSprites.FORK_PARRYING_DAGGER; }

	@Override
	public int DRMax( int lvl ){
		return Math.max(1, super.DRMax(lvl) / 2);
	}

	//extra damage of the answer to a parry
	@Override
	public float effect( int lvl ){
		return effect(30, 70, lvl);
	}

	@Override
	int parryRest(){
		return 2;
	}

	@Override
	float riposte(){
		return cursed ? 1f : 1f + effect(buffedLvl()) / 100f;
	}
}
