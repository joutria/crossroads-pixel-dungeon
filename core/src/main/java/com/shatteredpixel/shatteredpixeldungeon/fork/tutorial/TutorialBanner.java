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

package com.shatteredpixel.shatteredpixeldungeon.fork.tutorial;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.watabou.noosa.NinePatch;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;

/** What the current room asks for, always on screen. Tap it to read the whole explanation again. */
public class TutorialBanner extends Button {

	private static final int WIDTH = 112;

	private NinePatch bg;
	private RenderedTextBlock text;
	private String shown = "";
	private final float midX, y0;

	private TutorialBanner( float midX, float y0 ){
		super();
		this.midX = midX;
		this.y0 = y0;
	}

	//GameScene.create
	public static void add( GameScene scene, float midX, float y0 ){
		if (Tutorial.level() == null) return;
		TutorialBanner banner = new TutorialBanner(midX, y0);
		banner.camera = PixelScene.uiCamera;
		scene.add(banner);
	}

	@Override
	protected void createChildren(){
		super.createChildren();
		bg = Chrome.get(Chrome.Type.TOAST_TR);
		add(bg);
		text = PixelScene.renderTextBlock(6);
		text.maxWidth(WIDTH);
		text.align(RenderedTextBlock.CENTER_ALIGN);
		add(text);
	}

	@Override
	public synchronized void update(){
		super.update();
		TutorialLevel level = Tutorial.level();
		if (level == null) return;
		String goal = level.goal();
		if (goal.equals(shown)) return;
		shown = goal;
		text.text(goal);
		text.hardlight(Window.TITLE_COLOR);
		float w = text.width() + bg.marginHor(), h = text.height() + bg.marginVer();
		setRect(midX - w/2f, y0, w, h);
	}

	@Override
	protected void layout(){
		super.layout();
		bg.x = x;
		bg.y = y;
		bg.size(width, height);
		text.setPos(x + bg.marginLeft(), y + bg.marginTop());
		PixelScene.align(text);
	}

	@Override
	protected void onClick(){
		TutorialLevel level = Tutorial.level();
		if (level != null) GameScene.show(new WndTitledMessage(Tutorial.icon(), level.title(), level.explanation()));
	}
}
