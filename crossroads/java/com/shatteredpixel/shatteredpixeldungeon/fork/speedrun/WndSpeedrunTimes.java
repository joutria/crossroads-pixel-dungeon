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

package com.shatteredpixel.shatteredpixeldungeon.fork.speedrun;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Group;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** The fastest won runs, apart from the rankings: here only the time counts. */
public class WndSpeedrunTimes extends Window {

	private static final int WIDTH = 120; //fits the smallest phones (135 wide with the frame)

	//RankingsScene, beside the dailies button: the board, once the timer is on or there are times on it
	public static float addButton( Group scene, float left, float top ){
		if (!Speedrun.on() && Speedrun.board().isEmpty()) return left;
		IconButton btn = new IconButton(Icons.get(Icons.STATS)){
			@Override
			protected void onClick(){
				ShatteredPixelDungeon.scene().addToFront(new WndSpeedrunTimes());
			}

			@Override
			protected String hoverText(){
				return Messages.get(WndSpeedrunTimes.class, "title");
			}
		};
		btn.icon().hardlight(1f, 1f, 0.5f);
		btn.setRect(left, top, 16, 20);
		scene.add(btn);
		return left + 16;
	}

	public WndSpeedrunTimes(){
		super();
		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2, 2);
		PixelScene.align(title);
		add(title);
		float pos = title.bottom() + 4;

		ArrayList<Speedrun.Entry> board = Speedrun.board();
		if (board.isEmpty()){
			RenderedTextBlock none = PixelScene.renderTextBlock(Messages.get(this, Speedrun.on() ? "none" : "none_off"), 6);
			none.maxWidth(WIDTH);
			none.setPos(0, pos);
			add(none);
			pos = none.bottom() + 2;
		} else {
			SimpleDateFormat day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
			for (int i = 0; i < board.size(); i++){
				Speedrun.Entry e = board.get(i);
				StringBuilder line = new StringBuilder();
				line.append(i + 1).append(". _").append(Speedrun.clock(e.seconds)).append("_  ").append(heroName(e.hero));
				line.append("  ").append(day.format(new Date(e.date)));
				if (!"dungeon".equals(e.mode)) line.append("  ").append(Messages.get(this, "mode_" + e.mode));
				if (e.challenges > 0) line.append("  ").append(Messages.get(this, "challenges", e.challenges));
				if (e.daily) line.append("  ").append(Messages.get(this, "daily"));
				else if (e.seeded) line.append("  ").append(Messages.get(this, "seeded"));
				RenderedTextBlock row = PixelScene.renderTextBlock(line.toString(), 6);
				row.maxWidth(WIDTH);
				row.setHightlighting(true, i == 0 ? 0xFFFF44 : TITLE_COLOR);
				row.setPos(0, pos);
				add(row);
				pos = row.bottom() + 2;
			}
		}

		RenderedTextBlock note = PixelScene.renderTextBlock(Messages.get(this, "note"), 6);
		note.maxWidth(WIDTH);
		note.hardlight(0xAAAAAA);
		note.setPos(0, pos + 2);
		add(note);
		pos = note.bottom();

		resize(WIDTH, (int)pos);
	}

	private static String heroName( String cls ){
		try {
			return Messages.titleCase(HeroClass.valueOf(cls).title());
		} catch (Exception e){
			return cls;
		}
	}
}
