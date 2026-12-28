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
import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

/** The Doctor's saw, from Remixed PD: weak, but the wounds keep bleeding. */
public class BoneSaw extends MeleeWeapon {
	{
		image = ForkItemSprites.FORK_BONE_SAW;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.2f;
		tier = 1;
		bones = false;
	}

	@Override
	public int max( int lvl ){
		return 4*(tier+1) + lvl*(tier+1);
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		float chance = 0.3f;
		if (attacker instanceof Hero) chance += 0.1f*((Hero) attacker).pointsInTalent(Talent.DOC_ANATOMY);
		if (Random.Float() < chance){
			Buff.affect(defender, Bleeding.class).set(Math.max(1, damage * 0.4f));
			ForkFx.gash(attacker.pos, defender.pos);
		}
		return super.proc(attacker, defender, damage);
	}
}
