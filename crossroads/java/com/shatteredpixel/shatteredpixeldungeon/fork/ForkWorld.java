package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.Chronicler;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalArena;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalBoss;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.RushLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.Temple;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.OathAltar;
import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.FallenEcho;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.Npc;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Hunter;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Prisoner;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.PetShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Salamander;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkPortal;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneQuestGiver;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.AltStairsTile;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.farewell.Farewell;
import com.shatteredpixel.shatteredpixeldungeon.fork.farewell.FarewellLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.TutorialLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

/**
 * Where the fork's NPCs, oath altars, the Volcanic Rifts and the Echoes of the past
 * live in the dungeon, and how you travel in and out of the fork's side areas.
 * Side areas use branch 2 and 4-7 (zones, see ForkZones), 3 (Echoes), 8 (the temple and the rivals), 9 (the boss
 * rush, a run of its own) 21 (the tutorial, another), 22 (the farewell before floor 1) and 23 (Santa's workshop, one more
 * run of its own); SPD uses 0 and 1.
 */
public class ForkWorld {

	//Dungeon.newLevel: levels for the fork's branches
	public static Level branchLevel( int depth, int branch ){
		if (branch == EchoLevel.BRANCH) return new EchoLevel();
		if (branch == TempleLevel.BRANCH) return depth % 5 == 0 ? new RivalArena() : new TempleLevel();
		if (branch == Rush.BRANCH) return new RushLevel();
		if (branch == Workshop.BRANCH) return Workshop.newLevel(depth);
		if (branch == com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.BRANCH) return com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.newLevel(depth);
		if (branch == Tutorial.BRANCH) return new TutorialLevel();
		if (branch == Farewell.BRANCH) return new FarewellLevel();
		if (Abyss.is(branch)) return new AbyssLevel(); //no bottom
		Level region = ForkRegions.newLevel(depth, branch); //the new regions on the way down
		if (region != null) return region;
		Zone z = ForkZones.ofBranch(branch);
		if (z != null) return z.newLevel();
		return new DeadEndLevel();
	}

	//Hero.actTransition: tinted stairs back up to an alternate path only work once you've been in it.
	//The hero must get the turn back, so this can't be part of activate, where true means "on the way"
	public static boolean closed( LevelTransition transition ){
		if (Rush.shut(transition) || Workshop.stairs(transition) || com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.stairs(transition) || Tutorial.stairs(transition) || Farewell.shut(transition)) return true;
		if (Dungeon.branch != 0 || transition.destBranch < 2 || transition.type != LevelTransition.Type.BRANCH_ENTRANCE) return false;
		if (ForkRegions.isRegionBranch(transition.destBranch) || Abyss.is(transition.destBranch)) return false;
		Zone z = ForkZones.ofBranch(transition.destBranch);
		if (z == null || z.taken()) return false;
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(
				com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(ZoneGates.class, "link_blocked",
						ForkRegions.displayDepth(ForkQuests.get(z.id + "_door"), 0)) + " " + ZoneGates.hint(z));
		return true;
	}

