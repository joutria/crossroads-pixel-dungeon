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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;

/** What the Devourer has eaten: the traits at work first, then the ones known, and how many meals each still needs. */
public class WndBelly extends Window {

	private static final int WIDTH_P = 126, WIDTH_L = 160, GAP = 2, BAR = 3;

	private static class Row {
		Trait trait;
		float top, bottom;
	}

	private final int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	private final ArrayList<Row> rows = new ArrayList<>();
	private final Hero hero;
	private final Belly belly;

	public WndBelly( Hero hero ){
		super();
		this.hero = hero;
		belly = Belly.of(hero);

		IconTitle title = new IconTitle(new ItemSprite(ForkItemSprites.FORK_BELLY), Messages.titleCase(Messages.get(this, "title")));
		title.setRect(0, 0, width, 0);
		add(title);

		RenderedTextBlock sum = PixelScene.renderTextBlock(Messages.get(this, "sum", belly.speciesEaten(), belly.healthGained()), 6);
		sum.maxWidth(width);
		sum.setPos(0, title.bottom() + GAP);
		PixelScene.align(sum);
		add(sum);

		Component content = new Component();
		float y = header(content, Messages.get(this, "active", belly.active().size(), belly.slots()), 0);
		if (belly.active().isEmpty()) y = note(content, Messages.get(this, "none"), y);
		for (Trait t : belly.active()) y = row(content, t, y);

		if (hero.subClass == HeroSubClass.CHIMERA){
			y = header(content, Messages.get(this, "blends"), y + GAP);
			if (belly.blends() == 0) y = note(content, Messages.get(this, "no_blends"), y);
			for (Trait.Blend b : Trait.Blend.values()) if (belly.blends(b)) y = note(content, "_" + b.title() + ":_ " + b.desc(), y);
		}

		ArrayList<Trait> others = new ArrayList<>();
		for (Trait t : Trait.values()) if (belly.meals(t) > 0 && !belly.active().contains(t)) others.add(t);
		others.sort((a, b) -> belly.meals(b) - belly.meals(a));
		if (!others.isEmpty()){
			y = header(content, Messages.get(this, "others"), y + GAP);
			for (Trait t : others) y = row(content, t, y);
		}
		content.setSize(width, y);

		float top = sum.bottom() + 2*GAP;
		float tall = Math.min(y, Math.min(170, PixelScene.uiCamera.height * 0.85f - top));
		resize(width, (int) Math.ceil(top + tall));
		ScrollPane pane = new ScrollPane(content){
			@Override
			public void onClick( float x, float y ){
				for (Row r : rows) if (y >= r.top && y < r.bottom){
					Sample.INSTANCE.play(Assets.Sounds.CLICK);
					open(r.trait);
				}
			}
		};
		add(pane);
		pane.setRect(0, top, width, tall);
	}

	private float header( Component content, String what, float y ){
		RenderedTextBlock text = PixelScene.renderTextBlock(what, 7);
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

	private float note( Component content, String what, float y ){
		RenderedTextBlock text = PixelScene.renderTextBlock(what, 6);
		text.maxWidth(width - GAP);
		text.setPos(0, y);
		PixelScene.align(text);
		content.add(text);
		return text.bottom() + 2*GAP;
	}

	//name and rank, what it does and how far it is from the next rank
	private float row( Component content, Trait t, float y ){
		int rank = belly.learnt(t), meals = belly.meals(t);
		Row r = new Row();
		r.trait = t;
		r.top = y - GAP;

		RenderedTextBlock name = PixelScene.renderTextBlock(t.title() + (rank == 0 ? "" : " " + Belly.roman(rank)), 7);
		name.maxWidth(width - 50);
		if (rank == 0) name.hardlight(0x999999);
		else if (rank == Trait.MEALS.length) name.hardlight(0x44FF44);
		name.setPos(0, y);
		PixelScene.align(name);
		content.add(name);

		int next = rank == Trait.MEALS.length ? meals : Trait.MEALS[rank];
		RenderedTextBlock count = PixelScene.renderTextBlock(rank == Trait.MEALS.length ? Messages.get(this, "mastered") : Messages.get(this, "meals", meals, next), 6);
		count.hardlight(0xCCCCCC);
		count.setPos(width - count.width() - GAP, y + 1);
		PixelScene.align(count);
		content.add(count);

		ColorBlock back = new ColorBlock(width - GAP, BAR, 0xFF333333);
		back.y = name.bottom() + 1;
		content.add(back);
		ColorBlock bar = new ColorBlock((width - GAP) * Math.min(1f, meals/(float) next), BAR, rank == Trait.MEALS.length ? 0xFF44CC44 : 0xFFCC4444);
		bar.y = back.y;
		content.add(bar);

		r.bottom = back.y + BAR + 2*GAP;
		rows.add(r);
		return r.bottom + GAP;
	}

	private void open( Trait t ){
		final boolean works = belly.active().contains(t);
		final int rank = belly.learnt(t);
		//it can take a free place straight away
		final boolean free = !works && rank > 0 && belly.active().size() < belly.slots();
		String txt = t.desc();
		for (Trait.Blend b : Trait.Blend.values()){
			if (hero.subClass == HeroSubClass.CHIMERA && (b.one == t || b.two == t)) txt += "\n\n_" + b.title() + ":_ " + b.desc();
		}
		if (rank < Trait.MEALS.length) txt += "\n\n" + Messages.get(this, "next", Trait.MEALS[rank] - belly.meals(t));
		if (!works && rank > 0 && !free) txt += "\n\n" + Messages.get(this, "full");
		ArrayList<String> options = new ArrayList<>();
		if (works) options.add(Messages.get(this, "let_go"));
		if (free) options.add(Messages.get(this, "take"));
		options.add(Messages.get(this, "back"));
		GameScene.show(new WndOptions(new ItemSprite(ForkItemSprites.FORK_BELLY), t.title() + (rank == 0 ? "" : " " + Belly.roman(rank)), txt, options.toArray(new String[0])){
			@Override
			protected void onSelect( int index ){
				if (index != 0 || !works && !free) return;
				if (works) belly.letGo(t);
				else belly.take(t);
				WndBelly.this.hide();
				GameScene.show(new WndBelly(hero));
			}
		});
	}

	/** There is no room for a trait that has just grown: which one makes way for it, if any. */
	static void replace( Hero hero, Trait in ){
		Belly b = Belly.of(hero);
		if (b == null || !hero.isAlive() || b.active().contains(in) || b.active().size() < b.slots()) return;
		GameScene.show(choice(hero, in));
	}

	public static Window choice( Hero hero, Trait in ){
		final Belly b = Belly.of(hero);
		final List<Trait> old = new ArrayList<>(b.active());
		String[] options = new String[old.size() + 1];
		for (int i = 0; i < old.size(); i++) options[i] = Messages.get(WndBelly.class, "instead_of", old.get(i).title(), Belly.roman(b.learnt(old.get(i))));
		options[old.size()] = Messages.get(WndBelly.class, "leave_it");
		return new WndOptions(new ItemSprite(ForkItemSprites.FORK_BELLY), in.title() + " " + Belly.roman(b.learnt(in)),
				in.desc() + "\n\n" + Messages.get(WndBelly.class, "no_room"), options){
			@Override
			protected void onSelect( int index ){
				if (index < old.size()) b.replace(old.get(index), in);
			}
		};
	}
}
