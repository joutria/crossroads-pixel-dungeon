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

package com.shatteredpixel.shatteredpixeldungeon.fork.skills;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;

/** The abilities the hero knows, one row each. A row opens the ability with its Use and Quickslot buttons. */
public class WndSkills extends Window {

	private static final int WIDTH = 120, ROW = 20, GAP = 2;

	public WndSkills( Skills skills ){
		super();

		IconTitle title = new IconTitle(new BuffIcon(skills, true), Messages.titleCase(skills.name()));
		title.setRect(0, 0, WIDTH, 0);
		add(title);

		RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(WndSkills.class, "text"), 6);
		text.maxWidth(WIDTH);
		text.setPos(0, title.bottom() + GAP*2);
		add(text);

		float y = text.bottom() + GAP*2;
		for (final Skill skill : skills.known()){
			ItemButton icon = new ItemButton(){
				@Override
				protected void onClick(){
					open(skill);
				}
			};
			icon.item(skill);
			icon.setRect(0, y, ROW, ROW);
			add(icon);

			RedButton name = new RedButton(Messages.titleCase(skill.name()), 8){
				@Override
				protected void onClick(){
					open(skill);
				}
			};
			name.setRect(ROW + GAP, y, WIDTH - ROW - GAP, ROW);
			add(name);
			y += ROW + GAP;
		}

		resize(WIDTH, (int) y);
	}

	private void open( Skill skill ){
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		GameScene.show(new WndUseItem(this, skill));
	}
}
