/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork.speedrun;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.MenuPane;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.ui.Component;

/** The run's time, under the menu at the top right, only while the run is timed. */
public class SpeedrunClock extends Component {

	//the picture behind the menu, with the floor number beside it
	private static final float MENU_HEIGHT = 24;
	//ui/DangerIndicator, which keeps its width to itself
	private static final float DANGER_WIDTH = 24;

	private final Component below;
	private BitmapText text;
	private long shown = -1;

	//GameScene.create, right after the menu: it sits under it
	public static void add( Group scene, Component menu, Camera camera ){
		if (!Speedrun.timed()) return;
		SpeedrunClock clock = new SpeedrunClock(menu);
		clock.camera = camera;
		scene.add(clock);
	}

	private SpeedrunClock( Component below ){
		super();
		this.below = below;
	}

	@Override
	protected void createChildren(){
		text = new BitmapText("", PixelScene.pixelFont);
		text.hardlight(0xFFFF88);
		add(text);
	}

	@Override
	public void update(){
		super.update();
		long secs = (long)Speedrun.seconds();
		if (secs != shown){
			shown = secs;
			text.text(Speedrun.clock(secs));
			text.measure();
		}
		//the menu never says how big it is (its width and height stay 0): measured from its corner. The corner right under it
		//belongs to the sign of the enemies in sight, so the clock goes to the left of that one
		text.x = below.left() + MenuPane.WIDTH - DANGER_WIDTH - 2 - text.width();
		text.y = below.top() + MENU_HEIGHT + 2;
		PixelScene.align(text);
		visible = Speedrun.timed();
	}
}
