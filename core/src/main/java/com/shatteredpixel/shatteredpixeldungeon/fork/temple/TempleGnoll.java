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

package com.shatteredpixel.shatteredpixeldungeon.fork.temple;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGuard;
import com.watabou.utils.Random;

/** A gnoll guard sworn to the temple: asleep at its post, with a spear that reaches two tiles. Grows with the depth. */
public class TempleGnoll extends GnollGuard {
	{
		HP = HT = 15 + 2*Dungeon.scalingDepth();
		defenseSkill = 5 + Dungeon.scalingDepth()/2;
		EXP = 4 + Dungeon.scalingDepth()/3;
		maxLvl = 50;
		state = SLEEPING;
	}

	@Override
	public int damageRoll(){
		int d = Dungeon.scalingDepth();
		int dmg = Random.NormalIntRange(2 + d/3, 6 + d*2/3);
		//the tip of the spear hurts more: stay close
		return enemy != null && !Dungeon.level.adjacent(pos, enemy.pos) ? dmg*3/2 : dmg;
	}

	@Override
	public int attackSkill( Char target ){
		return 10 + Dungeon.scalingDepth();
	}

	@Override
	public int drRoll(){
		return Random.NormalIntRange(0, 2 + Dungeon.scalingDepth()/5);
	}
}
