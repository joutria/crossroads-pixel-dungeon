package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.GameMath;

/** Something that gives light on a cutscene's stage, or nothing but the light if it has no picture. */
class Candle extends Group {

	private static final float SECONDS = 0.5f;

	private final Halo halo;
	private final Image picture;
	private final Emitter fire;
	private final float brightness;
	private float glow;
	private boolean lit;
	private float time;

	//x and y in tiles; flame: how wide the fire is in pixels, 0 for none
	Candle( Image picture, float x, float y, int flame, int color, float radius, float brightness ){
		float size = DungeonTilemap.SIZE;
		float cx = (x + 0.5f) * size, cy = (y + 0.5f) * size;
		this.brightness = brightness;
		this.picture = picture;
		halo = new Halo( radius, color, 0 );
		halo.point( cx, cy );
		add( halo );
		if (picture != null){
			picture.x = cx - picture.width() / 2f;
			picture.y = cy - picture.height() + 2;
			add( picture );
		}
		fire = new Emitter();
		fire.autoKill = false;
		float top = picture == null ? cy : picture.y;
		fire.pos( cx - flame / 2f - 2, top - 2, flame, 1 );
		if (flame > 0) add( fire );
	}

	void light( boolean on ){
		if (on && !lit) fire.pour( FlameParticle.FACTORY, fire.width > 6 ? 0.03f : 0.09f );
		fire.on = on;
		lit = on;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		float step = Game.elapsed / SECONDS;
		glow += GameMath.gate( -step, (lit ? 1 : 0) - glow, step );
		halo.alpha( glow * brightness * (0.93f + 0.07f * (float)Math.sin( time * 7 )) );
		//what shines without a flame looks dull once its light is gone
		if (picture != null && fire.parent == null) picture.brightness( 0.5f + 0.5f * glow );
	}
}
