/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
package com.shatteredpixel.shatteredpixeldungeon.fork.update;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;

//fork: background download of a new APK build while playing.
// A thin line along the top of the screen fills up as the update downloads; once it's done the
// player installs it whenever they want, from the title screen "Update" button or the in-game menu.
// The Android launcher (debug builds) provides the download; on other platforms this does nothing.
public class ForkUpdateBar {

	public interface Download {
		//true while the APK is downloading
		boolean downloading();
		//0..1, or a negative number if the size isn't known yet
		float progress();
		//true once the APK is downloaded and can be installed
		boolean ready();
		//build number of the update being downloaded or ready
		int build();
		//opens the system installer for the downloaded APK
		void install();
		//bytes downloaded so far, and in all (0 or less while unknown)
		long done();
		long total();
		//bytes per second, 0 while unknown
		long speed();
		//what it is doing: downloading, pending, wifi, network or retry (WndForkUpdate has a text for each)
		String state();
	}

	public static Download download = null;

	private static final int HEIGHT = 1;
	private static final int TRACK_COLOR = 0x80000000;
	private static final int FILL_COLOR = 0xFFFFFF44;
	private static final int READY_COLOR = 0xFF44FF44;

	private static ColorBlock track;
	private static ColorBlock fill;

	private static int announcedBuild = 0;

	public static boolean ready(){
		return download != null && download.ready();
	}

	//there is a new version: found, downloading or ready
	public static boolean pending(){
		return ready() || (download != null && download.downloading())
				|| com.shatteredpixel.shatteredpixeldungeon.services.updates.Updates.updateAvailable();
	}

	//for the buttons that lead to it
	public static String label(){
		if (ready()) return Messages.get(ForkUpdateBar.class, "install");
		if (download != null && download.downloading()){
			return download.progress() < 0 ? Messages.get(ForkUpdateBar.class, "downloading")
					: Messages.get(ForkUpdateBar.class, "percent", (int)(Math.min(1f, download.progress())*100));
		}
		return Messages.get(ForkUpdateBar.class, "available");
	}

	//called from PixelScene.update()
	public static void update( Scene scene ){
		if (!ready() || announcedBuild == download.build()) return;
		if (scene instanceof GameScene){
			announcedBuild = download.build();
			GLog.p(Messages.get(ForkUpdateBar.class, "ready"));
		}
	}

	//called from PixelScene.draw(), after the scene so the bar is above everything
	public static void draw(){
		if (download == null || PixelScene.uiCamera == null) return;
		boolean ready = download.ready();
		if (!ready && !download.downloading()) return;

		//a new scene clears the graphics buffers: blocks kept from the last one came out several pixels tall,
		//over the health bar
		if (track == null || track.camera != PixelScene.uiCamera){
			track = new ColorBlock(1, HEIGHT, TRACK_COLOR);
			fill = new ColorBlock(1, HEIGHT, 0xFFFFFFFF);
		}
		track.camera = fill.camera = PixelScene.uiCamera;

		float width = PixelScene.uiCamera.width;
		float progress;
		if (ready) {
			progress = 1f;
			fill.hardlight(READY_COLOR);
			//gentle pulse so a finished download is noticeable
			fill.alpha(0.6f + 0.4f*(float)Math.abs(Math.sin(Game.timeTotal*2)));
		} else {
			progress = download.progress();
			fill.hardlight(FILL_COLOR);
			fill.alpha(1f);
			if (progress < 0){
				//size unknown yet: a short segment sweeping across
				float seg = width/6f;
				float x = ((Game.timeTotal*width/2f) % (width + seg)) - seg;
				track.size(width, HEIGHT); track.x = 0; track.y = 0; track.draw();
				fill.size(seg, HEIGHT); fill.x = x; fill.y = 0; fill.draw();
				return;
			}
		}

		track.size(width, HEIGHT); track.x = 0; track.y = 0;
		track.draw();
		fill.size(Math.max(1, width*Math.min(1f, progress)), HEIGHT); fill.x = 0; fill.y = 0;
		fill.draw();
	}

	//in-game menu button, only while there is an update: installs it, or shows how the download goes
	public static RedButton menuButton( final Window wnd ){
		RedButton btn = new RedButton( label() ) {
			private String shown = text();
			@Override
			public void update() {
				super.update();
				String label = label();
				if (!label.equals(shown)) text(shown = label);
			}
			@Override
			protected void onClick() {
				wnd.hide();
				if (ready()) WndForkUpdate.install();
				else GameScene.show(new WndForkUpdate());
			}
		};
		btn.icon(Icons.get(Icons.DATA));
		btn.textColor(Window.TITLE_COLOR);
		return btn;
	}
}
