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

package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.GameSettings;

import java.util.Locale;

/**
 * The places behind the main menu: the surface and one per region. Their pictures are in custom/title/, made by
 * tools/fork/title_scenes.py from each region's own tiles, and {@link TitleScenery} moves them.
 */
public enum TitlePlace {

	//sky by day, never so bright that the buttons over it can't be read, sky by night (top and bottom), what floats in the air, and who walks by
	SURFACE ( 0xFF4488FF, 0xFFCCEEFF, 0xFF001155, 0xFF335980, 0xFFE070, Air.FIREFLIES,
			null, new Walker( Assets.Sprites.RAT, 16, 15, 10, 24, false, 6, 7, 8, 9, 10 ) ),
	SEWERS  ( 0xFF3E5C5A, 0xFF9DB89A, 0xFF0C1A22, 0xFF27444C, 0xB8D8A8, Air.DUST,
			new Walker( Assets.Sprites.RAT, 16, 15, 10, 26, false, 6, 7, 8, 9, 10 ),
			new Walker( Assets.Sprites.CRAB, 16, 16, 15, -14, false, 3, 4, 5, 6 ) ),
	PRISON  ( 0xFF8A5A34, 0xFFB07C40, 0xFF120E1C, 0xFF3A2C3C, 0xFFC880, Air.DUST,
			new Walker( Assets.Sprites.SKELETON, 12, 15, 15, -12, false, 4, 5, 6, 7, 8, 9 ),
			new Walker( Assets.Sprites.GUARD, 12, 16, 15, 25, false, 2, 3, 4, 5, 6, 7 ) ),
	CAVES   ( 0xFF2C4C74, 0xFF8EB4CC, 0xFF070C1C, 0xFF20385C, 0xC8E0F0, Air.DUST,
			new Walker( Assets.Sprites.BRUTE, 12, 16, 12, 24, false, 4, 5, 6, 7 ),
			new Walker( Assets.Sprites.BAT, 15, 15, 12, -26, true, 0, 1 ) ),
	CITY    ( 0xFF2A6C74, 0xFF78B494, 0xFF08161E, 0xFF1E5A50, 0xA0FFC0, Air.DUST,
			new Walker( Assets.Sprites.GOLEM, 17, 19, 12, 21, false, 2, 3, 4, 5 ),
			new Walker( Assets.Sprites.MONK, 15, 14, 15, -20, false, 11, 12, 13, 14, 15, 16 ) ),
	HALLS   ( 0xFF7C2410, 0xFFCC6824, 0xFF1C0410, 0xFF6C1818, 0xFFA040, Air.EMBERS,
			new Walker( Assets.Sprites.SUCCUBUS, 12, 15, 15, 25, false, 3, 4, 5, 6, 7, 8 ),
			new Walker( Assets.Sprites.EYE, 16, 18, 12, -8, true, 5, 6 ) ),
	ICE     ( 0xFF5494C8, 0xFFA4CCE4, 0xFF0C2050, 0xFF4878B0, 0xFFFFFF, Air.SNOW,
			new Walker( "custom/regions/kobold.png", 12, 15, 12, 24, false, 4, 5, 6, 7 ),
			new Walker( "custom/regions/ice_elemental.png", 16, 16, 10, -10, false, 2, 3, 4, 5 ) ),
	SPIDERS ( 0xFF6C6438, 0xFFA49860, 0xFF14120C, 0xFF44402C, 0xF0E8C0, Air.DUST,
			new Walker( "custom/regions/spider_servant.png", 16, 16, 12, 25, false, 3, 4, 5, 6 ),
			new Walker( "custom/regions/spider_servant.png", 16, 16, 12, -14, false, 19, 20, 21, 22 ) ),
	EARTH   ( 0xFF9C6C2C, 0xFFC09450, 0xFF1C1008, 0xFF5C3C1C, 0xFFE0A0, Air.DUST,
			new Walker( "custom/regions/earth_elemental.png", 16, 16, 10, 21, false, 2, 3, 4, 5 ),
			new Walker( "custom/regions/snail.png", 16, 16, 8, -3, false, 18, 19, 20, 21, 22 ) ),
	NECRO   ( 0xFF2C6048, 0xFF6CA474, 0xFF06120E, 0xFF1C4C3C, 0x90FFB0, Air.EMBERS,
			new Walker( "custom/regions/undead.png", 12, 16, 12, 24, false, 4, 5, 6, 7, 8, 9 ),
			new Walker( "custom/regions/death_knight.png", 12, 16, 12, -12, false, 2, 3, 4, 5, 6, 7 ) ),
	GUTS    ( 0xFF98243C, 0xFFB04C44, 0xFF20040C, 0xFF6C1428, 0xFFB0A0, Air.DUST,
			new Walker( "custom/regions/zombie.png", 12, 15, 10, 20, false, 2, 3, 4, 5 ),
			new Walker( "custom/regions/nightmare.png", 16, 18, 10, -12, false, 2, 3, 4, 3 ) );

	enum Air { DUST, SNOW, EMBERS, FIREFLIES }

	/** Someone who crosses the scene: their sheet and the frames of their walk, as in their own sprite. */
	static class Walker {
		final String sheet;
		final int width, height, fps, speed;
		final boolean flies;
		final Object[] frames;

		//the ground goes by at 14 a second: faster than that walks to the right of the screen
		Walker( String sheet, int width, int height, int fps, int speed, boolean flies, Integer... frames ){
			this.sheet = sheet;
			this.width = width;
			this.height = height;
			this.fps = fps;
			this.speed = speed;
			this.flies = flies;
			this.frames = frames;
		}
	}

	final int[] day, night;
	final int airColor;
	final Air air;
	final Walker[] walkers;

	TitlePlace( int dayTop, int dayLow, int nightTop, int nightLow, int airColor, Air air, Walker... walkers ){
		//the same arrays every time: TextureCache tells gradients apart by them
		day = new int[]{ dayTop, dayLow };
		night = new int[]{ nightTop, nightLow };
		this.airColor = airColor;
		this.air = air;
		this.walkers = walkers;
	}

	String layer( String name ){
		return "custom/title/" + name().toLowerCase( Locale.ENGLISH ) + "_" + name + ".png";
	}

	// *** What the player chose ***

	//instead of a place: a new one each time, or SPD's own menu
	public static final String CHANGING = "CHANGING";
	public static final String CLASSIC  = "CLASSIC";

	private static final String KEY  = "fork_title_place";
	private static final String LAST = "fork_title_last";

	public static String chosen(){
		return GameSettings.getString( KEY, CHANGING );
	}

	public static void choose( String choice ){
		GameSettings.put( KEY, choice );
		TitleScenery.leave();
	}

	public static String title( String choice ){
		return Messages.get( TitlePlace.class, choice.toLowerCase( Locale.ENGLISH ) );
	}

	/** The place to show now, or null for SPD's menu. They take turns, so all of them are seen. */
	static TitlePlace pick(){
		String choice = chosen();
		if (choice.equals( CLASSIC )) return null;
		for (TitlePlace p : values()) if (p.name().equals( choice )) return p;

		int next = (GameSettings.getInt( LAST, -1, -1, values().length - 1 ) + 1) % values().length;
		GameSettings.put( LAST, next );
		return values()[next];
	}
}
