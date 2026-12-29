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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;

import java.util.ArrayList;
import java.util.List;

/**
 * The dried rose's part in the surface ending (the Amulet carried up), one of three:
 * - carried out: the hero carries the dried rose at the win, after the ghost's quest. The sad ghost sees the light
 *   and rests ("back_rose", among those who come out);
 * - left in the dungeon: the hero had the rose (identified) after the ghost's quest, but doesn't carry it at the win:
 *   dropped, sold, lost or changed into something else. The ghost waits by it ("below_rose", among those who stay);
 * - fused: the rose was fused with the handle of abyss in this run, wherever it is now. The hollow soul stays at the
 *   last stair ("below_hollow", among those who stay).
 * A run where the rose played no part (no rose, or no ghost's quest) has none of them.
 * They are told by EndingScene and AmuletVoice like the people helped or left behind, but never count for badges.
 */
public class RoseEnding {

	public static final String CARRIED = "rose", LEFT = "rose", FUSED = "hollow";

	private static final String KEY = "hollow_rose";

	//HollowRose.fuse: remembered for the ending of this run
	public static void markFused(){
		ForkQuests.set(KEY, 1);
	}

	public static boolean fused(){
		return ForkQuests.noted(KEY) > 0;
	}

	private static boolean carried( Hero hero ){
		for (Item i : hero.belongings) if (i.getClass() == DriedRose.class) return true;
		return false;
	}

	/** Adds the rose's ending, if it has one, to those who come out or to those who stay. */
	public static void addTo( List<String> helped, List<String> left ){
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		if (fused()){
			left.add(FUSED);
		} else if (Ghost.Quest.completed() && carried(hero)){
			helped.add(CARRIED);
		} else if (Ghost.Quest.completed() && Statistics.itemTypesDiscovered.contains(DriedRose.class)){
			left.add(LEFT);
		}
	}

	public static boolean is( String who ){
		return CARRIED.equals(who) || LEFT.equals(who) || FUSED.equals(who);
	}

	/** The people in a list, without the rose: only people count for badges. */
	public static List<String> people( List<String> list ){
		ArrayList<String> people = new ArrayList<>();
		for (String who : list) if (!is(who)) people.add(who);
		return people;
	}
}
