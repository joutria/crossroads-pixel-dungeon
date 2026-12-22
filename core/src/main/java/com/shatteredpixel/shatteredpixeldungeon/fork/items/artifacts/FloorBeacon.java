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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/**
 * Lloyd's Beacon, restored with tighter rules for this fork:
 * it only returns you to a mark on the floor you are on, and it does nothing in boss arenas,
 * so it can't be used to escape a fight or to skip back to earlier floors.
 * Reuses SPD's dormant LloydsBeacon class for everything else (charging, zapping, boss upgrades).
 */
public class FloorBeacon extends LloydsBeacon {

	public int returnBranch = 0;

	private static boolean blockedHere(){
		return Dungeon.bossLevel() || (Dungeon.level != null && Dungeon.level.locked);
	}

	private int shownFloor(){
		return com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions.displayDepth(returnDepth, returnBranch);
	}

	private boolean markOnThisFloor(){
		return returnDepth == Dungeon.depth && returnBranch == Dungeon.branch;
	}

	@Override
	public void execute( Hero hero, String action ) {

		if (action.equals(AC_ZAP) || action.equals(AC_SET) || action.equals(AC_RETURN)) {
			if (blockedHere()) {
				GLog.w(Messages.get(LloydsBeacon.class, "preventing"));
				QuickSlotButton.cancel();
				return;
			}
		}

		if (action.equals(AC_RETURN) && !markOnThisFloor()) {
			GLog.w(Messages.get(this, "other_floor", shownFloor()));
			return;
		}

		super.execute(hero, action);

		if (action.equals(AC_SET) && returnDepth == Dungeon.depth) {
			returnBranch = Dungeon.branch;
		}
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (returnDepth != -1){
			desc += "\n\n" + Messages.get(this, markOnThisFloor() ? "desc_set_here" : "desc_set_elsewhere", shownFloor());
		}
		return desc;
	}

	private static final String BRANCH = "return_branch";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(BRANCH, returnBranch);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		returnBranch = bundle.getInt(BRANCH);
	}
}
