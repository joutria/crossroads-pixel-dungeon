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
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

/**
 * Main dev menu window, opened from the in-game menu.
 */
public class WndDevMenu extends Window {

	//three columns in landscape so the whole menu fits on short screens
	private final int COLS       = PixelScene.landscape() ? 3 : 2;
	private final int WIDTH      = COLS == 3 ? 180 : 120;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 2;

	private float pos;
	private int col;
	private final java.util.ArrayList<RedButton> row = new java.util.ArrayList<>();

	public WndDevMenu(){
		super();

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(DevMenu.class, "title"), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2, 2 );
		PixelScene.align(title);
		add( title );
		pos = title.bottom() + 2;

		header("sec_spawn");
		button("items", new Runnable() { public void run() {
			GameScene.show(new WndDevItems());
		}});
		button("mobs", new Runnable() { public void run() {
			GameScene.show(new WndDevMobs());
		}});
		button("elements", new Runnable() { public void run() {
			GameScene.show(new WndDevElements());
		}});
		confirmButton("kill_all", new Runnable() { public void run() {
			DevMenu.killAllEnemies();
		}});

		header("sec_hero");
		button(DevMenu.godMode(Dungeon.hero) ? "god_mode_on" : "god_mode_off", new Runnable() { public void run() {
			DevMenu.toggleGodMode();
		}});
		confirmButton("heal", new Runnable() { public void run() {
			DevMenu.heal();
		}});
		confirmButton("level_up", new Runnable() { public void run() {
			DevMenu.levelUp(1);
		}});
		confirmButton("level_up_5", new Runnable() { public void run() {
			DevMenu.levelUp(5);
		}});
		confirmButton("strength", new Runnable() { public void run() {
			DevMenu.addStrength();
		}});
		confirmButton("gold", new Runnable() { public void run() {
			DevMenu.giveItem(Gold.class);
		}});
		button("upgrade", new Runnable() { public void run() {
			GameScene.selectItem(new WndBag.ItemSelector() {
				@Override
				public String textPrompt() {
					return Messages.get(DevMenu.class, "upgrade_prompt");
				}
				@Override
				public boolean itemSelectable( Item item ) {
					return item.isUpgradable();
				}
				@Override
				public void onSelect( Item item ) {
					if (item != null){
						item.upgrade();
						item.identify();
						Item.updateQuickslot();
						GLog.p(Messages.get(DevMenu.class, "upgraded", item.name()));
					}
				}
			});
		}});
		confirmButton("identify", new Runnable() { public void run() {
			DevMenu.identifyAll();
		}});

		header("sec_map");
		confirmButton("reveal", new Runnable() { public void run() {
			DevMenu.revealMap();
		}});
		button("teleport", new Runnable() { public void run() {
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect( Integer cell ) {
					if (cell != null) DevMenu.teleportHero(cell);
				}
				@Override
				public String prompt() {
					return Messages.get(DevMenu.class, "teleport_prompt");
				}
			});
		}});
		button("depth", new Runnable() { public void run() {
			GameScene.show(new WndDevDepth());
		}});
		flush();

		header("sec_fork");
		confirmButton("time_night", new Runnable() { public void run() {
			DevMenu.skipTo(true);
		}});
		confirmButton("time_day", new Runnable() { public void run() {
			DevMenu.skipTo(false);
		}});
		confirmButton("pressure_up", new Runnable() { public void run() {
			DevMenu.addPressure(30);
		}});
		confirmButton("pressure_reset", new Runnable() { public void run() {
			DevMenu.addPressure(-100);
		}});
		for (final com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone z
				: com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone.values()){
			confirmButton(z == com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone.VOLCANIC ? "go_rifts" : "go_" + z.id,
					new Runnable() { public void run() {
				DevMenu.goToZone(z);
			}});
		}
		confirmButton("alt_door_here", new Runnable() { public void run() {
			DevMenu.altDoorHere();
		}});
		confirmButton("echo_here", new Runnable() { public void run() {
			DevMenu.openEchoHere();
		}});
		confirmButton("temple_here", new Runnable() { public void run() {
			DevMenu.openTempleHere();
		}});
		confirmButton("rival_here", new Runnable() { public void run() {
			DevMenu.openRivalHere();
		}});
		confirmButton("perk", new Runnable() { public void run() {
			DevMenu.offerPerk();
		}});
		for (final com.shatteredpixel.shatteredpixeldungeon.fork.living.DevLiving d
				: com.shatteredpixel.shatteredpixeldungeon.fork.living.DevLiving.values()){
			confirmButton("living_" + d.name().toLowerCase(java.util.Locale.ENGLISH), new Runnable() { public void run() {
				d.run();
			}});
		}
		flush();

		resize( WIDTH, (int)pos );
	}

	private void header( String key ){
		flush();
		RenderedTextBlock txt = PixelScene.renderTextBlock( Messages.get(DevMenu.class, key), 7 );
		txt.hardlight( TITLE_COLOR );
		txt.setPos( 0, pos + GAP );
		PixelScene.align(txt);
		add( txt );
		pos = txt.bottom() + GAP;
	}

	//buttons are laid out COLS per row; each one closes this window and runs its action.
	//On desktop, resting the mouse on a button says what it does.
	private void button( final String key, final Runnable action ){
		final String label = Messages.get(DevMenu.class, key);
		final String desc = Messages.get(DevMenu.class, descKey(key));
		RedButton btn = new RedButton( label, 7 ){
			@Override
			protected void onClick() {
				hide();
				action.run();
			}
			@Override
			protected String hoverText() {
				return desc;
			}
		};
		btn.multiline = true;
		add( btn );
		float w = (WIDTH - GAP * (COLS - 1)) / (float)COLS;
		btn.setRect( col * (w + GAP), pos, w, BTN_HEIGHT );
		row.add( btn );
		col++;
		if (col >= COLS) flush();
	}

	//actions that change the game right away ask first, and "Back" returns to this menu
	private void confirmButton( final String key, final Runnable action ){
		button(key, new Runnable() { public void run() {
			WndDevPick.show(null, Messages.get(DevMenu.class, key), Messages.get(DevMenu.class, descKey(key)),
					Messages.get(DevMenu.class, "do_it"), action, new Runnable() {
						@Override
						public void run() {
							GameScene.show(new WndDevMenu());
						}
					});
		}});
	}

	//god mode's two labels share one description
	private static String descKey( String key ){
		if (key.startsWith("god_mode")) return "god_mode_desc";
		return key + "_desc";
	}

	private void flush(){
		if (col > 0){
			//a row is as tall as its tallest label
			int h = BTN_HEIGHT;
			for (RedButton b : row) h = Math.max( h, (int)Math.ceil(b.reqHeight()) );
			for (RedButton b : row) b.setSize( b.width(), h );
			row.clear();
			col = 0;
			pos += h + GAP;
		}
	}
}
