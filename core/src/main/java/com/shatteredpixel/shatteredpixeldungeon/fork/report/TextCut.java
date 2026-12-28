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

package com.shatteredpixel.shatteredpixeldungeon.fork.report;

/**
 * Texts of the reports are cut to fit (a database's limit, a link's length, a line of the log). Java counts a text in
 * halves of letters: an emoji and some rare letters are two halves, and a cut between them leaves half a letter, which
 * servers, pages and logs can't read (a report with one can be refused or garbled). Every cut of a report text goes through
 * here, and never splits a letter.
 */
final class TextCut {

	private TextCut(){}

	/** The text if it fits in maxLength halves, else its start, one half shorter when the last letter would be split. */
	static String cut( String text, int maxLength ){
		if (text.length() <= maxLength) return text;
		int end = Math.max(0, maxLength);
		if (end > 0 && Character.isHighSurrogate(text.charAt(end - 1)) && Character.isLowSurrogate(text.charAt(end))) end--;
		return text.substring(0, end);
	}

	/** Half a letter with nothing to pair with (from a text cut by an older version), at i. */
	static boolean lonelyHalf( CharSequence text, int i ){
		char c = text.charAt(i);
		if (Character.isHighSurrogate(c)) return i + 1 >= text.length() || !Character.isLowSurrogate(text.charAt(i + 1));
		if (Character.isLowSurrogate(c)) return i == 0 || !Character.isHighSurrogate(text.charAt(i - 1));
		return false;
	}
}