	//Level.activateTransition: trips into and out of the fork's side areas
	public static boolean activate( Hero hero, LevelTransition transition ){
		if (Tutorial.in() || Farewell.in()) return false; //plain stairs, to its second floor and to floor 1
		//the new regions are part of the way down: their stairs work like SPD's own
		if (ForkRegions.isRegionBranch(transition.destBranch) || ForkRegions.inRegion()) return false;
		if (Abyss.is(transition.destBranch) || Abyss.in()) return false; //and so do the Abyss's
		//the temple and the rivals' dens open from either path
		if (transition.destBranch == TempleLevel.BRANCH && Dungeon.branch != TempleLevel.BRANCH){
			ForkQuests.returnDepth = Dungeon.depth;
			ForkQuests.returnBranch = Dungeon.branch;
			ForkQuests.returnPos = transition.cell();
			go(transition.destDepth, transition.destBranch, -1);
			return true;
		}
		if (Dungeon.branch == 0 && transition.destBranch >= 2){
			Zone z = ForkZones.ofBranch(transition.destBranch);
			//tinted stairs back up to the alternate path. SPD's own ascent: you arrive by the stairs you came down
			if (z != null && transition.type == LevelTransition.Type.BRANCH_ENTRANCE) return false;
			if (z != null){
				//an alternate path: its two floors run alongside this region's next two
				if (ForkQuests.get(z.id) == 0){
					ForkQuests.set(z.id, 1);
					ForkQuests.log(z.id, Dungeon.depth);
				}
				go(transition.destDepth, transition.destBranch, -1);
				return true;
			}
			ForkQuests.returnDepth = Dungeon.depth;
			ForkQuests.returnBranch = 0;
			ForkQuests.returnPos = transition.cell();
			go(transition.destDepth, transition.destBranch, -1);
			return true;
		}
		if (Dungeon.branch >= 2){
			Zone z = ForkZones.current();
			boolean up = transition.type == LevelTransition.Type.REGULAR_ENTRANCE
					|| transition.type == LevelTransition.Type.BRANCH_ENTRANCE
					|| transition.type == LevelTransition.Type.SURFACE; //rooms on depth 1 make a surface exit
			//the plain stairs down on an alternate path's floor lead to the next floor of the normal path
			//(SPD's own descent: you arrive by the tinted stairs back up)
			if (z != null && transition.type == LevelTransition.Type.BRANCH_EXIT && transition.destBranch == 0){
				return false;
			}
			//an alternate path's stairs up lead back to its way in (dev menu trips have none, so they use the return spot)
			if (up && z != null && Dungeon.depth == z.entryDepth() && ForkQuests.get(z.id + "_door") > 0){
				go(ForkQuests.get(z.id + "_door"), 0, ForkQuests.get(z.id + "_lock"));
				return true;
			}
			boolean leaving = up && (Dungeon.branch == EchoLevel.BRANCH || Dungeon.branch == TempleLevel.BRANCH
					|| (z != null && Dungeon.depth == z.entryDepth()));
			if (leaving && ForkQuests.returnDepth > 0){
				go(ForkQuests.returnDepth, ForkQuests.returnBranch, ForkQuests.returnPos);
				return true;
			}
			if (z != null && transition.type == LevelTransition.Type.REGULAR_EXIT && z.isLastFloor()){
				//an alternate path comes out on the region's boss floor, by its tinted stairs back up
				com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.pathFinished();
				go(Dungeon.depth + 1, 0, -3);
				return true;
			}
		}
		return false;
	}

	//InterlevelScene.fall: which branch you land on when you fall to the next floor
	public static int fallBranch(){
		//the temple's pits lead to the floor below the one it was entered from
		if (Dungeon.branch == TempleLevel.BRANCH) return ForkRegions.isRegionBranch(ForkQuests.returnBranch) ? ForkQuests.returnBranch : 0;
		Zone z = ForkZones.current();
		//falling off an alternate path's last floor lands you on the boss floor
		if (z != null && z.isLastFloor()) return 0;
		return Dungeon.branch;
	}

	//straight into a side area's first floor (used by the dev menu)
	public static void enter( int depth, int branch ){
		go(depth, branch, -1);
	}

	private static void go( int depth, int branch, int pos ){
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = branch;
		InterlevelScene.returnPos = pos;
		Game.switchScene(InterlevelScene.class);
	}

