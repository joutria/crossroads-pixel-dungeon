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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.watabou.noosa.Image;

/** The hero screen's button for the looks; they are chosen on their own screen, SkinsScene. */
public class WndSkins {

	private WndSkins(){}

	/** Among the options of the hero screen. */
	public static class Button extends StyledButton {

		public Button(){
			super(Chrome.Type.BLANK, Messages.get(Skins.class, "title"), 6);
			leftJustify = true;
			icon(new Image(Skins.Skin.ELF.sheet, 0, 90, 12, 15));
		}

		@Override
		protected void onClick(){
			ShatteredPixelDungeon.switchNoFade(SkinsScene.class);
		}
	}
}
