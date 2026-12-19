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


package com.shatteredpixel.shatteredpixeldungeon.fork.dev;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * Dev menu: pick a gas, element or terrain, then tap a tile to place it there
 * (most fill the tapped tile and the 8 around it).
 */
public class WndDevElements extends Window {

	private static final int WIDTH = 120;

	public WndDevElements(){
		super();

		int height = (int)Math.min(200, PixelScene.uiCamera.height * 0.8f);

		ScrollingListPane list = new ScrollingListPane();
		add(list);

		list.addTitle(Messages.get(DevMenu.class, "elements_hint"));

		for (final DevMenu.Element e : DevMenu.Element.values()){
			list.addItem(new ScrollingListPane.ListItem(null, null, e.title()){
				@Override
				public boolean onClick( float x, float y ) {
					if (inside(x, y)) {
						hide();
						pickCell(e);
						return true;
					}
					return false;
				}
			});
		}

		resize(WIDTH, height);
		list.setRect(0, 0, WIDTH, height);
	}

	private static void pickCell( final DevMenu.Element e ){
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell != null) DevMenu.place(e, cell);
			}
			@Override
			public String prompt() {
				return Messages.get(DevMenu.class, "place_prompt", e.title());
			}
		});
	}
}