	//ForkFloor.decorate, for new main-path floors: NPCs, altars, the crack and echo portals
	//also runs on the alternate paths' floors (main == false), where only the zone's own quest giver goes
	public static void decorate( Level level ){
		if (!(level instanceof RegularLevel) || Dungeon.bossLevel()) return;
		boolean main = Dungeon.branch == 0;
		int depth = Dungeon.depth;
		int entrance = level.entrance();
		Temple.place(level);
		RivalBoss.place(level);
		if (!main){
			Zone z = ForkZones.current();
			if (z != null && depth == z.entryDepth() && ForkQuests.get(ZoneQuestGiver.key(z)) == 0
					&& ForkSettings.on(ForkSettings.Feature.QUESTS)){
				ZoneQuestGiver g = new ZoneQuestGiver();
				g.setZone(z);
				place(level, g, QuestNPC.freeCell(level, entrance, 3));
			}
			return;
		}

		if (main && Oaths.on() && depth % 5 == 1){
			int cell = QuestNPC.freeCell(level, -1, 0);
			for (int tries = 0; tries < 300; tries++){
				int c = QuestNPC.freeCell(level, -1, 0);
				if (c >= 0 && level.distance(c, entrance) >= 2 && level.distance(c, entrance) <= 4){
					cell = c;
					break;
				}
			}
			place(level, new OathAltar(), cell);
		}

		seenBefore();
		late = 0;
		if (ForkQuests.present(Npc.ASH)){
			for (int v = 1; v <= 3; v++){
				if (due("floor_ash_" + v, v < 3, null)){
					SisterAsh a = new SisterAsh();
					a.visit = v;
					placed("floor_ash_" + v, place(level, a, QuestNPC.freeCell(level, entrance, 6)));
				}
			}
		}
		if (ForkQuests.present(Npc.HUNTER)){
			for (int v = 1; v <= 5; v++){
				if (due("floor_hunter_" + v, true, null)){
					Hunter h = new Hunter();
					h.visit = v;
					placed("floor_hunter_" + v, place(level, h, QuestNPC.freeCell(level, entrance, 6)));
				}
			}
		}
		if (ForkQuests.present(Npc.PRISONER) && due("floor_prisoner", false, "prisoner")){
			placed("floor_prisoner", Prisoner.place(level));
		}
		if (ForkQuests.present(Npc.ADVENTURER) && due("floor_adventurer", false, "adventurer")){
			LostAdventurer a = new LostAdventurer();
			a.HP = a.HT = 30 + 2*depth;
			//far from the stairs down, so the escort means something
			int cell = QuestNPC.freeCell(level, level.exit(), 12);
			placed("floor_adventurer", place(level, a, cell >= 0 ? cell : QuestNPC.freeCell(level, entrance, 4)));
		}
		if (ForkQuests.present(Npc.ECHO)){
			FallenEcho.placeIfBones(level);
		}
		//each region's alternate path: a locked way in on the region's second floor
		Zone zone = ForkZones.forDepth(depth);
		if (main && zone != null && zone.on() && ForkQuests.get(zone.id + "_door") == 0){
			ZoneGates.place(level, zone, false);
		}

		//the Tamer stands in her own room, if the floor has one
		if (PetShopRoom.onLevel(level)) placed("floor_tamer", true);
		//everybody else just stands somewhere on their floor
		for (Npc n : Npc.values()){
			if (n.cls != null && ForkQuests.present(n) && due("floor_" + n.id, false, n.id)){
				placed("floor_" + n.id, place(level, Reflection.newInstance(n.cls), QuestNPC.freeCell(level, entrance, n.distance)));
			}
		}

		//echo portals for the regions after the prison, once the Chronicler's quest is on;
		//any region passed without one opens its portal here, or the five shards could never be found
		if (main && ForkQuests.get("chronicler") >= 1 && depth > 10){
			for (int bossDepth = 15; bossDepth <= bossOf(depth); bossDepth += 5){
				if (ForkQuests.get("echo_portal_" + bossDepth) == 0){
					openEchoPortal(level, QuestNPC.freeCell(level, entrance, 6), bossDepth, false);
				}
			}
		}

		//salamanders on the normal path through the caves
		if (main && ForkSettings.on(ForkSettings.Feature.ZONE_ENEMIES) && depth >= 11 && depth <= 14 && Random.Int(2) == 0){
			int cell = QuestNPC.freeCell(level, entrance, 8);
			if (cell >= 0){
				Salamander s = new Salamander();
				s.pos = cell;
				level.mobs.add(s);
			}
		}
	}

	//floors on the way down that are not SPD's own
	public static boolean onDescent(){
		return ForkRegions.inRegion() || Abyss.in();
	}

	//Every way down has its own way back up, and the alternate path's stairs look a bit different
	//(tinted towards the zone's colour, with its particles on the alternate floors):
	// - an alternate floor's own stairs: tinted, with particles;
	// - the first alternate floor also has plain stairs down to the next normal floor, and that
	//   normal floor gets tinted stairs back up to it;
	// - the boss floor gets tinted stairs back up to the last alternate floor.
	//Runs on every new floor (ForkFloor) and on every floor loaded from a save (Dungeon.loadLevel),
	//so floors generated before this existed get these stairs too. It only adds what is missing.
	public static void retrofit( Level level ){
		if (level == null) return;
		Abyss.openStairs(level);
		retrofitStairs(level);
		//after the stairs, so the room never takes their place
		com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasControl.ensure(level);
	}

