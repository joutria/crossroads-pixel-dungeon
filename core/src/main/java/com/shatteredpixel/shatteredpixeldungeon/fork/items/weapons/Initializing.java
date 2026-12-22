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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

/** Weapon enchantment from Renewed Pixel Dungeon: a strong opening blow against unhurt enemies. */
public class Initializing extends Weapon.Enchantment {

	private static final ItemSprite.Glowing WHITE = new ItemSprite.Glowing( 0xFFEE99 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		if (defender.HP < defender.HT) return damage;
		int level = Math.max(0, weapon.buffedLvl());
		// +40% at lvl 0, +52% at lvl 2, never past +100%
		float bonus = (0.4f + 0.6f*level/(level+8f)) * procChanceMultiplier(attacker);
		if (defender.sprite != null) defender.sprite.emitter().burst(Speck.factory(Speck.STAR), 4);
		return damage + Math.round(damage * bonus);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return WHITE;
	}
}
