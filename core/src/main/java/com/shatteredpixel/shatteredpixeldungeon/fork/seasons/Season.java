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

package com.shatteredpixel.shatteredpixeldungeon.fork.seasons;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;
import com.watabou.utils.GameSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

/**
 * The holidays of the year, by the phone's date: SPD's nine (utils/Holiday, which still picks the food), five from
 * Colombia and twelve from the rest of the world. Two can fall on the same day. The player can also keep one of them on all year (WndSeasons).
 */
public enum Season {

	NEW_YEAR     ( Holiday.NEW_YEARS ),
	KINGS        ( null ),
	LUNAR        ( Holiday.LUNAR_NEW_YEAR ),
	SETSUBUN     ( null ),
	CARNIVAL     ( null ),
	EID          ( null ),
	NOWRUZ       ( null ),
	HOLI         ( null ),
	EASTER       ( Holiday.EASTER ),
	APRIL_FOOLS  ( Holiday.APRIL_FOOLS ),
	SONGKRAN     ( null ),
	MIDSUMMER    ( null ),
	MATARIKI     ( null ),
	PRIDE        ( Holiday.PRIDE ),
	INDEPENDENCE ( null ),
	SPD_BIRTHDAY ( Holiday.SHATTEREDPD_BIRTHDAY ),
	ENKUTATASH   ( null ),
	FRIENDSHIP   ( null ),
	MID_AUTUMN   ( null ),
	DIWALI       ( null ),
	HALLOWEEN    ( Holiday.HALLOWEEN ),
	DAY_OF_DEAD  ( null ),
	PD_BIRTHDAY  ( Holiday.PD_BIRTHDAY ),
	CANDLES      ( null ),
	HANUKKAH     ( null ),
	CHRISTMAS    ( Holiday.WINTER_HOLIDAYS );

	//the one SPD also knows, or null
	public final Holiday holiday;

	Season( Holiday holiday ){
		this.holiday = holiday;
	}

	private static final String CHOICE = "fork_season";
	public static final String AUTO = "";

