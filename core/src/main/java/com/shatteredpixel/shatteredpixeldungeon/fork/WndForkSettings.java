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
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;

/**
 * The fork's feature switches. The main window lists the feature groups and the dev menu
 * switch; each group opens its own window with a checkbox and an info button per feature,
 * which keeps every window short enough for a phone screen.
 */
public class WndForkSettings extends Window {

	private static final int WIDTH_P    = 120;
	private static final int WIDTH_L    = 210;
	private static final int TTL_HEIGHT = 16;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 1;

	public WndForkSettings() {
		this(null);
	}

	public WndForkSettings( final ForkSettings.Group group ) {
		super();

		//landscape phones are short, so buttons go in two columns there
		final int cols = PixelScene.landscape() ? 2 : 1;
		final int WIDTH = cols == 2 ? WIDTH_L : WIDTH_P;
		final int colWidth = (WIDTH - (cols-1)*2) / cols;
		int i = 0;

		String ttl = group == null ? Messages.get(this, "title") : Messages.get(ForkSettings.class, group.key);
		RenderedTextBlock title = PixelScene.renderTextBlock( ttl, group == null ? 12 : 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2 );
		PixelScene.align(title);
		add( title );

		float pos = TTL_HEIGHT;

		if (group == null) {
			RenderedTextBlock note = PixelScene.renderTextBlock( Messages.get(this, "note"), 6 );
			note.maxWidth(WIDTH);
			note.setPos(0, pos);
			PixelScene.align(note);
			add( note );
			pos = note.bottom() + 2*GAP;

			for (final ForkSettings.Group g : ForkSettings.Group.values()) {
				RedButton btn = new RedButton( Messages.get(ForkSettings.class, g.key) ){
					@Override
					protected void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().addToFront(new WndForkSettings(g));
					}
				};
				btn.setRect((i % cols) * (colWidth + 2), pos + (i / cols) * (BTN_HEIGHT + GAP), colWidth, BTN_HEIGHT);
				add(btn);
				i++;
			}
			pos += ((i + cols - 1) / cols) * (BTN_HEIGHT + GAP);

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
			addInfo(dev, "dev_menu_desc");
			pos = dev.bottom() + GAP;

		} else {
			for (final ForkSettings.Feature f : ForkSettings.Feature.values()) {
				if (f.group != group) continue;

				CheckBox cb = new CheckBox( Messages.titleCase(Messages.get(ForkSettings.class, f.key)) ){
					@Override
					protected void onClick() {
						super.onClick();
						ForkSettings.set(f, checked());
					}
				};
				cb.checked( ForkSettings.on(f) );
				cb.setRect( (i % cols) * (colWidth + 2), pos + (i / cols) * (BTN_HEIGHT + GAP), colWidth-16, BTN_HEIGHT );
				add( cb );
				addInfo(cb, f.key + "_desc");
				i++;
			}
			pos += ((i + cols - 1) / cols) * (BTN_HEIGHT + GAP);
		}

		resize( WIDTH, (int)pos );
	}

	private void addInfo( CheckBox cb, final String descKey ){
		IconButton info = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.scene().add(
						new WndMessage(Messages.get(ForkSettings.class, descKey))
				);
			}
		};
		info.setRect(cb.right(), cb.top(), 16, BTN_HEIGHT);
		add(info);
	}
}
