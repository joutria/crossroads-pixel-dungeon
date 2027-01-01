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

package com.shatteredpixel.shatteredpixeldungeon.fork.speedrun;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.challenges.MoreChallenges;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

/**
 * The speedrun timer (Jose, Dec 29 2026): "an optional feature you can enable from settings. It starts off and has a
 * separate leaderboard where points doesn't matter but time does".
 *
 * It counts real time with the run on screen, windows and menus included, as speedrun timers do, and stops while the
 * app is in the background or on another screen. Only a run that had the timer on from its first turn is timed, so
 * switching it on halfway can't make a run look fast. Won runs go on their own board, fastest first, kept apart from
 * Shattered's rankings and their points.
 */
public class Speedrun {

	//a frame longer than this is the app coming back from the background, not play
	static final float LONGEST_FRAME = 0.5f;
	public static final int BOARD_SIZE = 20;
	static final String FILE = "speedrun_times.dat";

	private static float seconds = 0;
	private static boolean timed = false;
	private static boolean finished = false;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.SPEEDRUN_TIMER);
	}

	// ---- the run ----

	//ForkHooks.runStarted
	public static void newRun(){
		seconds = 0;
		finished = false;
		timed = on() && !Tutorial.in();
	}

	public static void reset(){
		seconds = 0;
		timed = false;
		finished = false;
	}

	public static boolean timed(){
		return timed;
	}

	public static float seconds(){
		return seconds;
	}

	//GameScene.update, every frame
	public static void frame( float elapsed ){
		if (!timed || finished || Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		if (elapsed <= 0 || elapsed > LONGEST_FRAME) return;
		seconds += elapsed;
	}

	private static final String SECONDS = "speedrun_seconds";
	private static final String TIMED = "speedrun_timed";
	private static final String FINISHED = "speedrun_finished";

	public static void store( Bundle bundle ){
		bundle.put(SECONDS, seconds);
		bundle.put(TIMED, timed);
		bundle.put(FINISHED, finished);
	}

	public static void restore( Bundle bundle ){
		seconds = bundle.contains(SECONDS) ? bundle.getFloat(SECONDS) : 0;
		timed = bundle.contains(TIMED) && bundle.getBoolean(TIMED);
		finished = bundle.contains(FINISHED) && bundle.getBoolean(FINISHED);
	}

	//Dungeon.win and fail: a won run goes on the board, and the clock stops either way
	public static void runFinished( boolean win ){
		if (!timed || finished) return;
		finished = true;
		if (!win) return;
		Entry e = new Entry();
		e.seconds = seconds;
		e.hero = Dungeon.hero != null ? Dungeon.hero.heroClass.name() : "";
		e.date = System.currentTimeMillis();
		e.challenges = MoreChallenges.totalCount();
		e.seeded = Dungeon.customSeedText != null && !Dungeon.customSeedText.isEmpty();
		e.daily = Dungeon.daily;
		e.mode = Rush.in() ? "rush" : Workshop.in() ? "workshop" : "dungeon";
		int place = add(e);
		GLog.p(Messages.get(Speedrun.class, "won", clock(seconds)));
		if (place >= 0) GLog.p(Messages.get(Speedrun.class, "place", place + 1));
	}

	public static String clock( float secs ){
		long s = (long)Math.floor(secs);
		long h = s / 3600, m = (s / 60) % 60, r = s % 60;
		return h > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, r) : String.format(Locale.ROOT, "%d:%02d", m, r);
	}

	// ---- the board ----

	public static class Entry implements Comparable<Entry> {
		public float seconds;
		public String hero = "";
		public long date;
		public int challenges;
		public boolean seeded, daily;
		public String mode = "dungeon";

		@Override
		public int compareTo( Entry o ){
			return Float.compare(seconds, o.seconds);
		}

		Bundle bundle(){
			Bundle b = new Bundle();
			b.put("seconds", seconds);
			b.put("hero", hero);
			b.put("date", date);
			b.put("challenges", challenges);
			b.put("seeded", seeded);
			b.put("daily", daily);
			b.put("mode", mode);
			return b;
		}

		static Entry of( Bundle b ){
			Entry e = new Entry();
			e.seconds = b.getFloat("seconds");
			e.hero = b.getString("hero");
			e.date = b.getLong("date");
			e.challenges = b.getInt("challenges");
			e.seeded = b.getBoolean("seeded");
			e.daily = b.getBoolean("daily");
			e.mode = b.contains("mode") ? b.getString("mode") : "dungeon";
			return e;
		}
	}

	public static ArrayList<Entry> board(){
		ArrayList<Entry> list = new ArrayList<>();
		try {
			Bundle b = FileUtils.bundleFromFile(FILE);
			int n = b.getInt("count");
			for (int i = 0; i < n; i++) if (b.contains("time" + i)) list.add(Entry.of(b.getBundle("time" + i)));
		} catch (IOException e){
			//no times yet
		}
		Collections.sort(list);
		return list;
	}

	//the place it took on the board (0 is the fastest), or -1 if it was too slow to stay
	static int add( Entry e ){
		ArrayList<Entry> list = board();
		list.add(e);
		Collections.sort(list);
		while (list.size() > BOARD_SIZE) list.remove(list.size() - 1);
		save(list);
		return list.indexOf(e);
	}

	static void save( ArrayList<Entry> list ){
		Bundle b = new Bundle();
		b.put("count", list.size());
		for (int i = 0; i < list.size(); i++) b.put("time" + i, list.get(i).bundle());
		try {
			FileUtils.bundleToFile(FILE, b);
		} catch (IOException e){
			Game.reportException(e);
		}
	}

	public static void clearBoard(){
		save(new ArrayList<>());
	}
}
