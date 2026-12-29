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
package com.shatteredpixel.shatteredpixeldungeon.fork.hero;

import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

/** What the hero's combat style does, whether it readies itself, and which one the Rat King uses. */
public class WndCombatStyle extends Window {

	private static final int WIDTH = 130;
	private static final int BTN   = 18;
	private static final int GAP   = 3;

	public WndCombatStyle(){
		final Hero hero = Dungeon.hero;
		final CombatStyle.Style style = CombatStyle.style(hero);
		CombatStyle.setExplained(style);

		IconTitle title = new IconTitle(style.icon(), Messages.titleCase(style.title()));
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		float pos = title.bottom() + GAP;

		CombatStyle.Style[] choices = CombatStyle.choices(hero);
		if (choices.length > 1){
			float w = WIDTH / (float) choices.length;
			for (int i = 0; i < choices.length; i++){
				final CombatStyle.Style s = choices[i];
				RedButton pick = new RedButton(""){
					@Override
					protected void onClick() {
						CombatStyle.choose(hero, s);
						hide();
						GameScene.show(new WndCombatStyle());
					}
					@Override
					protected String hoverText() {
						return Messages.titleCase(s.title());
					}
				};
				pick.icon(s.icon());
				pick.icon().alpha(s == style ? 1f : 0.4f);
				pick.setRect(i * w, pos, w, BTN + 2);
				add(pick);
			}
			pos += BTN + 2 + GAP;
		}

		int left = CombatStyle.cooldown(hero);
		String text = style.desc();
		if (style == CombatStyle.Style.DOUBLE) text += CombatStyle.subclassInfo(hero.subClass);
		text += "\n\n" + Messages.get(this, "how", style.recharge);
		if (left > 0) text += "\n\n" + Messages.get(this, "left", left);
		RenderedTextBlock body = PixelScene.renderTextBlock(text, 6);
		body.maxWidth(WIDTH);
		body.setPos(0, pos);
		add(body);
		pos = body.bottom() + 2*GAP;

		final RedButton use = new RedButton(useText(hero)){
			@Override
			protected void onClick() {
				hide();
				if (hero.ready && hero.isAlive()) CombatStyle.toggle(hero);
			}
		};

		if (style.canBeAutomatic()){
			CheckBox auto = new CheckBox(Messages.get(this, "automatic")){
				@Override
				protected void onClick() {
					super.onClick();
					CombatStyle.automatic(hero, checked());
					//ticking it readies the style at once: the button below must not put it away again
					use.text(useText(hero));
				}
			};
			auto.checked(CombatStyle.automatic(hero));
			auto.setRect(0, pos, WIDTH, BTN);
			add(auto);
			pos = auto.bottom() + GAP;
		}

		Locks.set(use, left == 0, Messages.get(this, "left", left));
		use.setRect(0, pos, WIDTH, BTN);
		add(use);

		resize(WIDTH, (int) use.bottom());
	}

	private String useText( Hero hero ){
		return Messages.get(this, CombatStyle.armed(hero) ? "put_away" : "ready");
	}
}
