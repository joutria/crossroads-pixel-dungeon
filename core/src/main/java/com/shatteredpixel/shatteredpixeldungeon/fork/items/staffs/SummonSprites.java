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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;

/** Summoning PD's own creatures. */
public class SummonSprites {

	public static class Chicken extends ForkMobSprite {
		public Chicken(){
			super();
			setup("custom/mods/sum_chicken.png", 15, 15, f(0, 1), 2, f(0, 1), f(2, 3, 2, 1), f(4, 5, 6));
		}
	}

	public static class Sentry extends ForkMobSprite {
		public Sentry(){
			super();
			setup("custom/mods/sum_magic_missile.png", 15, 15, f(0), 1, f(0), f(0), f(0));
		}

		@Override
		public void turnTo( int from, int to ){}
	}

	public static class Wizard extends ForkMobSprite {
		public Wizard(){
			super();
			setup("custom/mods/sum_wizard.png", 12, 15, f(0, 0, 0, 1, 0, 0, 1, 1), 2, f(0, 2, 3, 4), f(0, 5, 6), f(0, 7, 8, 8, 9, 10));
		}
	}

	//SPD's lotus, the colour of a rose
	public static class Rose extends ForkMobSprite {
		public Rose(){
			super();
			setup(Assets.Sprites.LOTUS, 19, 16, f(0), 1, f(0), f(0), f(0));
			perspectiveRaise = 0f;
			renderShadow = false;
			resetColor();
		}

		@Override
		public void resetColor(){
			super.resetColor();
			hardlight(1f, 0.45f, 0.7f);
		}

		@Override
		public void turnTo( int from, int to ){}
	}

	public static class RoseWraith extends ForkMobSprite {
		public RoseWraith(){
			super();
			setup("custom/mods/sum_rose_wraith.png", 14, 15, f(0, 1), 5, f(0, 1), f(0, 2, 3), f(0, 4, 5, 6, 7));
		}
	}

	public static class Robot extends ForkMobSprite {
		public Robot(){
			super();
			setup("custom/mods/sum_dm150.png", 22, 20, f(0, 1), 5, f(0, 1), f(2, 3), f(0, 7, 0, 7, 8));
		}
	}

	public static class ImpQueen extends ForkMobSprite {
		public ImpQueen(){
			super();
			setup("custom/mods/sum_imp_queen.png", 16, 16, f(6, 6, 6, 7, 6, 6, 7, 7), 4, f(7, 8), f(9, 10, 11, 12), f(21, 22, 23, 24, 25));
		}
	}

	public static class Impling extends ForkMobSprite {
		public Impling(){
			super();
			setup("custom/mods/sum_imp_minion.png", 16, 16, f(0, 1, 2, 3), 6, f(0, 1, 2, 3), f(7, 8, 9, 10, 11, 12, 13), f(16, 17, 18, 19, 20));
		}
	}
}
