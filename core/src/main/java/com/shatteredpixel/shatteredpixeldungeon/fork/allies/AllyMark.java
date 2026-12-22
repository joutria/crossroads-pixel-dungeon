package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;

/**
 * A blue ring on the floor under every creature on your side, so allies stand out in a fight.
 * One image is shared by all of them: CharSprite.draw calls this right before drawing itself.
 */
public class AllyMark {

	private static final int WIDTH = 16, HEIGHT = 7;

	private static Image ring;

	public static void draw( CharSprite sprite ){
		Char ch = sprite.ch;
		if (ch == null || ch.alignment != Char.Alignment.ALLY || ch == Dungeon.hero || !ch.isAlive()) return;
		if (!ForkSettings.on(ForkSettings.Feature.ALLY_MARKS)) return;

		//graphics buffers are thrown away between scenes, and each scene has its own camera
		Camera camera = sprite.camera();
		if (ring == null || ring.camera != camera){
			ring = new Image("custom/ally_mark.png");
			ring.camera = camera;
		}
		ring.x = sprite.x + (sprite.width() - WIDTH) / 2f;
		ring.y = sprite.y + sprite.height() - HEIGHT + 2;
		ring.alpha(0.85f * sprite.alpha());
		ring.draw();
	}
}
