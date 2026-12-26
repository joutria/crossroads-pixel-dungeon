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
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;

/** Each look, whose it is, how to get it, and a button to put it on. */
public class WndSkins extends Window {

	private static final int WIDTH = 126, GAP = 3, BTN = 16;

	public WndSkins(){
		super();
		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(Skins.class, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2f, GAP);
		PixelScene.align(title);
		add(title);
		RenderedTextBlock body = PixelScene.renderTextBlock(Messages.get(Skins.class, "body"), 6);
		body.maxWidth(WIDTH);
		body.setPos(0, title.bottom() + GAP);
		add(body);
		float y = body.bottom() + 2*GAP;

		for (final Skins.Skin s : Skins.Skin.values()){
			final boolean mine = s.unlocked() || DeviceCompat.isDebug(), on = Skins.worn(s.cls) == s;
			Image look = new Image(s.sheet, 0, 90, 12, 15);
			look.scale.set(2);
			look.x = 1;
			look.y = y;
			if (!mine) look.hardlight(0.25f, 0.25f, 0.3f);
			add(look);
			RenderedTextBlock text = PixelScene.renderTextBlock("_" + s.title() + "_ (" + Messages.titleCase(s.cls.title()) + ")\n"
					+ (mine ? s.desc() : s.goal()), 6);
			text.maxWidth(WIDTH - 30);
			text.setPos(29, y);
			PixelScene.align(text);
			add(text);
			y = Math.max(y + 30, text.bottom()) + GAP;
			if (!mine) {
				y += GAP;
				continue;
			}
			RedButton wear = new RedButton(Messages.get(Skins.class, on ? "take_off" : "wear"), 7){
				@Override
				protected void onClick(){
					super.onClick();
					Skins.wear(s.cls, on ? null : s);
					//the heroes on this screen are drawn again
					ShatteredPixelDungeon.switchNoFade(HeroSelectScene.class);
				}
			};
			if (on) wear.textColor(TITLE_COLOR);
			wear.setRect(0, y, WIDTH, BTN);
			add(wear);
			y = wear.bottom() + 2*GAP;
		}
		resize(WIDTH, (int) Math.ceil(y - GAP));
	}

	/** Among the options of the hero screen. */
	public static class Button extends StyledButton {

		public Button(){
			super(Chrome.Type.BLANK, Messages.get(Skins.class, "title"), 6);
			leftJustify = true;
			icon(new Image(Skins.Skin.ELF.sheet, 0, 90, 12, 15));
		}

		@Override
		protected void onClick(){
			ShatteredPixelDungeon.scene().addToFront(new WndSkins());
		}
	}
}
