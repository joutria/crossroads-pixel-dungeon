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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.watabou.noosa.TextureFilm;

/** Everybody on Lantern Night. One row each in custom/lantern/creatures.png, drawn by tools/art/lantern/lantern_art.py. */
public class LanternSprites {

	static final String SHEET = "custom/lantern/creatures.png";
	static final int COLS = 16;
	//the first of the twelve animals' rows, in the order of the race
	static final int SPIRITS = 9;

	static abstract class Row extends ForkMobSprite {

		Row( int row ){
			this(row, 3);
		}

		Row( int row, int fps ){
			frames(row, fps);
		}

		void frames( int row, int fps ){
			int o = row * COLS;
			setup(SHEET, 16, 16, f(o, o, o, o + 1), fps, f(o + 2, o + 3, o + 4, o + 5),
					f(o, o + 6, o + 7, o + 7, o), f(o + 8, o + 9, o + 10));
		}
	}

	public static class LionHead extends Row {
		public LionHead(){ super(0, 4); }
		@Override public int blood(){ return 0xFFE03A2A; }
	}

	public static class ColdWisp extends Row {
		public ColdWisp(){
			super(1, 6);
		}
		@Override public int blood(){ return 0xFF9AB8E8; }
	}

	public static class Steam extends Row {
		public Steam(){
			super(2, 5);
			boltType = MagicMissile.FROST;
		}
		@Override public int blood(){ return 0xFFE8EEF4; }
	}

	public static class Dumpling extends Row {
		public Dumpling(){ super(3, 5); }
		@Override public int blood(){ return 0xFFF0E6CC; }
	}

	public static class SparkImp extends Row {
		public SparkImp(){
			super(4, 6);
			boltType = MagicMissile.FIRE;
		}
		@Override public int blood(){ return 0xFFF0A030; }
	}

	public static class Guardian extends Row {
		public Guardian(){ super(5, 2); }
		@Override public int blood(){ return 0xFF9A9A90; }
	}

	public static class Cub extends Row {
		public Cub(){ super(6, 4); }
		@Override public int blood(){ return 0xFFC0302A; }
	}

	public static class LinSprite extends Row {
		public LinSprite(){ super(7); }
	}

	public static class HearthSprite extends Row {
		public HearthSprite(){ super(8, 5); }
	}

	/** One of the twelve, walking free: its row is its animal's. */
	public static class SpiritSprite extends Row {

		public SpiritSprite(){
			super(SPIRITS, 4);
		}

		//for the cutscenes, where there is nobody to link
		public SpiritSprite as( Animal a ){
			frames(SPIRITS + a.ordinal(), 4);
			return this;
		}

		@Override
		public void link( Char ch ){
			if (ch instanceof Spirit) frames(SPIRITS + ((Spirit) ch).animal.ordinal(), 4);
			super.link(ch);
			if (ch instanceof Spirit) boltType = ((Spirit) ch).animal == Animal.DRAGON ? MagicMissile.FIRE : -1;
		}
	}

	/** One of the twelve in its paper lantern, until it is torn open. */
	public static class CagedSprite extends Row {

		public CagedSprite(){
			super(SPIRITS, 3);
		}

		@Override
		public void link( Char ch ){
			if (ch instanceof LanternProps.CagedSpirit) show(((LanternProps.CagedSpirit) ch));
			super.link(ch);
		}

		void show( LanternProps.CagedSpirit s ){
			int row = SPIRITS + s.animal.ordinal();
			frames(row, 3);
			if (!s.free){
				int o = row * COLS;
				idle = new Animation(3, true);
				TextureFilm frames = new TextureFilm(texture, 16, 16);
				idle.frames(frames, o + 11, o + 11, o + 11, o + 12);
				play(idle, true);
			}
		}
	}

	public static class NianSprite extends ForkMobSprite {
		public NianSprite(){
			setup("custom/lantern/nian.png", 22, 24, f(0, 0, 0, 1), 3, f(2, 3, 4, 5), f(0, 6, 7, 7, 0), f(8, 9, 10));
			tallTop = 9;
		}
		@Override public int blood(){ return 0xFFC0302A; }
	}
}
