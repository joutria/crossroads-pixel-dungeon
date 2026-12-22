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

package com.shatteredpixel.shatteredpixeldungeon.fork.temple;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** A block of the temple's stone puzzle. Tap it from one side to push it the other way. */
public class StoneBlock extends NPC {
	{
		spriteClass = Sprite.class;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);
		state = PASSIVE;
	}

	int home = -1;
	boolean set = false;

	@Override
	protected boolean act(){
		throwItems();
		spend(TICK);
		return true;
	}

	@Override
	public int defenseSkill( Char enemy ){
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ){}

	@Override
	public boolean add( Buff buff ){
		return false;
	}

	@Override
	public boolean reset(){
		return true;
	}

	@Override
	public boolean interact( Char c ){
		if (c != Dungeon.hero || !(Dungeon.level instanceof TempleLevel)) return true;
		TempleLevel level = (TempleLevel) Dungeon.level;
		int dir = pos - c.pos, to = pos + dir, from = pos;
		boolean straight = Math.abs(dir) == 1 || Math.abs(dir) == level.width();
		if (set || !straight || !level.inBlockRoom(to) || !level.passable[to] || Actor.findChar(to) != null
				|| c.rooted){
			GLog.i(Messages.get(this, set ? "set" : straight ? "stuck" : "diagonal"));
			return true;
		}
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.4f, 1.4f);
		sprite.move(from, to);
		pos = to;
		c.sprite.move(c.pos, from);
		c.move(from);
		level.blockMoved();
		Dungeon.hero.spendAndNext(1/c.speed());
		return true;
	}

	void goHome(){
		if (set || home < 0 || pos == home) return;
		if (Actor.findChar(home) != null && Actor.findChar(home) != this) return;
		pos = home;
		if (sprite != null) sprite.place(pos);
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("home", home);
		bundle.put("set", set);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		home = bundle.getInt("home");
		set = bundle.getBoolean("set");
	}

	public static class Sprite extends MobSprite {
		public Sprite(){
			texture("custom/mods/tiles_temple.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			idle = new Animation(1, true);
			idle.frames(frames, 20); //the pedestal
			run = idle.clone();
			attack = idle.clone();
			zap = idle.clone();
			die = idle.clone();
			play(idle);
		}

		@Override
		public void turnTo( int from, int to ){}
	}
}
