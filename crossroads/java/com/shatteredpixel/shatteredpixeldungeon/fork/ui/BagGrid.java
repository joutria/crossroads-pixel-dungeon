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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkUi;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

import java.util.function.Consumer;

//The grid of WndBag (the inventory window) for the fork: as many columns as it takes for the slots to be as big as
//possible on this screen, room for the load bar, and the helmet and shield slots. Used to be written inside WndBag;
//its sizes are protected there, so they come in as arguments.
public class BagGrid {

	//room for the load bar, under the title
	public static int gridTop( int titleHeight ){
		return titleHeight + ForkUi.loadBarHeight();
	}

	//Picks columns, rows and slot size. The same for every bag, so that the window doesn't change between tabs.
	//current holds SPD's columns, rows, slot width and height, kept if nothing fits. Returns those four,
	//then the window's width and height
	public static int[] fit( int[] current, int slotWidthL, int slotWidthP, int slotHeightL, int slotHeightP, int colsL, int colsP,
							 int margin, int marginHor, int marginVer, int gridTop ){
		int nCols = current[0], nRows = current[1], slotWidth = current[2], slotHeight = current[3];
		boolean land = PixelScene.landscape();
		boolean gear = ForkUi.gearSlots();
		//more items than slots happen when the bigger backpack is switched off during a run
		int slots = 5 + (gear ? 2 : 0) + Math.max(20 + ForkHooks.extraBackpackSlots(),
				ForkUi.mostBagSlots());
		int maxWidth = land ? slotWidthL : slotWidthP;
		int maxHeight = land ? slotHeightL : slotHeightP;
		//a wide screen fits all the worn items in one row
		int from = land ? (gear ? 7 : colsL) : colsP;
		int best = 0;
		for (int cols = from; cols <= (land ? 12 : 7); cols++){
			int rows = (slots + cols - 1) / cols;
			int w = Math.min(maxWidth, (PixelScene.uiCamera.width - marginHor - margin * (cols - 1)) / cols);
			int h = Math.min(maxHeight, (PixelScene.uiCamera.height - marginVer - gridTop - margin * (rows - 1)) / rows);
			if (Math.min(w, h) > best){
				best = Math.min(w, h);
				nCols = cols;
				nRows = rows;
				slotWidth = w;
				slotHeight = h;
			}
		}
		return new int[]{ nCols, nRows, slotWidth, slotHeight,
				slotWidth * nCols + margin * (nCols - 1),
				gridTop + slotHeight * nRows + margin * (nRows - 1) };
	}

	//the helmet and shield slots, after SPD's five worn ones. Returns how many it placed
	public static int placeGear( Belongings stuff, Consumer<Item> placeItem ){
		if (!ForkUi.gearSlots()) return 0;
		placeItem.accept( stuff.helmet != null ? stuff.helmet : new WndBag.Placeholder( ForkItemSprites.FORK_HELMET_HOLDER ) );
		placeItem.accept( stuff.shield != null ? stuff.shield : new WndBag.Placeholder( ForkItemSprites.FORK_SHIELD_HOLDER ) );
		return 2;
	}
}
