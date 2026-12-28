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

package com.shatteredpixel.shatteredpixeldungeon.fork.journal;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.List;

/**
 * Every message of the run (MessageHistory), in their colours, a page at a time. It opens on the newest page,
 * scrolled to the newest message at the bottom, as the log on screen reads. A line names the floor and the turn
 * each time the floor changes.
 */
public class WndMessageHistory extends Window {

	//enough to read back a fight or a floor; a few dozen text blocks keep the window quick on a phone
	public static final int PAGE = 60;

	private static final int BTN_HEIGHT = 18;
	private static final int GAP = 2;
	static final int FLOOR_COLOR = 0x9A9F94;

	private final int width;
	private final RenderedTextBlock info;
	private final ScrollPane pane;
	private final Component content;
	private RedButton older, newer;
	private int page; //0 is the newest
	private final int total, pages;

	public WndMessageHistory(){
		super();
		width = (int)Math.min(PixelScene.uiCamera.width - 10, PixelScene.landscape() ? 220 : 150);
		total = MessageHistory.size();
		pages = pages(total);

		IconTitle title = new IconTitle(Icons.get(Icons.JOURNAL), Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		info = PixelScene.renderTextBlock(6);
		info.hardlight(FLOOR_COLOR);
		info.maxWidth(width);
		info.setPos(0, title.bottom() + GAP);
		add(info);

		content = new Component();
		pane = new ScrollPane(content);
		add(pane);

		if (total == 0){
			info.text(Messages.get(this, "none"));
			pane.visible = pane.active = false;
			resize(width, (int)Math.ceil(info.bottom()));
			return;
		}

		info.text(Messages.get(this, "info"));
		float top = info.bottom() + 2*GAP;
		float bottom = PixelScene.uiCamera.height - 24; //the window's frame and a margin
		float buttons = pages > 1 ? BTN_HEIGHT + GAP : 0;
		float paneHeight = Math.max(40, Math.min(bottom - top - buttons, PixelScene.landscape() ? 160 : 220));

		if (pages > 1){
			older = new RedButton(Messages.get(this, "older"), 7){
				@Override
				protected void onClick() {
					show(page + 1);
				}
			};
			newer = new RedButton(Messages.get(this, "newer"), 7){
				@Override
				protected void onClick() {
					show(page - 1);
				}
			};
			float half = (width - GAP) / 2f;
			older.setRect(0, top + paneHeight + GAP, half, BTN_HEIGHT);
			newer.setRect(half + GAP, older.top(), half, BTN_HEIGHT);
			add(older);
			add(newer);
		}

		resize(width, (int)Math.ceil(top + paneHeight + buttons));
		pane.setRect(0, top, width, paneHeight);
		show(0);
	}

	public static int pages( int total ){
		return Math.max(1, (total + PAGE - 1) / PAGE);
	}

	/** The messages of a page, as indexes into the history: page 0 ends with the newest. */
	public static int[] bounds( int total, int page ){
		int to = Math.max(0, total - page * PAGE);
		return new int[]{ Math.max(0, to - PAGE), to };
	}

	/** The line shown above the messages of a floor. */
	public static String floorLine( int floor, int turn ){
		return floor <= 0 ? Messages.get(WndMessageHistory.class, "start", turn)
				: Messages.get(WndMessageHistory.class, "floor", floor, turn);
	}

	/** One message as it is shown: repeats are counted, not listed. */
	public static String line( MessageHistory.Entry e ){
		return e.times > 1 ? Messages.get(WndMessageHistory.class, "times", e.text, e.times) : e.text;
	}

	private void show( int index ){
		page = Math.max(0, Math.min(pages - 1, index));
		if (older != null){
			older.enable(page < pages - 1); //not a lock: page arrows
			newer.enable(page > 0); //not a lock: page arrows
			int[] b = bounds(total, page);
			info.text(Messages.get(this, "range", b[0] + 1, b[1], total));
		}

		content.clear();
		int[] b = bounds(total, page);
		List<MessageHistory.Entry> list = MessageHistory.range(b[0], b[1]);
		float w = pane.width() - 4; //room for the scroll bar
		float pos = 0;
		int lastFloor = Integer.MIN_VALUE;
		for (MessageHistory.Entry e : list){
			if (e.floor != lastFloor){
				lastFloor = e.floor;
				if (pos > 0) pos += 2;
				RenderedTextBlock head = PixelScene.renderTextBlock(floorLine(e.floor, e.turn), 6);
				head.hardlight(Window.TITLE_COLOR);
				head.maxWidth((int)w);
				head.setPos(0, pos);
				PixelScene.align(head);
				content.add(head);
				pos = head.bottom() + 1;
				ColorBlock rule = new ColorBlock(w, 1, 0xFF000000 | FLOOR_COLOR);
				rule.alpha(0.5f);
				rule.x = 0;
				rule.y = pos;
				content.add(rule);
				pos += 3;
			}
			RenderedTextBlock msg = PixelScene.renderTextBlock(6);
			msg.setHightlighting(false); //as on screen: the marks in a message are part of it
			msg.text(line(e));
			msg.hardlight(e.color);
			msg.maxWidth((int)w);
			msg.setPos(0, pos);
			PixelScene.align(msg);
			content.add(msg);
			pos = msg.bottom() + 2;
		}
		content.setSize(pane.width(), pos);
		pane.setRect(pane.left(), pane.top(), pane.width(), pane.height());
		//the newest message is at the bottom, as on screen
		pane.scrollTo(0, Math.max(0, pos - pane.height()));
	}

	//the button in the in-game menu
	public static RedButton button( final Window menu ){
		RedButton btn = new RedButton(Messages.get(WndMessageHistory.class, "button")){
			@Override
			protected void onClick() {
				menu.hide();
				GameScene.show(new WndMessageHistory());
			}
		};
		btn.icon(Icons.get(Icons.JOURNAL));
		return btn;
	}
}
