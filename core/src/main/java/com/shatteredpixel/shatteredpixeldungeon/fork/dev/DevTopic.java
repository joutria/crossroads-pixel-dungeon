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

package com.shatteredpixel.shatteredpixeldungeon.fork.dev;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * What the dev menu's search can filter by. The words that point to a topic are in the message files
 * (words_...), as word beginnings without accents, so each language has its own.
 */
public enum DevTopic {

	//dangers: things can cause them, protect from them or be immune to them
	FIRE        (Burning.class),
	COLD        (Chill.class, Frost.class),
	ELECTRICITY (Electricity.class),
	POISON      (Poison.class),
	GAS         (ToxicGas.class, ParalyticGas.class),
	ACID        (Corrosion.class, Ooze.class),
	BLEEDING    (Bleeding.class),
	PARALYSIS   (Paralysis.class, Roots.class),
	BLINDNESS   (Blindness.class),
	MIND        (Terror.class, Charm.class, Sleep.class),
	MAGIC,
	CURSES,

	//uses
	HEALING,
	SHIELD,
	STEALTH,
	TRAVEL,
	ALLIES,
	EXPLOSIONS,
	WATER,
	PLANTS,
	FOOD,
	UPGRADES;

	/** Effects that an enemy immune to this topic shrugs off. */
	final Class<?>[] effects;

	DevTopic( Class<?>... effects ){
		this.effects = effects;
	}

	boolean danger(){
		return ordinal() <= CURSES.ordinal();
	}

	public String title(){
		return Messages.get(this, name());
	}

	String[] words(){
		return Messages.get(this, "words_" + name()).split(",");
	}
}
