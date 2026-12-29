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

package com.shatteredpixel.shatteredpixeldungeon.fork.rivals;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;

/**
 * The den of one of the four rivals: an arena in its region's colours, next to the floor before the region's
 * boss (branch 8, at the boss's depth). Optional: the stairs back are always open.
 */
public class RivalArena extends EchoLevel {

	{
		color1 = 0x40201a;
		color2 = 0xff8a5c;
		//the whole den is in sight from its entrance: with the echoes' 8 tiles the rival waited out of view at the far
		//end and the den looked empty, so players left without the fight (Dec 2026). Not saved, so old dens get it too
		viewDistance = 21;
	}

	@Override
	protected void createMobs(){
		RivalBoss boss = RivalBoss.of(Dungeon.depth);
		if (boss == null) return;
		boss.setHome(bossCell());
		mobs.add(boss);
	}
}
