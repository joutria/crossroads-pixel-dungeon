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

package com.shatteredpixel.shatteredpixeldungeon.fork.rivals;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Cerberus, in the halls: faster than you, with a bite that bleeds. It breathes fire in a cone; under half its
 * health it leaps on you, and under a quarter hellfire breaks out all around.
 */
public class Cerberus extends RivalBoss {

	private int leap = -1;
	private boolean breath = true;

	{
		spriteClass = Sprite.class;
		HP = HT = 500;
		defenseSkill = 26;
		acc = 44;
		dmgMin = 24; dmgMax = 40;
		armor = 14;
		EXP = 80;
		maxLvl = 40;
		baseSpeed = 1.5f;
		specialCooldown = 6f;
		properties.add(Property.DEMONIC);
		properties.add(Property.FIERY);
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0) Buff.affect(enemy, Bleeding.class).set(0.3f*damage, getClass());
		return damage;
	}

	@Override
	protected boolean special( Char enemy ){
		if (HP*4 <= HT){
			specialCooldown = 4f;
			for (int i = 0; i < 3; i++){
				int c = enemy.pos + Random.IntRange(-3, 3) + Random.IntRange(-3, 3)*Dungeon.level.width();
				if (Dungeon.level.insideMap(c) && !Dungeon.level.solid[c] && c != enemy.pos) GameScene.add(Blob.seed(c, 3, Fire.class));
			}
		}
		breath = !breath;
		ArrayList<Integer> cells = new ArrayList<>();
		if (breath && HP*2 <= HT && Dungeon.level.distance(pos, enemy.pos) > 1 && !rooted){
			leap = enemy.pos;
			for (int i : PathFinder.NEIGHBOURS9) cells.add(leap + i);
			yell(Messages.get(this, "leap"));
		} else {
			Ballistica aim = new Ballistica(pos, enemy.pos, Ballistica.WONT_STOP);
			cells.addAll(new ConeAOE(aim, 6, 60, Ballistica.STOP_SOLID).cells);
			yell(Messages.get(this, "breath"));
		}
		warn(cells);
		return true;
	}

	@Override
	protected void strike( int cell, Char ch ){
		if (leap >= 0){
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.ROCK), 2);
			hurt(ch, 28, 44);
		} else {
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(FlameParticle.FACTORY, 4);
			hurt(ch, 20, 34);
			if (ch != null && ch.alignment != alignment && ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch, 4f);
			if (Dungeon.level.flamable[cell]) GameScene.add(Blob.seed(cell, 2, Fire.class));
		}
	}

	@Override
	protected void struck( int[] cells ){
		if (leap >= 0){
			int to = Actor.findChar(leap) == null && Dungeon.level.passable[leap] ? leap : QuestNPC.freeNeighbour(Dungeon.level, leap);
			leap = -1;
			if (to >= 0 && !rooted){
				int from = pos;
				if (sprite != null) sprite.jump(from, to, new Callback(){
					@Override
					public void call(){}
				});
				pos = to;
				Dungeon.level.occupyCell(this);
			}
			PixelScene.shake(3, 0.3f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		} else {
			if (sprite != null && cells.length > 0) sprite.attack(cells[0]);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("leap", leap);
		bundle.put("breath", breath);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		leap = bundle.getInt("leap");
		breath = bundle.getBoolean("breath");
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/mods/cerberus.png", 32, 32, f(0, 1, 2, 3, 4, 5, 6, 7, 8), 10, f(9, 10, 11, 12, 13, 14, 15, 16, 17),
					f(18, 19, 20, 21), f(27, 28, 29, 30, 31, 32, 33, 34, 35));
		}
	}
}
