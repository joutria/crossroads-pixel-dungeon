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
package com.shatteredpixel.shatteredpixeldungeon.fork.lantern;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.Locale;

/**
 * The twelve animals of the calendar, in the order of the great race. Each one walks with the hero in its own way
 * (Spirit), and each year's animal sets one rule for the whole of Lantern Night (LanternNight.year()).
 */
public enum Animal {

	RAT, OX, TIGER, RABBIT, DRAGON, SNAKE, HORSE, GOAT, MONKEY, ROOSTER, DOG, PIG;

	//the animal of a lunar year: 2020 was the Rat's
	public static Animal ofLunarYear( int year ){
		return values()[Math.floorMod(year - 2020, 12)];
	}

	public String id(){
		return name().toLowerCase(Locale.ENGLISH);
	}

	//"the Goat", in the player's language
	public String title(){
		return Messages.get(Animal.class, id());
	}

	//a text with an animal's name in it: Spanish joins "a el" and "de el" ("al Buey", "del Mono")
	public static String join( String text ){
		return text.replaceAll("(^|[^\\p{L}])([Dd]e|[Aa]) el (?=\\p{Lu})", "$1$2l ");
	}

	//what it does when it walks with you
	public String power(){
		return Messages.get(Animal.class, id() + "_power");
	}

	//the rule of its year
	public String rule(){
		return Messages.get(Animal.class, id() + "_rule");
	}

	public Animal previous(){
		return values()[(ordinal() + 11) % 12];
	}

	//its colour, for its lantern and its glow
	public int color(){
		switch (this){
			case RAT:     return 0xB8B0A8;
			case OX:      return 0x9A6A44;
			case TIGER:   return 0xF0A030;
			case RABBIT:  return 0xF4F0F0;
			case DRAGON:  return 0x40C070;
			case SNAKE:   return 0x80B040;
			case HORSE:   return 0xB06030;
			case GOAT:    return 0xE8E0C8;
			case MONKEY:  return 0xC08850;
			case ROOSTER: return 0xE04030;
			case DOG:     return 0xD0A060;
			default:      return 0xF0A0A8; //the pig
		}
	}
}
