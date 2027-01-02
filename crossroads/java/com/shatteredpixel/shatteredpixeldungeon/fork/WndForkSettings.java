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

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.WndSeasons;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;

/**
 * The fork's feature switches. The main window lists the feature groups and the dev menu
 * switch; each group opens its own window with a checkbox and an info button per feature,
 * which keeps every window short enough for a phone screen.
 */
public class WndForkSettings extends Window {

	private static final int WIDTH_P    = 122;
	private static final int WIDTH_L    = 224;
	private static final int TTL_HEIGHT = 16;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 1;

	//a switch was changed since the main window opened: some only show once the screen is made again
	static boolean changed = false;

	private final ForkSettings.Group group;

	public WndForkSettings() {
		this(null);
	}

	//WndGame: the same switches without leaving the game
	public static RedButton menuButton( final Window menu ){
		RedButton btn = new RedButton( Messages.get(WndForkSettings.class, "short_title") ){
			@Override
			protected void onClick() {
				menu.hide();
				GameScene.show(new WndForkSettings());
			}
		};
		btn.icon(Icons.get(Icons.CHALLENGE_COLOR));
		return btn;
	}

	public WndForkSettings( final ForkSettings.Group group ) {
		super();
		this.group = group;
		if (group == null) changed = false;

		//landscape phones are short, so buttons go in two columns there
		final int cols = PixelScene.landscape() ? 2 : 1;
		final int WIDTH = cols == 2 ? WIDTH_L : WIDTH_P;
		final int colWidth = (WIDTH - (cols-1)*2) / cols;
		int i = 0;

		String ttl = group == null ? Messages.get(this, "title") : Messages.get(ForkSettings.class, group.key);
		RenderedTextBlock title = PixelScene.renderTextBlock( ttl, group == null ? 12 : 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2 );
		PixelScene.align(title);
		add( title );

		float pos = TTL_HEIGHT;

		if (group == null) {
			RenderedTextBlock note = PixelScene.renderTextBlock( Messages.get(this, "note"), 6 );
			note.maxWidth(WIDTH);
			note.setPos(0, pos);
			PixelScene.align(note);
			add( note );
			pos = note.bottom() + 2*GAP;

			ProfileButton profile = new ProfileButton();
			profile.setRect(0, pos, WIDTH, BTN_HEIGHT);
			add(profile);
			pos = profile.bottom() + 3*GAP;

			for (final ForkSettings.Group g : ForkSettings.Group.values()) {
				GroupButton btn = new GroupButton(g);
				btn.setRect((i % cols) * (colWidth + 2), pos + (i / cols) * (BTN_HEIGHT + GAP), colWidth, BTN_HEIGHT);
				add(btn);
				i++;
			}
			pos += ((i + cols - 1) / cols) * (BTN_HEIGHT + GAP);

			//not a gameplay feature: shows the dev menu button in the in-game menu
			CheckBox dev = new CheckBox( Messages.titleCase(Messages.get(ForkSettings.class, "dev_menu")) ){
				@Override
				protected void onClick() {
					super.onClick();
					ForkSettings.devMenu(checked());
				}
			};
			dev.checked( ForkSettings.devMenu() );
			dev.setRect( 0, pos + 2*GAP, WIDTH-16, BTN_HEIGHT );
			add( dev );
			addInfo(dev, "dev_menu_desc");
			pos = dev.bottom() + 3*GAP;

			RedButton reset = new RedButton( Messages.get(this, "reset") ){
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.scene().addToFront(new WndOptions(
							Messages.get(WndForkSettings.class, "reset"),
							Messages.get(WndForkSettings.class, "reset_body"),
							Messages.get(WndForkSettings.class, "reset_yes"),
							Messages.get(WndForkSettings.class, "reset_no")){
						@Override
						protected void onSelect( int index ) {
							if (index != 0) return;
							ForkSettings.reset();
							changed = true;
						}
					});
				}
			};
			reset.setRect(0, pos, WIDTH, BTN_HEIGHT);
			add(reset);
			pos = reset.bottom() + GAP;

		} else {
			if (group == ForkSettings.Group.INTERFACE){
				RedButton style = ForkUi.styleButton();
				style.setRect(0, pos, WIDTH, BTN_HEIGHT);
				add(style);
				pos = style.bottom() + GAP;
				RedButton graphics = GraphicsSettings.button();
				graphics.setRect(0, pos, WIDTH, BTN_HEIGHT);
				add(graphics);
				pos = graphics.bottom() + 2*GAP;
			}

			if (group == ForkSettings.Group.ITEMS){
				RedButton seasons = WndSeasons.button();
				seasons.setRect(0, pos, WIDTH, BTN_HEIGHT);
				add(seasons);
				pos = seasons.bottom() + 2*GAP;
			}

			boolean newGames = false;
			for (final ForkSettings.Feature f : ForkSettings.Feature.values()) {
				if (f.group != group) continue;

				CheckBox cb = new CheckBox( label(f) ){
					@Override
					protected void onClick() {
						super.onClick();
						ForkSettings.set(f, checked());
						if (f == ForkSettings.Feature.SEASONS) Holiday.clearCachedHoliday();
						changed = true;
					}
				};
				cb.checked( ForkSettings.on(f) );
				cb.setRect( (i % cols) * (colWidth + 2), pos + (i / cols) * (BTN_HEIGHT + GAP), colWidth-16, BTN_HEIGHT );
				add( cb );
				addInfo(cb, f.key + "_desc");
				newGames |= ForkSettings.newGamesOnly(f);
				i++;
			}
			pos += ((i + cols - 1) / cols) * (BTN_HEIGHT + GAP);

			if (newGames){
				RenderedTextBlock note = PixelScene.renderTextBlock( Messages.get(this, "new_games"), 6 );
				note.maxWidth(WIDTH);
				note.setPos(0, pos + GAP);
				PixelScene.align(note);
				add( note );
				pos = note.bottom() + GAP;
			}
		}

