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

/**
 * Web addresses the menus open.
 */
public class ForkLinks {

	//the repository's original name on purpose: GitHub forwards it to the current one, so it works
	// before and after a rename
	public static final String REPO     = "https://github.com/joutria/shattered-pixel-dungeon";
	public static final String RELEASES = REPO + "/releases";
	public static final String NEW_ISSUE = REPO + "/issues/new";

	//cuts a title at a word so it fits a news button's two lines without touching its date
	public static String shorten( String title ){
		final int max = 37;
		if (title.length() <= max) return title;
		int cut = title.lastIndexOf(' ', max);
		return title.substring(0, cut > 0 ? cut : max).replaceAll("[,;:.]$", "") + "...";
	}
}
