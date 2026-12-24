/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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


package com.shatteredpixel.shatteredpixeldungeon.android;

import android.app.Activity;

//fork: the Google Play version (-Pplay) has no self-updater: Google Play doesn't allow an app to download and install
// its own updates, so the code that does it (src/github/java and services/updates/forkUpdates) isn't in it at all.
// AndroidLauncher never calls this in that version either (BuildConfig.PLAY).
public class ForkUpdateHook {

	public static void install( Activity activity ){}

}
