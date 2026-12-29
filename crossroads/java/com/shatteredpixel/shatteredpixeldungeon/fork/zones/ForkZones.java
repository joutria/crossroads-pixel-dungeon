package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

/**
 * The fork's 2-floor zones, one per region, as an alternate path (like the alternate floors
 * of The Binding of Isaac). On the second floor of each region there is a locked way in; open it
 * and go through, and the zone's two floors run alongside the region's 3rd and 4th floors. The zone
 * ends with a mini boss by the way out, which leads to the region's boss floor. Its stairs up lead
 * back to the way in, so both paths can be walked. Each zone's way in opens differently (see Lock),
 * and each zone has its own quest giver on its first floor (ZoneQuestGiver), worth as much as the
 * SPD quest of the floors it runs alongside.
 * Branch 1 is SPD's (mine and vault) and branch 3 is the Echoes of the past.
 *
 * Quest progress keys, by zone id: "id" (0 = not found, 1 = entered, 2 = mini boss beaten),
 * "id_depth" (the zone's first floor), "id_door" (the floor with the way in), "id_lock" (its cell),
 * "id_blasts" and "id_paid" (lock progress).
 */
public class ForkZones {

	public enum Zone {
		CISTERNS   ( 4, "cisterns",   Feature.ZONE_CISTERNS,   2,  Lock.KEY,      ForkPortal.Grate.class ),
		QUARANTINE ( 5, "quarantine", Feature.ZONE_QUARANTINE, 7,  Lock.BURN,     ForkPortal.Seal.class ),
		VOLCANIC   ( 2, "volcanic",   Feature.ZONE_VOLCANIC,   12, Lock.BLAST,    ForkPortal.Crack.class ),
		COLD       ( 6, "cold",       Feature.ZONE_COLD,       17, Lock.BLOOD,    ForkPortal.Frost.class ),
		VEIL       ( 7, "veil",       Feature.ZONE_VEIL,       22, Lock.OFFERING, ForkPortal.Mirror.class );

		public final int branch;
		public final String id;
		public final Feature feature;
		//the floor with the way in: the region's second floor. The zone takes the next two floors
		//and comes out on the region's boss floor. A 6th region would only need another row here.
		public final int doorDepth;
		public final Lock lock;
		public final Class<? extends ForkPortal> portal;

		Zone( int branch, String id, Feature feature, int doorDepth, Lock lock, Class<? extends ForkPortal> portal ){
			this.branch = branch;
			this.id = id;
			this.feature = feature;
			this.doorDepth = doorDepth;
			this.lock = lock;
			this.portal = portal;
		}

		//the region's boss floor, where the zone comes out
		public int bossDepth(){
			return doorDepth + 3;
		}

		//the hero has been in
		public boolean taken(){
			return ForkQuests.get(id) >= 1;
		}

		public boolean on(){
			return ForkSettings.on(feature);
		}

		//the zone's first floor this run, or 0 while its way in hasn't appeared
		public int entryDepth(){
			return ForkQuests.get(id + "_depth");
		}

		public boolean bossBeaten(){
			return ForkQuests.get(id) >= 2;
		}

		public boolean isLastFloorDepth( int depth ){
			return depth == entryDepth() + 1;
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

	//the zone whose way in is on this depth, or null
	public static Zone forDepth( int depth ){
		for (Zone z : Zone.values()){
			if (depth == z.doorDepth) return z;
		}
		return null;
	}

	//the zone of the region this depth belongs to, or null
	public static Zone forRegion( int depth ){
		for (Zone z : Zone.values()){
			if (depth > z.doorDepth - 2 && depth <= z.bossDepth()) return z;
		}
		return null;
	}

	//how each zone's way in is opened
	public enum Lock {
		KEY,      //a locked grate: one enemy on the floor carries the key
		BURN,     //a wooden barricade: burn it (or blow it up)
		BLAST,    //a cracked wall: two explosions next to it
		BLOOD,    //a blood altar: pay with your own health
		OFFERING  //an altar of offerings: hand over a cursed item, or relics
	}

	//marks the entrance cell with the zone's particles
	public static void markEntrance( Zone z, int cell, Level level ){
		Blob.seed(cell, 1, z.portal, level);
	}
}
