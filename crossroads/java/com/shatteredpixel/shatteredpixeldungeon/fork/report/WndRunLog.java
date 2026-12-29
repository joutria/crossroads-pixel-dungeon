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

package com.shatteredpixel.shatteredpixeldungeon.fork.report;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/** The notes of this run and of the last finished ones (RunLog), to read, copy or publish. */
public class WndRunLog extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 200;
	private static final int BTN_HEIGHT = 18;
	private static final int GAP = 2;

	private final ArrayList<String> runs = new ArrayList<>();
	private int shown = 0;
	private final RenderedTextBlock preview;
	private final ScrollPane pane;
	private RedButton older, newer;

	public WndRunLog(){
		super();
		final int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		//a finished run is already in the file
		if (Game.scene() instanceof GameScene && RunLog.any() && heroAlive()) runs.add(RunLog.text());
		runs.addAll(RunLog.runs());

		IconTitle title = new IconTitle(Icons.get(Icons.NEWS), Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		RenderedTextBlock info = PixelScene.renderTextBlock(Messages.get(this, runs.isEmpty() ? "none" : "info"), 6);
		info.maxWidth(width);
		info.setPos(0, title.bottom() + GAP);
		add(info);
		float top = info.bottom() + 2*GAP;

		if (RunLogSender.available()){
			CheckBox auto = new CheckBox(Messages.get(this, "auto")){
				@Override
				protected void onClick() {
					super.onClick();
					RunLogSender.allow(checked());
				}
			};
			auto.checked(RunLogSender.allowed());
			auto.setRect(0, top, width, BTN_HEIGHT);
			add(auto);
			top = auto.bottom() + GAP;
		}

		Component content = new Component();
		preview = PixelScene.renderTextBlock(5);
		preview.setHightlighting(false);
		preview.hardlight(0xAAAAAA);
		preview.maxWidth(width - 4);
		content.add(preview);
		pane = new ScrollPane(content);
		add(pane);
		if (runs.isEmpty()){
			pane.visible = pane.active = false;
			resize(width, (int)Math.ceil(top));
			return;
		}

		if (runs.size() > 1){
			older = new RedButton(Messages.get(this, "older"), 7){
				@Override
				protected void onClick() {
					show(shown + 1);
				}
			};
			newer = new RedButton(Messages.get(this, "newer"), 7){
				@Override
				protected void onClick() {
					show(shown - 1);
				}
			};
			float half = (width - GAP) / 2f;
			newer.setRect(0, top, half, BTN_HEIGHT);
			older.setRect(half + GAP, top, half, BTN_HEIGHT);
			add(newer);
			add(older);
			top = older.bottom() + GAP;
		}

		float paneHeight = Math.max(30, Math.min(PixelScene.uiCamera.height - 30 - top - BTN_HEIGHT - GAP, 110));

		RedButton share = new RedButton(Messages.get(this, "share"), 8){
			@Override
			protected void onClick() {
				//always copied too: a long run doesn't fit in the address
				Gdx.app.getClipboard().setContents(runs.get(shown));
				if (ShatteredPixelDungeon.platform.openURI(BugReport.runUrl(runs.get(shown)))){
					hide();
				} else {
					ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(WndBugReport.class, "no_browser")));
				}
			}
		};
		RedButton copy = new RedButton(Messages.get(WndBugReport.class, "copy"), 8){
			@Override
			protected void onClick() {
				Gdx.app.getClipboard().setContents(runs.get(shown));
				text(Messages.get(WndBugReport.class, "copied"));
			}
		};
		float shareWidth = Math.round(width * 0.6f);
		share.setRect(0, top + paneHeight + GAP, shareWidth, BTN_HEIGHT);
		copy.setRect(shareWidth + GAP, share.top(), width - shareWidth - GAP, BTN_HEIGHT);
		add(share);
		add(copy);

		resize(width, (int)Math.ceil(share.bottom()));
		pane.setRect(0, top, width, paneHeight);
		show(0);
	}

	private static boolean heroAlive(){
		return com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.isAlive();
	}

	private void show( int index ){
		shown = Math.max(0, Math.min(runs.size() - 1, index));
		if (older != null){
			older.enable(shown < runs.size() - 1); //not a lock: page arrows
			newer.enable(shown > 0); //not a lock: page arrows
		}
		preview.text(runs.get(shown));
		preview.setPos(0, 0);
		pane.content().setSize(pane.width(), preview.bottom() + 2);
		pane.scrollTo(0, 0);
	}

	//the button in the in-game menu
	public static RedButton button( final Window menu ){
		RedButton btn = new RedButton(Messages.get(WndRunLog.class, "button")){
			@Override
			protected void onClick() {
				menu.hide();
				GameScene.show(new WndRunLog());
			}
		};
		btn.icon(Icons.get(Icons.RANKINGS));
		return btn;
	}
}
