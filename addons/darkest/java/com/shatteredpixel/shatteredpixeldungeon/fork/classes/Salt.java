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
import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Darkest PD's salt: a pinch thrown at evil things. Breaks on use, hurts undead and demons double. */
public class Salt extends MissileWeapon {

	{
		image = ForkItemSprites.FORK_SALT;
		hitSound = Assets.Sounds.HIT_MAGIC;
		tier = 1;
		baseUses = 1;
		sticky = false;
		bones = false;
	}

	@Override
	public int min( int lvl ) {
		return 1 + lvl;
	}

	@Override
	public int max( int lvl ) {
		return 4 + lvl;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		boolean holy = Char.hasProp(defender, Char.Property.UNDEAD) || Char.hasProp(defender, Char.Property.DEMONIC);
		if (holy){
			damage *= 2;
		}
		ForkFx.salt(defender.pos, holy);
		return super.proc(attacker, defender, damage);
	}
}
