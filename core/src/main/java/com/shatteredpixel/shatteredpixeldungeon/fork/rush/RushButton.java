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

package com.shatteredpixel.shatteredpixeldungeon.fork.rush;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

/** Among the options of the hero screen: play the boss rush instead of the dungeon. */
public class RushButton extends StyledButton {

	public RushButton(){
		super(Chrome.Type.BLANK, Messages.get(Rush.class, "title"), 6);
		leftJustify = true;
		icon(Icons.get(Icons.SKULL));
		show();
	}

	//the workshop next to it can take its place
	private boolean shown = false;

	@Override
	public void update(){
		super.update();
		if (shown != Rush.picked) show();
	}

	private void show(){
		shown = Rush.picked;
		if (Rush.picked) icon().hardlight(1f, 1.5f, 0.67f);
		else icon().resetColor();
	}

	@Override
	protected void onClick(){
		ShatteredPixelDungeon.scene().addToFront(new WndOptions(Icons.get(Icons.SKULL), Messages.get(Rush.class, "title"),
				Messages.get(Rush.class, "explain", Rush.COUNT), Messages.get(Rush.class, "rush"), Messages.get(Rush.class, "normal")){
			@Override
			protected void onSelect( int index ){
				Rush.picked = index == 0;
				show();
			}
		});
	}
}
