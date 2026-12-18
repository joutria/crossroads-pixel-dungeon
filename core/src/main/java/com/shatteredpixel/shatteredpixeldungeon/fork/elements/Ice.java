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

package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

import java.util.HashMap;

/**
 * Frozen water. Lasts a while, then thaws. Creatures that move across it may slip and fall,
 * losing a turn. Fire melts it into steam.
 */
public class Ice extends Blob {

	public static final float SLIP_CHANCE = 0.25f;

	//last known position of each char, to tell who moved this turn. Not saved; worst case is one missed slip.
	private final HashMap<Integer, Integer> lastPos = new HashMap<>();

	@Override
	protected void evolve() {
		int cell;
		Level l = Dungeon.level;
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				cell = i + j*l.width();
				//ice only holds on water
				off[cell] = cur[cell] > 0 && l.water[cell] ? cur[cell] - 1 : 0;
				volume += off[cell];
			}
		}

		HashMap<Integer, Integer> seen = new HashMap<>();
		for (Char ch : Actor.chars()){
			seen.put(ch.id(), ch.pos);
			if (cur[ch.pos] <= 0 || ch.flying || ch.isImmune(Frost.class) || ch.paralysed > 0) continue;
			Integer prev = lastPos.get(ch.id());
			if (prev != null && prev != ch.pos && Random.Float() < SLIP_CHANCE){
				Paralysis.prolong(ch, Paralysis.class, 1f);
				if (ch.sprite != null && Dungeon.level.heroFOV[ch.pos]) {
					ch.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "slip"));
				}
			}
		}
		lastPos.clear();
		lastPos.putAll(seen);
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.pour( SnowParticle.FACTORY, 0.8f );
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
