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
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

//The grid of InventoryPane (the inventory at the bottom of a wide screen) for the fork: rows for the bigger backpack,
//which grow as it fills up, and the helmet and shield slots. Used to be written inside InventoryPane.
public class InventoryGrid {

	private static final int COLS = 10;
	public static final int MAX_SLOTS = 40;

	public static int paneHeight( int spdHeight, int rows, int slotHeight ){
		return spdHeight + (rows - 2) * (slotHeight + 1);
	}

	//helmet and shield take the end of the third row
	private static boolean gearSlot( int cell ){
		return ForkUi.gearSlots() && (cell == 3*COLS-2 || cell == 3*COLS-1);
	}

	public static int neededRows( Bag bag ){
		boolean big = ForkHooks.extraBackpackSlots() > 0;
		boolean gear = ForkUi.gearSlots();
		int min = big || gear ? 3 : 2;
		//always a free slot in sight, up to the last one
		int cells = Math.min(MAX_SLOTS, ForkUi.bagSlots(bag) + (big ? 1 : 0));
		if (gear && cells > 3*COLS - 2) cells += 2;
		return Math.max(min, (cells + COLS - 1) / COLS);
	}

	//slots of the bag on screen. The other bags are as big as the backpack
	public static int shownSlots( Bag bag, int rows ){
		boolean gear = ForkUi.gearSlots();
		return Math.min(Math.max(slotCount(), ForkUi.bagSlots(bag)), rows*COLS - (gear && rows >= 3 ? 2 : 0));
	}

	//puts a slot in its cell of the grid and tells which one is next
	public static int placeSlot( InventorySlot slot, int cell, float x, float y, int slotWidth, int slotHeight ){
		while (gearSlot(cell)) cell++;
		slot.setRect(x + 4 + (cell % COLS)*(slotWidth+1), y + 4 + (1 + cell / COLS)*(slotHeight+1), slotWidth, slotHeight);
		return cell + 1;
	}

	private static int slotCount(){
		return 20 + ForkHooks.extraBackpackSlots();
	}

	//the helmet and shield slots (the 6th and 7th equipped ones) go at the end of the last row. False for SPD's five
	public static boolean placeGear( InventorySlot slot, int n, float x, float y, int slotWidth, int slotHeight ){
		if (n < 5) return false;
		slot.setRect(x + 4 + (n+3)*(slotWidth+1), y + 4 + 3*(slotHeight+1), slotWidth, slotHeight);
		return true;
	}

	public static void showGear( InventorySlot helmet, InventorySlot shield, Belongings stuff ){
		helmet.item(stuff.helmet == null ? new WndBag.Placeholder( ForkItemSprites.FORK_HELMET_HOLDER ) : stuff.helmet);
		shield.item(stuff.shield == null ? new WndBag.Placeholder( ForkItemSprites.FORK_SHIELD_HOLDER ) : stuff.shield);
		helmet.visible = helmet.active = shield.visible = shield.active = ForkUi.gearSlots();
	}

	//the extra rows, with the bigger backpack on. False if slot i isn't shown
	public static boolean showSlot( InventorySlot slot, int i, int shownSlots, boolean backpack ){
		boolean shown = i < 20 || i < shownSlots;
		slot.visible = slot.active = shown;
		if (!shown){
			slot.item(null);
			return false;
		}
		slot.burden(backpack ? ForkUi.slotLoad(i) : 0);
		return true;
	}
}
