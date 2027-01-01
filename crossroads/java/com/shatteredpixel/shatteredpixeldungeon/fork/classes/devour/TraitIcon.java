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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour;

import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Shade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;

/** The best known creature of each family, as the picture of its trait. */
public class TraitIcon {

	public static final int SIZE = 18;

	private static CharSprite sprite( Trait t ){
		switch (t){
			case RAT:     return new RatSprite();
			case SNAKE:   return new SnakeSprite();
			case GNOLL:   return new GnollSprite();
			case CRAB:    return new CrabSprite();
			case SWARM:   return new SwarmSprite();
			case SLIME:   return new SlimeSprite();
			case BONES:   return new SkeletonSprite();
			case THIEF:   return new ThiefSprite();
			case SPARK:   return new DM100Sprite();
			case GUARD:   return new GuardSprite();
			case NECRO:   return new NecromancerSprite();
			case BAT:     return new BatSprite();
			case BRUTE:   return new BruteSprite();
			case SHAMAN:  return new ShamanSprite.Red();
			case SPIDER:  return new SpinnerSprite();
			case FIRE:    return new ElementalSprite.Fire();
			case FROST:   return new ElementalSprite.Frost();
			case GHOUL:   return new GhoulSprite();
			case GOLEM:   return new GolemSprite();
			case WARLOCK: return new WarlockSprite();
			case MONK:    return new MonkSprite();
			case WRAITH:  return new WraithSprite();
			case EYE:     return new EyeSprite();
			case CLAW:    return new ScorpioSprite();
			case PIRANHA: return new PiranhaSprite();
			case MIMIC:   return new MimicSprite();
			case ROOT:    return new RotHeartSprite();
			case SHADE:   return new Shade.Sprite();
		}
		return new RatSprite();
	}

	public static CharSprite of( Trait t ){
		CharSprite s = sprite(t);
		s.idle();
		float big = Math.max(s.width, s.height);
		if (big > SIZE) s.scale.set(SIZE / big);
		return s;
	}
}
