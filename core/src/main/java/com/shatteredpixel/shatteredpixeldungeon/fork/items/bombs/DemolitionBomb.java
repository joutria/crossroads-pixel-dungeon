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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** A stronger bomb, after Summoning Pixel Dungeon's boosted ones: wider blast and a second shock wave at its heart. */
public class DemolitionBomb extends Bomb {

	{
		image = ForkItemSprites.FORK_BOMB_DEMOLITION;
	}

	@Override
	protected int explosionRange() {
		return 2;
	}

	@Override
	public void explode( int cell ) {
		super.explode(cell);
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (!Dungeon.level.insideMap(c)) continue;
			if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(BlastParticle.FACTORY, 10);
			Char ch = Actor.findChar(c);
			if (ch != null && ch.isAlive()){
				int dmg = Random.NormalIntRange(4 + Dungeon.scalingDepth(), 12 + 3*Dungeon.scalingDepth()) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, this);
				if (ch == Dungeon.hero && !ch.isAlive()){
					GLog.n(Messages.get(this, "ondeath"));
					Dungeon.fail(this);
				}
			}
		}
	}

	@Override
	public int value() {
		return quantity * (20 + 60);
	}
}
