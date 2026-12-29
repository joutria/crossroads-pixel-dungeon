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

import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkUi;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.List;

/**
 * The hero looks, one hero at a time: the chosen look's picture large in the middle, its name and how to get it under it,
 * a button to wear it, and a row with every look of that hero to pick from. Arrows go to the other heroes that have looks.
 * A look not yet earned shows darkened, with a key and what is still missing.
 */
public class SkinsScene extends PixelScene {

	private static final int GOLD = Window.TITLE_COLOR, FRAME = 0xFFB8902C, PANEL = 0xFF23252B, DARK = 0xFF16171B;
	private static final int GREEN = 0x7FD46A, GREY = 0x9A9AA0;

	//the hero shown, kept while the screen is redrawn
	private static HeroClass hero = null;
	//the look picked in the row: null for the usual one
	private static Skins.Skin picked = null;

	private float left, top, width, height;

	@Override
	public void create(){
		super.create();
		List<HeroClass> heroes = Skins.heroes();
		if (hero == null || !heroes.contains(hero)){
			HeroClass sel = GamesInProgress.selectedClass;
			hero = sel != null && heroes.contains(sel) ? sel : heroes.get(0);
			picked = Skins.worn(hero);
		}

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK).scale(1f / defaultZoom);
		float w = Camera.main.width - insets.left - insets.right;
		float h = Camera.main.height - insets.top - insets.bottom;
		//one column, as on a phone held upright, also on wide screens
		width = Math.min(w - 8, landscape() ? Math.min(200, (h - 8) * 0.62f) : w - 8);
		left = insets.left + (w - width) / 2f;
		top = insets.top;
		height = h;

		ColorBlock bg = new ColorBlock(Camera.main.width, Camera.main.height, DARK);
		add(bg);

		float y = top + 4;
		RenderedTextBlock title = renderTextBlock(Messages.get(Skins.class, "title"), 12);
		title.hardlight(GOLD);
		title.setPos(left + (width - title.width()) / 2f, y);
		align(title);
		add(title);
		y = title.bottom() + 4;

		//which hero, with arrows to the others
		boolean more = heroes.size() > 1;
		StyledButton prevHero = arrow(false, () -> otherHero(-1));
		StyledButton nextHero = arrow(true, () -> otherHero(1));
		prevHero.setRect(left, y - 2, 16, 16);
		nextHero.setRect(left + width - 16, y - 2, 16, 16);
		prevHero.visible = prevHero.active = nextHero.visible = nextHero.active = more;
		add(prevHero);
		add(nextHero);
		RenderedTextBlock name = renderTextBlock(Messages.titleCase(hero.title()), 9);
		name.setPos(left + (width - name.width()) / 2f, y + 2);
		align(name);
		add(name);
		y += 18;

		//the bottom of the column, from the bottom up: the row of looks, the wear button, the look's name
		float rowH = 38, btnH = 20, infoH = 38;
		float bottom = top + height - 4;
		float rowY = bottom - rowH;
		float btnY = rowY - 6 - btnH;
		float infoY = btnY - 4 - infoH;
		float splashH = Math.max(40, infoY - 4 - y);

		splash(left, y, width, splashH);

		ColorBlock info = new ColorBlock(width, infoH, PANEL);
		info.x = left;
		info.y = infoY;
		add(info);
		border(left, infoY, width, infoH);
		boolean mine = picked == null || picked.unlocked() || DeviceCompat.isDebug();
		boolean on = Skins.worn(hero) == picked;
		RenderedTextBlock lookName = renderTextBlock(picked == null ? Messages.get(Skins.class, "usual") : picked.title(), 9);
		lookName.hardlight(GOLD);
		lookName.setPos(left + (width - lookName.width()) / 2f, infoY + 3);
		align(lookName);
		add(lookName);
		String line = picked == null ? Messages.get(Skins.class, "usual_desc") : mine ? picked.desc() : picked.goal();
		RenderedTextBlock desc = renderTextBlock(line, 6);
		desc.maxWidth((int) width - 8);
		desc.align(RenderedTextBlock.CENTER_ALIGN);
		desc.setPos(left + (width - desc.width()) / 2f, lookName.bottom() + 2);
		align(desc);
		add(desc);
		//a locked look shows how far along the way to it the player is
		if (!mine){
			float barW = width - 40, filled = Math.max(0, Math.min(1, picked.progress()));
			ColorBlock track = new ColorBlock(barW, 3, 0xFF3A3C44);
			track.x = left + 20; track.y = desc.bottom() + 3;
			add(track);
			ColorBlock fill = new ColorBlock(Math.max(1, barW * filled), 3, FRAME);
			fill.x = track.x; fill.y = track.y;
			add(fill);
			desc.setPos(desc.left(), desc.top() - 1);
		}
		RenderedTextBlock state = renderTextBlock(Messages.get(Skins.class, on ? "wearing" : mine ? "ready" : "locked"), 6);
		state.hardlight(on || mine ? GREEN : GREY);
		state.setPos(left + (width - state.width()) / 2f, desc.bottom() + (mine ? 2 : 8));
		align(state);
		add(state);

