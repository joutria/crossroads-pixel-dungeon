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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * There is no room for a trait: the new one on top, and below a card for each one at work, with its creature and what it does
 * now. A tap on a card puts the new one in its place (Jose, Jan 1 2027: "with the icons of the enemies").
 */
public class WndSwap extends Window {

	private static final int WIDTH_P = 126, WIDTH_L = 170, GAP = 2, PAD = 4, BTN = 16;

	private final int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	private final Hero hero;
	private final Belly belly;
	private final Trait in;

	private final ArrayList<Trait> cards = new ArrayList<>();
	private final ArrayList<Float> ends = new ArrayList<>();

	public WndSwap( Hero hero, Trait in ){
		super();
		this.hero = hero;
		this.in = in;
		belly = Belly.of(hero);

		Component head = new Component();
		add(head);
		float y = card(head, in, 0, true);
		RenderedTextBlock ask = PixelScene.renderTextBlock(Messages.get(this, "ask"), 7);
		ask.hardlight(TITLE_COLOR);
		ask.maxWidth(width);
		ask.setPos((width - ask.width())/2f, y + 2*GAP);
		PixelScene.align(ask);
		add(ask);

		Component content = new Component();
		float end = 0;
		for (Trait t : belly.active()){
			end = card(content, t, end, false) + GAP;
			cards.add(t);
			ends.add(end);
		}
		content.setSize(width, end);

		float top = ask.bottom() + 2*GAP;
		float tall = Math.min(end, PixelScene.uiCamera.height * 0.9f - top - BTN - GAP);
		resize(width, (int) Math.ceil(top + tall + GAP + BTN));
		ScrollPane pane = new ScrollPane(content){
			@Override
			public void onClick( float x, float y ){
				for (int i = 0; i < ends.size(); i++) if (y < ends.get(i)){
					Sample.INSTANCE.play(Assets.Sounds.CLICK);
					pick(cards.get(i));
					return;
				}
			}
		};
		add(pane);
		pane.setRect(0, top, width, tall);

		RedButton keep = new RedButton(Messages.get(this, "keep"), 7){
			@Override
			protected void onClick(){
				hide();
			}
		};
		keep.setRect(0, height - BTN, width, BTN);
		add(keep);
	}

	/** The new trait takes the place of this one. */
	public void pick( Trait out ){
		hide();
		belly.replace(out, in);
	}

	//its creature, its name and rank, and what it does at that rank. Returns where it ends
	private float card( Component content, Trait t, float y, boolean fresh ){
		int rank = belly.learnt(t);
		NinePatch back = Chrome.get(fresh ? Chrome.Type.TOAST_TR : Chrome.Type.RED_BUTTON);
		content.add(back);

		int left = PAD + TraitIcon.SIZE + PAD, room = width - left - PAD;
		RenderedTextBlock name = PixelScene.renderTextBlock(t.title() + " " + Belly.roman(rank), 7);
		name.maxWidth(room);
		name.hardlight(rank == Trait.MEALS.length ? 0x44FF44 : fresh ? TITLE_COLOR : 0xFFFFFF);
		name.setPos(left, y + PAD);
		PixelScene.align(name);

		String what = t.desc(rank);
		if (!fresh && hero.subClass == HeroSubClass.CHIMERA){
			for (Trait.Blend b : Trait.Blend.values()) if (belly.blends(b) && (b.one == t || b.two == t)) what += " " + Messages.get(this, "blend", b.title());
		}
		RenderedTextBlock text = PixelScene.renderTextBlock(what, 5);
		text.maxWidth(room);
		text.setPos(left, name.bottom() + GAP);
		PixelScene.align(text);

		float tall = Math.max(text.bottom() + PAD - y, TraitIcon.SIZE + 2*GAP);
		back.x = 0;
		back.y = y;
		back.size(width, tall);

		CharSprite icon = TraitIcon.of(t);
		icon.x = PAD + (TraitIcon.SIZE - icon.width())/2f;
		icon.y = y + (tall - icon.height())/2f;
		PixelScene.align(icon);
		content.add(icon);
		content.add(name);
		content.add(text);
		return y + tall;
	}
}
