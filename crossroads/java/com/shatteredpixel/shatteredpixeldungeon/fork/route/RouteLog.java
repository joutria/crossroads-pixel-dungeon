package com.shatteredpixel.shatteredpixeldungeon.fork.route;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyMark;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoDM300;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoGoo;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoKing;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoTengu;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoYog;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionBoss;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalBoss;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.FrostGuardian;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.MagmaColossus;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.PlagueDoctor;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ShadowLord;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneQuestGiver;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * What the route map remembers of each floor: the people met there, its bosses, its alchemy pot and what
 * is left to do. People, beaten bosses and pots are saved with the fork's quest progress, one
 * "met_floor_class", "slain_floor_class" or "pot_floor" key each. Runs saved before this existed get theirs
 * worked out once, from their saved floors and from the progress that was already kept.
 */
public class RouteLog {

	private static final String MET = "met_", SLAIN = "slain_", POT = "pot_", SCANNED = "route_log";
	//class names are saved without this, so that keys stay short
	private static final String ROOT = ShatteredPixelDungeon.class.getPackage().getName() + ".";

	//the boss rush and the workshop have no route to remember
	private static boolean ownRun(){
		return Rush.in() || Workshop.in() || com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.in();
	}

	//--- taking note ---

	//Hero.checkVisibleMobs: someone in sight
	public static void saw( Mob mob ){
		if (mob.alignment == Char.Alignment.NEUTRAL && AllyMark.isCharacter(mob) && !ownRun() && !com.shatteredpixel.shatteredpixeldungeon.fork.farewell.Farewell.in()){
			note(MET, RouteMap.here(), mob.getClass().getName());
		}
	}

	//Hero.checkVisibleMobs: a place in sight
	public static void saw( Notes.Landmark place ){
		if (place == Notes.Landmark.ALCHEMY && !ownRun()) ForkQuests.set(POT + RouteMap.here(), 1);
	}

	//a pot on an alternate floor that shares its journal notes with a normal floor whose pot is already there
	public static boolean unnoted( Notes.Landmark place ){
		return place == Notes.Landmark.ALCHEMY && !ownRun() && !pot(RouteMap.here());
	}

	//ForkHooks.mobDied
	public static void mobDied( Mob mob ){
		if (mob.alignment == Char.Alignment.ENEMY && Char.hasProp(mob, Char.Property.BOSS)
				&& !(mob instanceof YogFist) && !ownRun()){
			note(SLAIN, RouteMap.here(), mob.getClass().getName());
		}
	}

	private static void note( String what, int floor, String cls ){
		if (cls.startsWith(ROOT)) ForkQuests.set(what + floor + "_" + cls.substring(ROOT.length()), 1);
	}

	//--- looking it up ---

	public static ArrayList<Mob> people( int floor ){
		return noted(MET, floor);
	}

	public static ArrayList<Mob> beaten( int floor ){
		ArrayList<Mob> all = noted(SLAIN, floor);
		//the bosses that already had progress of their own, also in runs from before the map kept them
		Mob boss = boss(floor);
		if (boss != null && isBeaten(floor)){
			for (Mob m : all) if (m.getClass() == boss.getClass()) return all;
			all.add(0, boss);
		}
		return all;
	}

	//the boss of a floor the hero has been to and that is still alive, or null
	public static Mob left( int floor ){
		return RouteMap.visited(floor) && !isBeaten(floor) ? boss(floor) : null;
	}

	public static boolean pot( int floor ){
		return ForkQuests.get(POT + floor) > 0;
	}

	private static ArrayList<Mob> noted( String what, int floor ){
		ArrayList<Mob> all = new ArrayList<>();
		String start = what + floor + "_";
		for (String key : ForkQuests.keys(start)){
			Class<?> cls = Reflection.forName(ROOT + key.substring(start.length()));
			//a class that is gone in a newer version is just left out
			Object o = cls != null && Mob.class.isAssignableFrom(cls) ? Reflection.newInstance(cls) : null;
			if (o == null) continue;
			Zone zone = ForkZones.ofBranch(RouteMap.branch(floor));
			if (o instanceof ZoneQuestGiver && zone != null) ((ZoneQuestGiver) o).setZone(zone);
			//pets on show in the shop get their looks from the shop. Their tamer stands for all of them
			if (((Mob) o).spriteClass == null) continue;
			all.add((Mob) o);
		}
		return all;
	}

	//who guards a floor, or null
	public static Mob boss( int floor ){
		int d = RouteMap.depth(floor), b = RouteMap.branch(floor);
		Zone zone = ForkZones.ofBranch(b);
		if (zone != null){
			if (d != RouteMap.first(zone) + 1) return null;
			switch (zone){
				case CISTERNS:   return new EelMother();
				case QUARANTINE: return new PlagueDoctor();
				case COLD:       return new FrostGuardian();
				case VEIL:       return new ShadowLord();
				default:         return new MagmaColossus();
			}
		}
		if (d % 5 != 0) return null;
		if (ForkRegions.isRegionBranch(b)) return Region.of(ForkRegions.regionOf(b)).newBoss();
		if (b == TempleLevel.BRANCH) return RivalBoss.of(d);
		boolean echo = b == EchoLevel.BRANCH;
		if (b != 0 && !echo) return null;
		switch (d){
			case 5:  return echo ? new EchoGoo() : new Goo();
			case 10: return echo ? new EchoTengu() : new Tengu();
			case 15: return echo ? new EchoDM300() : new DM300();
			case 20: return echo ? new EchoKing() : new DwarfKing();
			case 25: return echo ? new EchoYog() : new YogDzewa();
			default: return null;
		}
	}

