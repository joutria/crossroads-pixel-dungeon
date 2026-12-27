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

package com.shatteredpixel.shatteredpixeldungeon.fork.journal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.List;

/**
 * Every message of the run, kept with the run. SPD's log only shows the last few lines on screen, so a message
 * that told the player something important (a prize, a quest step) was lost once it scrolled away. GLog.i hands
 * each message here (ForkHooks.messageLogged); WndMessageHistory shows them. Saved with the fork quests, so it survives saving and closing
 * the game. Older saves have none: their history starts when they are loaded.
 */
public class MessageHistory {

	//about 50 floors of a busy run; the oldest go first
	public static final int MAX = 2500;

	public static class Entry {
		public final String text;
		public final int color;
		public final int floor;   //the floor as the player sees it, 0 before the dungeon
		public final int turn;
		public int times = 1;     //the same message again and again on one floor counts up instead

		Entry( String text, int color, int floor, int turn ){
			this.text = text;
			this.color = color;
			this.floor = floor;
			this.turn = turn;
		}
	}

	private static final ArrayList<Entry> entries = new ArrayList<>();

	//ForkQuests.reset: a new run, or another saved one
	public static synchronized void reset(){
		entries.clear();
	}

	//GLog.i, with the colour mark still in front, as the on-screen log gets it
	public static void add( String text ){
		if (text == null || Dungeon.hero == null) return; //title screens, and the start of a run before the hero
		int color = CharSprite.DEFAULT;
		if (text.startsWith(GLog.POSITIVE)){
			text = text.substring(GLog.POSITIVE.length());
			color = CharSprite.POSITIVE;
		} else if (text.startsWith(GLog.NEGATIVE)){
			text = text.substring(GLog.NEGATIVE.length());
			color = CharSprite.NEGATIVE;
		} else if (text.startsWith(GLog.WARNING)){
			text = text.substring(GLog.WARNING.length());
			color = CharSprite.WARNING;
		} else if (text.startsWith(GLog.HIGHLIGHT)){
			text = text.substring(GLog.HIGHLIGHT.length());
			color = CharSprite.NEUTRAL;
		}
		text = text.trim();
		if (text.isEmpty()) return;
		add(text, color, floor(), (int)Statistics.duration);
	}

	static synchronized void add( String text, int color, int floor, int turn ){
		if (!entries.isEmpty()){
			Entry last = entries.get(entries.size() - 1);
			if (last.floor == floor && last.color == color && last.text.equals(text)){
				last.times++;
				return;
			}
		}
		entries.add(new Entry(text, color, floor, turn));
		if (entries.size() > MAX) entries.subList(0, entries.size() - MAX).clear();
	}

	private static int floor(){
		try {
			return ForkRegions.displayDepth();
		} catch (RuntimeException e){
			return Dungeon.depth;
		}
	}

	public static synchronized int size(){
		return entries.size();
	}

	/** A copy of the messages from index from (inclusive) to to (exclusive), oldest first. */
	public static synchronized List<Entry> range( int from, int to ){
		from = Math.max(0, from);
		to = Math.min(entries.size(), to);
		return from >= to ? new ArrayList<>() : new ArrayList<>(entries.subList(from, to));
	}

	// ---- saved with the run ----

	private static final String NODE = "fork_messages";

	public static synchronized void store( Bundle quests ){
		if (entries.isEmpty()) return;
		int n = entries.size();
		String[] texts = new String[n];
		int[] colors = new int[n], floors = new int[n], turns = new int[n], times = new int[n];
		for (int i = 0; i < n; i++){
			Entry e = entries.get(i);
			texts[i] = e.text;
			colors[i] = e.color;
			floors[i] = e.floor;
			turns[i] = e.turn;
			times[i] = e.times;
		}
		Bundle b = new Bundle();
		b.put("texts", texts);
		b.put("colors", colors);
		b.put("floors", floors);
		b.put("turns", turns);
		b.put("times", times);
		quests.put(NODE, b);
	}

	public static synchronized void restore( Bundle quests ){
		entries.clear();
		if (quests == null || !quests.contains(NODE)) return; //saved before there was a history: it starts now
		Bundle b = quests.getBundle(NODE);
		String[] texts = b.getStringArray("texts");
		int[] colors = b.getIntArray("colors"), floors = b.getIntArray("floors"),
				turns = b.getIntArray("turns"), times = b.getIntArray("times");
		if (texts == null) return;
		for (int i = Math.max(0, texts.length - MAX); i < texts.length; i++){
			if (texts[i] == null) continue;
			Entry e = new Entry(texts[i], at(colors, i, CharSprite.DEFAULT), at(floors, i, 0), at(turns, i, 0));
			e.times = Math.max(1, at(times, i, 1));
			entries.add(e);
		}
	}

	private static int at( int[] values, int i, int fallback ){
		return values != null && i < values.length ? values[i] : fallback;
	}
}
