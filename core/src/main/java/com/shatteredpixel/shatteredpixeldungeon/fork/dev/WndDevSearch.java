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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Dev menu: finds anything in the dev menu by name, by what it does ("contra veneno"), by topic and by kind.
 * The search is remembered while the game runs.
 */
public class WndDevSearch extends Window {

	private static final int BAR_HEIGHT = 18;
	private static final int GAP        = 2;
	private static final int PAGE       = 40; //results shown at once: long lists are slow to build

	private static String query = "";
	private static DevTopic topic = null;
	private static DevCatalog.Kind kind = null;

	private final int width = PixelScene.landscape() ? 200 : 128;
	private ScrollingListPane list;
	private ArrayList<DevCatalog.Result> results;
	private int shown = 0;

	public static void open(){
		GameScene.show(new WndDevSearch());
	}

	private void reopen(){
		hide();
		open();
	}

	public WndDevSearch(){
		super();

		boolean empty = query.isEmpty() && topic == null && kind == null;

		RedButton bar = new RedButton( query.isEmpty() ? Messages.get(this, "placeholder") : query, 8 ){
			@Override
			protected void onClick() {
				askText();
			}
		};
		bar.icon(Icons.MAGNIFY.get());
		if (!query.isEmpty()) bar.textColor(TITLE_COLOR);
		add(bar);
		bar.setRect(0, 0, empty ? width : width - BAR_HEIGHT - GAP, BAR_HEIGHT);

		if (empty){
			resize(width, (int)Math.ceil(topicGrid(this, bar.bottom() + GAP, false)));
			return;
		}

		RedButton clear = new RedButton(""){
			@Override
			protected void onClick() {
				query = "";
				topic = null;
				kind = null;
				reopen();
			}
			@Override
			protected String hoverText() {
				return Messages.get(WndDevSearch.class, "clear");
			}
		};
		clear.icon(Icons.CLOSE.get());
		add(clear);
		clear.setRect(width - BAR_HEIGHT, 0, BAR_HEIGHT, BAR_HEIGHT);

		RedButton topicBtn = new RedButton( Messages.get(this, "topic", topic == null ? Messages.get(this, "any") : topic.title()), 7 ){
			@Override
			protected void onClick() {
				chooseTopic();
			}
		};
		if (topic != null) topicBtn.textColor(TITLE_COLOR);
		add(topicBtn);
		topicBtn.setRect(0, bar.bottom() + GAP, (width - GAP) / 2f, BAR_HEIGHT);

		RedButton kindBtn = new RedButton( Messages.get(this, "kind", kind == null ? Messages.get(this, "any") : kind.title()), 7 ){
			@Override
			protected void onClick() {
				chooseKind();
			}
		};
		if (kind != null) kindBtn.textColor(TITLE_COLOR);
		add(kindBtn);
		kindBtn.setRect((width + GAP) / 2f, topicBtn.top(), (width - GAP) / 2f, BAR_HEIGHT);

		results = DevCatalog.search(query, topic, kind);

		float top = topicBtn.bottom() + GAP;
		int height = (int)Math.min(220, PixelScene.uiCamera.height * 0.85f);

		if (results.isEmpty()){
			RenderedTextBlock none = PixelScene.renderTextBlock(Messages.get(this, "none"), 7);
			none.maxWidth(width);
			none.setPos(0, top + 4);
			add(none);
			resize(width, (int)none.bottom() + 4);
			return;
		}

		list = new ScrollingListPane();
		add(list);
		more();
		resize(width, height);
		list.setRect(0, top, width, height - top);
	}

	//adds the next page of results to the list
	private void more(){
		int end = Math.min(results.size(), shown + PAGE);
		for (; shown < end; shown++){
			final DevCatalog.Result r = results.get(shown);
			if (shown == 0 || !section(r).equals(section(results.get(shown - 1)))){
				int count = 0;
				for (DevCatalog.Result other : results) if (section(other).equals(section(r))) count++;
				list.addTitle(section(r) + " (" + count + ")");
			}
			list.addItem(new Row(r));
		}
		if (shown < results.size()){
			list.addItem(new ScrollingListPane.ListItem(Icons.PLUS.get(), null,
					Messages.get(this, "more", results.size() - shown)){
				private boolean used = false;
				{ hardlight(TITLE_COLOR); }

				@Override
				public boolean onClick( float x, float y ) {
					if (used || !inside(x, y)) return false;
					used = true;
					label.text(Messages.get(WndDevSearch.class, "more_above"));
					more();
					return true;
				}
			});
		}
	}

	private static String section( DevCatalog.Result r ){
		return r.relation == null ? r.entry.kind.title() : Messages.get(WndDevSearch.class, "rel_" + r.relation.name());
	}

