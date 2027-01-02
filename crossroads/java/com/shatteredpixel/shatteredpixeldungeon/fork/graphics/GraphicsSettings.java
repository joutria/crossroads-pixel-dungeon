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

package com.shatteredpixel.shatteredpixeldungeon.fork.graphics;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameSettings;

/**
 * How much the game draws beyond Shattered's own pictures: light and shadow now, and later water, footprints and
 * grass (docs/fork/GRAPHICS.md). It is not one of {@link com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings}'
 * switches, because it changes nothing in the game itself, only what the phone has to draw.
 *
 * Until the player picks one, it is "automatic": what the device can take ({@link #deviceDefault}), one step lower
 * each time the game keeps drawing slowly with it on ({@link #slow}).
 */
public class GraphicsSettings extends GameSettings {

	public enum Quality {
		//only Shattered's pictures
		OFF,
		//light and shadow, and flames that flicker, at 2 light pixels a cell
		LOW,
		//the same at 4 light pixels a cell, and tall grass casts shadows too
		HIGH
	}

	private static final String KEY = "fork_gfx_quality";       //-1 automatic, or a Quality
	static final String AUTO_CAP = "fork_gfx_auto_cap";  //how far automatic has come down on this device

	private static Quality cached;

	public static Quality quality(){
		if (cached == null){
			int chosen = getInt(KEY, -1, -1, Quality.values().length - 1);
			cached = chosen >= 0 ? Quality.values()[chosen] : automatic();
		}
		return cached;
	}

	public static boolean on(){
		return quality() != Quality.OFF;
	}

	public static boolean automaticMode(){
		return getInt(KEY, -1, -1, Quality.values().length - 1) < 0;
	}

	//null goes back to automatic
	public static void quality( Quality q ){
		put(KEY, q == null ? -1 : q.ordinal());
		cached = null;
	}

	static Quality automatic(){
		Quality device = deviceDefault();
		int cap = getInt(AUTO_CAP, Quality.HIGH.ordinal(), 0, Quality.HIGH.ordinal());
		return Quality.values()[Math.min(device.ordinal(), cap)];
	}

	public static Quality deviceDefault(){
		Quality q = deviceDefault(DeviceCompat.isAndroid(), DeviceCompat.isDesktop(),
				DeviceCompat.getPlatformVersion(), Runtime.getRuntime().maxMemory());
		//a phone that can take it: how much, it measures itself (PhoneBudget)
		return q == Quality.LOW ? PhoneBudget.measured() : q;
	}

	/**
	 * Phones from before Android 8, or that give the game less than 192 MB, are the ones that already struggle with
	 * Shattered alone: they start with it off. Other phones and tablets start at LOW, computers at HIGH.
	 */
	public static Quality deviceDefault( boolean android, boolean desktop, int androidVersion, long maxMemory ){
		if (desktop) return Quality.HIGH;
		if (android && (androidVersion < 26 || maxMemory < 192L * 1024 * 1024)) return Quality.OFF;
		return Quality.LOW;
	}

	//the game kept drawing slowly with the extra pictures on: automatic takes one step down, and remembers it
	static void slow(){
		if (!automaticMode() || quality() == Quality.OFF) return;
		put(AUTO_CAP, quality().ordinal() - 1);
		cached = null;
	}

	public static void forget(){
		cached = null;
	}

	//WndForkSettings, under Interface
	public static RedButton button(){
		return new RedButton( Messages.get(GraphicsSettings.class, "button", name(quality())), 9 ){
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.scene().addToFront(window(this));
			}
		};
	}

	//the four choices; the button that opened it says the new one
	public static WndOptions window( RedButton from ){
		return new WndOptions(
				Messages.get(GraphicsSettings.class, "title"),
				Messages.get(GraphicsSettings.class, "body"),
				Messages.get(GraphicsSettings.class, "auto", name(automatic())),
				name(Quality.HIGH), name(Quality.LOW), name(Quality.OFF)){
			@Override
			protected void onSelect( int index ) {
				quality(index == 0 ? null : Quality.values()[Quality.values().length - index]);
				from.text(Messages.get(GraphicsSettings.class, "button", name(quality())));
			}
		};
	}

	static String name( Quality q ){
		return Messages.get(GraphicsSettings.class, q.name().toLowerCase());
	}
}
