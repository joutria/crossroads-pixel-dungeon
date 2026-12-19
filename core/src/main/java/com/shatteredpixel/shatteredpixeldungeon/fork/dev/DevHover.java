package com.shatteredpixel.shatteredpixeldungeon.fork.dev;

import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.watabou.noosa.PointerArea;

/**
 * Dev menu: an invisible area that shows a tooltip when the mouse rests on it (desktop).
 * It never blocks input, so taps and scrolling still reach the list underneath.
 */
public class DevHover extends Button {

	private final String text;

	public DevHover( String text ){
		super();
		this.text = text;
		hotArea.blockLevel = PointerArea.NEVER_BLOCK;
	}

	@Override
	protected String hoverText() {
		return text;
	}
}
