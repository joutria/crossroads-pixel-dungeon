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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.restored;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/**
 * The Scroll of Magical Infusion from SPD before v0.7.0: upgrades an item without
 * risking its enchantment or glyph. Works exactly like today's Magical Infusion spell,
 * but drops on its own as a scroll from the fork's list.
 */
public class ScrollOfMagicalInfusion extends MagicalInfusion {

	{
		image = ForkItemSprites.FORK_SCROLL_INFUSION;
		unique = false;
	}

	@Override
	public String actionName( String action, com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero ) {
		if (action.equals(AC_CAST)) return Messages.get(this, "ac_read");
		return super.actionName(action, hero);
	}

	@Override
	public int value() {
		return 60 * quantity;
	}
}
