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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * Everything the hero knows, in the same three parts and with the same row whatever it is: the icon opens its description
 * and the quickslot choice, then its name and how it is doing, and on the right the button that uses it or turns it on or
 * off. Those that always work come last and have no button.
 */
public class WndSkills extends Window {

	private static final int WIDTH_P = 126, WIDTH_L = 160;
	private static final int ROW = 22, GAP = 2, BTN = 42;

	private final int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

	private Component content = new Component();

	public WndSkills(){
		super();

		IconTitle title = new IconTitle(SkillsIndicator.icon(), Messages.titleCase(Messages.get(Skills.class, "name")));
		title.setRect(0, 0, width, 0);
		add(title);

		float top = title.bottom() + GAP, tallest = PixelScene.uiCamera.height * 0.85f;
		float end = fill(top);
		if (end <= tallest){
			add(content);
			resize(width, (int) Math.ceil(end));
			return;
		}

		//somebody who knows that many needs to scroll. The pane takes every touch, so it presses the buttons itself
		content.destroy();
		content = new Component();
		taps.clear();
		content.setSize(width, fill(0));
		resize(width, (int) tallest);
		ScrollPane pane = new ScrollPane(content){
			@Override
			public void onClick( float x, float y ){
				for (Tap t : taps){
					if (t.button.inside(x, y)){
						Sample.INSTANCE.play(Assets.Sounds.CLICK);
						t.press.run();
						return;
					}
				}
			}
		};
		add(pane);
		pane.setRect(0, top, width, (int) tallest - top);
	}

	private static class Tap {
		final Component button;
		final Runnable press;

		Tap( Component button, Runnable press ){
			this.button = button;
			this.press = press;
		}
	}

	private final ArrayList<Tap> taps = new ArrayList<>();

	//returns where it ends
	private float fill( float y ){
		for (Skill.Kind kind : Skill.Kind.values()){
			ArrayList<Skill> some = new ArrayList<>();
			for (Skill s : Skills.of(Dungeon.hero)) if (s.kind() == kind) some.add(s);
			if (some.isEmpty()) continue;
			y = header(kind, y + GAP);
			for (Skill s : some) y = row(s, y) + GAP;
		}
		return y - GAP;
	}

	private float header( Skill.Kind kind, float y ){
		RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(WndSkills.class, "kind_" + kind.name().toLowerCase(java.util.Locale.ENGLISH)), 7);
		text.hardlight(TITLE_COLOR);
		text.maxWidth(width);
		text.setPos(0, y);
		PixelScene.align(text);
		content.add(text);
		ColorBlock line = new ColorBlock(width, 1, 0xFF222222);
		line.y = text.bottom() + 1;
		content.add(line);
		return line.y + 1 + GAP;
	}

	private float row( final Skill skill, float y ){
		boolean button = skill.kind() != Skill.Kind.PASSIVE;
		float left = ROW + GAP, room = width - left - (button ? BTN + GAP : 0);

		RenderedTextBlock name = PixelScene.renderTextBlock(Messages.titleCase(skill.name()), 7);
		name.maxWidth((int) room);
		content.add(name);

		String how = skill.state();
		int slot = Dungeon.quickslot.getSlot(skill);
		if (button && slot >= 0) how += "\n" + Messages.get(WndSkills.class, "in_slot", slot + 1);
		RenderedTextBlock state = PixelScene.renderTextBlock(how, 6);
		state.maxWidth((int) room);
		state.hardlight(skill.kind() == Skill.Kind.TOGGLE && skill.isOn() ? 0x44FF44 : !button || skill.ready() ? 0xCCCCCC : 0x999999);
		content.add(state);

		float text = name.height() + GAP + state.height();
		float height = Math.max(ROW, text);
		name.setPos(left, y + (height - text) / 2f);
		PixelScene.align(name);
		state.setPos(left, name.bottom() + GAP);
		PixelScene.align(state);

		ItemButton icon = new ItemButton(){
			@Override
			protected void onClick(){
				look(skill);
			}
		};
		icon.item(skill);
		icon.setRect(0, y + (height - ROW) / 2f, ROW, ROW);
		content.add(icon);
		taps.add(new Tap(icon, () -> look(skill)));

		if (button){
			RedButton use = new RedButton(Messages.get(WndSkills.class, skill.kind() == Skill.Kind.ACTIVE ? "use" : skill.isOn() ? "off" : "on"), 7){
				@Override
				protected void onClick(){
					press(skill);
				}
			};
			//it is only dimmed: pressing it says what is missing
			if (!skill.ready()) use.textColor(0x888888);
			use.setRect(width - BTN, icon.top(), BTN, ROW);
			content.add(use);
			taps.add(new Tap(use, () -> press(skill)));
		}
		return y + height;
	}

	private void look( Skill skill ){
		if (alive()) GameScene.show(new WndUseItem(this, skill));
	}

	private void press( Skill skill ){
		hide();
		if (alive()) skill.execute(Dungeon.hero, Skill.AC_USE);
	}

	private static boolean alive(){
		Hero hero = Dungeon.hero;
		return hero != null && hero.isAlive() && hero.ready;
	}
}
