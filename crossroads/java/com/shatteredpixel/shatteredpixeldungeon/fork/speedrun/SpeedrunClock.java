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
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.ui.Component;

/** The run's time, under the menu at the top right, only while the run is timed. */
public class SpeedrunClock extends Component {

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
		text.x = below.right() - text.width() - 3;
		text.y = below.bottom() + 1;
		PixelScene.align(text);
		visible = Speedrun.timed();
	}
}
