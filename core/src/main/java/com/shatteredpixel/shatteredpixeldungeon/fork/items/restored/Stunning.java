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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

/**
 * The Stunning enchantment from old SPD: a chance to paralyze the target for a moment.
 */
public class Stunning extends Weapon.Enchantment {

	private static final ItemSprite.Glowing YELLOW = new ItemSprite.Glowing( 0xCCAA44 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max(0, weapon.buffedLvl());
		// lvl 0 - 13%, lvl 1 - 22%, lvl 2 - 30%
		float procChance = (level+1f)/(level+8f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance){
			Buff.prolong(defender, Paralysis.class, Math.max(1f, procChance*1.5f));
			defender.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 6);
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return YELLOW;
	}
}
