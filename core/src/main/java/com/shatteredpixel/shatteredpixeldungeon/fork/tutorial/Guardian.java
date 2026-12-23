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

package com.shatteredpixel.shatteredpixeldungeon.fork.tutorial;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BruteSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;

/** The end of the tutorial: slow but tough, so that oil, friends and special attacks are worth using. */
public class Guardian extends Mob {

	{
		spriteClass = BruteSprite.class;
		HP = HT = 45;
		defenseSkill = 4;
		EXP = 5;
		maxLvl = 10;
		properties.add(Property.MINIBOSS);
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange(3, 8);
	}

	@Override
	public int attackSkill( Char target ){
		return 11;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange(0, 2);
	}

	@Override
	public float attackDelay(){
		return super.attackDelay()*1.5f;
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		if (state != SLEEPING) BossHealthBar.assignBoss(this);
	}
}
