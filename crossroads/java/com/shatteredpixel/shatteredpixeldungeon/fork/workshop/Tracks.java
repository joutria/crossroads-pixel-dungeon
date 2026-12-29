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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/** Footprints of enemies in the snow. The number in each cell is how many turns they have left. */
public class Tracks extends Blob {

	public static final int LAST = 15;

	@Override
	protected void evolve(){
		int w = Dungeon.level.width();
		for (int y = area.top; y < area.bottom; y++) for (int x = area.left; x < area.right; x++){
			int cell = x + y*w;
			//walking twice over the same place doesn't make them last longer
			off[cell] = Math.min(LAST, cur[cell]) - 1;
			if (off[cell] < 0) off[cell] = 0;
			volume += off[cell];
		}
	}

	@Override
	public void use( BlobEmitter emitter ){
		super.use(emitter);
		emitter.pour(PRINT, 0.5f);
	}

	@Override
	public String tileDesc(){
		return Messages.get(this, "desc");
	}

	private static final Emitter.Factory PRINT = new Emitter.Factory(){
		@Override
		public void emit( Emitter emitter, int index, float x, float y ){
			((Print) emitter.recycle(Print.class)).reset(x, y);
		}
	};

	public static class Print extends PixelParticle {

		void reset( float x, float y ){
			revive();
			this.x = x;
			this.y = y;
			color(0x24405E);
			size(Random.Float(1.5f, 2.2f));
			left = lifespan = 1.6f;
		}

		@Override
		public void update(){
			super.update();
			am = 0.7f * Math.min(1f, left);
		}
	}
}
