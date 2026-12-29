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

package com.shatteredpixel.shatteredpixeldungeon.fork.tutorial;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;

/** What the special attack is practised on: it stands still and never breaks. */
public class Dummy extends Mob {

	{
		spriteClass = StatueSprite.class;
		HP = HT = 100;
		defenseSkill = 0;
		EXP = 0;
		maxLvl = -1;
		state = PASSIVE;
		properties.add(Property.INORGANIC);
		properties.add(Property.IMMOVABLE);
	}

	@Override
	public void damage( int dmg, Object src ){
		HP = HT;
		super.damage(Math.min(dmg, HT - 1), src);
	}

	@Override
	protected boolean act(){
		state = PASSIVE;
		HP = HT;
		return super.act();
	}

	@Override
	public boolean reset(){
		return true;
	}
}
