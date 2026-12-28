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

package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.TreeSet;

/**
 * Before this fix a fire potion breaking on water only made steam, even when a wooden barricade stood right beside it,
 * so a hero standing in water could neither drink nor throw one to open it, and lost the potions trying.
 * The first time a run from before the fix is opened, it gets one potion of liquid flame back for every wooden
 * barricade next to water still standing on the floors it has been to. Once per run; new runs never get one.
 */
public class FireRefund {

	public static final String DONE = "fire_refund";

	//Dungeon.init: a run that starts with the fix never lost a potion to it
	public static void newRun(){
		ForkQuests.set(DONE, 1);
	}

	//Dungeon.loadGame, once there is a hero
	public static void onLoad( int save ){
		try {
			refund(save);
		} catch (Exception e){
			//every older run passes here once: whatever goes wrong with the refund, the run itself must still open
			Game.reportException(e);
		}
	}

	private static void refund( int save ){
		if (Dungeon.hero == null || ForkQuests.noted(DONE) > 0) return;
		ForkQuests.set(DONE, 1);
		//with the water rule off, or before the potion is known, none could have been wasted on water
		if (!ForkSettings.on(ForkSettings.Feature.WATER_POTIONS)) return;
		if (!new PotionOfLiquidFlame().isKnown()) return;

		int count = 0;
		for (int id : Dungeon.generatedLevels.toArray(new Integer[0])){
			int depth = id % 1000, branch = id / 1000;
			try {
				Bundle file = FileUtils.bundleFromFile(GamesInProgress.depthFile(save, depth, branch));
				count += count(file.getBundle("level"), depth, branch);
			} catch (IOException e){
				//a floor with no file of its own: nothing to count there
			} catch (Exception e){
				Game.reportException(e);
			}
		}
		give(count);
	}

	static void give( int count ){
		if (count <= 0) return;
		PotionOfLiquidFlame potions = new PotionOfLiquidFlame();
		potions.quantity(count);
		//loading a game there is no floor yet to drop it on: a full backpack takes it anyway, like PendingUse
		if (!potions.collect(Dungeon.hero.belongings.backpack)) Dungeon.hero.belongings.backpack.items.add(potions);
		GLog.p(Messages.get(FireRefund.class, "given", count));
	}

	//the wooden barricades next to water still standing on one saved floor: the ones a fire potion couldn't open
	public static int count( Bundle level, int depth, int branch ){
		if (level == null || !level.contains("map")) return 0;
		int[] map = level.getIntArray("map");
		int width = level.getInt("width");
		if (width <= 0 || map == null) return 0;
		TreeSet<Integer> barricades = new TreeSet<>();
		for (int c = 0; c < map.length; c++) if (map[c] == Terrain.BARRICADE) barricades.add(c);

		int count = 0;
		for (int c : barricades){
			if (byWater(map, width, c)) count++;
		}
		return count;
	}

	private static boolean byWater( int[] map, int width, int cell ){
		int x = cell % width, y = cell / width, height = map.length / width;
		for (int dx = -1; dx <= 1; dx++){
			for (int dy = -1; dy <= 1; dy++){
				if (dx == 0 && dy == 0) continue;
				int nx = x + dx, ny = y + dy;
				if (nx < 0 || ny < 0 || nx >= width || ny >= height) continue;
				if ((Terrain.flags[map[nx + ny * width]] & Terrain.LIQUID) != 0) return true;
			}
		}
		return false;
	}
}
