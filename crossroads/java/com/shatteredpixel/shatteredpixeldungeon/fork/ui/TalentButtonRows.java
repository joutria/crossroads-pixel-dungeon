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

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;

import java.util.List;

//TalentsPane's choice of talents (a subclass, an armor ability...) in rows when they don't fit side by side: the fork
//has more to pick from. SPD places them in one row first, then this moves them. Used to replace SPD's lines there.
public class TalentButtonRows {

	//returns the bottom of the last row
	public static float place( List<TalentButton> buttons, float x, float width, float top ){
		int perRow = buttons.size();
		if (width >= TalentButton.WIDTH && perRow*TalentButton.WIDTH > width){
			int rows = (int)Math.ceil(perRow / (float)(int)(width/TalentButton.WIDTH));
			perRow = (int)Math.ceil(perRow / (float)rows);
		}
		float rowTop = top;
		for (int first = 0; first < buttons.size(); first += perRow){
			int inRow = Math.min(perRow, buttons.size() - first);
			float gap = (width - inRow*TalentButton.WIDTH)/(inRow+1);
			float left = x + gap;
			for (TalentButton btn : buttons.subList(first, first + inRow)){
				btn.setPos(left, rowTop);
				PixelScene.align(btn);
				left += btn.width() + gap;
			}
			rowTop += TalentButton.HEIGHT + 2;
		}
		return buttons.get(buttons.size()-1).bottom();
	}
}
