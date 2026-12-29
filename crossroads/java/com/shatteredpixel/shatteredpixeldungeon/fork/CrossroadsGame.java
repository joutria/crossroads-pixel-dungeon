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
import com.watabou.utils.PlatformSupport;

//The game the launchers start: SPD's ShatteredPixelDungeon with the fork's watch over frames, errors and pauses.
//These used to be written inside ShatteredPixelDungeon.java; the launchers (Android, PC, iOS) create this class instead.
public class CrossroadsGame extends ShatteredPixelDungeon {

	public CrossroadsGame( PlatformSupport platform ){
		super( platform );
	}

	@Override
	public void create() {
		super.create();
		ForkHooks.appStarted(); //killswitch watchdog
	}

	//the killswitch watches frames that never end and keeps the run on an overflow
	@Override
	public void render() {
		ForkHooks.frameStarted();
		try {
			super.render();
		} catch (VirtualMachineError e) {
			ForkHooks.renderStopped(e);
			throw e;
		} finally {
			ForkHooks.frameEnded();
		}
	}

	//every error the game catches counts in the run log and goes in an error report (if the player agrees)
	@Override
	protected void logException( Throwable tr ) {
		try {
			ForkHooks.errorReported(tr);
		} catch (Throwable t) {
			//the log below still gets it
		}
		super.logException(tr);
	}

	@Override
	public void pause() {
		ForkHooks.appPaused(true);
		super.pause();
	}

	@Override
	public void resume() {
		super.resume();
		ForkHooks.appPaused(false);
	}
}
