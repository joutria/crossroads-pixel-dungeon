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

package com.shatteredpixel.shatteredpixeldungeon.fork.skills;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.CombatStyle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.watabou.input.GameAction;
import com.watabou.noosa.Image;

/** The abilities button, next to the combat style's. It is there from the first ability on and opens their list. */
public class SkillsIndicator extends Tag {

	private static final int COLOR = 0x5C6B7A;
	public static final int GOLD   = 0xFFDD55;
	//lower screens than this have no room for one more tag in the column
	private static final int TALL  = 200;

	private static SkillsIndicator instance;

	private Image icon;
	private int count = 0;

	public SkillsIndicator(){
		super(COLOR);
		setColor(COLOR); //a tag stays black until then
		instance = this;
		setSize(SIZE, SIZE);
		count = Skills.of(Dungeon.hero).size();
		visible = count > 0;
	}

	public static Image icon(){
		Image icon = new BuffIcon(BuffIndicator.MANY_POWER, true);
		icon.hardlight(GOLD);
		return icon;
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		icon = icon();
		add(icon);
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.TAG_SKILLS;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (instance == this) instance = null;
	}

	//next to the combat style's tag instead of above it
	public static boolean beside(){
		return instance != null && instance.visible && CombatStyle.on() && PixelScene.uiCamera.height < TALL;
	}

	//ForkUi.placeStyleTag, above the combat style's or beside it on low screens. Returns where the next tag goes
	public static float place( float left, float bottom, float width, boolean flipped ){
		if (instance == null || !instance.visible) return bottom;
		if (beside()){
			instance.setRect(flipped ? left + width : left - SIZE, bottom, SIZE, SIZE);
			instance.flip(flipped);
			return bottom;
		}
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
	}

	@Override
	public synchronized void update() {
		//it stays active, since what is not active never finds out that there is something to show
		int now = Skills.of(Dungeon.hero).size();
		if (now != count){
			boolean more = now > count;
			count = now;
			visible = now > 0;
			GameScene.layoutTags();
			if (more) flash();
		}
		hotArea.active = visible;
		super.update();
		if (visible && Dungeon.hero != null) icon.alpha(Dungeon.hero.ready ? 1f : 0.5f);
	}

	@Override
	protected void onClick() {
		Hero hero = Dungeon.hero;
		if (!visible || hero == null || !hero.ready || !hero.isAlive()) return;
		GameScene.show(new WndSkills());
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase(Messages.get(Skills.class, "name"));
	}
}
