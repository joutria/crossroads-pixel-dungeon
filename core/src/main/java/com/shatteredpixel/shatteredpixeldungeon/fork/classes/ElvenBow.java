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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Skins;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Remixed PD's elven bow. Works like the huntress's spirit bow: endless arrows that grow with you. */
public class ElvenBow extends SpiritBow {

	{
		image = ForkItemSprites.FORK_ELVEN_BOW;
	}

	//the workshop's elf shoots candy canes
	@Override
	public SpiritArrow knockArrow(){
		SpiritArrow arrow = super.knockArrow();
		if (Skins.worn(HeroClass.ELF) != null) arrow.image = ForkItemSprites.WORKSHOP_CANE;
		return arrow;
	}
}
