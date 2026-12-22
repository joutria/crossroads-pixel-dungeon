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

package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.LavaWalk;
import com.watabou.utils.PathFinder;

/**
 * SPD's hero pathing treats allies as walls, so walking to a spot behind your pet makes you
 * go the long way round (or not at all in a corridor). Here the path may go through allies,
 * and when the next step is an ally you swap places with it, just like tapping it.
 * Hooks: Hero.getCloser.
 */
public class AllySwap {

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ALLY_SWAP);
	}

	//an ally the hero can walk through by swapping places
	public static boolean swappable( Char ch ){
		if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ALLY || !ch.isAlive()) return false;
		Hero hero = Dungeon.hero;
		if (Char.hasProp(ch, Char.Property.IMMOVABLE) || Char.hasProp(ch, Char.Property.STATIC)
				|| Char.hasProp(ch, Char.Property.OBJECT)) return false;
		if (Char.hasProp(ch, Char.Property.LARGE) && !Dungeon.level.openSpace[hero.pos]) return false;
		if (ch.paralysed > 0 || ch.rooted || ch.buff(Vertigo.class) != null) return false;
		//it has to be able to stand where the hero was, and the hero where it is
		if (!Dungeon.level.passable[ch.pos] && !hero.flying && !LavaWalk.open(hero, ch.pos)) return false;
		return true;
	}

	//Hero.getCloser: the shortest path, letting it go through allies when that is shorter
	public static PathFinder.Path heroPath( Hero hero, int target, boolean[] passable, boolean[] fov ){
		if (!on()) return Dungeon.findPath(hero, target, passable, fov, true);

		boolean[] through = Dungeon.findPassable(hero, passable, fov, true).clone();
		boolean any = false;
		for (Char c : Actor.chars()){
			if (c != hero && fov[c.pos] && swappable(c)){
				through[c.pos] = true;
				any = true;
			}
		}
		PathFinder.Path normal = Dungeon.findPath(hero, target, passable, fov, true);
		if (!any) return normal;
		PathFinder.Path viaAllies = PathFinder.find(hero.pos, target, through);
		if (viaAllies == null) return normal;
		if (normal == null || viaAllies.size() < normal.size()) return viaAllies;
		return normal;
	}

	//Hero.getCloser: the next step holds an ally, so swap with it.
	//1 = swapped, -1 = an ally is there but wouldn't move (stop walking), 0 = no ally there
	public static int swapStep( Hero hero, int step ){
		if (!on()) return 0;
		Char ch = Actor.findChar(step);
		if (ch == null || ch.alignment != Char.Alignment.ALLY || !(ch instanceof Mob)) return 0;
		if (!swappable(ch)) return -1;
		int before = hero.pos;
		ch.interact(hero);
		return hero.pos != before ? 1 : -1;
	}
}