	private static void retrofitStairs( Level level ){
		if (Dungeon.branch == 0){
			Zone z = ForkZones.forRegion(Dungeon.depth);
			if (z == null || !z.on()) return;
			//Tengu's floor is redrawn during the fight: its stairs back up appear once he's beaten
			if (level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel
					&& ((com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel) level).state()
					!= com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel.State.WON) return;
			int door = ForkQuests.get(z.id + "_door");
			if (door <= 0) return;
			if (Dungeon.depth == door + 2){
				linkUp(level, z, door + 1, LevelTransition.Type.BRANCH_EXIT);
			} else if (Dungeon.depth == door + 3){
				linkUp(level, z, door + 2, LevelTransition.Type.REGULAR_EXIT);
			}
			return;
		}
		Zone z = ForkZones.current();
		if (z == null) return;
		for (LevelTransition t : level.transitions){
			if (t.type == LevelTransition.Type.REGULAR_ENTRANCE || t.type == LevelTransition.Type.REGULAR_EXIT){
				com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob b = level.blobs.get(z.portal);
				if (b == null || b.cur == null || b.cur[t.cell()] == 0) ForkZones.markEntrance(z, t.cell(), level);
				tint(level, z, t.cell());
			}
		}
		if (Dungeon.depth != z.entryDepth() || z.isLastFloorDepth(Dungeon.depth)) return;
		for (LevelTransition t : level.transitions){
			if (t.type == LevelTransition.Type.BRANCH_EXIT && t.destBranch == 0){
				t.destType = LevelTransition.Type.BRANCH_ENTRANCE; //saves from before: arrive by the way back up
				return;
			}
		}
		int cell = stairsCell(level, level.entrance(), 8, level.exit());
		if (cell < 0) return;
		Level.set(cell, Terrain.EXIT, level);
		level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.BRANCH_EXIT,
				Dungeon.depth + 1, 0, LevelTransition.Type.BRANCH_ENTRANCE));
	}

	//tinted stairs on a normal floor, back up to the alternate floor you came down from
	private static void linkUp( Level level, Zone z, int destDepth, LevelTransition.Type destType ){
		for (LevelTransition t : level.transitions){
			if (t.type == LevelTransition.Type.BRANCH_ENTRANCE && t.destBranch == z.branch){
				//a boss fight can redraw the floor: put the stairs back if they were drawn over
				if (level.map[t.cell()] != Terrain.ENTRANCE) Level.set(t.cell(), Terrain.ENTRANCE, level);
				tint(level, z, t.cell());
				return;
			}
		}
		int cell = stairsCell(level, level.entrance(), 2, -1);
		if (cell < 0) return;
		Level.set(cell, Terrain.ENTRANCE, level);
		level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.BRANCH_ENTRANCE,
				destDepth, z.branch, destType));
		tint(level, z, cell);
	}

	private static void tint( Level level, Zone z, int cell ){
		for (com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap c : level.customTiles){
			if (c instanceof AltStairsTile && c.tileX + c.tileY * level.width() == cell) return;
		}
		AltStairsTile tile = AltStairsTile.add(level, z, cell);
		//added while the floor is on screen (Tengu's floor after the fight): draw it now
		if (tile != null && Dungeon.level == level
				&& com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.scene()
				instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene){
			com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(tile, false);
			com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateMap(cell);
		}
	}

	//Dungeon.switchLevel, position -3: the tinted stairs back up to the alternate path, if this floor has them
	public static int linkCell( Level level ){
		for (LevelTransition t : level.transitions){
			if (t.type == LevelTransition.Type.BRANCH_ENTRANCE && ForkZones.ofBranch(t.destBranch) != null
					&& Dungeon.branch == 0) return t.cell();
		}
		return -1;
	}

	//InterlevelScene: allies come along between the alternate paths and the normal path
	public static boolean zoneTrip( LevelTransition t ){
		return t != null && (ForkZones.ofBranch(t.destBranch) != null || ForkZones.ofBranch(Dungeon.branch) != null);
	}

	//a roomy, plain floor cell at least minDist from one cell (and from another, if given),
	//as close to the first one as possible
	public static int stairsCell( Level level, int from, int minDist, int awayFrom ){
		int best = -1, bestDist = Integer.MAX_VALUE;
		for (int strict = 2; strict >= 0 && best < 0; strict--){
			for (int c = 0; c < level.length(); c++){
				int t = level.map[c];
				if (t != Terrain.EMPTY && t != Terrain.EMPTY_DECO && t != Terrain.EMPTY_SP && t != Terrain.GRASS) continue;
				if (!level.insideMap(c) || level.findMob(c) != null || level.heaps.get(c) != null) continue;
				if (level.traps.get(c) != null || level.plants.get(c) != null || QuestNPC.onTransition(level, c)) continue;
				int d = level.distance(c, from);
				if (d < minDist - (2 - strict)) continue;
				if (awayFrom >= 0 && level.distance(c, awayFrom) < 3 + strict) continue;
				int open = 0;
				for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) if (level.passable[c + n]) open++;
				if (open < 4 + 2*strict) continue;
				//not on a custom-drawn part of a boss arena, unless the whole floor is drawn that way (the Dwarf King's)
				boolean custom = false;
				if (strict > 0) for (com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap ct : level.customTiles){
					int x = c % level.width(), y = c / level.width();
					if (x >= ct.tileX && x < ct.tileX + ct.tileW && y >= ct.tileY && y < ct.tileY + ct.tileH){
						custom = true;
						break;
					}
				}
				if (custom) continue;
				if (d < bestDist){
					best = c;
					bestDist = d;
				}
			}
		}
		return best;
	}

	private static boolean place( Level level, Mob npc, int cell ){
		if (cell < 0) return false;
		npc.pos = cell;
		level.mobs.add(npc);
		return true;
	}

	//boss floor of the region a floor belongs to
	public static int bossOf( int depth ){
		return ((depth - 1) / 5 + 1) * 5;
	}

	//how many characters this floor got because their own floor was missed
	private static int late = 0;

	//is this character's floor here? If you went past it without them ever appearing (an alternate path
	//around it, a run saved before they existed, no room for them), they wait on the next new floor,
	//one per floor. Those who come back in every region only catch up inside theirs.
	private static boolean due( String floorKey, boolean sameRegion, String quest ){
		int floor = ForkQuests.get(floorKey);
		if (floor <= 0 || ForkQuests.get("placed_" + floorKey) > 0) return false;
		if (quest != null && ForkQuests.get("log_" + quest) > 0) return false; //already met
		if (Dungeon.depth == floor) return true;
		if (Dungeon.depth < floor || late > 0) return false;
		if (sameRegion && bossOf(Dungeon.depth) != bossOf(floor)) return false;
		late++;
		return true;
	}

	private static void placed( String floorKey, boolean done ){
		if (done) ForkQuests.set("placed_" + floorKey, 1);
	}

	//runs from before "placed" was noted down: the regulars were already on the floors made so far
	private static void seenBefore(){
		if (ForkQuests.get("placed_known") > 0) return;
		ForkQuests.set("placed_known", 1);
		for (String key : new String[]{ "floor_ash_1", "floor_ash_2", "floor_ash_3", "floor_hunter_1",
				"floor_hunter_2", "floor_hunter_3", "floor_hunter_4", "floor_hunter_5" }){
			int floor = ForkQuests.get(key);
			if (floor != Dungeon.depth && Dungeon.levelHasBeenGenerated(floor, 0)) placed(key, true);
		}
	}

	//a shadowy portal into the echo of the region whose boss lives at bossDepth
	public static void openEchoPortal( Level level, int cell, int bossDepth, boolean live ){
		if (cell < 0) return;
		ForkQuests.set("echo_portal_" + bossDepth, 1);
		ForkQuests.set("echo_" + bossDepth, Math.max(1, ForkQuests.get("echo_" + bossDepth)));
		ForkQuests.log("echo_" + bossDepth, Dungeon.depth);
		if (level.map[cell] == Terrain.EMPTY || level.map[cell] == Terrain.GRASS || level.map[cell] == Terrain.EMBERS){
			Level.set(cell, Terrain.EMPTY_SP, level);
		}
		level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.BRANCH_EXIT,
				bossDepth, EchoLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE));
		Blob portal = Blob.seed(cell, 1, ForkPortal.Echo.class, level);
		if (live){
			GameScene.updateMap(cell);
			GameScene.add(portal);
		}
	}
}
