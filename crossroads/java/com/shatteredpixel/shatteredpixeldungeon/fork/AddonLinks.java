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

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.Tomahawk;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Lantern;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

/**
 * Where a piece of one addon has to know about a piece of another. Addons don't use each other's code (unless their addon.txt says
 * "needs"), so what one asks about another is asked here, and stays in one place when either of them changes.
 */
public class AddonLinks {

	//Darkest's night and pressure: Yet Another's lantern gives light
	public static boolean lanternLit( Char ch ){
		return Lantern.lit(ch);
	}

	//ARranged's weapon evolution: it doesn't touch Summoning's staffs
	public static boolean isSummonStaff( Item item ){
		return item instanceof SummonStaff;
	}

	//Renewed's thrown weapons: Remixed's tomahawk is made for it
	public static boolean madeToBeThrown( Item weapon ){
		return weapon instanceof Tomahawk;
	}

	//Magic Ling's dens share their branch with ARranged's temple: they never fall on the same floor
	public static final int TEMPLE_BRANCH = TempleLevel.BRANCH;
}
