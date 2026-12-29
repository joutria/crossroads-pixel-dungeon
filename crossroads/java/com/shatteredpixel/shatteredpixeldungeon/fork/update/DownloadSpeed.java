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

package com.shatteredpixel.shatteredpixeldungeon.fork.update;

import java.util.ArrayDeque;

/**
 * Bytes per second over the last few seconds. The system counts downloaded bytes in jumps,
 * so the speed between two readings alone would keep going from zero to far too much.
 */
public class DownloadSpeed {

	private static final long WINDOW = 5000;

	//{time in ms, bytes so far}, oldest first
	private final ArrayDeque<long[]> samples = new ArrayDeque<>();

	public synchronized void sample( long bytes, long now ){
		//the download started again
		if (!samples.isEmpty() && bytes < samples.getLast()[1]) samples.clear();
		samples.addLast(new long[]{now, bytes});
		while (samples.size() > 2 && now - samples.getFirst()[0] > WINDOW) samples.removeFirst();
	}

	public synchronized void clear(){
		samples.clear();
	}

	//0 while it isn't known
	public synchronized long perSecond(){
		if (samples.size() < 2) return 0;
		long[] first = samples.getFirst(), last = samples.getLast();
		long time = last[0] - first[0];
		return time <= 0 ? 0 : (last[1] - first[1]) * 1000 / time;
	}
}
