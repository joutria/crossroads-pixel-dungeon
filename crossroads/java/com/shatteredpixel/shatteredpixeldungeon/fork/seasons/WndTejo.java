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

package com.shatteredpixel.shatteredpixeldungeon.fork.seasons;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;

/** Three throws: the disc swings from side to side and falls where it is when you tap. */
class WndTejo extends Window {

	private static final int WIDTH = 120, BAR = 14, GAP = 3, BTN_HEIGHT = 18;

	private final SeasonProps.Board board;
	private final ColorBlock disc;
	private final RenderedTextBlock text;
	private final RedButton button;

	//where the disc is, 0 to 1, and which way it goes
	private float at = 0f, way = 1f;
	//seconds left showing where a throw fell
	private float shown = 0f;

	WndTejo( SeasonProps.Board board ){
		super();
		this.board = board;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(this, "title")), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2f, GAP);
		PixelScene.align(title);
		add(title);

		text = PixelScene.renderTextBlock(6);
		text.maxWidth(WIDTH);
		text.setPos(0, title.bottom() + GAP);
		add(text);
		say(Messages.get(this, "body", board.left));

		//clay, gunpowder and bocín: each inner band is worth one point more
		float top = title.bottom() + GAP + 26;
		band(1f, 0xFF5E3A1C, top);
		band(0.65f, 0xFF8A5A2F, top);
		band(0.35f, 0xFFE67FAE, top);
		band(0.12f, 0xFFF2C94C, top);

		disc = new ColorBlock(3, BAR + 4, 0xFFF4F0E6);
		disc.y = top - 2;
		add(disc);

		button = new RedButton(Messages.get(this, "throw")){
			@Override
			protected void onClick(){
				if (board.left <= 0) hide();
				else if (shown <= 0) release();
			}
		};
		button.setRect(0, top + BAR + 2 * GAP, WIDTH, BTN_HEIGHT);
		add(button);

		resize(WIDTH, (int) button.bottom());
	}

	private void band( float share, int color, float top ){
		ColorBlock b = new ColorBlock(WIDTH * share, BAR, color);
		b.x = (WIDTH - b.width()) / 2f;
		b.y = top;
		PixelScene.align(b);
		add(b);
	}

	private void say( String s ){
		text.text(s, WIDTH);
	}

	private void release(){
		int p = board.thrown(Math.abs(at - 0.5f) * 2f);
		shown = 0.9f;
		say(Messages.get(this, "points_" + p) + "\n" + Messages.get(this, "so_far", board.points, board.left));
		if (board.left <= 0) button.text(Messages.get(this, "close"));
	}

	@Override
	public void update(){
		super.update();
		if (shown > 0) shown -= Game.elapsed;
		else if (board.left > 0){
			//each throw a little faster
			at += way * Game.elapsed * (0.8f + 0.25f * (SeasonProps.Board.THROWS - board.left));
			if (at >= 1f){ at = 1f; way = -1f; }
			if (at <= 0f){ at = 0f; way = 1f; }
		}
		disc.x = at * (WIDTH - disc.width());
	}

	@Override
	public void hide(){
		super.hide();
		//throwing takes a turn, however many throws
		if (board.left < SeasonProps.Board.THROWS && Dungeon.hero != null && Dungeon.hero.isAlive() && Dungeon.hero.ready) Dungeon.hero.spendAndNext(1f);
	}
}
