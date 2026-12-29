/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

/**
 * The old bosses' original sprites, from Shattered Pixel Dungeon v0.7.5 (before the 0.8 boss rework).
 * Goo, Tengu, the Dwarf King and Yog-Dzewa never changed, so those use SPD's current sprites.
 * Textures: custom/old_dm300.png, custom/old_burning_fist.png, custom/old_rotting_fist.png.
 */
public class OldBossSprites {

	public static class DM300 extends MobSprite {
		public DM300() {
			super();
			texture("custom/old_dm300.png");
			TextureFilm frames = new TextureFilm(texture, 22, 20);
			idle = new Animation(10, true);
			idle.frames(frames, 0, 1);
			run = new Animation(10, true);
			run.frames(frames, 2, 3);
			attack = new Animation(15, false);
			attack.frames(frames, 4, 5, 6);
			die = new Animation(20, false);
			die.frames(frames, 0, 7, 0, 7, 0, 7, 0, 7, 0, 7, 0, 7, 8);
			play(idle);
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete(anim);
			if (anim == die) {
				emitter().burst(Speck.factory(Speck.WOOL), 15);
			}
		}

		@Override
		public int blood() {
			return 0xFFFFFF88;
		}
	}

	public static class BurningFist extends MobSprite {
		private int posToShoot;

		public BurningFist() {
			super();
			texture("custom/old_burning_fist.png");
			TextureFilm frames = new TextureFilm(texture, 24, 17);
			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 1);
			run = new Animation(3, true);
			run.frames(frames, 0, 1);
			attack = new Animation(8, false);
			attack.frames(frames, 0, 5, 6);
			die = new Animation(10, false);
			die.frames(frames, 0, 2, 3, 4);
			play(idle);
		}

		@Override
		public void attack( int cell ) {
			posToShoot = cell;
			super.attack(cell);
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == attack) {
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
				MagicMissile.boltFromChar(parent, MagicMissile.SHADOW, this, posToShoot, new Callback() {
					@Override
					public void call() {
						ch.onAttackComplete();
					}
				});
				idle();
			} else {
				super.onComplete(anim);
			}
		}
	}

	public static class RottingFist extends MobSprite {
		private static final float FALL_SPEED = 64;

		public RottingFist() {
			super();
			texture("custom/old_rotting_fist.png");
			TextureFilm frames = new TextureFilm(texture, 24, 17);
			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 1);
			run = new Animation(3, true);
			run.frames(frames, 0, 1);
			attack = new Animation(2, false);
			attack.frames(frames, 0);
			die = new Animation(10, false);
			die.frames(frames, 0, 2, 3, 4);
			play(idle);
		}

		@Override
		public void attack( int cell ) {
			super.attack(cell);
			speed.set(0, -FALL_SPEED);
			acc.set(0, FALL_SPEED * 4);
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete(anim);
			if (anim == attack) {
				speed.set(0);
				acc.set(0);
				place(ch.pos);
				Camera.main.shake(4, 0.2f);
			}
		}
	}
}
