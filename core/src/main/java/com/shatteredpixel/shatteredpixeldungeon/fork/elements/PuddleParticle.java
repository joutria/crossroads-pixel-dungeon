package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/**
 * A bright glint now and then on a puddle or a sheet of ice. The surface itself is drawn by PuddleTiles.
 */
public class PuddleParticle extends PixelParticle {

	//seconds between two glints on a tile
	public static final float POUR = 3f;

	public static final Emitter.Factory ACID_FACTORY = factory(0xD6FF7A);
	public static final Emitter.Factory OIL_FACTORY = factory(0x9A7BD0);
	public static final Emitter.Factory ICE_FACTORY = factory(0xFFFFFF);

	private static Emitter.Factory factory( final int shine ){
		return new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				//tiles emit together: skip some at random so they don't blink in step
				if (Random.Int(2) == 0) return;
				((PuddleParticle) emitter.recycle(PuddleParticle.class)).reset(x, y, shine, 1f, Random.Float(0.6f, 1.6f), 0.9f);
			}
		};
	}

	private float maxAlpha;

	private void reset( float x, float y, int color, float size, float life, float alpha ){
		revive();
		this.x = x;
		this.y = y;
		speed.set(0, 0);
		color(color);
		size(size);
		left = lifespan = life;
		maxAlpha = alpha;
		am = 0;
	}

	@Override
	public void update(){
		super.update();
		float p = left / lifespan;
		//fade in quickly, stay, fade out
		am = maxAlpha * Math.min(1f, Math.min((1 - p) / 0.15f, p / 0.3f));
	}
}