	//tests set this, so that what a floor holds doesn't depend on the day they run
	public static GregorianCalendar today = null;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.SEASONS);
	}

	//------------------------------------------------------------------
	// the player's choice

	//the season kept on all year, or null to follow the date
	public static Season chosen(){
		String name = GameSettings.getString(CHOICE, AUTO);
		for (Season s : values()) if (s.name().equals(name)) return s;
		return null;
	}

	public static void choose( Season s ){
		GameSettings.put(CHOICE, s == null ? AUTO : s.name());
		Holiday.clearCachedHoliday();
	}

	//------------------------------------------------------------------
	// what is on now

	//daily runs are the same for everybody, so they only look at the date
	private static Season forced(){
		return Dungeon.daily ? null : chosen();
	}

	public static ArrayList<Season> active(){
		ArrayList<Season> now = new ArrayList<>();
		if (!on()) return now;
		Season forced = forced();
		GregorianCalendar day = day();
		for (Season s : values()) if (forced == null ? s.covers(day) : s == forced) now.add(s);
		return now;
	}

	//Holiday.getCurrentHoliday: the food and the Rat King follow the player's choice too
	public static Holiday holiday( Holiday byDate ){
		if (!on()) return Holiday.NONE;
		Season forced = forced();
		if (forced == null) return byDate;
		return forced.holiday == null ? Holiday.NONE : forced.holiday;
	}

	private static GregorianCalendar day(){
		return today != null ? today : (GregorianCalendar) GregorianCalendar.getInstance();
	}

	//the device's date, in its own time zone (or the tests' day)
	public static GregorianCalendar date(){
		return day();
	}

	//------------------------------------------------------------------
	// dates

	//the ones that follow the moon, worked out beforehand up to 2050 so that no internet is needed. A day more or less from
	//one country to another is inside the days each one lasts
	private static class Moon {
		//Eid al-Fitr, by the calendar of Saudi Arabia (Umm al-Qura)
		private static final int[] EID = {
			20270309, 20280226, 20290214, 20300204, 20310124, 20320114, 20330103, 20331223, 20341212, 20351201, 20361119,
			20371109, 20381029, 20391019, 20401007, 20410927, 20420916, 20430905, 20440824, 20450814, 20460804, 20470724,
			20480713, 20490702, 20500621 };
		//the day of the colours
		private static final int[] HOLI = {
			20260303, 20270322, 20280311, 20290301, 20300320, 20310309, 20320327, 20330316, 20340305, 20350324, 20360312,
			20370302, 20380321, 20390311, 20400329, 20410318, 20420307, 20430326, 20440314, 20450303, 20460322, 20470312,
			20480301, 20490319, 20500309 };
		//the third and main day of Diwali
		private static final int[] DIWALI = {
			20261108, 20271029, 20281017, 20291105, 20301026, 20311114, 20321102, 20331022, 20341110, 20351030, 20361019,
			20371107, 20381027, 20391017, 20401104, 20411024, 20421112, 20431101, 20441020, 20451108, 20461029, 20471018,
			20481105, 20491026, 20501114 };
		//the 15th day of the eighth Chinese month
		private static final int[] MID_AUTUMN = {
			20260925, 20270915, 20281003, 20290922, 20300912, 20311001, 20320919, 20330908, 20340927, 20350916, 20361004,
			20370924, 20380913, 20391002, 20400920, 20410910, 20420928, 20430917, 20441005, 20450925, 20460915, 20471004,
			20480922, 20490911, 20500930 };
		//the first day; it begins the evening before
		private static final int[] HANUKKAH = {
			20251215, 20261205, 20271225, 20281213, 20291202, 20301221, 20311210, 20321128, 20331217, 20341207, 20351226,
			20361214, 20371203, 20381222, 20391212, 20401130, 20411218, 20421208, 20431227, 20441215, 20451204, 20461224,
			20471213, 20481130, 20491220, 20501210 };
		//the Friday that is a holiday in New Zealand, as its government published it
		private static final int[] MATARIKI = {
			20260710, 20270625, 20280714, 20290706, 20300621, 20310711, 20320702, 20330624, 20340707, 20350629, 20360718,
			20370710, 20380625, 20390715, 20400706, 20410719, 20420711, 20430703, 20440624, 20450707, 20460629, 20470719,
			20480703, 20490625, 20500715 };
	}

	//if the day is among those that go from some days before one of the table to some days after
	private static boolean around( GregorianCalendar day, int[] table, int before, int after ){
		GregorianCalendar d = noon(day);
		d.add(Calendar.DATE, -after);
		for (int i = -after; i <= before; i++){
			int n = d.get(Calendar.YEAR) * 10000 + (d.get(Calendar.MONTH) + 1) * 100 + d.get(Calendar.DAY_OF_MONTH);
			if (Arrays.binarySearch(table, n) >= 0) return true;
			d.add(Calendar.DATE, 1);
		}
		return false;
	}

	public boolean covers( GregorianCalendar day ){
		int month = day.get(Calendar.MONTH), date = day.get(Calendar.DAY_OF_MONTH);
		switch (this){
			case KINGS:
				return month == Calendar.JANUARY && date >= 5 && date <= 11;
			case CARNIVAL: {
				//from Saturday to Tuesday, before Ash Wednesday: 50 to 47 days before Easter Sunday
				GregorianCalendar later = noon(day);
				later.add(Calendar.DATE, 47);
				for (int i = 0; i < 4; i++){
					if (easterSunday(later)) return true;
					later.add(Calendar.DATE, 1);
				}
				return false;
			}
			case INDEPENDENCE:
				return month == Calendar.JULY && date >= 17 && date <= 20;
			case FRIENDSHIP: {
				//the week that ends on the third Saturday of September
				if (month != Calendar.SEPTEMBER) return false;
				GregorianCalendar first = noon(day);
				first.set(Calendar.DAY_OF_MONTH, 1);
				int saturday = 1 + (Calendar.SATURDAY - first.get(Calendar.DAY_OF_WEEK) + 7) % 7 + 14;
				return date <= saturday && date > saturday - 7;
			}
			case SETSUBUN:
				return month == Calendar.FEBRUARY && date >= 2 && date <= 4;
			case NOWRUZ:
				return month == Calendar.MARCH && date >= 19 && date <= 22;
			case SONGKRAN:
				return month == Calendar.APRIL && date >= 13 && date <= 15;
			case MIDSUMMER:
				//the Friday between June 19 and 25, and the Saturday
				return month == Calendar.JUNE && (day.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY && date >= 19 && date <= 25
						|| day.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY && date >= 20 && date <= 26);
			case ENKUTATASH:
				return month == Calendar.SEPTEMBER && (date == 11 || date == 12);
			case DAY_OF_DEAD:
				return month == Calendar.NOVEMBER && date <= 2;
			case EID:        return around(day, Moon.EID, 0, 2);
			case HOLI:       return around(day, Moon.HOLI, 1, 1);
			case DIWALI:     return around(day, Moon.DIWALI, 2, 2);
			case MID_AUTUMN: return around(day, Moon.MID_AUTUMN, 1, 1);
			case HANUKKAH:   return around(day, Moon.HANUKKAH, 1, 7);
			case MATARIKI:   return around(day, Moon.MATARIKI, 0, 2);
			case CANDLES:
				return month == Calendar.DECEMBER && (date == 7 || date == 8);
			default:
				return Holiday.getHolidayForDate(day) == holiday;
		}
	}

	//a copy at noon, so that adding days never falls into the hour that daylight saving skips
	private static GregorianCalendar noon( GregorianCalendar day ){
		return new GregorianCalendar(day.get(Calendar.YEAR), day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH), 12, 0);
	}

	//SPD celebrates Easter for seven days, with the Sunday on the fifth
	private static boolean easterSunday( GregorianCalendar day ){
		if (day.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) return false;
		return Holiday.isEaster(day.get(Calendar.YEAR), day.get(Calendar.DAY_OF_YEAR), day.getActualMaximum(Calendar.DAY_OF_YEAR) == 366);
	}

	//the first and last day of the next time it comes, or of now if it is on
	public GregorianCalendar[] next(){
		GregorianCalendar day = noon(day());
		int tries = 0;
		if (covers(day)){
			//back to the day it began
			do day.add(Calendar.DATE, -1); while (covers(day) && ++tries < 30);
			day.add(Calendar.DATE, 1);
		} else {
			while (!covers(day) && ++tries < 800) day.add(Calendar.DATE, 1);
		}
		GregorianCalendar from = noon(day);
		while (covers(day) && ++tries < 900) day.add(Calendar.DATE, 1);
		day.add(Calendar.DATE, -1);
		return new GregorianCalendar[]{ from, day };
	}

	public String dates(){
		GregorianCalendar[] d = next();
		if (!covers(d[0])) return ""; //past the end of its table
		if (d[0].getTimeInMillis() == d[1].getTimeInMillis()) return date(d[0]);
		return Messages.get(Season.class, "from_to", date(d[0]), date(d[1]));
	}

	private static String date( GregorianCalendar d ){
		String month = Messages.get(Season.class, "months").split(",")[d.get(Calendar.MONTH)].trim();
		return Messages.get(Season.class, "date", month, d.get(Calendar.DAY_OF_MONTH));
	}

	//------------------------------------------------------------------

	public String id(){
		return name().toLowerCase(Locale.ENGLISH);
	}

	//what stands for it in the calendar
	public int image(){
		switch (this){
			case NEW_YEAR: return ForkItemSprites.SEASON_DOLL;
			case LUNAR: return ForkItemSprites.SEASON_FIRECRACKERS;
			case CARNIVAL: return ForkItemSprites.SEASON_CORNSTARCH;
			case EASTER: return ForkItemSprites.SEASON_EGG;
			case FRIENDSHIP: return ForkItemSprites.SEASON_SWEET;
			case HALLOWEEN: return ForkItemSprites.SEASON_MASK;
			case CANDLES: return ForkItemSprites.SEASON_CANDLE;
			case CHRISTMAS: return ForkItemSprites.SEASON_PRESENT;
			case SETSUBUN: return ForkItemSprites.SEASON_BEANS;
			case EID: return ForkItemSprites.SEASON_COOKIES;
			case NOWRUZ: return ForkItemSprites.SEASON_SPROUTS;
			case HOLI: return ForkItemSprites.SEASON_POWDER;
			case SONGKRAN: return ForkItemSprites.SEASON_WATER;
			case MIDSUMMER: return ForkItemSprites.SEASON_FLOWERS;
			case MATARIKI: return ForkItemSprites.SEASON_KITE;
			case ENKUTATASH: return ForkItemSprites.SEASON_DAISIES;
			case MID_AUTUMN: return ForkItemSprites.SEASON_MOONCAKE;
			case DIWALI: return ForkItemSprites.SEASON_LAMP;
			case DAY_OF_DEAD: return ForkItemSprites.SEASON_PETALS;
			case HANUKKAH: return ForkItemSprites.SEASON_TOP;
			case KINGS: return ItemSpriteSheet.CROWN;
			case INDEPENDENCE: return ForkItemSprites.SEASON_CALENDAR;
			case APRIL_FOOLS: return ItemSpriteSheet.AMULET;
			case PRIDE: return ItemSpriteSheet.PASTY;
			default: return ForkItemSprites.SEASON_CALENDAR;
		}
	}

	public String title(){
		return Messages.get(Season.class, id());
	}

	public String desc(){
		return Messages.get(Season.class, id() + "_desc");
	}
}
