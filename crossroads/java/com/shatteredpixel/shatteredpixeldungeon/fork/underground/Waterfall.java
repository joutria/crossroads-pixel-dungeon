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

package com.shatteredpixel.shatteredpixeldungeon.fork.underground;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.RegionDecor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.ColorMath;
import com.watabou.utils.Random;

/**
 * A thin stream of water running down the face of a wall into the pool at its foot. It sits on the wall cell,
 * only draws, never spreads or fades, and is saved with the floor like the regions' dust and snow.
 */
public class Waterfall extends RegionDecor.Ambient {

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		//a narrow strip in the lower part of the wall's face
		emitter.bound.set(0.38f, 0.35f, 0.62f, 0.9f);
		emitter.pour(STREAM, 0.035f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	private static final Emitter.Factory STREAM = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((Drop) emitter.recycle(Drop.class)).reset(x, y);
			//now and then a ripple where it lands
			if (Random.Int(14) == 0 && Dungeon.level != null){
				int w = Dungeon.level.width();
				int pool = DungeonTilemap.worldToTile(x, y, w) + w;
				if (pool >= 0 && pool < Dungeon.level.length() && Dungeon.level.water[pool]) GameScene.ripple(pool);
			}
		}
	};

	public static class Drop extends PixelParticle {

		public Drop() {
			super();
			acc.y = 60;
			am = 0.7f;
			size(2);
		}

		public void reset( float x, float y ) {
			revive();
			this.x = x;
			this.y = y;
			color(ColorMath.random(0xe6f4f8, 0x5d9ab8));
			speed.set(Random.Float(-1.5f, 1.5f), Random.Float(18, 26));
			left = lifespan = Random.Float(0.45f, 0.6f);
		}

		@Override
		public void update() {
			super.update();
			am = left / lifespan * 0.8f;
		}
	}
}
