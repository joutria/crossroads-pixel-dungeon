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

package com.shatteredpixel.shatteredpixeldungeon.fork.challenges;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;

import java.util.EnumSet;

/**
 * Our challenges, by group, so that each list fits a phone. Opened from Shattered's challenge window: on the hero screen
 * they are chosen for the next runs, and during a run they show the run's own.
 */
public class WndMoreChallenges extends Window {

	static final int WIDTH = 120;     //the width of Shattered's challenge window
	private static final int TTL_HEIGHT = 16;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP = 1;

	//WndChallenges: the button under Shattered's nine. During a run only that run's are shown,
	//so the window of another run (rankings, saved games) doesn't get one
	public static float addButton( Window wnd, final boolean editable, float pos ){
		if (!editable && !(ShatteredPixelDungeon.scene() instanceof GameScene && Dungeon.hero != null)) return pos;
		int n = editable ? MoreChallenges.chosen().size() : MoreChallenges.count();
		RedButton btn = new RedButton( Messages.get(WndMoreChallenges.class, "button", n) ){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront(new WndMoreChallenges(editable));
			}
		};
		btn.icon(Icons.get(n > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
		btn.setRect(0, pos + 2*GAP, WIDTH, BTN_HEIGHT);
		wnd.add(btn);
		return btn.bottom();
	}

	public WndMoreChallenges( boolean editable ){
		this(editable, null);
	}

	public WndMoreChallenges( final boolean editable, final MoreChallenges.Group group ){
		super();

		String ttl = group == null ? Messages.get(this, "title") : Messages.get(this, group.key());
		RenderedTextBlock title = PixelScene.renderTextBlock( ttl, group == null ? 12 : 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2 );
		PixelScene.align(title);
		add( title );

		float pos = TTL_HEIGHT;
		EnumSet<MoreChallenges.Chal> set = editable ? MoreChallenges.chosen() : MoreChallenges.active();

		if (group == null){
			RenderedTextBlock note = PixelScene.renderTextBlock( Messages.get(this, editable ? "note" : "note_run"), 6 );
			note.maxWidth(WIDTH);
			note.setPos(0, pos);
			PixelScene.align(note);
			add( note );
			pos = note.bottom() + 3*GAP;

			for (final MoreChallenges.Group g : MoreChallenges.Group.values()){
				int on = 0, all = 0;
				for (MoreChallenges.Chal c : MoreChallenges.Chal.values()){
					if (c.group != g) continue;
					all++;
					if (set.contains(c)) on++;
				}
				RedButton btn = new RedButton( Messages.get(this, g.key()) + " (" + on + "/" + all + ")" ){
					@Override
					protected void onClick() {
						hide();
						ShatteredPixelDungeon.scene().addToFront(new WndMoreChallenges(editable, g));
					}
				};
				btn.setRect(0, pos, WIDTH, BTN_HEIGHT);
				add(btn);
				pos = btn.bottom() + GAP;
			}

			if (editable && !set.isEmpty()){
				RedButton clear = new RedButton( Messages.get(this, "clear") ){
					@Override
					protected void onClick() {
						MoreChallenges.clearChosen();
						hide();
						ShatteredPixelDungeon.scene().addToFront(new WndMoreChallenges(true));
					}
				};
				clear.setRect(0, pos + 2*GAP, WIDTH, BTN_HEIGHT);
				add(clear);
				pos = clear.bottom() + GAP;
			}

		} else {
			for (final MoreChallenges.Chal c : MoreChallenges.Chal.values()){
				if (c.group != group) continue;
				CheckBox cb = new CheckBox( Messages.titleCase(Messages.get(MoreChallenges.class, c.key())) ){
					@Override
					protected void onClick() {
						super.onClick();
						MoreChallenges.choose(c, checked());
					}
				};
				cb.checked( set.contains(c) );
				cb.active = editable;
				cb.setRect(0, pos, WIDTH - 16, BTN_HEIGHT);
				add(cb);

				IconButton info = new IconButton(Icons.get(Icons.INFO)){
					@Override
					protected void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().addToFront(
								new WndMessage(Messages.get(MoreChallenges.class, c.key() + "_desc")));
					}
				};
				info.setRect(cb.right(), pos, 16, BTN_HEIGHT);
				add(info);
				pos = cb.bottom() + GAP;
			}
		}

		resize( WIDTH, (int)pos );
	}
}
