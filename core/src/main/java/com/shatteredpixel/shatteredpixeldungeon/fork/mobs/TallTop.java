package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

/**
 * The top rows of a creature much taller than its cell, drawn again above tall grass and walls so that they don't
 * hide its head. It lives among the scene's effects, under the fog, and follows its sprite until that one is gone.
 */
class TallTop extends Image {

	private final CharSprite body;
	private final float part;
	private RectF shown;

	TallTop( CharSprite body, float part ){
		super(body.texture);
		this.body = body;
		this.part = part;
		follow();
	}

	private void follow(){
		RectF f = body.frame();
		if (f != shown || flipHorizontal != body.flipHorizontal){
			shown = f;
			flipHorizontal = body.flipHorizontal;
			frame(new RectF(f.left, f.top, f.right, f.top + (f.bottom - f.top) * part));
		}
		x = body.x;
		y = body.y;
		scale.set(body.scale);
		origin.set(body.origin);
		angle = body.angle;
		rm = body.rm; gm = body.gm; bm = body.bm; am = body.am;
		ra = body.ra; ga = body.ga; ba = body.ba; aa = body.aa;
	}

	@Override
	public void update(){
		super.update();
		if (!body.alive || body.parent == null) killAndErase();
	}

	//see-through bodies are drawn only once, or this part would look more solid than the rest
	@Override
	public boolean isVisible(){
		return body.exists && body.isVisible() && body.alpha() >= 1 && (body.ch == null || body.ch.isAlive());
	}

	@Override
	public void draw(){
		follow();
		//the matrix is made here, once the body is where this frame draws it
		updateMatrix();
		super.draw();
	}
}
