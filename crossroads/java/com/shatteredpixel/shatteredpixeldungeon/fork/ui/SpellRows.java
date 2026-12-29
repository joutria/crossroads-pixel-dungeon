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

import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;

import java.util.List;

//WndClericSpells for the rat king, who knows more spells of one tier than fit side by side: the rest go on in another
//row. SPD places them in one row first, then this moves them. Used to replace SPD's lines there.
public class SpellRows {

	//returns the top of the last row
	public static int place( List<IconButton> spellBtns, int top, int width, int btnSize ){
		int perRow = width / (btnSize + 4);
		for (int first = 0; first < spellBtns.size(); first += perRow) {
			if (first > 0) top += btnSize + 2;
			int last = Math.min(first + perRow, spellBtns.size());
			int left = 2 + (width - (last - first) * (btnSize + 4)) / 2;
			for (IconButton btn : spellBtns.subList(first, last)) {
				btn.setRect(left, top, btnSize, btnSize);
				left += btn.width() + 4;
			}
		}
		return top;
	}
}
