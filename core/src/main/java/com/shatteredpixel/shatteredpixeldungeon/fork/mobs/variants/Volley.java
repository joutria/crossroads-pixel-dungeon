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

package com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.noosa.MovieClip;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

/**
 * The ranged shot shared by the enemy variants: a throw or arrow every few turns,
 * melee in between. Each variant keeps one of these and forwards its hooks here.
 */
public class Volley {

	public final int range;
	public final float reloadTime;
	//archers and slingers stand back while reloading; brutes and monks keep charging
	public final boolean holdsGround;

	public float reload = 0;
	public boolean ranged = false;

	public Volley( int range, float reloadTime, boolean holdsGround ){
		this.range = range;
		this.reloadTime = reloadTime;
		this.holdsGround = holdsGround;
	}

	public boolean ready(){
		return reload <= 0;
	}

	//a clear shot at a target that is not adjacent, in range, with the shot ready
	public boolean canShoot( Mob m, Char enemy ){
		if (enemy == null || !ready()) return false;
		if (Dungeon.level.adjacent(m.pos, enemy.pos)) return false;
		if (Dungeon.level.distance(m.pos, enemy.pos) > range) return false;
		return new Ballistica(m.pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	//call from doAttack, before the attack runs
	public void startAttack( Mob m, Char enemy ){
		ranged = enemy != null && !Dungeon.level.adjacent(m.pos, enemy.pos);
		if (ranged) reload = reloadTime;
	}

	public void spend( float time ){
		if (reload > 0) reload -= time;
	}

	//true when the mob should wait in place instead of walking up to its target
	public boolean holdGround( Mob m, Char enemy, boolean enemySeen ){
		return holdsGround && enemySeen && enemy != null && !ready() && m.state == m.HUNTING
				&& !Dungeon.level.adjacent(m.pos, enemy.pos)
				&& Dungeon.level.distance(m.pos, enemy.pos) <= range;
	}

	//sprite side: throws the missile when the target is not adjacent, then lands the attack
	public static boolean throwAt( final CharSprite sprite, int cell, Item missile, MovieClip.Animation anim ){
		if (sprite.ch == null || Dungeon.level.adjacent(cell, sprite.ch.pos)) return false;
		((MissileSprite)sprite.parent.recycle( MissileSprite.class )).
				reset( sprite, cell, missile, new Callback() {
					@Override
					public void call() {
						sprite.ch.onAttackComplete();
					}
				} );
		sprite.play( anim );
		sprite.turnTo( sprite.ch.pos, cell );
		return true;
	}

	private static final String RELOAD = "volley_reload";

	public void store( Bundle bundle ){
		bundle.put( RELOAD, reload );
	}

	public void restore( Bundle bundle ){
		reload = bundle.getFloat( RELOAD );
	}
}
