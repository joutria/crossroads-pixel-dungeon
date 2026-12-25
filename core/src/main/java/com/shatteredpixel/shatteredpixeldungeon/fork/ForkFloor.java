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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkLevelFeatures;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.CeremonialDagger;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Lantern;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.PotionOfMight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.ScrollOfMagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.Random;

/**
 * Everything the fork adds to a freshly generated floor, in one place.
 * Hook from Dungeon.newLevel, right after level.create().
 */
public class ForkFloor {

	public static void decorate( Level level ){
		//rocky edges, waterfalls, pits and moss, before anyone looks for a free cell
		com.shatteredpixel.shatteredpixeldungeon.fork.underground.Underground.decorate(level);
		ForkLevelFeatures.decorate(level);

		ForkWorld.retrofit(level); //the alternate paths' extra stairs, on every kind of floor

		//the alternate paths' floors get the NPCs of the main floors they replace
		if (level instanceof RegularLevel && Dungeon.branch != 0
				&& com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.current() != null){
			ForkWorld.decorate(level);
		}
		if (level instanceof RegularLevel) com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear.place(level);
		if (level instanceof RegularLevel) com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras.place(level);

		if (!(level instanceof RegularLevel) || Dungeon.branch != 0){
			com.shatteredpixel.shatteredpixeldungeon.fork.living.Living.decorate(level); //the new regions; it skips side areas by itself
			return;
		}

		ForkFeelings.apply(level);
		ForkMobsSpawner.populate(level);
		ForkWorld.decorate(level);
		com.shatteredpixel.shatteredpixeldungeon.fork.quests.Recruiter.place(level);

		//a shackled prisoner to free, now and then (Brogue's captives)
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.Captive.place(level);

		com.shatteredpixel.shatteredpixeldungeon.fork.living.Living.decorate(level);

		//the last dead hero's heirloom, on the first floor
		if (Dungeon.depth == 1) com.shatteredpixel.shatteredpixeldungeon.fork.fate.Heirloom.place(level);

		//one lantern per run, on floor 2; one ceremonial dagger, on floor 4
		if (Dungeon.depth == 2 && ForkSettings.on(ForkSettings.Feature.STEALTH_LANTERN)){
			dropSomewhere(level, new Lantern());
		}
		if (Dungeon.depth == 4 && ForkSettings.on(ForkSettings.Feature.PRESSURE)){
			dropSomewhere(level, new CeremonialDagger());
		}

		if (ForkSettings.on(ForkSettings.Feature.RESTORED_CONSUMABLES)){
			//about one Potion of Might and two Scrolls of Magical Infusion per run, from the fork's own list
			if (Random.Float() < 0.05f) dropSomewhere(level, new PotionOfMight());
			if (Random.Float() < 0.08f) dropSomewhere(level, new ScrollOfMagicalInfusion());
		}
	}

	//false only if the floor has no free cell at all. When the random tries miss, it takes a cell the hero can walk to
	//(it used to give up, and the item was lost: an heirloom too)
	public static boolean dropSomewhere( Level level, Item item ){
		for (int tries = 0; tries < 30; tries++){
			int cell = level.randomRespawnCell(null);
			if (cell == -1) continue;
			if (level.heaps.get(cell) != null || level.map[cell] == Terrain.ENTRANCE || level.map[cell] == Terrain.EXIT) continue;
			level.drop(item, cell);
			return true;
		}
		int cell = com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC.freeCell(level, -1, 0);
		if (cell < 0) return false;
		level.drop(item, cell);
		return true;
	}
}
