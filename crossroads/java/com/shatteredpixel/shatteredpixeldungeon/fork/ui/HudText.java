package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;

/**
 * Size and opacity of the small numbers on the health, pressure and experience bars.
 */
public class HudText {

	private static boolean big(){
		return ForkSettings.on(ForkSettings.Feature.BIG_NUMBERS);
	}

	public static float scale(){
		return big() ? 0.75f : 0.5f;
	}

	public static float alpha(){
		return big() ? 1f : 0.6f;
	}
}
