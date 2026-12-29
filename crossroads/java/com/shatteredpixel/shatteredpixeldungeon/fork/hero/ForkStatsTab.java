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
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHeroInfo;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;

import java.util.Locale;

//WndHero's first tab: icons, bars and explanations instead of SPD's plain text (SPD's StatsTab stays in WndHero,
//no longer shown). Used to be written inside WndHero.
public class ForkStatsTab extends Group {

	//SPD's title of its own stats tab, WndHero$StatsTab, which is private to the window
	private static final String TITLE = "windows.wndhero$statstab.title";

	//tall phones have room for more, which saves scrolling. SPD's window is always 120 tall
	public static int windowHeight(){
		return PixelScene.landscape() ? 120 : Math.max(120, Math.min(160, PixelScene.uiCamera.height - 90));
	}

	private final int width, height;
	private HeroOverview overview;

	public ForkStatsTab( int width, int height ){
		this.width = width;
		this.height = height;
	}

	public void initialize(){

		for (Gizmo g : members){
			if (g != null) g.destroy();
		}
		clear();

		Hero hero = Dungeon.hero;

		IconTitle title = new IconTitle();
		title.icon( HeroSprite.avatar(hero) );
		if (hero.name().equals(hero.className()))
			title.label( Messages.get(TITLE, hero.lvl, hero.className() ).toUpperCase( Locale.ENGLISH ) );
		else
			title.label((hero.name() + "\n" + Messages.get(TITLE, hero.lvl, hero.className())).toUpperCase(Locale.ENGLISH));
		title.color(Window.TITLE_COLOR);
		title.setRect( 0, 0, width-16, 0 );
		add(title);

		IconButton infoButton = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				super.onClick();
				if (ShatteredPixelDungeon.scene() instanceof GameScene){
					GameScene.show(new WndHeroInfo(hero.heroClass));
				} else {
					ShatteredPixelDungeon.scene().addToFront(new WndHeroInfo(hero.heroClass));
				}
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
			}

		};
		infoButton.setRect(title.right(), 0, 16, 16);
		add(infoButton);

		overview = new HeroOverview();
		add(overview);
		float top = Math.max(title.bottom(), 16) + 3;
		//the rows share the space there is, and scroll if it is too little
		overview.rowHeight(Math.max(18, Math.min(24, (int)((height - top) / 5))));
		overview.setRect(0, top, width, height - top);
		overview.refresh();
	}

	public void layoutList(){
		overview.setPos(overview.left(), overview.top());
	}
}
