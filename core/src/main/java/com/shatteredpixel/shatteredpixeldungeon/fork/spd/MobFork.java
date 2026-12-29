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

package com.shatteredpixel.shatteredpixeldungeon.fork.spd;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;

//What the fork's enemies and allies do on their turn before SPD's own AI, which used to be written inside Mob.act
//and Mob.Wandering. Mob opens what these need with its fork* methods; tick is SPD's Actor.TICK.
public class MobFork {

	//null lets SPD's turn go on, otherwise the turn is over and this is what act() returns
	public static Boolean turn( Mob mob, boolean enemyInFOV, float tick ){
		//special enemies step out of hazards or run for water when burning
		int hazardStep = ForkHooks.hazardStep(mob);
		if (hazardStep != -1){
			mob.forkEnemySeen(enemyInFOV);
			int oldPos = mob.pos;
			mob.move( hazardStep );
			mob.forkSpend( 1 / mob.speed() );
			return mob.forkMoveSprite( oldPos, mob.pos );
		}
		//hungry beasts go for the bait you threw
		int bait = ForkHooks.baitStep(mob);
		if (bait != ForkHooks.NO_BAIT){
			mob.forkEnemySeen(false);
			if (bait == ForkHooks.EATING_BAIT){
				mob.forkSpend( tick );
				return true;
			}
			int oldPos = mob.pos;
			mob.move( bait );
			mob.forkSpend( 1 / mob.speed() );
			return mob.forkMoveSprite( oldPos, mob.pos );
		}
		//an enemy that picked up a wand zaps it, and clever ones use the terrain against the hero
		if (ForkHooks.mobActed(mob)){
			mob.forkSpend( tick );
			return true;
		}
		return null;
	}

	//allies with orders follow, hold their spot or retreat instead of roaming. True if it stays, its turn spent
	public static boolean wander( Mob mob, float tick ){
		int ordered = ForkHooks.wanderTarget(mob);
		if (ordered == ForkHooks.ALLY_STAYS){
			mob.forkSpend( tick );
			return true;
		} else if (ordered >= 0){
			mob.forkTarget(ordered);
		}
		return false;
	}
}
