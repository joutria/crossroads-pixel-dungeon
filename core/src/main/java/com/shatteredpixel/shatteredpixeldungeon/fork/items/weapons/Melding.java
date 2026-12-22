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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/** Armor glyph from Renewed Pixel Dungeon ("stealth" there): a hit may leave you invisible for a moment. */
public class Melding extends Armor.Glyph {

	private static final ItemSprite.Glowing DARK = new ItemSprite.Glowing( 0x333366 );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {
		int level = Math.max(0, armor.buffedLvl());
		// lvl 0 - 8%, lvl 1 - 14%, lvl 2 - 20%
		float chance = (level+1f)/(level+13f) * procChanceMultiplier(defender);
		if (Random.Float() < chance && defender.buff(Invisibility.class) == null){
			Buff.prolong(defender, Invisibility.class, 3f + Math.min(4f, level/3f));
			if (defender.sprite != null) defender.sprite.centerEmitter().start(Speck.factory(Speck.LIGHT), 0.2f, 4);
			Sample.INSTANCE.play(Assets.Sounds.MELD);
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return DARK;
	}
}
