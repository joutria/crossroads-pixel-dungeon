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

package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkUi;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.watabou.noosa.Group;

//The title screen's buttons of the fork, placed and added. Used to be written inside TitleScene.
public class TitleButtons {

	private final StyledButton report, update;

	//left, bottom and width of the screen without its cutouts, and where SPD's first button starts
	public TitleButtons( Group scene, Chrome.Type type, float left, float bottom, float width, float firstButton ){
		report = report(scene, type, left + 2, bottom - 16);
		update = update(scene, type, left + (width - 110) / 2f, firstButton - 18);
	}

	//they come and go with SPD's
	public void fade( float alpha ){
		report.enable(alpha != 0); //not a lock: faded out with the rest of the menu
		update.enable(alpha != 0); //not a lock: faded out with the rest of the menu
		report.alpha(alpha);
		update.alpha(alpha);
	}

	//bug report, in the free corner opposite the version
	private static StyledButton report( Group scene, Chrome.Type type, float x, float y ){
		StyledButton btn = ForkUi.titleReportButton(type);
		btn.setRect(x, y, btn.reqWidth() + 4, 14);
		PixelScene.align(btn);
		scene.add(btn);
		return btn;
	}

	//new version, between the title and the buttons. Only seen while there is one
	private static StyledButton update( Group scene, Chrome.Type type, float x, float y ){
		StyledButton btn = ForkUi.titleUpdateButton(type);
		btn.setRect(x, y, 110, 16);
		PixelScene.align(btn);
		scene.add(btn);
		return btn;
	}
}
