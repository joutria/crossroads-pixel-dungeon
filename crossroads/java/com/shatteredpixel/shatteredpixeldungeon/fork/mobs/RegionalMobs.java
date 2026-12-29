package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The fork's new enemies on the normal path, two per region (the caves have the miner mole
 * here and salamanders placed by ForkWorld). Each one takes the place of one enemy in a
 * floor's rotation, a bit more than a third of the time, so SPD's own enemies stay the
 * most common.
 */
public class RegionalMobs {

	public static final float CHANCE = 0.35f;

	@SuppressWarnings("unchecked")
	public static Class<? extends Mob>[] forDepth( int depth ){
		if (depth >= 2 && depth <= 4)   return new Class[]{ MudSlug.class, Leech.class };
		if (depth >= 6 && depth <= 9)   return new Class[]{ MadAlchemist.class, GuardDog.class };
		if (depth >= 11 && depth <= 14) return new Class[]{ MinerMole.class };
		if (depth >= 16 && depth <= 19) return new Class[]{ Gargoyle.class, CourtMage.class };
		if (depth >= 21 && depth <= 24) return new Class[]{ Shade.class, SoulEater.class };
		return new Class[0];
	}

	public static void add( ArrayList<Class<? extends Mob>> rotation, int depth ){
		if (!ForkSettings.on(ForkSettings.Feature.ZONE_ENEMIES) || Dungeon.branch != 0 || rotation.isEmpty()) return;
		for (Class<? extends Mob> cls : forDepth(depth)){
			if (Random.Float() < CHANCE){
				rotation.set(Random.Int(rotation.size()), cls);
			}
		}
	}
}
