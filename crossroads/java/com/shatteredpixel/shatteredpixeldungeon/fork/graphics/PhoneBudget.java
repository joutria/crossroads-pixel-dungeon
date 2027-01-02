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

package com.shatteredpixel.shatteredpixeldungeon.fork.graphics;

import com.watabou.noosa.Game;
import com.watabou.utils.GameSettings;

import java.util.ArrayList;
import java.util.List;

/**
 * Phone tuning (Jose, Jan 1 2027, picked after round 3): how much of each second the light map may take, and which
 * quality automatic starts at, measured on the phone itself instead of guessed from its Android version.
 *
 * - The budget: the light map is made again at most 30 times a second on High and 10 on Low, and it measures how long
 *   that takes. When it takes more than {@link #SHARE} of the time, it is made less often instead, so a slow phone
 *   keeps all the light and shadow, with flames that flicker a little less smoothly, and the game keeps its frames.
 * - The probe: once per version of the game, automatic times a floor as busy as the busiest ones of the game
 *   (a prison floor's torches plus fire, 4 texels a cell) and picks High, Low or Off from it. A phone that later draws
 *   slowly still comes one step down (GraphicsSettings.slow), and a new version measures again.
 */
public class PhoneBudget {

	//the light map's share of each second at most: 6%, one millisecond in a frame at 60 frames a second
	public static final float SHARE = 0.06f;
	//the probe's floor made again in this long or less: High; Low; slower: Off. On a computer it takes about 0.3 ms
	public static final float HIGH_MS = 2.5f, LOW_MS = 8f;

	//how long to wait between two pictures: the quality's own step, or longer if each picture costs more than the budget
	public static float step( float base, float averageCost ){
		if (averageCost <= 0) return base;
		return Math.max(base, Math.min(0.5f, averageCost / SHARE));
	}

	//the average of the last pictures' costs, in seconds, weighting the newest a fifth
	public static float average( float average, float cost ){
		return average <= 0 ? cost : average * 0.8f + cost * 0.2f;
	}

	public static GraphicsSettings.Quality tier( float probeMs ){
		if (probeMs <= HIGH_MS) return GraphicsSettings.Quality.HIGH;
		if (probeMs <= LOW_MS) return GraphicsSettings.Quality.LOW;
		return GraphicsSettings.Quality.OFF;
	}

	// *** the probe ***

	private static final String PROBE = "fork_gfx_probe";          //the tier the probe found, +1 (0: none yet)
	private static final String PROBE_VERSION = "fork_gfx_probe_v"; //the version of the game it was found with

	//the tier of this device, measured once per version of the game
	public static GraphicsSettings.Quality measured(){
		int found = GameSettings.getInt(PROBE, 0, 0, GraphicsSettings.Quality.values().length);
		if (found > 0 && GameSettings.getInt(PROBE_VERSION, -1) == Game.versionCode){
			return GraphicsSettings.Quality.values()[found - 1];
		}
		GraphicsSettings.Quality q = tier(probeMs());
		//a new version may draw faster: what automatic learned from slow frames with the old one is forgotten
		GameSettings.put(GraphicsSettings.AUTO_CAP, GraphicsSettings.Quality.HIGH.ordinal());
		GameSettings.put(PROBE, q.ordinal() + 1);
		GameSettings.put(PROBE_VERSION, Game.versionCode);
		return q;
	}

	//how long the speed test may go on, in milliseconds
	private static final float WARM_UP = 250f;

	//the best of its runs, in milliseconds. A game just installed or updated starts out interpreted on Android, many times slower
	//than it will run, so it goes on until a run is fast enough for High or WARM_UP has passed: whatever else the phone is doing
	//can only make a run slower, never faster
	public static float probeMs(){
		Probe p = new Probe();
		return best(p);
	}

	static float best( Runnable p ){
		float best = Float.MAX_VALUE;
		long start = System.nanoTime();
		for (int i = 0; i < 4 || (best > HIGH_MS && (System.nanoTime() - start) / 1e6f < WARM_UP); i++){
			long t0 = System.nanoTime();
			p.run();
			best = Math.min(best, (System.nanoTime() - t0) / 1e6f);
		}
		return best;
	}

	//a 48x48 floor of rooms and corridors with 32 flickering lights that cast shadows and 12 things, at 4 texels a cell
	static class Probe implements Runnable {
		static final int W = 48;
		final boolean[] walls = new boolean[W * W];
		final List<LightField.Light> lights = new ArrayList<>();
		final List<LightField.Occluder> things = new ArrayList<>();
		final LightField field = new LightField(W, W, 4);
		final byte[] bytes = new byte[field.texW * field.texH * 4];
		float time;

		Probe(){
			//8x8 rooms with a wall around each, and a door in the middle of each side
			for (int y = 0; y < W; y++) for (int x = 0; x < W; x++){
				boolean wall = x % 8 == 0 || y % 8 == 0;
				boolean door = (x % 8 == 4) || (y % 8 == 4);
				walls[x + y * W] = wall && !door;
			}
			for (int i = 0; i < 32; i++){
				int x = 2 + (i * 11) % (W - 4), y = 2 + (i * 7 + i / 6) % (W - 4);
				if (walls[x + y * W]) x++;
				lights.add(new LightField.Light(x + y * W, x + 0.5f, y + 0.5f, 5.5f, LightSources.TORCH, 0.7f, true).casting());
			}
			for (int i = 0; i < 12; i++){
				int x = 3 + (i * 5) % (W - 6), y = 3 + (i * 13) % (W - 6);
				things.add(new LightField.Occluder(x + 0.5f, y + 0.6f, 0.32f, 0.9f, 0.9f));
			}
		}

		@Override
		public void run(){
			//every flame flickers, so every light is worked out again, as on a busy floor
			time += 0.033f;
			for (int i = 0; i < lights.size(); i++){
				LightField.Light l = lights.get(i);
				l.power = l.basePower * (0.85f + 0.15f * (float) Math.sin(time * 9 + i));
				l.x = l.baseX + 0.04f * (float) Math.sin(time * 7 + i);
			}
			field.compute(walls, 0xFFFFFF, 0.6f, lights, things);
			LightMap.bytes(field, bytes);
		}
	}
}
