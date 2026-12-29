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
import java.util.List;

/**
 * The last layer: which pieces of each addon go into the game, and in which order. Each addon offers its pieces in a class of
 * its own (DarkestAddon, SummoningAddon...) and says nothing about the others; the order is decided only here.
 * What happens at each moment of the game (a hit, a new floor, a turn) is put in order in {@link ForkHooks} and {@link ForkUi}.
 *
 * New loot goes AT THE END of its list. Saved games keep the chances of the loot by place, so a piece put before another, or taken
 * out, would give players the wrong things. To take something out, turn off its switch (ForkSettings) instead.
 * ConsistencyTest fails if any of this changes what players find.
 */
class Assembly {

	interface Loot { void add( ForkLoot loot ); }
	interface Bombs { void add( ForkLoot.Bombs bombs ); }
	interface Pool { void add( List<Class<?>> pool ); }
	interface Abilities { ArmorAbility[] of( HeroClass cls ); } //null for a hero of others

	/** Things found in the dungeon, after Shattered's own of each kind. */
	static final Loot[] LOOT = {
			OldShatteredAddon::wands,
			SummoningAddon::wands,
			RenewedAddon::weapons,
			SummoningAddon::staffs,
			CursedAddon::wands,
			CursedAddon::artifacts,
			OwnPieces::trinkets,
			OldShatteredAddon::artifacts,
			DarkestAddon::artifacts,
			OwnPieces::weapons,
	};

	/** Bombs made at the alchemy pot, in the order of the catalog. */
	static final Bombs[] BOMBS = {
			SummoningAddon::webBomb,
			RenewedAddon::dizzyBomb,
			SummoningAddon::strongBombs,
	};

	/** Uncommon enchantments and glyphs, after Shattered's. */
	static final Pool[] ENCHANTS = {
			OldShatteredAddon::enchants,
			RenewedAddon::enchants,
	};
	static final Pool[] GLYPHS = {
			RenewedAddon::glyphs,
	};

	/** Armor abilities of the heroes that Shattered doesn't have. */
	private static final Abilities[] ABILITIES = {
			DarkestAddon::abilities,
			RemixedAddon::abilities,
			SummoningAddon::abilities,
			RatKingAddon::abilities,
			OwnPieces::abilities,
	};

	static ArmorAbility[] abilities( HeroClass cls ){
		for (Abilities addon : ABILITIES){
			ArmorAbility[] abilities = addon.of(cls);
			if (abilities != null) return abilities;
		}
		throw new IllegalArgumentException("no addon has armor abilities for " + cls);
	}
}
