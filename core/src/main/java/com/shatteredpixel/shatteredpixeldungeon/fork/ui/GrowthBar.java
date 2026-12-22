package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

/** A thin experience bar. Drawn from two one-pixel images, nothing runs per frame. */
public class GrowthBar extends Component {

	private static final int BG = 0xFF1B1C17, FULL = 0xFFFFCC33;

	private Image bg, fill;
	private float value = 0;

	@Override
	protected void createChildren() {
		bg = new Image(TextureCache.createSolid(BG));
		add(bg);
		fill = new Image(TextureCache.createSolid(FULL));
		add(fill);
	}

	public void value( float v ){
		value = v;
		layout();
	}

	public void alpha( float a ){
		bg.alpha(a);
		fill.alpha(a);
	}

	@Override
	protected void layout() {
		bg.x = fill.x = x;
		bg.y = fill.y = y;
		bg.scale.set(width, height);
		fill.scale.set(width * value, height);
	}
}
