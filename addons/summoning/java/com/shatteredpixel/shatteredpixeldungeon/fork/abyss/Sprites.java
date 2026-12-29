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

package com.shatteredpixel.shatteredpixeldungeon.fork.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;

/** SPD's own sprites in shadow colours, as Summoning PD does for the Abyss, plus its drake. */
public class Sprites {

	private static abstract class ShadowSprite extends ForkMobSprite {
		protected float tone = 0.7f;

		//keeps the tint after a flash
		@Override
		public void resetColor(){
			super.resetColor();
			hardlight(tone, tone, tone + 0.15f);
		}

		@Override
		public int blood(){
			return 0xFF333344;
		}
	}

	public static class Rat extends ShadowSprite {
		public Rat(){
			super();
			setup(Assets.Sprites.RAT, 16, 15, f(0, 0, 0, 1), 2, f(6, 7, 8, 9, 10), f(2, 3, 4, 5, 0), f(11, 12, 13, 14));
			resetColor();
		}
	}

	public static class Phantom extends ShadowSprite {
		public Phantom(){
			super();
			setup(Assets.Sprites.WRAITH, 14, 15, f(0, 1), 5, f(0, 1), f(0, 2, 3), f(0, 4, 5, 6, 7));
			tone = 0.85f;
			resetColor();
		}
	}

	public static class Elf extends ShadowSprite {
		public Elf(){
			super();
			boltType = MagicMissile.SHADOW;
			setup(Assets.Sprites.NECRO, 16, 16, f(0, 0, 0, 1, 0, 0, 0, 0, 1), 4, f(0, 0, 0, 2, 3, 4), f(5, 6, 7, 8), f(9, 10, 11, 12));
			resetColor();
		}
	}

	public static class Blinker extends ShadowSprite {
		public Blinker(){
			super();
			boltType = MagicMissile.SHADOW;
			setup(Assets.Sprites.TENGU, 14, 16, f(0, 0, 0, 1), 2, f(2, 3, 4, 5, 0), f(6, 7, 7, 0), f(8, 9, 10, 10, 10));
			resetColor();
		}
	}

	public static class Drake extends ShadowSprite {
		public Drake(){
			super();
			boltType = MagicMissile.SHADOW;
			setup("custom/mods/drake.png", 16, 16, f(0, 1), 10, f(0, 2, 3), f(4, 5, 6, 7, 0), f(8, 9, 10, 11));
			tone = 1f;
			resetColor();
		}
	}

	public static class Nightmare extends ShadowSprite {
		public Nightmare(){
			super();
			setup(Assets.Sprites.WRAITH, 14, 15, f(0, 1), 5, f(0, 1), f(0, 2, 3), f(0, 4, 5, 6, 7));
			tone = 0.55f;
			scale.set(1.6f);
			resetColor();
		}
	}

	public static class Spawner extends ShadowSprite {
		public Spawner(){
			super();
			setup(Assets.Sprites.SPAWNER, 16, 16, f(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15), 8, f(0), f(0), f(0));
			perspectiveRaise = 8/16f;
			tone = 0.75f;
			resetColor();
		}

		@Override
		public void die(){
			Splash.at(center(), 0x333344, 60);
			killAndErase();
		}
	}
}
