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

import com.shatteredpixel.shatteredpixeldungeon.fork.fate.SocketMarks;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;

//What the fork draws on an item's slot: its gem sockets, and the experience of items that level up
public class SlotMarks {

	private final ItemSlot slot;
	private final SocketMarks sockets = new SocketMarks();
	private GrowthBar growth; //made when needed

	public SlotMarks( ItemSlot slot ){
		this.slot = slot;
		slot.add(sockets);
	}

	//left, bottom and width of the slot without its margins
	public void place( float left, float bottom, float width ){
		sockets.place( left, bottom - sockets.height() );
		if (growth != null) growth.setRect( left + 1, bottom - 1, width - 2, 1 );
	}

	public void item( Item item, float alpha ){
		sockets.item(item);
		sockets.alpha(alpha);
		growth = GrowthBar.update(slot, growth, item, alpha);
	}

	public void alpha( float value ){
		sockets.alpha(value);
		if (growth != null) growth.alpha(value);
	}

	//the slot was opened or locked: the bar keeps its colour
	public void enable( float alpha ){
		sockets.alpha(alpha);
	}

	public void show( boolean on ){
		if (on) slot.add(sockets);
		else    slot.remove(sockets);
	}
}
