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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Small variants of SPD enemies that reuse their sprites (recoloured) with one new trick:
 * a ranged shot every few turns. They replace about 1 in 6 of their base enemy.
 */
public class ForkVariants {

	public static final float CHANCE = 1/6f;

	public static final HashMap<Class<? extends Mob>, Class<? extends Mob>> VARIANTS = new HashMap<>();
	static {
		VARIANTS.put(Gnoll.class,    GnollSlinger.class);
		VARIANTS.put(Skeleton.class, SkeletonArcher.class);
		VARIANTS.put(Brute.class,    BruteThrower.class);
		VARIANTS.put(Monk.class,     MonkShuriken.class);
	}

	public static final Class<?>[] ALL = new Class<?>[]{
			GnollSlinger.class, SkeletonArcher.class, BruteThrower.class, MonkShuriken.class };

	//called by MobSpawner on each floor's enemy rotation, after SPD's own rare variants
	public static void swap( ArrayList<Class<? extends Mob>> rotation, int depth ){
		com.shatteredpixel.shatteredpixeldungeon.fork.mobs.RegionalMobs.add(rotation, depth);
		if (!ForkSettings.on(ForkSettings.Feature.ENEMY_VARIANTS)) return;
		for (int i = 0; i < rotation.size(); i++){
			Class<? extends Mob> alt = VARIANTS.get(rotation.get(i));
			if (alt != null && Random.Float() < CHANCE){
				rotation.set(i, alt);
			}
		}
	}
}
