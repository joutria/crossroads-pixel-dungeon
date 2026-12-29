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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MimicSprite;
import com.watabou.noosa.TextureFilm;

/** Everybody in the workshop. One row each in custom/workshop/creatures.png, drawn by tools/sprites/workshop_art.py. */
public class WorkshopSprites {

	private static final String SHEET = "custom/workshop/creatures.png";
	private static final int COLS = 16;

	static abstract class Row extends ForkMobSprite {

		Row( int row ){
			this(row, 3);
		}

		Row( int row, int fps ){
			int o = row * COLS;
			setup(SHEET, 16, 16, f(o, o, o, o + 1), fps, f(o + 2, o + 3, o + 4, o + 5),
					f(o, o + 6, o + 7, o + 7, o), f(o + 8, o + 9, o + 10));
		}
	}

	public static class Snowman extends Row {
		public Snowman(){ super(0); }
		@Override public int blood(){ return 0xFFE4EEF8; }
	}

	public static class Snowling extends Row {
		public Snowling(){ super(1); }
		@Override public int blood(){ return 0xFFE4EEF8; }
	}

	public static class Wolf extends Row {
		public Wolf(){ super(2); }
	}

	public static class Bird extends Row {
		public Bird(){ super(4, 6); }
		@Override public int blood(){ return 0xFFF4F0E6; }
	}

	public static class Soldier extends Row {
		public Soldier(){
			super(5);
			boltType = MagicMissile.FORCE;
		}
		@Override public int blood(){ return 0xFF8D8D98; }
	}

	public static class Toy extends Row {
		public Toy(){ super(6, 6); }
		@Override public int blood(){ return 0xFFF2C94C; }
	}

	public static class Imp extends Row {
		public Imp(){ super(7, 5); }
		@Override public int blood(){ return 0xFFE8604C; }
	}

	public static class Helper extends Row {
		public Helper(){ super(8); }
	}

	public static class Grumbler extends Row {
		public Grumbler(){ super(9, 5); }
	}

	/** In a cage until somebody opens it. */
	static abstract class Captive extends Row {

		private final int row;

		Captive( int row ){
			super(row);
			this.row = row;
		}

		@Override
		public void link( Char ch ){
			super.link(ch);
			caged(ch instanceof WorkshopProps.Captive && !((WorkshopProps.Captive) ch).free);
		}

		void caged( boolean in ){
			int o = row * COLS;
			idle = new Animation(3, true);
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			if (in) idle.frames(frames, o + 11, o + 11, o + 11, o + 12);
			else idle.frames(frames, o, o, o, o + 1);
			play(idle, true);
		}
	}

	public static class Elf extends Captive {
		public Elf(){ super(10); }
	}

	public static class Santa extends Captive {
		public Santa(){ super(11); }
	}

	public static class Bell extends Row {
		private final Animation swing;

		public Bell(){
			super(12, 4);
			swing = attack.clone();
		}

		//not the attack: that one would make it hit somebody when it ends
		void swing(){
			play(swing, true);
		}

		@Override
		public void onComplete( Animation anim ){
			if (anim == swing) idle();
			else super.onComplete(anim);
		}

		@Override public int blood(){ return 0xFFF2C94C; }
	}

	public static class Letters extends ForkMobSprite {
		public Letters(){
			int o = 13 * COLS;
			setup(SHEET, 16, 16, f(o), 1, f(o), f(o), f(o));
		}
	}

	/** Looks like a present until it bites. */
	public static class Biter extends MimicSprite {

		public Biter(){
			super();
			texture(SHEET);
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			int o = 3 * COLS;
			advancedHiding = new Animation(1, true);
			advancedHiding.frames(frames, o + 11);
			hiding = advancedHiding.clone();
			idle = new Animation(4, true);
			idle.frames(frames, o, o, o + 1);
			run = new Animation(10, true);
			run.frames(frames, o + 2, o + 3, o + 4, o + 5);
			attack = new Animation(10, false);
			attack.frames(frames, o, o + 6, o + 7, o + 7);
			die = new Animation(8, false);
			die.frames(frames, o + 8, o + 9, o + 10);
			play(idle, true);
		}

		@Override
		public int blood(){
			return 0xFFC0392B;
		}
	}

	public static class Krampus extends ForkMobSprite {
		public Krampus(){
			setup("custom/workshop/krampus.png", 22, 24, f(0, 0, 0, 1), 3, f(2, 3, 4, 5), f(0, 6, 7, 7, 0), f(8, 9, 10));
			tallTop = 9;
		}
	}
}
