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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * A scrolling list of stats: an icon, a name, a value and maybe a bar, in two columns or one per line, under section
 * titles. Tapping a stat explains it. Used by the tabs of the hero window (WndHero); nothing runs per frame.
 */
public class StatList extends Component {

	public static final int GOOD = 0x44FF44, BAD = 0xFF6644, GREAT = 0xFFDD33, PLAIN = 0xFFFFFF, DIM = 0xAAAAAA;

	private static final int ICON = 16, GAP = 2, BAR = 2, HEADER = 11;
	private static final int BAR_BG = 0xFF1B1C17;

	//icons are made when needed: the list and the explanation window each show their own
	public interface IconSource { Image get(); }

	private ScrollPane pane;
	private Component content;
	private final ArrayList<Row> rows = new ArrayList<>();

	private float rowHeight = 18;

	@Override
	protected void createChildren() {
		content = new Component();
		pane = new ScrollPane(content){
			@Override
			public void onClick( float x, float y ) {
				for (Row r : rows){
					if (r.info != null && r.inside(x, y)){
						Sample.INSTANCE.play(Assets.Sounds.CLICK);
						GameScene.show(new WndTitledMessage(r.source.get(), r.name + ": " + r.text, r.info));
						return;
					}
				}
			}
		};
		add(pane);
	}

	//taller rows, to fill a tab that doesn't need to scroll
	public void rowHeight( float value ){
		rowHeight = value;
	}

	public void clearRows(){
		for (Row r : rows){
			r.destroy();
			content.remove(r);
		}
		rows.clear();
	}

	public void header( String title ){
		put(new Row(title));
	}

	//half a line
	public Row cell( IconSource icon, String name, String value, String info ){
		return put(new Row(icon, name, value, info, false));
	}

	//a whole line
	public Row line( IconSource icon, String name, String value, String info ){
		return put(new Row(icon, name, value, info, true));
	}

	private Row put( Row r ){
		rows.add(r);
		content.add(r);
		return r;
	}

	@Override
	protected void layout() {
		float w = width - 3; //room for the scroll bar
		float half = (int) ((w - GAP) / 2);
		float top = 0;
		boolean right = false;
		for (Row r : rows){
			if (right && r.full){
				right = false;
				top += rowHeight;
			}
			if (r.header){
				if (top > 0) top += 3;
				r.setRect(0, top, w, HEADER);
				top += HEADER;
			} else if (r.full){
				r.setRect(0, top, w, rowHeight);
				top += rowHeight;
			} else {
				r.setRect(right ? half + GAP : 0, top, half, rowHeight);
				if (right) top += rowHeight;
				right = !right;
			}
		}
		if (right) top += rowHeight;
		content.setSize(width, top);
		pane.setRect(x, y, width, height);
	}

	public void toTop(){
		pane.scrollTo(0, 0);
	}

	public static class Row extends Component {

		private final boolean header, full;
		private final IconSource source;
		private final String name, text, info;

		private Image icon;
		private final RenderedTextBlock label;
		private RenderedTextBlock value;
		private ColorBlock back, bar;
		private float from, to;

		private Row( String title ){
			header = full = true;
			source = null;
			text = info = null;
			name = title;
			label = PixelScene.renderTextBlock(title, 7);
			label.hardlight(Window.TITLE_COLOR);
			add(label);
			back = new ColorBlock(1, 1, 0xFF7B8073);
			add(back);
		}

		private Row( IconSource source, String name, String text, String info, boolean full ){
			header = false;
			this.full = full;
			this.source = source;
			this.name = name;
			this.text = text;
			this.info = info;
			icon = source.get();
			add(icon);
			label = PixelScene.renderTextBlock(name, 6);
			label.setHightlighting(false);
			label.hardlight(DIM);
			add(label);
			value = PixelScene.renderTextBlock(text, 6);
			value.setHightlighting(false);
			add(value);
		}

		public Row color( int color ){
			value.hardlight(color);
			return this;
		}

		//a filled bar under the value, from 0 to 1
		public Row bar( float level, int color ){
			return bar(0, level, color);
		}

		public Row bar( float from, float to, int color ){
			this.from = gate(Math.min(from, to));
			this.to = gate(Math.max(from, to));
			back = new ColorBlock(1, 1, BAR_BG);
			add(back);
			bar = new ColorBlock(1, 1, 0xFF000000 | color);
			add(bar);
			return this;
		}

		private static float gate( float v ){
			return Math.max(0, Math.min(1, v));
		}

		//cuts what does not fit, as names are longer in some languages: the explanation window shows all of it
		private static void fit( RenderedTextBlock text, String full, float room ){
			while (text.width() > room && full.length() > 4){
				full = full.substring(0, full.length() - 1);
				text.text(full.trim() + ".");
			}
		}

		@Override
		protected void layout() {
			if (header){
				label.setPos(x, y);
				PixelScene.align(label);
				back.size(Math.max(0, right() - label.right() - 3), 1);
				back.x = label.right() + 3;
				back.y = PixelScene.align(label.top() + label.height() / 2f);
				return;
			}

			icon.x = x + (ICON - icon.width()) / 2f;
			icon.y = y + (ICON - icon.height()) / 2f;
			PixelScene.align(icon);

			float left = x + ICON + GAP;
			float room = right() - left;
			fit(label, name, room);
			label.setPos(left, y);
			PixelScene.align(label);
			fit(value, text, room);
			value.setPos(left, y + (back == null ? 8 : 7));
			PixelScene.align(value);

			if (back != null){
				back.size(room, BAR);
				back.x = left;
				back.y = bar.y = y + ICON - BAR;
				bar.size(room * (to - from), BAR);
				bar.x = left + room * from;
			}
		}
	}
}