		//wear, with the arrows that go through this hero's looks beside it
		StyledButton prevLook = arrow(false, () -> otherLook(-1));
		StyledButton nextLook = arrow(true, () -> otherLook(1));
		prevLook.setRect(left, btnY, 18, btnH);
		nextLook.setRect(left + width - 18, btnY, 18, btnH);
		add(prevLook);
		add(nextLook);
		StyledButton wear = new StyledButton(Chrome.Type.RED_BUTTON, Messages.get(Skins.class, on ? "worn" : mine ? "wear" : "locked"), 9){
			@Override
			protected void onClick(){
				super.onClick();
				Skins.wear(hero, picked);
				redraw();
			}
		};
		wear.textColor(on || !mine ? GREY : GOLD);
		Locks.set(wear, mine && !on, on ? Messages.get(Skins.class, "already_worn") : picked == null ? null : picked.goal());
		wear.setRect(left + 22, btnY, width - 44, btnH);
		add(wear);

		thumbnails(left, rowY, width, rowH);

		//back to the heroes
		IconButton back = new IconButton(Icons.EXIT.get()){
			@Override
			protected void onClick(){
				onBackPressed();
			}
		};
		back.setRect(Camera.main.width - insets.right - 20, insets.top, 20, 20);
		add(back);

		fadeIn();
	}

	private StyledButton arrow( boolean right, Runnable action ){
		StyledButton b = new StyledButton(Chrome.Type.GREY_BUTTON_TR, right ? ">" : "<", 9){
			@Override
			protected void onClick(){
				super.onClick();
				action.run();
			}
		};
		b.textColor(GOLD);
		return b;
	}

	private void otherHero( int step ){
		List<HeroClass> heroes = Skins.heroes();
		int i = heroes.indexOf(hero);
		hero = heroes.get((i + step + heroes.size()) % heroes.size());
		picked = Skins.worn(hero);
		redraw();
	}

	private void otherLook( int step ){
		List<Skins.Skin> looks = looks();
		int i = looks.indexOf(picked);
		picked = looks.get((i + step + looks.size()) % looks.size());
		redraw();
	}

	//the usual look first, then the others
	private static List<Skins.Skin> looks(){
		List<Skins.Skin> looks = new ArrayList<>();
		looks.add(null);
		looks.addAll(Skins.of(hero));
		return looks;
	}

	private static void redraw(){
		ShatteredPixelDungeon.switchNoFade(SkinsScene.class);
	}

	//the look's picture, cut to the box; its pixels all the same size, as on the hero screen
	private void splash( float x, float y, float w, float h ){
		String art = picked == null ? Skins.ownSplash(hero) : picked.splash;
		SmartTexture tex = TextureCache.get(art);
		Image img = new Image(tex);
		float z = Camera.main.zoom;
		float scale;
		if (art.startsWith("splashes/fork_")){
			int pix = Math.max(1, Math.round(h * z * ForkUi.SPLASH_PIXEL / tex.height));
			scale = pix / (ForkUi.SPLASH_PIXEL * z);
		} else {
			scale = h / tex.height;
		}
		float cw = Math.min(tex.width, w / scale), ch = Math.min(tex.height, h / scale);
		float x0 = (tex.width - cw) / 2f, y0 = (tex.height - ch) / 2f;
		img.frame(tex.uvRect(x0, y0, x0 + cw, y0 + ch));
		img.scale.set(scale);
		img.x = x + (w - img.width()) / 2f;
		img.y = y + (h - img.height()) / 2f;
		align(img);
		add(img);
		if (picked != null && !(picked.unlocked() || DeviceCompat.isDebug())) img.hardlight(0.35f, 0.35f, 0.4f);
		border(img.x, img.y, img.width(), img.height());
	}

	//every look of this hero, the picked one framed in gold
	private void thumbnails( float x, float y, float w, float h ){
		List<Skins.Skin> looks = looks();
		float size = h;
		float gap = 4;
		float total = looks.size() * size + (looks.size() - 1) * gap;
		float cx = x + (w - total) / 2f;
		for (final Skins.Skin s : looks){
			final boolean mine = s == null || s.unlocked() || DeviceCompat.isDebug();
			Component cell = new com.shatteredpixel.shatteredpixeldungeon.ui.Button(){
				@Override
				protected void onClick(){
					picked = s;
					redraw();
				}
			};
			cell.setRect(cx, y, size, size);
			add(cell);
			ColorBlock box = new ColorBlock(size, size, PANEL);
			box.x = cx;
			box.y = y;
			add(box);
			if (s == picked) border(cx, y, size, size);
			Image look = Skins.portrait(hero, s);
			look.x = cx + (size - look.width()) / 2f;
			look.y = y + (size - look.height()) / 2f;
			align(look);
			if (!mine) look.hardlight(0.25f, 0.25f, 0.3f);
			add(look);
			if (!mine){
				ItemSprite key = new ItemSprite(ItemSpriteSheet.GOLDEN_KEY);
				key.x = cx + size - key.width() - 1;
				key.y = y + size - key.height() - 1;
				add(key);
			}
			cx += size + gap;
		}
	}

	private void border( float x, float y, float w, float h ){
		ColorBlock[] lines = {new ColorBlock(w + 2, 1, FRAME), new ColorBlock(w + 2, 1, FRAME), new ColorBlock(1, h, FRAME), new ColorBlock(1, h, FRAME)};
		lines[0].x = x - 1; lines[0].y = y - 1;
		lines[1].x = x - 1; lines[1].y = y + h;
		lines[2].x = x - 1; lines[2].y = y;
		lines[3].x = x + w; lines[3].y = y;
		for (ColorBlock l : lines) add(l);
	}

	@Override
	protected void onBackPressed(){
		hero = null;
		ShatteredPixelDungeon.switchNoFade(HeroSelectScene.class);
	}
}
