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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EnergyParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

/** Armor glyph from Renewed Pixel Dungeon: being hit feeds your wands and staff. */
public class Charging extends Armor.Glyph {

	private static final ItemSprite.Glowing BLUE = new ItemSprite.Glowing( 0x6666FF );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		if (!(defender instanceof Hero)) return damage;
		int level = Math.max(0, armor.buffedLvl());
		// lvl 0 - 20%, lvl 1 - 33%, lvl 2 - 43%
		float chance = (level+1f)/(level+5f) * procChanceMultiplier(defender);
		if (Random.Float() < chance){
			((Hero) defender).belongings.charge(0.2f * Math.max(1f, chance));
			if (defender.sprite != null) defender.sprite.emitter().burst(EnergyParticle.FACTORY, 8);
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return BLUE;
	}
}
