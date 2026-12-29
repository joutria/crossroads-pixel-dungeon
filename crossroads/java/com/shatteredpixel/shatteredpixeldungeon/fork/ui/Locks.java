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

package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * Nothing that keeps the player out stays silent: a locked option or button still answers a tap, with why it is locked
 * and what opens it (Button.lock, WndOptions.lockedReason, QuestNPC.lockIf). tools/checks ExplainedLocksTest fails
 * when new code disables a choice without saying why.
 */
public class Locks {

	//the line that tells where the reason was shown last, for the tests
	public static String lastShown = null;

	//a tap on something locked
	public static void explain( String why ){
		if (why == null || why.isEmpty()) why = unavailable();
		lastShown = why;
		if (ShatteredPixelDungeon.scene() != null) ShatteredPixelDungeon.scene().addToFront(new WndMessage(why));
	}

	//in a run, where a line in the log is enough (stairs, doors)
	public static void say( String why ){
		lastShown = why;
		GLog.w(why);
	}

	//locks a button with its reason, or opens it
	public static void set( StyledButton b, boolean open, String why ){
		b.enable(open);
		if (!open) b.lock(why == null ? unavailable() : why);
	}

	public static void set( ItemSlot b, boolean open, String why ){
		b.enable(open);
		if (!open) b.lock(why == null ? unavailable() : why);
	}

	//for a button that SPD's line before this one has just opened or closed: says why if it closed it
	public static void why( Button b, String why ){
		if (!b.active) b.lock(why == null ? unavailable() : why);
	}

	//null when the choice can be made, else why not: the first reason that holds
	public static String first( String... whys ){
		for (String w : whys) if (w != null) return w;
		return null;
	}

	public static String unless( boolean ok, String why ){
		return ok ? null : why;
	}

	public static String gold( int price ){
		return Dungeon.gold >= price ? null : Messages.get(Locks.class, "gold", price, Dungeon.gold);
	}

	//something counted: "you need 3 bottle caps and have 1"
	public static String need( int have, int need, String what ){
		return have >= need ? null : Messages.get(Locks.class, "need", need, what, have);
	}

	public static String relics( int have, int need ){
		return need( have, need, Messages.get(Locks.class, "relics"));
	}

	public static String unavailable(){
		return Messages.get(Locks.class, "unavailable");
	}
}
