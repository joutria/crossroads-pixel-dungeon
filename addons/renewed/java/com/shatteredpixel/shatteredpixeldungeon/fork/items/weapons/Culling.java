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
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

/** Weapon enchantment from Renewed Pixel Dungeon: hits harder the more wounded the target is. */
public class Culling extends Weapon.Enchantment {

	private static final ItemSprite.Glowing PINK = new ItemSprite.Glowing( 0xCC33FF );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max(0, weapon.buffedLvl());
		if (defender.HT <= 0 || defender.HP >= defender.HT) return damage;
		float missing = 1f - defender.HP / (float) defender.HT;
		// up to +35% at lvl 0, +45% at lvl 2, never past +80%
		float bonus = (0.35f + 0.45f*level/(level+7f)) * missing * procChanceMultiplier(attacker);
		int extra = Math.round(damage * bonus);
		if (extra > 0 && defender.sprite != null) defender.sprite.emitter().burst(ShadowParticle.CURSE, 3);
		return damage + extra;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return PINK;
	}
}