	private static boolean isBeaten( int floor ){
		int d = RouteMap.depth(floor), b = RouteMap.branch(floor);
		Zone zone = ForkZones.ofBranch(b);
		if (zone != null) return zone.bossBeaten();
		if (ForkRegions.isRegionBranch(b)) return RegionBoss.beaten(Region.of(ForkRegions.regionOf(b)));
		if (b == TempleLevel.BRANCH) return ForkQuests.get("rival_" + d) >= 2;
		if (b == EchoLevel.BRANCH) return ForkQuests.get("echo_" + d) >= 2;
		if (!ForkQuests.keys(SLAIN + floor + "_").isEmpty()) return true;
		//SPD's bosses seal their floor, so whoever has been further down has beaten them
		return b == 0 && d % 5 == 0 && (RouteMap.visited(d + 1)
				|| RouteMap.visited(RouteMap.code(d + 1, ForkRegions.branchOf(d / 5))));
	}

	//what the hero left half done on a floor: quests and keys, by name
	public static ArrayList<String> unfinished( int floor ){
		return unfinished(floor, QuestLog.all());
	}

	//the same for many floors at once: the quests are only worked out once
	public static ArrayList<String> unfinished( int floor, ArrayList<QuestNote> quests ){
		ArrayList<String> all = new ArrayList<>();
		if (!RouteMap.visited(floor)) return all;
		int d = RouteMap.depth(floor), b = RouteMap.branch(floor);
		for (QuestNote quest : QuestLog.at(floor, quests)) all.add(quest.title);
		String rift = com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RiftMarks.waitingOn(floor);
		if (rift != null) all.add(rift);
		for (Notes.KeyRecord key : Notes.getRecords(Notes.KeyRecord.class)){
			if (key.isFor(d, b)) all.add(Messages.titleCase(key.title()));
		}
		return all;
	}

	//the journal only keeps the depth of a quest: those of an alternate path belong to it,
	//and the others to the path where the hero has been
	public static int floorOf( String quest ){
		int d = ForkQuests.get("log_" + quest);
		if (d >= 1000) return d;
		for (Zone z : Zone.values()){
			if (quest.equals(z.id) || quest.equals(ZoneQuestGiver.key(z))) return RouteMap.code(d, z.branch);
		}
		if (!RouteMap.visited(d)){
			for (Zone z : Zone.values()) if (RouteMap.visited(RouteMap.code(d, z.branch))) return RouteMap.code(d, z.branch);
			for (int k = 1; k <= ForkRegions.REGIONS; k++){
				int region = RouteMap.code(d, ForkRegions.branchOf(k));
				if (RouteMap.visited(region)) return region;
			}
		}
		return d;
	}

	//--- runs from before ---

	//RouteMap.onSwitch, while the floor is loading: reads each saved floor once, without building it
	static void workOut( Level level ){
		if (ForkQuests.get(SCANNED) > 0) return;
		ForkQuests.set(SCANNED, 1);
		int here = RouteMap.here();
		for (int floor : Dungeon.generatedLevels){
			int d = RouteMap.depth(floor), b = RouteMap.branch(floor);
			//the alternate floors share their notes with the normal ones
			if (Notes.contains(Notes.Landmark.ALCHEMY, ForkRegions.noteDepth(d, b))
					&& (b == 0 || ForkRegions.noteDepth(d, b) != d)) ForkQuests.set(POT + floor, 1);
			if (floor == here) continue;
			try {
				String file = GamesInProgress.depthFile(GamesInProgress.curSlot, d, b);
				if (!FileUtils.fileExists(file)) continue;
				Bundle saved = FileUtils.bundleFromFile(file).getBundle("level");
				boolean[] seen = saved.getBooleanArray("visited");
				for (Bundle mob : saved.getBundleArray("mobs")){
					int pos = mob.getInt("pos");
					if (pos < 0 || pos >= seen.length || !seen[pos]) continue;
					String name = mob.getString("__className");
					Class<?> cls = Reflection.forName(name);
					if (cls == null || !(NPC.class.isAssignableFrom(cls) || cls == LostAdventurer.class || cls == Rival.class)) continue;
					if (AllyMark.isCharacter((Char) Reflection.newInstance(cls))) note(MET, floor, name);
				}
			} catch (Exception e){
				//a floor that can't be read only misses its people on the map
				ShatteredPixelDungeon.reportException(e);
			}
		}
		for (Mob mob : level.mobs){
			if (mob.pos >= 0 && level.visited[mob.pos] && mob.alignment == Char.Alignment.NEUTRAL && AllyMark.isCharacter(mob)){
				note(MET, here, mob.getClass().getName());
			}
		}
	}
}
