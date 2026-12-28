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

package com.shatteredpixel.shatteredpixeldungeon.fork.badges;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Badges.Badge;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

//How the fork's badges are granted. Used to be written inside Badges.java, which keeps one line that hands over its
//private list of this run's badges and its way of showing one (Badges.validateFork).
public class BadgeGrants {

	//finishing the tutorial
	public static void validateTutorial(){
		Badges.validateFork(EnumSet.of(Badge.TUTORIAL));
	}

	//badges of the story, granted once however often it is called
	public static void validateStory( Badge badge ){
		Badges.validateFork(EnumSet.of(badge));
	}

	//grants those that are still missing. When a run from before they existed brings many at once,
	//only the first few get their banner
	public static void validate( Set<Badge> earned, HashSet<Badge> local, Consumer<Badge> displayBadge ){
		int banners = 0;
		boolean places = false;
		for (Badge badge : earned){
			if (badge.type == Badges.BadgeType.HIDDEN){
				places |= !Badges.isUnlocked(badge);
				Badges.unlock(badge);
			} else if (badge.type == Badges.BadgeType.LOCAL ? local.add(badge) : !Badges.isUnlocked(badge)){
				if (!Badges.isUnlocked(badge) && ++banners > 2) announce(badge);
				else displayBadge.accept(badge);
			}
		}
		if (!places) return;
		for (Badge all : new Badge[]{ Badge.ALL_ZONES, Badge.ALL_REGIONS }){
			boolean complete = true;
			for (String part : ForkHooks.badgeParts(all)){
				complete &= Badges.isUnlocked(Badge.valueOf(part));
			}
			if (complete) displayBadge.accept(all);
		}
	}

	//what Badges.displayBadge says and does for a new badge, without its banner
	private static void announce( Badge badge ){
		if (badge.type != Badges.BadgeType.JOURNAL && !Dungeon.customSeedText.isEmpty()) return;
		Badges.unlock(badge);
		ForkHooks.badgeEarned(badge);

		GLog.h( Messages.get(Badges.class, "new", badge.title() + " (" + badge.desc() + ")") );
		GLog.newLine();
	}

	//the places of a badge that asks for all of them, after its description. Null for the other badges
	public static String partsDesc( Badge badge, String result ){
		String[] parts = ForkHooks.badgeParts(badge);
		if (parts == null) return null;
		for (int i = 0; i < parts.length; i++){
			//places the player hasn't been to keep their secret
			result += Badges.isUnlocked(Badge.valueOf(parts[i]))
					? "\n_" + ForkHooks.badgePartName(badge, i) + "_" : "\n???";
		}
		return result;
	}
}
