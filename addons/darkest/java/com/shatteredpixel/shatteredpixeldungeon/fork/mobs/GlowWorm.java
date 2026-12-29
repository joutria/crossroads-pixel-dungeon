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

package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Darkest PD's Glow Worm: crawls out only at night, poisons what it bites,
 * and bursts into toxic gas when killed. At daybreak, any worm out of sight burrows away.
 */
public class GlowWorm extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 8 + 2*Dungeon.scalingDepth();
		defenseSkill = 2 + Dungeon.scalingDepth()/2;
		EXP = 2 + Dungeon.scalingDepth()/4;
		maxLvl = 30;
		state = WANDERING;
		properties.add(Property.ACIDIC);
	}

	@Override
	public int attackSkill( Char target ) {
		return 8 + Dungeon.scalingDepth();
	}

	@Override
	public int damageRoll() {
		int d = Dungeon.scalingDepth();
		return Random.NormalIntRange(1, 3 + d/3);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0) Buff.affect(enemy, Poison.class).set(2 + Dungeon.scalingDepth()/4);
		return damage;
	}

	@Override
	protected boolean act() {
		if (!DayNight.isNight() && !Dungeon.level.heroFOV[pos]){
			destroy();
			if (sprite != null) sprite.killAndErase();
			return true;
		}
		return super.act();
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		GameScene.add(Blob.seed(pos, 60 + 5*Dungeon.scalingDepth(), ToxicGas.class));
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	public static void spawnOutOfSight(){
		for (int tries = 0; tries < 20; tries++){
			int cell = Dungeon.level.randomRespawnCell(null);
			if (cell == -1 || Dungeon.level.heroFOV[cell] || Actor.findChar(cell) != null) continue;
			if (Dungeon.level.distance(cell, Dungeon.hero.pos) < 8) continue;
			GlowWorm w = new GlowWorm();
			w.pos = cell;
			GameScene.add(w);
			return;
		}
	}

	//Darkest Pixel Dungeon's original glowworm sprite (GPL-3.0), custom/dpd_glowworm.png
	public static class Sprite extends com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite {
		public Sprite(){
			super();
			texture("custom/dpd_glowworm.png");
			com.watabou.noosa.TextureFilm frames = new com.watabou.noosa.TextureFilm(texture, 16, 16);
			idle = new Animation(5, true);
			idle.frames(frames, 0, 1);
			run = idle.clone();
			attack = new Animation(15, false);
			attack.frames(frames, 2, 3, 4);
			die = new Animation(9, false);
			die.frames(frames, 5, 6, 7);
			play(idle);
		}

		@Override
		public int blood() {
			return 0xFF8BA077;
		}
	}
}
