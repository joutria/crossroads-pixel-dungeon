package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

/**
 * The fork's optional 2-floor zones, one per region. Each one opens from a marked cell on
 * one floor of its region (the zone's first floor sits at that depth on its own branch,
 * the second one depth lower) and ends with a mini boss guarding the way out.
 * Branch 1 is SPD's (mine and vault) and branch 3 is the Echoes of the past.
 *
 * Quest progress keys, by zone id: "id" (0 = not found, 1 = entered, 2 = mini boss beaten),
 * "id_depth" (the floor the entrance is on) and "floor_id" (the floor picked for it this run).
 */
public class ForkZones {

	public enum Zone {
		CISTERNS   ( 4, "cisterns",   Feature.ZONE_CISTERNS,   2,  3, ForkPortal.Grate.class ),
		QUARANTINE ( 5, "quarantine", Feature.ZONE_QUARANTINE, 6,  8, ForkPortal.Seal.class ),
		VOLCANIC   ( 2, "volcanic",   Feature.ZONE_VOLCANIC,   11, 13, ForkPortal.Crack.class ),
		COLD       ( 6, "cold",       Feature.ZONE_COLD,       16, 18, ForkPortal.Frost.class ),
		VEIL       ( 7, "veil",       Feature.ZONE_VEIL,       21, 23, ForkPortal.Mirror.class );

		public final int branch;
		public final String id;
		public final Feature feature;
		//the entrance can be on any floor from minDepth to maxDepth (never a boss floor below it)
		public final int minDepth, maxDepth;
		public final Class<? extends ForkPortal> portal;

		Zone( int branch, String id, Feature feature, int minDepth, int maxDepth, Class<? extends ForkPortal> portal ){
			this.branch = branch;
			this.id = id;
			this.feature = feature;
			this.minDepth = minDepth;
			this.maxDepth = maxDepth;
			this.portal = portal;
		}

		public boolean on(){
			return ForkSettings.on(feature);
		}

		//the floor the entrance is on this run, or 0 while it hasn't appeared
		public int entryDepth(){
			return ForkQuests.get(id + "_depth");
		}

		public boolean bossBeaten(){
			return ForkQuests.get(id) >= 2;
		}

		public boolean isLastFloor(){
			return Dungeon.branch == branch && Dungeon.depth == entryDepth() + 1;
		}

		public Level newLevel(){
			switch (this){
				case CISTERNS:   return new CisternLevel();
				case QUARANTINE: return new QuarantineLevel();
				case COLD:       return new ColdLevel();
				case VEIL:       return new VeilLevel();
				case VOLCANIC: default: return new VolcanicLevel();
			}
		}

		//called by each mini boss when it dies
		public void beaten(){
			ForkQuests.set(id, 2);
			ForkQuests.finish(id);
		}
	}

	public static Zone ofBranch( int branch ){
		for (Zone z : Zone.values()){
			if (z.branch == branch) return z;
		}
		return null;
	}

	public static Zone current(){
		return ofBranch(Dungeon.branch);
	}

	//the zone whose entrance can appear on this depth, or null
	public static Zone forDepth( int depth ){
		for (Zone z : Zone.values()){
			if (depth >= z.minDepth && depth <= z.maxDepth) return z;
		}
		return null;
	}

	//marks the entrance cell with the zone's particles
	public static void markEntrance( Zone z, int cell, Level level ){
		Blob.seed(cell, 1, z.portal, level);
	}
}
