package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.watabou.noosa.TextureFilm;

/**
 * Sprites for the new regions' enemies, copied from Remixed Dungeon's sheets
 * (GPL-3.0, NYRDS) with the frame lists of its sprite descriptions.
 */
public abstract class RegionSprite extends ForkMobSprite {

	protected void sheet( String name, int w, int h, int[] idle, int idleFps, int[] run, int[] attack, int[] zapF, int[] die ){
		setup("custom/regions/" + name + ".png", w, h, idle, idleFps, run, attack, die);
		if (zapF != null){
			TextureFilm frames = new TextureFilm(texture, w, h);
			zap = new Animation(10, false);
			Object[] o = new Object[zapF.length];
			for (int i = 0; i < zapF.length; i++) o[i] = zapF[i];
			zap.frames(frames, o);
		}
	}
}
