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

package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

/**
 * YAPD-style water-aware potions:
 * liquid flame fizzles on water (though a barricade beside it still catches) and burns weaker next to it, storm clouds thrown on water
 * electrify it, and any other potion thrown onto fire puts the flames out around it.
 */
public class WaterPotions {

	private static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.WATER_POTIONS);
	}

	//PotionOfLiquidFlame.shatter: returns the fire amount to seed per cell, or 0 to only make steam
	public static int liquidFlameAmount( int cell, int normal ){
		if (!on()) return normal;
		if (Dungeon.level.water[cell]){
			GameScene.add(Blob.seed(cell, 40, Steam.class));
			boolean caught = igniteBlockers(cell);
			if (Dungeon.level.heroFOV[cell]) GLog.i( Messages.get(WaterPotions.class, caught ? "fizzle_barricade" : "fizzle") );
			return 0;
		}
		for (int n : PathFinder.NEIGHBOURS8){
			if (Dungeon.level.water[cell+n]) return Math.max(1, normal/2);
		}
		return normal;
	}

	//the water puts out the flames, but what burns and stands in the way right beside it (a wooden barricade, a
	//bookshelf) still catches. Drinking the potion, or throwing it at a barricade next to you, breaks it on your own
	//tile: standing in water, nothing could open a barricade otherwise
	private static boolean igniteBlockers( int cell ){
		boolean caught = false;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = cell + n;
			if (!Dungeon.level.insideMap(c)) continue;
			if (Dungeon.level.flamable[c] && Dungeon.level.solid[c] && !Dungeon.level.water[c]){
				//1 burns it through on the fire's next turn, before humid weather can put the flame out
				GameScene.add(Blob.seed(c, 1, Fire.class));
				caught = true;
			}
		}
		return caught;
	}

	//PotionOfStormClouds.shatter: storms over water electrify it
	public static void stormShatter( int cell ){
		if (!on() || !Dungeon.level.water[cell]) return;
		GameScene.add(Blob.seed(cell, 8, Electricity.class));
		if (Dungeon.level.heroFOV[cell]) GLog.w( Messages.get(WaterPotions.class, "storm") );
	}

	//Potion.shatter: a splash of any potion puts out fire around where it lands
	public static void douse( int cell ){
		if (!on()) return;
		Blob fire = Dungeon.level.blobs.get(Fire.class);
		if (!com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.live(fire)) return;
		boolean doused = false;
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (fire.cur[c] > 0){
				fire.clear(c);
				CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 4);
				doused = true;
			}
		}
		if (doused && Dungeon.level.heroFOV[cell]) GLog.i( Messages.get(WaterPotions.class, "doused") );
	}
}
