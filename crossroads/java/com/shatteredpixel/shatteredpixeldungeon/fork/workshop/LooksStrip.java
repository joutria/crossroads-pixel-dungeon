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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * The picked hero's looks on the hero screen, the usual one first, then the others: in a row under the picture on a wide
 * screen, and in a column at the picture's right edge on a phone held upright, so they never cover the hero.
 * Tapping a look that is earned puts it on at once, and the picture and the heroes are drawn again with it; tapping
 * one not yet earned says what is still missing. Heroes with no other look show no row.
 */
public class LooksStrip extends Component {

	public static final int CELL = 28, CELL_H = 36, GAP = 3, LABEL = 8;
	private static final int FRAME = 0xFFB8902C, PANEL = 0xCC23252B, DARK = 0xCC101114;

	private HeroClass hero;
	//true: one look above the other, at the side of the picture
	public boolean column;
	private final ArrayList<com.watabou.noosa.Gizmo> parts = new ArrayList<>();
	private float alpha = 1;

	//the looks shown for a hero: none when it has no other look than its own
	public static List<Skins.Skin> looks( HeroClass cls ){
		List<Skins.Skin> looks = new ArrayList<>();
		if (cls == null || Skins.of(cls).isEmpty()) return looks;
		looks.add(null);
		looks.addAll(Skins.of(cls));
		return looks;
	}

	public void show( HeroClass cls ){
		hero = cls;
		for (com.watabou.noosa.Gizmo g : parts) g.killAndErase();
		parts.clear();
		List<Skins.Skin> looks = looks(cls);
		visible = active = !looks.isEmpty();
		if (!visible){
			width = height = 0;
			return;
		}
		RenderedTextBlock label = PixelScene.renderTextBlock(Messages.get(Skins.class, "title"), 6);
		label.hardlight(Window.TITLE_COLOR);
		add(label);
		parts.add(label);
		for (final Skins.Skin s : looks){
			final boolean mine = s == null || s.unlocked() || DeviceCompat.isDebug();
			final boolean on = Skins.worn(cls) == s;
			Button cell = new Button(){
				@Override
				protected void onClick(){
					if (!mine){
						ShatteredPixelDungeon.scene().addToFront(new WndTitledMessage(
								Skins.portrait(hero, s), s.title(), s.goal()));
						return;
					}
					if (on) return;
					Skins.wear(hero, s);
					//the picture and the hero buttons are drawn again in the new look
					ShatteredPixelDungeon.switchNoFade(HeroSelectScene.class);
				}
			};
			add(cell);
			parts.add(cell);
			ColorBlock box = new ColorBlock(CELL, CELL_H, mine ? PANEL : DARK);
			add(box);
			parts.add(box);
			//the portrait, as large as the heroes' own in their victory pictures, so it reads on a phone
			Image look = Skins.portrait(cls, s);
			if (!mine) look.hardlight(0.3f, 0.3f, 0.35f);
			add(look);
			parts.add(look);
			if (on){
				for (int i = 0; i < 4; i++){
					ColorBlock line = new ColorBlock(i < 2 ? CELL + 2 : 1, i < 2 ? 1 : CELL_H, FRAME);
					add(line);
					parts.add(line);
				}
			}
			if (!mine){
				ItemSprite key = new ItemSprite(ItemSpriteSheet.GOLDEN_KEY);
				key.scale.set(0.75f);
				add(key);
				parts.add(key);
			}
		}
		width = Math.max(label.width(), column ? CELL : widthFor(looks.size()));
		height = LABEL + (column ? heightFor(looks.size()) : CELL_H);
		layout();
	}

	//how wide the row of n looks is
	public static int widthFor( int n ){
		return n * CELL + (n - 1) * GAP;
	}

	//how tall the column of n looks is
	public static int heightFor( int n ){
		return n * CELL_H + (n - 1) * GAP;
	}

	@Override
	protected void layout(){
		if (hero == null || parts.isEmpty()) return;
		List<Skins.Skin> looks = looks(hero);
		int i = 0;
		RenderedTextBlock label = (RenderedTextBlock) parts.get(i++);
		label.setPos(x + (width - label.width()) / 2f, y);
		PixelScene.align(label);
		int n = looks.size();
		float cx = x + (width - (column ? CELL : widthFor(n))) / 2f, cy = y + LABEL;
		for (Skins.Skin s : looks){
			boolean mine = s == null || s.unlocked() || DeviceCompat.isDebug();
			boolean on = Skins.worn(hero) == s;
			((Button) parts.get(i++)).setRect(cx, cy, CELL, CELL_H);
			ColorBlock box = (ColorBlock) parts.get(i++);
			box.x = cx; box.y = cy;
			Image look = (Image) parts.get(i++);
			look.x = cx + (CELL - look.width()) / 2f;
			look.y = cy + (CELL_H - look.height()) / 2f;
			PixelScene.align(look);
			if (on){
				ColorBlock top = (ColorBlock) parts.get(i++), bottom = (ColorBlock) parts.get(i++);
				ColorBlock left = (ColorBlock) parts.get(i++), right = (ColorBlock) parts.get(i++);
				top.x = cx - 1; top.y = cy - 1;
				bottom.x = cx - 1; bottom.y = cy + CELL_H;
				left.x = cx - 1; left.y = cy;
				right.x = cx + CELL; right.y = cy;
			}
			if (!mine){
				ItemSprite key = (ItemSprite) parts.get(i++);
				key.x = cx + CELL - key.width() - 1;
				key.y = cy + CELL_H - key.height() - 1;
			}
			if (column) cy += CELL_H + GAP;
			else cx += CELL + GAP;
		}
		alpha(alpha);
	}

	//fades with the rest of the hero screen
	//HeroSelectScene, landscape: on the picture, at its bottom left corner beside the buttons
	public void showBeside( HeroClass cl, com.watabou.utils.RectF insets, float leftPortion ){
		column = false;
		show(cl);
		if (visible){
			setPos(insets.left + leftPortion + 6, com.watabou.noosa.Camera.main.height - insets.bottom - height() - 6);
			PixelScene.align(this);
		}
	}

	//HeroSelectScene, upright: in a column at the picture's right edge, level with the hero, so they never cover it
	public void showInColumn( HeroClass cl, com.watabou.utils.RectF insets, Image background, Component startBtn ){
		column = true;
		show(cl);
		if (visible){
			float right = com.watabou.noosa.Camera.main.width - insets.right - 4;
			float mid = background.y + background.height() * 0.55f;
			float top = Math.min(mid - height()/2f, startBtn.top() - height() - 4);
			setPos(right - width(), Math.max(insets.top + 20, top));
			PixelScene.align(this);
		}
	}

	public void alpha( float a ){
		alpha = a;
		for (com.watabou.noosa.Gizmo g : parts){
			if (g instanceof com.watabou.noosa.Visual) ((com.watabou.noosa.Visual) g).alpha(a);
			else if (g instanceof RenderedTextBlock) ((RenderedTextBlock) g).alpha(a);
			else if (g instanceof Button) ((Button) g).active = a != 0 && visible;
		}
	}
}
