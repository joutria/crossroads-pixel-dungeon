package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/**
 * Brown splotches that sit still on the floor, so a mud tile reads as a puddle of mud.
 */
public class MudParticle extends PixelParticle {

	private static final int[] COLORS = { 0x5C3A1E, 0x6B4423, 0x4A2E17, 0x7A5230 };

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((MudParticle) emitter.recycle(MudParticle.class)).reset(x, y);
		}
	};

	public MudParticle(){
		super();
		lifespan = 1.6f;
	}

	public void reset( float x, float y ){
		revive();
		this.x = x;
		this.y = y;
		speed.set(0, 0);
		color(COLORS[Random.Int(COLORS.length)]);
		size(Random.Float(2.5f, 4.5f));
		left = lifespan;
	}

	@Override
	public void update(){
		super.update();
		float p = left / lifespan;
		//fade in quickly, stay, fade out
		am = p > 0.85f ? (1 - p) / 0.15f * 0.85f : Math.min(0.85f, p / 0.3f * 0.85f);
	}
}