		resize( WIDTH, (int)pos );
	}

	//all the switches at once, and which set is in use
	private static class ProfileButton extends RedButton {

		private String shown;

		ProfileButton(){
			super( "" );
			icon(Icons.get(Icons.SHUFFLE));
		}

		//profiles and groups open over this window, so the name changes while this is showing
		@Override
		public void update() {
			super.update();
			String now = WndForkProfiles.currentName();
			if (!now.equals(shown)){
				shown = now;
				text(Messages.get(WndForkSettings.class, "profile", now));
			}
		}

		@Override
		protected void onClick() {
			super.onClick();
			ShatteredPixelDungeon.scene().addToFront(new WndForkProfiles());
		}
	}

	//a group with its icon and how many of its switches are on
	private static class GroupButton extends RedButton {

		private final ForkSettings.Group group;
		private final int total;
		private int on = -1;
		private RenderedTextBlock count;

		GroupButton( ForkSettings.Group group ){
			super( Messages.get(ForkSettings.class, group.key) );
			this.group = group;
			total = ForkSettings.count(group, false);
			leftJustify = true;
			icon(groupIcon(group));
			count = PixelScene.renderTextBlock(6);
			add(count);
		}

		//the group's window opens over this one, so the number changes while this is showing
		@Override
		public void update() {
			super.update();
			int now = ForkSettings.count(group, true);
			if (now != on){
				on = now;
				count.text(on + "/" + total);
				count.hardlight(on == total ? 0xAAAAAA : TITLE_COLOR);
				layout();
			}
		}

		@Override
		protected void layout() {
			super.layout();
			if (icon != null){
				//icons have different widths: names start at the same place
				icon.x = x + 3 + (16 - icon.width())/2f;
				PixelScene.align(icon);
				text.setPos(x + 21, text.top());
				PixelScene.align(text);
			}
			if (count == null) return;
			count.setPos(right() - count.width() - 4, y + (height - count.height())/2f);
			PixelScene.align(count);
		}

		@Override
		protected void onClick() {
			super.onClick();
			ShatteredPixelDungeon.scene().addToFront(new WndForkSettings(group));
		}
	}

	private static Image groupIcon( ForkSettings.Group g ){
		switch (g){
			case HEROES:    return Icons.get(Icons.TALENT);
			case GEAR:      return new ItemSprite(ForkItemSprites.FORK_HALBERD);
			case MAGIC:     return new ItemSprite(ForkItemSprites.FORK_BOOK_FIRE);
			case ITEMS:     return Icons.get(Icons.BACKPACK_LRG);
			case ALLIES:    return new ItemSprite(ForkItemSprites.FORK_WHISTLE);
			case SURVIVAL:  return new ItemSprite(ItemSpriteSheet.TORCH);
			case ENEMIES:   return Icons.get(Icons.SKULL);
			case FLOORS:    return Icons.get(Icons.STAIRS);
			case PATHS:     return Icons.get(Icons.STAIRS_CHASM);
			case NPCS:      return new ItemSprite(ItemSpriteSheet.GOLD);
			case INTERFACE: default: return Icons.get(Icons.PREFS);
		}
	}

	private static String label( ForkSettings.Feature f ){
		String name = Messages.titleCase(Messages.get(ForkSettings.class, f.key));
		return ForkSettings.newGamesOnly(f) ? name + " *" : name;
	}

	@Override
	public void hide() {
		super.hide();
		//bars, backpack size and such are laid out when the game screen is made
		if (group == null && changed && ShatteredPixelDungeon.scene() instanceof GameScene){
			changed = false;
			ShatteredPixelDungeon.seamlessResetScene();
		}
	}

	private void addInfo( CheckBox cb, final String descKey ){
		IconButton info = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.scene().addToFront(
						new WndMessage(Messages.get(ForkSettings.class, descKey))
				);
			}
		};
		info.setRect(cb.right(), cb.top(), 16, BTN_HEIGHT);
		add(info);
	}
}
