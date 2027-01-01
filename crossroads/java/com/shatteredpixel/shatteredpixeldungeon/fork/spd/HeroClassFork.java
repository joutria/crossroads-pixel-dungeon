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

package com.shatteredpixel.shatteredpixeldungeon.fork.spd;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkAssets;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;

//The pictures of HeroClass for the fork: a look the player picked, or the fork classes' own sheets and splashes,
//which used to be extra cases inside HeroClass.spritesheet and splashArt. Null lets SPD's own switch answer.
public class HeroClassFork {

	public static String spritesheet( HeroClass cls ){
		String skin = ForkHooks.skinSheet(cls);
		if (skin != null) return skin;
		switch (cls) {
			case SORCERESS:
				return ForkAssets.Sprites.FORK_SORCERESS;
			case EXILE:
				return ForkAssets.Sprites.FORK_EXILE;
			case NECROMANCER:
				return ForkAssets.Sprites.FORK_NECROMANCER;
			case ELF:
				return ForkAssets.Sprites.FORK_ELF;
			case GNOLL:
				return ForkAssets.Sprites.FORK_GNOLL;
			case DOCTOR:
				return ForkAssets.Sprites.FORK_DOCTOR;
			case HIGH_PRIEST:
				return ForkAssets.Sprites.FORK_HIGH_PRIEST;
			case CONJURER:
				return ForkAssets.Sprites.FORK_CONJURER;
			case RAT_KING:
				return ForkAssets.Sprites.FORK_RAT_KING;
			case TIME_SHIFTER:
				return ForkAssets.Sprites.FORK_TIME_SHIFTER;
			case DEVOURER:
				return ForkAssets.Sprites.FORK_DEVOURER;
			default:
				return null;
		}
	}

	public static String splashArt( HeroClass cls ){
		String skin = ForkHooks.skinSplash(cls);
		if (skin != null) return skin;
		switch (cls) {
			case SORCERESS:
				return ForkAssets.Splashes.FORK_SORCERESS;
			case EXILE:
				return ForkAssets.Splashes.FORK_EXILE;
			case NECROMANCER:
				return ForkAssets.Splashes.FORK_NECROMANCER;
			case ELF:
				return ForkAssets.Splashes.FORK_ELF;
			case GNOLL:
				return ForkAssets.Splashes.FORK_GNOLL;
			case DOCTOR:
				return ForkAssets.Splashes.FORK_DOCTOR;
			case HIGH_PRIEST:
				return ForkAssets.Splashes.FORK_HIGH_PRIEST;
			case CONJURER:
				return ForkAssets.Splashes.FORK_CONJURER;
			case RAT_KING:
				return ForkAssets.Splashes.FORK_RAT_KING;
			case TIME_SHIFTER:
				return ForkAssets.Splashes.FORK_TIME_SHIFTER;
			case DEVOURER:
				return ForkAssets.Splashes.FORK_DEVOURER;
			default:
				return null;
		}
	}
}
