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

package com.shatteredpixel.shatteredpixeldungeon.fork.lore;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.GameSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.TreeSet;

/**
 * The surveyor's log: fifteen pages of the city's old mapping expedition, three in each of the fork's new
 * regions. Bram Ren, the Cartographer's great-grandfather, wrote the first nine and turned back at the ice;
 * Ilsa Marn, the draughtswoman, went on alone and wrote the last six. Lore bible: docs/fork/LORE.md.
 *
 * Like SPD's region lore pages, found pages are kept across runs (in the game's preferences, not the save),
 * and each run drops at most one page per region: the first one still missing, on a later floor of the region
 * the more of its pages were already found. The journal lists them under the Story tab, and the Cartographer
 * reads the ones found in this run.
 *
 * To add pages: new ids go at the end of their region's list (found ones are stored by id, never by position),
 * with "title_<id>" and "text_<id>" in both languages. A new region needs its line in pages().
 */
public class Expedition {

	public static final int PER_REGION = 3;

	//kept in the game's preferences: the ids of every page ever found, comma-separated
	private static final String FOUND = "fork_lore_expedition";

	//per run, in ForkQuests: "lore_<region>" = 1 once that region's page was placed in this run,
	//"lore_got_<page>" = 1 once picked up in this run, "lore_read_<page>" = 1 once the Cartographer read it,
	//"lore_run" = how many were picked up in this run
	private static final String RUN = "lore_run";

	//every page in reading order; "<region id>_<n>"
	public static ArrayList<String> pages(){
		ArrayList<String> all = new ArrayList<>();
		for (Region r : Region.values()){
			for (int i = 1; i <= PER_REGION; i++) all.add(r.id + "_" + i);
		}
		return all;
	}

	//pages are placed only in runs with the new regions
	public static boolean on(){
		return shown() && ForkRegions.on();
	}

	//the journal and the Cartographer talk about the pages found in any run
	public static boolean shown(){
		return ForkSettings.on(ForkSettings.Feature.EXPEDITION_PAGES);
	}

	//--- what has been found, across runs ---

	public static TreeSet<String> found(){
		String text = GameSettings.getString(FOUND, "");
		return text.isEmpty() ? new TreeSet<>() : new TreeSet<>(Arrays.asList(text.split(",")));
	}

	public static boolean isFound( String page ){
		return found().contains(page);
	}

	public static int foundCount(){
		int n = 0;
		TreeSet<String> found = found();
		for (String p : pages()) if (found.contains(p)) n++;
		return n;
	}

	public static boolean complete(){
		return foundCount() == pages().size();
	}

	//the deepest region with a page found, or null
	public static Region deepestFound(){
		TreeSet<String> found = found();
		Region deepest = null;
		for (Region r : Region.values()){
			for (int i = 1; i <= PER_REGION; i++) if (found.contains(r.id + "_" + i)) deepest = r;
		}
		return deepest;
	}

	//ExpeditionPage: the hero picked one up
	static void markFound( String page ){
		TreeSet<String> found = found();
		boolean first = found.add(page);
		if (first) GameSettings.put(FOUND, String.join(",", found));
		if (ForkQuests.noted("lore_got_" + page) == 0){
			ForkQuests.set("lore_got_" + page, 1);
			ForkQuests.add(RUN, 1);
		}
	}

	//--- in this run ---

	//pages found in this run, for Rumors and the Bard
	public static int foundThisRun(){
		return ForkQuests.noted(RUN);
	}

	//Cartographer: the first page picked up in this run that she hasn't read yet; null if none
	public static String unread(){
		for (String p : pages()){
			if (ForkQuests.noted("lore_got_" + p) > 0 && ForkQuests.noted("lore_read_" + p) == 0) return p;
		}
		return null;
	}

	public static void read( String page ){
		ForkQuests.set("lore_read_" + page, 1);
	}

	//--- placing a page ---

	//RegionLevel.createItems: at most one page per region and run, like SPD's lore pages
	public static boolean drop( Level level, Region region, int floor ){
		String next = due(region, floor);
		if (next == null) return false;
		//somewhere the hero can walk to, never behind a locked or hidden door
		int cell = QuestNPC.freeCell(level, -1, 0);
		if (cell < 0) return false;
		ForkQuests.set("lore_" + region.id, 1);
		level.drop(new ExpeditionPage(next), cell);
		return true;
	}

	//ForkHooks.levelSwitched: a floor made before the log existed, in a run in progress, gets its page now
	public static void levelSwitched(){
		if (!ForkRegions.inRegion() || Dungeon.level == null) return;
		if (drop(Dungeon.level, ForkRegions.current(), ForkRegions.floorOf(Dungeon.depth))){
			GLog.p(Messages.get(ExpeditionPage.class, "dropped"));
		}
	}

	//the page this floor should have, or null: none left in the region, one already placed in this run, or too early
	private static String due( Region region, int floor ){
		if (!on() || region == null || floor >= 5 || ForkQuests.get("lore_" + region.id) > 0) return null;

		TreeSet<String> found = found();
		String next = null;
		int foundHere = 0;
		for (int i = 1; i <= PER_REGION; i++){
			String p = region.id + "_" + i;
			if (found.contains(p)) foundHere++;
			else if (next == null) next = p;
		}
		//the first missing page shows up on floor 1, 2 or 3 of the region, later the more were found
		return floor < 1 + foundHere ? null : next;
	}

	//RegionLevel: the page's cell is picked with a generator of its own so the rest of the floor stays the same
	public static long seed(){
		return Dungeon.seedCurDepth() + 0x10E0L;
	}

	//--- texts ---

	public static String title( String page ){
		return Messages.get(Expedition.class, "title_" + page);
	}

	public static String text( String page ){
		return Messages.get(Expedition.class, "text_" + page);
	}

	public static String regionOf( String page ){
		return page.substring(0, page.lastIndexOf('_'));
	}

	//Bram wrote the first three regions, Ilsa the rest
	public static int image( String page ){
		switch (regionOf(page)){
			case "spiders": return ItemSpriteSheet.PRISON_PAGE;
			case "earth":   return ItemSpriteSheet.CAVES_PAGE;
			case "ice":     return ItemSpriteSheet.CITY_PAGE;
			default:        return ItemSpriteSheet.HALLS_PAGE;
		}
	}
}
