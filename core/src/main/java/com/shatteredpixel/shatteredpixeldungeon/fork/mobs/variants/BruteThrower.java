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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BruteSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Bolas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.watabou.utils.Bundle;

/**
 * A caves brute with bolas: every 6 turns it throws them from up to 5 tiles away for half damage and a 3-turn cripple, then keeps charging.
 */
public class BruteThrower extends Brute {

	{
		spriteClass = Sprite.class;
	}

	private final Volley volley = new Volley( 5, 6f, false );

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

	//the bolas hits for half and tangles the legs
	@Override
	public int damageRoll() {
		int dmg = super.damageRoll();
		return volley.ranged ? Math.round(dmg * 0.5f) : dmg;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (volley.ranged) Buff.prolong(enemy, Cripple.class, 3f);
		return damage;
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

	public static class Sprite extends BruteSprite {

		private final Animation cast;

		//SPD's own sprite, recoloured: custom/fork_brute_thrower.png
		public Sprite(){
			super();
			texture("custom/fork_brute_thrower.png");
			cast = attack.clone();
			play(idle, true);
		}

		@Override
		public void attack( int cell ) {
			if (!Volley.throwAt(this, cell, new Bolas(), cast)) super.attack(cell);
		}
	}
}