	private void askText(){
		GameScene.show(new WndTextInput(Messages.get(this, "ask"), Messages.get(this, "ask_hint"), query, 40, false,
				Messages.get(this, "go"), Messages.get(DevMenu.class, "cancel")){
			@Override
			public void onSelect( boolean positive, String text ) {
				if (!positive) return;
				query = text.trim();
				reopen();
			}
		});
	}

	private void chooseTopic(){
		Window w = new Window();
		w.resize(width, (int)Math.ceil(topicGrid(w, 0, true)));
		GameScene.show(w);
	}

	private void chooseKind(){
		ArrayList<Choice> choices = new ArrayList<>();
		int[] counts = new int[DevCatalog.Kind.values().length];
		HashSet<DevCatalog.Entry> found = new HashSet<>(); //a result can be in two sections
		for (DevCatalog.Result r : DevCatalog.search(query, topic, null)){
			if (found.add(r.entry)) counts[r.entry.kind.ordinal()]++;
		}
		int total = found.size();
		choices.add(new Choice(Messages.get(this, "any") + " (" + total + ")", kind == null, new Runnable() {
			@Override
			public void run() {
				kind = null;
			}
		}));
		for (final DevCatalog.Kind k : DevCatalog.Kind.values()){
			if (counts[k.ordinal()] == 0) continue;
			choices.add(new Choice(k.title() + " (" + counts[k.ordinal()] + ")", kind == k, new Runnable() {
				@Override
				public void run() {
					kind = k;
				}
			}));
		}
		Window w = new Window();
		w.resize(width, (int)Math.ceil(grid(w, 0, choices)));
		GameScene.show(w);
	}

	// ---- grids of choices ----

	private static class Choice {
		final String label;
		final boolean chosen;
		final Runnable set;

		Choice( String label, boolean chosen, Runnable set ){
			this.label = label;
			this.chosen = chosen;
			this.set = set;
		}
	}

	private float topicGrid( Window w, float top, boolean withAny ){
		ArrayList<Choice> dangers = new ArrayList<>(), uses = new ArrayList<>();
		for (final DevTopic t : DevTopic.values()){
			(t.danger() ? dangers : uses).add(new Choice(t.title(), topic == t, new Runnable() {
				@Override
				public void run() {
					topic = t;
				}
			}));
		}
		if (withAny){
			uses.add(new Choice(Messages.get(this, "any"), topic == null, new Runnable() {
				@Override
				public void run() {
					topic = null;
				}
			}));
		}
		top = grid(w, title(w, top, "dangers"), dangers);
		return grid(w, title(w, top + GAP, "uses"), uses);
	}

	private float title( Window w, float top, String key ){
		RenderedTextBlock txt = PixelScene.renderTextBlock(Messages.get(this, key), 7);
		txt.hardlight(TITLE_COLOR);
		txt.setPos(0, top + 1);
		PixelScene.align(txt);
		w.add(txt);
		return txt.bottom() + GAP;
	}

	private float grid( final Window w, float top, List<Choice> choices ){
		int cols = PixelScene.landscape() ? 3 : 2;
		float cell = (width - GAP * (cols - 1)) / (float)cols;
		int h = BAR_HEIGHT - 2;
		ArrayList<RedButton> buttons = new ArrayList<>();
		for (final Choice c : choices){
			RedButton btn = new RedButton(c.label, 7){
				@Override
				protected void onClick() {
					c.set.run();
					if (w != WndDevSearch.this) w.hide();
					reopen();
				}
			};
			if (c.chosen) btn.textColor(TITLE_COLOR);
			btn.multiline = true;
			w.add(btn);
			btn.setSize(cell, h);
			h = Math.max(h, (int)Math.ceil(btn.reqHeight())); //all as tall as the longest label needs
			buttons.add(btn);
		}
		for (int i = 0; i < buttons.size(); i++){
			buttons.get(i).setRect((i % cols) * (cell + GAP), top + (i / cols) * (h + GAP), cell, h);
		}
		return top + ((buttons.size() + cols - 1) / cols) * (h + GAP);
	}

	/** One result: its icon, its name and, below, the list it belongs to. */
	private class Row extends ScrollingListPane.ListItem {

		private final DevCatalog.Entry entry;
		private final RenderedTextBlock group;

		Row( DevCatalog.Result r ){
			super(r.entry.icon(), null, r.entry.name);
			entry = r.entry;
			group = PixelScene.renderTextBlock(entry.group, 5);
			group.hardlight(0x999999);
			add(group);
		}

		@Override
		protected void layout() {
			super.layout();
			if (group == null) return;
			float h = label.height() + 1 + group.height();
			label.setPos(label.left(), y + 1 + (height() - 1 - h) / 2f);
			PixelScene.align(label);
			group.setPos(label.left(), label.bottom() + 1);
			PixelScene.align(group);
		}

		@Override
		public boolean onClick( float x, float y ) {
			if (!inside(x, y)) return false;
			entry.pick(new Runnable() {
				@Override
				public void run() {
					hide();
				}
			});
			return true;
		}
	}
}
