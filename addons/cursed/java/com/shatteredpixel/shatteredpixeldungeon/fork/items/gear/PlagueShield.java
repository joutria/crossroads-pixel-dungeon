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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** From Cursed Pixel Dungeon: whoever hits it is poisoned. */
public class PlagueShield extends Shield {
	{ image = ForkItemSprites.FORK_SHIELD_PLAGUE; }

	@Override
	public float effect( int lvl ){
		return turns(lvl);
	}

	//as long as it hurts at any depth: poison deals more the longer it lasts
	private int turns( int lvl ){
		return 4 + tier + Math.max(0, lvl);
	}

	@Override
	public String effectStat( int lvl ){
		return Integer.toString(turns(lvl));
	}

	@Override
	protected void onBlock( Hero hero, int blocked, Object src ){
		if (src instanceof Char && ((Char) src).isAlive()) Buff.affect((Char) src, Poison.class).set(turns(buffedLvl()));
	}
}
