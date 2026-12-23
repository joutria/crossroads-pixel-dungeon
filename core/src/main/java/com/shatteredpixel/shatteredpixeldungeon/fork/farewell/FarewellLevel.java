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

package com.shatteredpixel.shatteredpixeldungeon.fork.farewell;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;

/** The place where the hero is seen off, drawn in FarewellScene. */
public class FarewellLevel extends Level {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	private FarewellScene scene(){
		FarewellScene s = Dungeon.hero == null ? null : FarewellScene.of(Dungeon.hero.heroClass);
		return s == null ? FarewellScene.WARRIOR : s;
	}

	@Override
	public String tilesTex(){
		return scene().tiles;
	}

	@Override
	public String waterTex(){
		return scene().water;
	}

	@Override
	public void playLevelMusic(){
		Music.INSTANCE.playTracks(new String[]{ Assets.Music.THEME_2, Assets.Music.THEME_1 }, new float[]{ 1, 1 }, false);
	}

	@Override
	protected boolean build(){
		FarewellScene s = scene();
		setSize(s.width(), s.height());
		for (int i = 0; i < length(); i++) map[i] = s.terrain(i);
		transitions.add(new LevelTransition(this, s.find('@'), LevelTransition.Type.SURFACE));
		transitions.add(new LevelTransition(this, s.find('>'), LevelTransition.Type.REGULAR_EXIT,
				1, 0, LevelTransition.Type.SURFACE));
		return true;
	}

	@Override
	protected void createMobs(){
		FarewellScene s = scene();
		for (int i = 0; i < s.guests.length; i++) mobs.add(Guest.make(s.guests[i], s.find((char) ('1' + i))));
	}

	@Override
	protected void createItems(){
	}

	@Override
	public Mob createMob(){
		return null;
	}

	@Override
	public Actor addRespawner(){
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ){
		for (int i = length() - 1; i >= 0; i--){
			if (passable[i] && Actor.findChar(i) == null && getTransition(i) == null) return i;
		}
		return -1;
	}

	@Override
	public String tileName( int tile ){
		return tile == Terrain.EXIT ? Messages.get(this, "exit_name") : super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ){
		return tile == Terrain.EXIT ? Messages.get(this, "exit_desc") : super.tileDesc(tile);
	}
}
