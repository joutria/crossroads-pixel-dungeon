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

//The game's new name in every language: SPD's texts say Crossroads where they named Shattered. Used to be written
//inside Messages.getFromBundle. Credits and changelogs aren't message files, so they keep SPD's name.
public class MessagesFork {

	private static final String SPD_BIRTHDAY = "items.food.pasty.shattered_desc";
	private static final String SPD_UPDATE = "scenes.welcomescene.update_msg";

	//SPD's name as each translation writes it, longest first
	private static final String[] SPD_NAMES = {"破碎的像素地牢", "破碎像素地牢", "破碎地牢", "破碎像素地城",
			"섀터드 픽셀 던전", "Shattered"};

	//the text of a key, with the fork's name. Our own texts and the two that are about SPD itself stay as they are
	public static String withForkName( String key, String text ){
		if (key.startsWith("fork.") || key.equals(SPD_BIRTHDAY) || key.equals(SPD_UPDATE)) return text;
		for (String name : SPD_NAMES){
			if (text.contains(name)){
				text = text.replace(name, name.equals("Shattered") ? "Crossroads" : "Crossroads Pixel Dungeon");
			}
		}
		return text;
	}
}
