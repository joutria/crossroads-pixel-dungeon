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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.MidasSet;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

/** From Cursed Pixel Dungeon: what you defeat may leave gold. */
public class MidasShield extends Shield {
	{ image = ForkItemSprites.FORK_SHIELD_MIDAS; }

	@Override
	public float effect( int lvl ){
		return effect(20, 50, lvl);
	}

	@Override
	protected String effectText( int lvl ){
		return super.effectText(lvl) + "\n\n" + MidasSet.desc();
	}

	//Gear.mobDied
	static void killed( Mob mob, float chance ){
		if (mob.EXP <= 0 || Random.Float(100) >= chance) return;
		int depth = Dungeon.scalingDepth();
		int gold = Math.round(Random.IntRange(5 + depth, 10 + 3 * depth) * MidasSet.shieldMulti(Dungeon.hero));
		Heap heap = Dungeon.level.drop(new Gold(gold), mob.pos);
		if (heap.sprite != null) heap.sprite.drop();
	}
}
