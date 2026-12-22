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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;

/**
 * The combat style button, the lowest one in the column of tags so that it never moves.
 * Tap to ready the style, hold for its explanation.
 */
public class StyleIndicator extends Tag {

	private static final int READY      = 0x5C6B7A;
	private static final int ARMED      = 0xE0A020;
	private static final int RECHARGING = 0x3A3A3A;

	private static StyleIndicator instance;

	private Image icon;
	private BitmapText turns;

	//what is being shown
	private CombatStyle.Style style;
	private int cooldown = -1;
	private boolean armed;

	public StyleIndicator(){
		super(READY);
		instance = this;
		setSize(SIZE, SIZE);
		active = visible = CombatStyle.on();
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		turns = new BitmapText(PixelScene.pixelFont);
		add(turns);
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.TAG_STYLE;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (instance == this) instance = null;
	}

	//GameScene.layoutTags, returns where the next tag goes
	public static float place( float left, float bottom, float width, boolean flipped ){
		if (instance == null) return bottom;
		instance.active = instance.visible = CombatStyle.on();
		if (!instance.visible) return bottom;
		instance.setRect(left, bottom - SIZE, width, SIZE);
		instance.flip(flipped);
		return instance.top();
	}

	@Override
	protected synchronized void layout() {
		super.layout();
		if (icon == null) return;
		icon.x = flipped ? x + width - (SIZE + icon.width()) / 2f - 1 : x + (SIZE - icon.width()) / 2f + 1;
		icon.y = y + (height - icon.height()) / 2f;
		PixelScene.align(icon);
		turns.x = icon.center().x - turns.width() / 2f;
		turns.y = icon.center().y - turns.baseLine() / 2f;
		PixelScene.align(turns);
	}

	@Override
	public synchronized void update() {
		super.update();
		Hero hero = Dungeon.hero;
		if (!visible || hero == null) return;

		CombatStyle.Style nowStyle = CombatStyle.style(hero);
		int nowCooldown = CombatStyle.cooldown(hero);
		boolean nowArmed = CombatStyle.armed(hero);
		if (nowStyle != style || nowCooldown != cooldown || nowArmed != armed){
			boolean justReady = cooldown > 0 && nowCooldown == 0;
			if (nowStyle != style){
				if (icon != null){
					icon.killAndErase();
					icon.destroy();
				}
				icon = nowStyle.icon();
				addToBack(icon);
				sendToBack(bg);
			}
			style = nowStyle;
			cooldown = nowCooldown;
			armed = nowArmed;
			turns.text(cooldown > 0 ? Integer.toString(cooldown) : null);
			turns.measure();
			setColor(armed ? ARMED : cooldown > 0 ? RECHARGING : READY);
			if (justReady) flash();
			layout();
		}
		icon.alpha(cooldown > 0 ? 0.3f : hero.ready ? 1f : 0.5f);
	}

	@Override
	protected void onClick() {
		super.onClick();
		Hero hero = Dungeon.hero;
		if (!hero.ready || !hero.isAlive()) return;
		if (!CombatStyle.explained(CombatStyle.style(hero))) GameScene.show(new WndCombatStyle());
		else CombatStyle.toggle(hero);
	}

	@Override
	protected boolean onLongClick() {
		if (!Dungeon.hero.ready || !Dungeon.hero.isAlive()) return false;
		GameScene.show(new WndCombatStyle());
		return true;
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase(CombatStyle.style(Dungeon.hero).title());
	}
}
