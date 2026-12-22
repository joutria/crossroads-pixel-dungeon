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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * Dev menu: jump straight to any floor of the way down (1-51 with the new regions, else 1-26).
 * Floors in between are generated when you first visit them.
 */
public class WndDevDepth extends Window {

	private static final int WIDTH      = 120;
	private static final int COLS       = 6;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 1;

	public WndDevDepth(){
		super();

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(DevMenu.class, "depth_title"), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2, 2 );
		PixelScene.align(title);
		add( title );

		float top = title.bottom() + 4;
		float btnWidth = (WIDTH - (COLS - 1) * GAP) / (float)COLS;
		final int maxDepth = (ForkRegions.on() ? 51 : 26) + (com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss.on() ? 15 : 0);
		for (int d = 1; d <= maxDepth; d++){
			final int[] where = ForkRegions.fromDisplay(d);
			RedButton btn = new RedButton( Integer.toString(d), 8 ){
				@Override
				protected void onClick() {
					hide();
					DevMenu.goToDepth(where[0], where[1]);
				}
			};
			if (where[0] == Dungeon.depth && where[1] == Dungeon.branch) btn.textColor(TITLE_COLOR);
			else if (ForkRegions.isRegionBranch(where[1])) btn.textColor(0x88CCFF);
			int i = d - 1;
			btn.setRect( (i % COLS) * (btnWidth + GAP), top + (i / COLS) * (BTN_HEIGHT + GAP), btnWidth, BTN_HEIGHT );
			add( btn );
		}

		int rows = (maxDepth + COLS - 1) / COLS;
		resize( WIDTH, (int)(top + rows * (BTN_HEIGHT + GAP)) );
	}
}
