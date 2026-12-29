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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.watabou.noosa.Image;

/**
 * Opens the dev menu in one tap: a small tag on the right edge, below the place of the
 * enemy counter. Only there while the dev menu is on.
 */
public class DevTag extends Tag {

	private static final int COLOR = 0x8866CC;
	public static final int WIDTH = 20;
	public static final int HEIGHT = 16;

	private Image icon;

	public DevTag(){
		super(COLOR);
		setColor(COLOR); //Tag draws its background before it knows its color
		setSize(WIDTH, HEIGHT);
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		icon = Icons.get(Icons.PREFS);
		icon.scale.set(PixelScene.align(0.67f));
		add(icon);
	}

	@Override
	protected void layout() {
		super.layout();
		icon.x = x + 3 + (width - 3 - icon.width()) / 2f;
		icon.y = y + (height - icon.height()) / 2f;
		PixelScene.align(icon);
	}

	@Override
	public void update() {
		visible = Dungeon.hero != null && Dungeon.hero.isAlive();
		super.update();
	}

	@Override
	protected void onPointerDown() {
		brightnessWithColor(1.5f);
	}

	@Override
	protected void onPointerUp() {
		brightnessWithColor(1f);
	}

	@Override
	protected void onClick() {
		GameScene.show(new WndDevMenu());
	}

	@Override
	protected String hoverText() {
		return Messages.get(DevMenu.class, "title");
	}
}
