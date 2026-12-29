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

/** From Cursed Pixel Dungeon: a wall you carry. Stops almost half of all blows, but you walk slower. */
public class TitanShield extends Shield {
	public static final int SLOWER = 15;

	{ image = ForkItemSprites.FORK_SHIELD_TITAN; }

	@Override
	public int DRMax( int lvl ){
		return Math.max(2, Math.round(super.DRMax(lvl) * 1.3f));
	}

	@Override
	public float blockChance( int lvl ){
		return effect(25, 25, lvl);
	}

	@Override
	public float effect( int lvl ){
		return SLOWER;
	}

	@Override
	public int STRReq( int lvl ){
		return super.STRReq(lvl) + 2;
	}
}
