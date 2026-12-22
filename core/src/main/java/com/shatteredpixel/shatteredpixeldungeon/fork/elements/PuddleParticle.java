package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/**
 * Big, still patches that overlap into a puddle or a sheet of ice, with a bright glint now and then,
 * so the tile reads as covered. Few and long-lived: pour them slowly (see POUR).
 */
public class PuddleParticle extends PixelParticle {

	//seconds between two patches on a tile: about 15 alive per tile
	public static final float POUR = 0.17f;

	private static final int[] OIL     = { 0x17130F, 0x221B2E, 0x2E2414 };
	private static final int OIL_SHINE = 0x9A7BD0;
	private static final int[] ICE     = { 0xA9DDF5, 0xC4EBFA, 0x8CCBEA };
	private static final int ICE_SHINE = 0xFFFFFF;

	private static final int[] ACID    = { 0x4E8C14, 0x6CB31F, 0x3F7411 };
	private static final int ACID_SHINE = 0xD6FF7A;

	public static final Emitter.Factory ACID_FACTORY = factory(ACID, ACID_SHINE, 0.65f);
	public static final Emitter.Factory OIL_FACTORY = factory(OIL, OIL_SHINE, 0.75f);
	public static final Emitter.Factory ICE_FACTORY = factory(ICE, ICE_SHINE, 0.5f);

	private static Emitter.Factory factory( final int[] colors, final int shine, final float alpha ){
		return new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				PuddleParticle p = (PuddleParticle) emitter.recycle(PuddleParticle.class);
				if (Random.Int(6) == 0) p.reset(x, y, shine, Random.Float(1f, 2f), 1f, 1f);
				else p.reset(x, y, colors[Random.Int(colors.length)], Random.Float(4f, 7f), 2.6f, alpha);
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
