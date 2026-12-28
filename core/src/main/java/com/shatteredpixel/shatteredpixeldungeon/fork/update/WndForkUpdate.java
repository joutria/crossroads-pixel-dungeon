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

package com.shatteredpixel.shatteredpixeldungeon.fork.update;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkChanges;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.GrowthBar;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.AvailableUpdateData;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.Updates;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

/**
 * The new version: percentage, size, speed and time left while it downloads, then a button to install it.
 */
public class WndForkUpdate extends Window {

	private static final int WIDTH_P = 122;
	private static final int WIDTH_L = 180;
	private static final int BTN_HEIGHT = 18;
	private static final int GAP = 3;

	private final int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

	private final RenderedTextBlock percent, status, detail;
	private final GrowthBar bar;
	private final RedButton main;

	private float sinceRefresh = 0;

	public WndForkUpdate(){
		super();

		AvailableUpdateData data = Updates.updateData();
		String name = data != null && data.versionName != null ? data.versionName : null;

		IconTitle title = new IconTitle(Icons.get(Icons.DATA),
				name != null ? Messages.get(this, "title_named", name) : Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		percent = PixelScene.renderTextBlock(9);
		percent.hardlight(TITLE_COLOR);
		add(percent);
		status = PixelScene.renderTextBlock(6);
		add(status);
		bar = new GrowthBar();
		add(bar);
		detail = PixelScene.renderTextBlock(6);
		add(detail);

		//fixed places, so that nothing jumps around while the numbers change
		float pos = title.bottom() + GAP;
		percent.setPos(0, pos);
		status.setPos(0, pos + 2);
		bar.setRect(0, pos + 12, width, 4);
		detail.setPos(0, bar.bottom() + 2);
		pos = bar.bottom() + 12;

		RenderedTextBlock note = PixelScene.renderTextBlock(Messages.get(this, "note"), 6);
		note.maxWidth(width);
		note.setPos(0, pos);
		add(note);
		pos = note.bottom() + GAP;

		if (data != null && data.desc != null){
			RenderedTextBlock desc = PixelScene.renderTextBlock(data.desc, 6);
			desc.maxWidth(width);
			desc.setPos(0, pos);
			add(desc);
			pos = desc.bottom() + GAP;
		}

		main = new RedButton(""){
			@Override
			protected void onClick() {
				if (ForkUpdateBar.ready()) install();
				else if (Updates.updateAvailable()) Updates.launchUpdate(Updates.updateData());
			}
		};
		main.icon(Icons.get(Icons.DATA));
		main.setRect(0, pos, width, BTN_HEIGHT);
		add(main);
		pos = main.bottom() + 1;

		//leaving a game for the changes screen would lose the way back to it
		if (!(ShatteredPixelDungeon.scene() instanceof GameScene)){
			RedButton changes = new RedButton(Messages.get(this, "changes")){
				@Override
				protected void onClick() {
					ChangesScene.changesSelected = ForkChanges.TAB;
					ShatteredPixelDungeon.switchNoFade(ChangesScene.class);
				}
			};
			changes.icon(Icons.get(Icons.CHANGES));
			changes.setRect(0, pos, width, BTN_HEIGHT);
			add(changes);
			pos = changes.bottom() + 1;
		}

		refresh();
		resize(width, (int)pos);
	}

	static void install(){
		if (ShatteredPixelDungeon.scene() instanceof GameScene){
			try {
				Dungeon.saveAll();
			} catch (Exception e) {
				ShatteredPixelDungeon.reportException(e);
			}
		}
		ForkUpdateBar.download.install();
	}

	@Override
	public synchronized void update() {
		super.update();
		sinceRefresh += com.watabou.noosa.Game.elapsed;
		if (sinceRefresh >= 0.5f) refresh();
	}

	private void refresh(){
		sinceRefresh = 0;
		ForkUpdateBar.Download d = ForkUpdateBar.download;
		boolean ready = ForkUpdateBar.ready();
		boolean downloading = !ready && d != null && d.downloading();
		float progress = ready ? 1 : downloading ? Math.max(0, Math.min(1, d.progress())) : 0;

		percent.text((int)(progress * 100) + "%");
		bar.value(progress);

		status.text(Messages.get(this, ready ? "ready" : downloading ? "state_" + d.state() : "stopped"));
		status.setPos(width - status.width(), percent.top() + 2);
		PixelScene.align(status);

		String info = "";
		if (ready || downloading){
			if (d.total() > 0){
				info = ready ? Messages.get(this, "size", mb(d.total())) : Messages.get(this, "part", mb(d.done()), mb(d.total()));
			}
			if (downloading && d.speed() > 0){
				info += "  " + speed(d.speed());
				if (d.total() > 0) info += "  " + left((d.total() - d.done()) / d.speed());
			}
		}
		detail.text(info.trim());

		//while it downloads there is nothing to press
		main.text(Messages.get(this, ready ? "install" : downloading ? (d.state().equals("downloading") ? "wait" : "paused") : "download"));
		main.enable(ready || (!downloading && Updates.updateAvailable())); //not a lock: its own label says it is downloading
	}

	private static String mb( long bytes ){
		return Messages.decimalFormat("0.0", bytes / 1048576d);
	}

	private String speed( long perSecond ){
		return perSecond >= 1048576
				? Messages.get(this, "mb_s", mb(perSecond))
				: Messages.get(this, "kb_s", Math.max(1, perSecond / 1024));
	}

	private String left( long seconds ){
		return seconds < 60 ? Messages.get(this, "secs", Math.max(1, seconds)) : Messages.get(this, "mins", (seconds + 59) / 60);
	}
}
