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

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * Lists every fork feature with a checkbox and an info button.
 */
public class WndForkSettings extends Window {

	private static final int WIDTH      = 120;
	private static final int TTL_HEIGHT = 16;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 1;

	public WndForkSettings() {
		super();

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 12 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2 );
		PixelScene.align(title);
		add( title );

		RenderedTextBlock note = PixelScene.renderTextBlock( Messages.get(this, "note"), 6 );
		note.maxWidth(WIDTH);
		note.setPos(0, TTL_HEIGHT);
		PixelScene.align(note);
		add( note );

		float pos = note.bottom() + 2*GAP;
		for (final ForkSettings.Feature f : ForkSettings.Feature.values()) {

			CheckBox cb = new CheckBox( Messages.titleCase(Messages.get(ForkSettings.class, f.key)) ){
				@Override
				protected void onClick() {
					super.onClick();
					ForkSettings.set(f, checked());
				}
			};
			cb.checked( ForkSettings.on(f) );
			cb.setRect( 0, pos, WIDTH-16, BTN_HEIGHT );
			add( cb );

			IconButton info = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.scene().add(
							new WndMessage(Messages.get(ForkSettings.class, f.key + "_desc"))
					);
				}
			};
			info.setRect(cb.right(), pos, 16, BTN_HEIGHT);
			add(info);

			pos = cb.bottom() + GAP;
		}

		//not a gameplay feature: shows the dev menu button in the in-game menu
		CheckBox dev = new CheckBox( Messages.titleCase(Messages.get(ForkSettings.class, "dev_menu")) ){
			@Override
			protected void onClick() {
				super.onClick();
				ForkSettings.devMenu(checked());
			}
		};
		dev.checked( ForkSettings.devMenu() );
		dev.setRect( 0, pos + 2*GAP, WIDTH-16, BTN_HEIGHT );
		add( dev );

		IconButton devInfo = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.scene().add(
						new WndMessage(Messages.get(ForkSettings.class, "dev_menu_desc"))
				);
			}
		};
		devInfo.setRect(dev.right(), dev.top(), 16, BTN_HEIGHT);
		add(devInfo);
		pos = dev.bottom() + GAP;

		resize( WIDTH, (int)pos );
	}
}
