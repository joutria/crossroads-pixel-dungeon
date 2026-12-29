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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** A blade called by the wand of conjuration. It flies, hits often and falls apart by itself. */
public class ConjuredBlade extends DirectableAlly {

	{
		spriteClass = BladeSprite.class;
		HP = HT = 6;
		defenseSkill = 8;
		flying = true;
		baseSpeed = 1.5f;
		EXP = 0;
		properties.add(Property.INORGANIC);
		immunities.addAll(new BlobImmunity().immunities());
	}

	private int lvl = 0;
	public float left = 20;

	public static int min( int lvl ){ return 2 + lvl; }
	public static int max( int lvl ){ return 5 + 2*lvl; }
	public static int life( int lvl ){ return 15 + 2*Math.min(20, lvl); }

	public void setup( int lvl ){
		this.lvl = lvl;
		HP = HT = 6 + 3*lvl;
		defenseSkill = 8 + 2*lvl;
		left = life(lvl);
	}

	@Override
	public int attackSkill( Char target ) {
		return 12 + 3*lvl + (Dungeon.hero == null ? 0 : Dungeon.hero.lvl);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(min(lvl), max(lvl));
	}

	@Override
	protected boolean act() {
		if (left <= 0){
			die(null);
			return true;
		}
		return super.act();
	}

	@Override
	protected void spend( float time ) {
		left -= time;
		super.spend(time);
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("lvl", lvl);
		bundle.put("left", left);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		lvl = bundle.getInt("lvl");
		left = bundle.getFloat("left");
	}

	public static class BladeSprite extends ForkMobSprite {
		public BladeSprite(){
			super();
			setup("custom/mods/blade.png", 16, 16, f(0,1,2,1), 4, f(0,1), f(3,4,5,0), f(6,7,8));
		}

		@Override
		public int blood() {
			return 0xFF88CCFF;
		}
	}
}
