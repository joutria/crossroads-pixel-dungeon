package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//Strong current in the Cisterns. It used to drag swimmers one tile every
//two turns, but that was hard to read, so now it simply bogs them down:
//anything standing in it is slowed (the usual Slow icon shows it), except
//the eels and piranhas that live there. Only a few small patches exist per
//floor and they are marked with pale teal swirls instead of bubbles.
public class Current extends Blob {

	//kept so old saves still load; no longer used
	public int dir = 1;

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		int cell;
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j * level.width();
				if (!level.insideMap(cell)) continue;
				off[cell] = level.water[cell] ? cur[cell] : 0;
				volume += off[cell];
			}
		}
		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (ch.pos < 0 || cur[ch.pos] <= 0 || ch.flying || !ch.isAlive()) continue;
			if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha
					|| ch instanceof EelMother || ch instanceof ElectricEel) continue;
			if (com.shatteredpixel.shatteredpixeldungeon.fork.elements.GlyphTerrain.sureFooted(ch)) continue;
			Buff.prolong(ch, Slow.class, 1f);
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		emitter.pour(SwirlParticle.FACTORY, 0.15f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("dir", dir);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		dir = bundle.getInt("dir");
	}

	//small pale teal pixels circling over the tile
	public static class SwirlParticle extends PixelParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((SwirlParticle)emitter.recycle( SwirlParticle.class )).reset( x, y );
			}
		};

		private float cx, cy, angle, radius;

		public SwirlParticle() {
			super();
			color( 0xB0FFF0 );
			lifespan = 1.2f;
		}

		public void reset( float x, float y ) {
			revive();
			left = lifespan;
			size( 1.5f );
			cx = x; cy = y;
			angle = Random.Float( PointF.PI2 );
			radius = Random.Float( 2f, 5f );
			am = 0;
		}

		@Override
		public void update() {
			super.update();
			angle += 4f * com.watabou.noosa.Game.elapsed;
			radius = Math.max( 0.5f, radius - 2f * com.watabou.noosa.Game.elapsed );
			x = cx + (float)Math.cos(angle) * radius;
			y = cy + (float)Math.sin(angle) * radius * 0.6f;
			float p = left / lifespan;
			am = p < 0.5f ? p * 2 : (1 - p) * 2;
		}
	}
}
