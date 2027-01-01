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

import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;

/** When Lantern Night's scenes play: the first time the hero reaches the street, the kitchen and the gates, and at midnight. */
public class LanternScenes {

	static void floor( int floor ){
		switch (floor){
			case LanternNight.STREET:  StoryScene.LANTERN_OPENING.playOnce(); break;
			case LanternNight.KITCHEN: StoryScene.LANTERN_KITCHEN.playOnce(); break;
			case LanternNight.GATES:   StoryScene.LANTERN_GATES.playOnce(); break;
			default: break;
		}
	}

	static void ending(){
		StoryScene.LANTERN_ENDING.playOnce();
	}
}
