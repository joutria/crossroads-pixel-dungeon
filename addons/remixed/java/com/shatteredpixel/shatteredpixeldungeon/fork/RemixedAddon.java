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

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ArrowStorm;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.DeathTouch;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ForestCall;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.RaiseHorde;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.SoulDrain;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.WindStep;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.DoctorAbilities;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.GnollAbilities;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.PriestAbilities;

/** The pieces of Remixed Dungeon that {@link Assembly} puts into the game. */
class RemixedAddon {

	static ArmorAbility[] abilities( HeroClass cls ){
		switch (cls){
			case NECROMANCER: return new ArmorAbility[]{ new RaiseHorde(), new SoulDrain(), new DeathTouch() };
			case ELF:         return new ArmorAbility[]{ new ArrowStorm(), new ForestCall(), new WindStep() };
			case GNOLL:       return new ArmorAbility[]{ new GnollAbilities.PackHowl(), new GnollAbilities.AxeStorm(), new GnollAbilities.BloodRite() };
			case DOCTOR:      return new ArmorAbility[]{ new DoctorAbilities.Operation(), new DoctorAbilities.PlagueCloud(), new DoctorAbilities.Elixir() };
			case HIGH_PRIEST: return new ArmorAbility[]{ new PriestAbilities.HolyNova(), new PriestAbilities.Sanctuary(), new PriestAbilities.Verdict() };
			default:          return null;
		}
	}
}
