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

package com.shatteredpixel.shatteredpixeldungeon.fork.update;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.Updates;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.utils.ColorMath;

/**
 * Main menu button for a new version, with how much of it is downloaded. Hidden while there is none.
 */
public class ForkUpdateButton extends StyledButton {

	private String shown = "";

	public ForkUpdateButton( Chrome.Type type ) {
		super(type, "", 7);
		icon(Icons.get(Icons.DATA));
		//the Changes button used to look for updates, now this one does
		if (com.shatteredpixel.shatteredpixeldungeon.SPDSettings.updates()) Updates.checkForUpdate();
		visible = false; //an inactive button would never update and so never show up
	}

	@Override
	public void update() {
		super.update();
		visible = ForkUpdateBar.pending();
		if (!visible) return;

		String label = ForkUpdateBar.label();
		if (!label.equals(shown)){
			shown = label;
			text(label);
		}
		textColor(ForkUpdateBar.ready()
				? ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f)
				: Window.TITLE_COLOR);
	}

	@Override
	protected void onClick() {
		ShatteredPixelDungeon.scene().addToFront(new WndForkUpdate());
	}
}
