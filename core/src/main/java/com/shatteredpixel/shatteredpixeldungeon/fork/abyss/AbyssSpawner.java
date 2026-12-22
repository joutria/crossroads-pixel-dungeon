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

package com.shatteredpixel.shatteredpixeldungeon.fork.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** A rift that keeps letting shadows out until it is closed. Big hits barely hurt it, but they bring the next shadow sooner. */
public class AbyssSpawner extends AbyssMobs.Shadow {

	private static final int MAX_AROUND = 6;

	private float next = 20f;

	{
		spriteClass = Sprites.Spawner.class;
		HP = HT = 220;
		defenseSkill = 0;
		armor = 14;
		EXP = 40;
		state = PASSIVE;
		stationary = true;
		loot = PotionOfHealing.class;
		lootChance = 1f;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.MINIBOSS);
		properties.add(Property.STATIC);
	}

	@Override
	public void beckon( int cell ){
		//stays where it is
	}

	@Override
	public boolean reset(){
		return true;
	}

	@Override
	protected boolean act(){
		if (--next <= 0){
			next = 0;
			int enemies = 0;
			for (Mob m : Dungeon.level.mobs) if (m.alignment == alignment) enemies++;
			//never more than a crowd, however long you stay
			if (enemies < MAX_AROUND + 6 && summon(Random.element(AbyssMobs.rotation(1)), pos) != null) next = 45f;
		}
		alerted = false;
		return super.act();
	}

	@Override
	public void damage( int dmg, Object src ){
		int soft = HT/8;
		if (dmg > soft) dmg = soft + (int)Math.sqrt(dmg - soft);
		next -= dmg/4f;
		super.damage(dmg, src);
	}

	@Override
	public void die( Object cause ){
		super.die(cause);
		GLog.h(Messages.get(this, "on_death"));
	}

	private static final String NEXT = "next";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(NEXT, next);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		next = bundle.getFloat(NEXT);
	}
}
