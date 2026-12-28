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
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.journal.MessageHistory;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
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
 * A run from before the fix is counted once, the first time it is opened: one potion of liquid flame for every wooden
 * barricade next to water still standing on the floors it has been to. The potions are owed until the run knows the
 * fire potion, and handed over then (on loading, or the moment it is identified), so nothing is lost by not knowing it
 * yet. New runs never get any.
 */
public class FireRefund {

	public static final String DONE = "fire_refund";   //0 never counted, 1 marked by v2.7.34/35, 2 new run, 3 counted
	public static final String OWED = "fire_refund_owed";

	private static final int MARKED_BEFORE = 1, NEW_RUN = 2, COUNTED = 3;

	//Dungeon.init: a run that starts with the fix never lost a potion to it
	public static void newRun(){
		ForkQuests.set(DONE, NEW_RUN);
	}

	//Dungeon.loadGame, once there is a hero
	public static void onLoad( int save ){
		try {
			count(save);
			payOwed();
		} catch (Exception e){
			//every older run passes here: whatever goes wrong with the refund, the run itself must still open
			Game.reportException(e);
		}
	}

	//Potion.setKnown: the fire potion was just identified
	public static void potionKnown( Item potion ){
		if (!(potion instanceof PotionOfLiquidFlame)) return;
		//a won run and the rankings identify the whole backpack while going through it: nothing may be added to it then,
		//and the rankings show another run than the one these potions are owed to
		if (Dungeon.level == null || Statistics.gameWon) return;
		try {
			payOwed();
		} catch (Exception e){
			Game.reportException(e);
		}
	}

	private static void count( int save ){
		if (Dungeon.hero == null) return;
		int done = ForkQuests.noted(DONE);
		if (done == NEW_RUN || done == COUNTED) return;
		//v2.7.34 and v2.7.35 marked a run handled on its first load even when they gave nothing because the potion
		//wasn't known yet: those runs are counted again, unless the history shows the potions were given
		if (done == MARKED_BEFORE && givenBefore()){
			ForkQuests.set(DONE, COUNTED);
			return;
		}
		ForkQuests.set(DONE, COUNTED);
		//with the water rule off, none could have been wasted on water
		if (!ForkSettings.on(ForkSettings.Feature.WATER_POTIONS)) return;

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
		ForkQuests.set(OWED, count);
	}

	//how the message that came with the potions starts, in both languages: the player may have changed it since
	private static final String[] GIVEN = {
			"Fire potions now burn wooden barricades next to water",
			"Las pociones de fuego ya queman las barricadas de madera junto al agua" };

	//the message that came with the potions, in the run's saved message history
	private static boolean givenBefore(){
		for (MessageHistory.Entry e : MessageHistory.range(0, MessageHistory.size())){
			for (String start : GIVEN) if (e.text.startsWith(start)) return true;
		}
		return false;
	}

	//what is owed goes to the hero once the run knows the fire potion
	static void payOwed(){
		int owed = ForkQuests.noted(OWED);
		if (owed <= 0 || Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		if (!new PotionOfLiquidFlame().isKnown()) return;
		ForkQuests.set(OWED, 0);
		give(owed);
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
