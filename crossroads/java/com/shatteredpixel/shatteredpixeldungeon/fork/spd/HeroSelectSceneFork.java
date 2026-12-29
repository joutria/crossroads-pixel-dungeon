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

package com.shatteredpixel.shatteredpixeldungeon.fork.spd;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

import java.util.ArrayList;

//HeroSelectScene with more classes than SPD has: smaller buttons in more rows. SPD places its buttons first,
//then these move them. Used to be written inside HeroSelectScene; SPD's HeroBtn sizes are passed in, as that
//class is private to the scene.
public class HeroSelectSceneFork {

	public static boolean manyHeroes( ArrayList<StyledButton> heroBtns ){
		return heroBtns.size() > 12;
	}

	public static void rowsInLandscape( ArrayList<StyledButton> heroBtns, RectF insets, float leftArea, int btnHeight, float curY,
										int minWidth, int heroBtnHeight ){
		boolean many = manyHeroes(heroBtns);
		int cols = (int)Math.ceil(heroBtns.size()/(many ? 3f : 2f));
		int btnWidth = Math.max(minWidth, Math.min(minWidth + 15, (int)((leftArea - 4) / cols) - 1));
		if (many) btnHeight -= heroBtnHeight - 20;

		float curX = insets.left + (leftArea - btnWidth * cols + (cols-1))/2f;
		int count = 0;
		for (int i = 0; i < heroBtns.size(); i++){
			StyledButton button = heroBtns.get(i);
			button.setRect(curX, curY, btnWidth, btnHeight);
			PixelScene.align(button);
			curX += btnWidth+1;
			count++;
			if (count >= cols){
				curX -= btnWidth*count + count;
				curY += btnHeight+1;
				int left = heroBtns.size() - i - 1;
				if (left < cols){
					curX += (cols - left) * (btnWidth+1)/2f;
				}
				count = 0;
			}
		}
	}

	public static void rowsInPortrait( ArrayList<StyledButton> heroBtns, RectF insets, float w, float h, int minWidth, int heroBtnHeight,
									   RenderedTextBlock title, Component btnOptions, Component optionsPane ){
		int fit = Math.max(6, (int)(w / minWidth));
		int rows = heroBtns.size() > 6 ? Math.max(2, (heroBtns.size() + fit - 1) / fit) : 1;
		int perRow = (heroBtns.size() + rows - 1) / rows;

		int btnWidth = minWidth;
		float curX = insets.left + (w - btnWidth * perRow) / 2f;
		if (curX > 0) {
			btnWidth += Math.min(curX / (perRow / 2f), 15);
			curX = insets.left + (w - btnWidth * perRow) / 2f;
		}
		float rowStartX = curX;
		float curY = insets.top + h - heroBtnHeight * rows + 3;

		int inRow = 0;
		for (int i = 0; i < heroBtns.size(); i++){
			boolean lastRow = curY >= insets.top + h - heroBtnHeight;
			heroBtns.get(i).setRect(curX, curY, btnWidth, heroBtnHeight + (lastRow ? insets.bottom : 0));
			curX += btnWidth;
			inRow++;
			if (inRow >= perRow){
				inRow = 0;
				curY += heroBtnHeight;
				int left = Math.min(perRow, heroBtns.size() - i - 1);
				curX = rowStartX + (perRow - left) * btnWidth / 2f;
			}
		}

		StyledButton first = heroBtns.get(0);
		title.setPos(insets.left + (w - title.width()) / 2f, first.top() - title.height() - 4);
		btnOptions.setRect(first.left() + 16, first.top()-16, 20, 21);
		optionsPane.setPos(first.left(), 0);
	}
}
