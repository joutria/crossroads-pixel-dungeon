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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Class armors of the classes borrowed from Remixed, Summoning and Rat King PD. */
public class ModArmors {
	public static class GnollArmor extends ClassArmor {
		{ image = ForkItemSprites.FORK_ARMOR_GNOLL; }
	}
	public static class DoctorArmor extends ClassArmor {
		{ image = ForkItemSprites.FORK_ARMOR_DOCTOR; }
	}
	public static class HighPriestArmor extends ClassArmor {
		{ image = ForkItemSprites.FORK_ARMOR_HIGH_PRIEST; }
	}
	public static class ConjurerArmor extends ClassArmor {
		{ image = ForkItemSprites.FORK_ARMOR_CONJURER; }
	}
	public static class RatKingArmor extends ClassArmor {
		{ image = ForkItemSprites.FORK_ARMOR_RAT_KING; }
	}
	public static class TimeShifterArmor extends ClassArmor {
		{ image = ForkItemSprites.FORK_ARMOR_TIME_SHIFTER; }
	}
	public static class DevourerArmor extends ClassArmor {
		{ image = ForkItemSprites.FORK_ARMOR_DEVOURER; }
	}
}
