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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

/** The calendar: when each holiday comes and what it brings, and which one to keep on all year. */
public class WndSeasons extends Window {

	private static final int WIDTH_P = 126, WIDTH_L = 200, BTN_HEIGHT = 16, ROW = 23, GAP = 2;

	public WndSeasons(){
		super();
		final int cols = PixelScene.landscape() ? 2 : 1;
		final int width = cols == 2 ? WIDTH_L : WIDTH_P;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((width - title.width()) / 2f, GAP);
		PixelScene.align(title);
		add(title);

		RenderedTextBlock body = PixelScene.renderTextBlock(Messages.get(this, "body"), 6);
		body.maxWidth(width);
		body.setPos(0, title.bottom() + 2 * GAP);
		PixelScene.align(body);
		add(body);

		RedButton auto = new RedButton(Messages.get(this, "auto"), 7){
			@Override
			protected void onClick(){
				super.onClick();
				pick(null);
			}
		};
		if (Season.chosen() == null) auto.textColor(TITLE_COLOR);
		auto.setRect(0, body.bottom() + 2 * GAP, width, BTN_HEIGHT);
		add(auto);

		//what is on now goes first, and then the rest as they come
		final ArrayList<Season> now = Season.active(), list = new ArrayList<>(Arrays.asList(Season.values()));
		final HashMap<Season, Long> when = new HashMap<>();
		for (Season s : list) when.put(s, now.contains(s) ? 0 : s.next()[0].getTimeInMillis());
		Collections.sort(list, (a, b) -> Long.compare(when.get(a), when.get(b)));

		Component content = new Component();
		final float w = (width - (cols - 1) * GAP) / (float) cols;
		for (int i = 0; i < list.size(); i++){
			Season s = list.get(i);
			float x = i % cols * (w + GAP), y = i / cols * ROW;
			if (i >= cols){
				ColorBlock line = new ColorBlock(w, 1, 0xFF222222);
				line.x = x;
				line.y = y;
				content.add(line);
			}
			Image icon = new ItemSprite(s.image());
			icon.x = x + (16 - icon.width()) / 2f;
			icon.y = y + 1 + (ROW - icon.height()) / 2f;
			PixelScene.align(icon);
			content.add(icon);
			RenderedTextBlock text = PixelScene.renderTextBlock(s.title() + "\n" + s.dates(), 6);
			text.maxWidth((int) w - 20);
			if (now.contains(s)) text.hardlight(TITLE_COLOR);
			text.setPos(x + 19, y + 1 + (ROW - text.height()) / 2f);
			PixelScene.align(text);
			content.add(text);
		}
		int rows = (list.size() + cols - 1) / cols;
		content.setSize(width, rows * ROW + 1);

		float top = auto.bottom() + 2 * GAP;
		//half a row in sight shows that there is more below
		float tall = Math.min(content.height(), Math.min(170, PixelScene.uiCamera.height * 0.85f - top));
		tall = Math.min(content.height(), (float) Math.floor(tall / ROW - 0.5f) * ROW + ROW / 2f);
		resize(width, (int) Math.ceil(top + tall));

		ScrollPane pane = new ScrollPane(content){
			@Override
			public void onClick( float x, float y ){
				int i = (int) (y / ROW) * cols + (int) (x / (w + GAP));
				if (y < 0 || x < 0 || i >= list.size()) return;
				Sample.INSTANCE.play(Assets.Sounds.CLICK);
				WndSeasons.this.show(list.get(i));
			}
		};
		add(pane);
		pane.setRect(0, top, width, tall);
	}

	private void show( final Season s ){
		final boolean kept = Season.chosen() == s;
		ShatteredPixelDungeon.scene().addToFront(new WndOptions(new ItemSprite(s.image()), s.title(),
				s.dates() + "\n\n" + s.desc(), Messages.get(this, kept ? "stop" : "keep"), Messages.get(this, "back")){
			@Override
			protected void onSelect( int index ){
				if (index == 0) pick(kept ? null : s);
			}
		});
	}

	//shows the choice by making the window again
	private void pick( Season s ){
		Season.choose(s);
		hide();
		ShatteredPixelDungeon.scene().addToFront(new WndSeasons());
	}

	public static RedButton button(){
		RedButton btn = new RedButton(Messages.get(WndSeasons.class, "button"), 9){
			@Override
			protected void onClick(){
				super.onClick();
				ShatteredPixelDungeon.scene().addToFront(new WndSeasons());
			}
		};
		btn.icon(new ItemSprite(ForkItemSprites.SEASON_CALENDAR));
		return btn;
	}
}
