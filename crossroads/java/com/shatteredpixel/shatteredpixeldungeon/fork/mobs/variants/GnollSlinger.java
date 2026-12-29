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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;

import com.watabou.utils.Bundle;

/**
 * A sewer gnoll with a sling: a stone every 3 turns from up to 5 tiles away, waiting in place while it reloads.
 */
public class GnollSlinger extends Gnoll {

	{
		spriteClass = Sprite.class;
	}

	private final Volley volley = new Volley( 5, 3f, true );

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack(enemy) || volley.canShoot(this, enemy);
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		volley.startAttack(this, enemy);
		return super.doAttack(enemy);
	}

	@Override
	protected void spend( float time ) {
		volley.spend(time);
		super.spend(time);
	}

	@Override
	protected boolean getCloser( int target ) {
		if (volley.holdGround(this, enemy, enemySeen)) return true; //waits in place, reloading
		return super.getCloser(target);
	}

	@Override
	protected boolean moveSprite( int from, int to ) {
		if (from == to) return true;
		return super.moveSprite(from, to);
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		volley.store(bundle);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		volley.restore(bundle);
	}

	public static class Sprite extends GnollSprite {

		private final Animation cast;

		//SPD's own sprite, recoloured: custom/fork_gnoll_slinger.png
		public Sprite(){
			super();
			texture("custom/fork_gnoll_slinger.png");
			cast = attack.clone();
			play(idle, true);
		}

		@Override
		public void attack( int cell ) {
			if (!Volley.throwAt(this, cell, new ThrowingStone(), cast)) super.attack(cell);
		}
	}
}
