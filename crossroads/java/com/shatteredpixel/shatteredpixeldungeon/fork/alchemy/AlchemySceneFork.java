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

package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

//AlchemyScene with five slots in two columns, and a line above them that can say what a recipe lacks.
//Used to be written inside AlchemyScene; its slots are private classes there, so they come in as Components.
public class AlchemySceneFork {

	//the text can be wider than SPD's and change later. Returns where its bottom stays
	public static int placeText( RenderedTextBlock desc, int top, int pw, int w, boolean guideOpen ){
		desc.maxWidth(!guideOpen ? Math.max(pw, Math.min(w - 10, 200)) : pw);
		return top + (int)Math.ceil(desc.height());
	}

	//the line above the slots, null for the usual one. Longer texts grow upwards
	public static void showText( RenderedTextBlock desc, int descBottom, String text, float centerX ){
		desc.text(text == null ? Messages.get(AlchemyScene.class, "text") : text);
		desc.hardlight(text == null ? 0xFFFFFF : 0xFFFF44);
		desc.setPos(Math.max(0, centerX - desc.width()/2f), descBottom - desc.height());
		PixelScene.align(desc);
	}

	//SPD places everything for one column of three slots, this makes room for the second one
	public static void placeColumns( NinePatch inputBG, int left, int pw, int btnSize, int rows,
									 Component[] inputs, Component cancel, Component repeat, Component combine, Component output ){
		int edge = Math.max(0, Math.min(6, (pw - 132)/3));
		inputBG.x = left + edge;
		inputBG.size(2*btnSize + 2 + 8, rows*btnSize + 4 + 8);

		float top = inputBG.y + 4;
		for (int i = 0; i < inputs.length; i++){
			int col = i / rows, row = i % rows;
			//the second column has one less, so it sits half a slot lower
			inputs[i].setRect(left + edge + 4 + col*(btnSize + 2),
					top + row*(btnSize + 2) + col*(btnSize + 2)/2f, btnSize, btnSize);
		}

		cancel.setPos(left + edge + 2, cancel.top());
		repeat.setPos(left + edge + 18, repeat.top());

		float outLeft = left + pw - btnSize - Math.min(10, edge + 1);
		float inRight = inputBG.x + inputBG.width();
		combine.setRect((inRight + outLeft - 30)/2f, inputs[1].top()+5, 30, inputs[1].height()-10);
		output.setRect(outLeft, inputs[1].top(), btnSize, btnSize);
	}
}
