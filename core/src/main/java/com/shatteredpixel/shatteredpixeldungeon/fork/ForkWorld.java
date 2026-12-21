package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.Chronicler;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.OathAltar;
import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.FallenEcho;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.Npc;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Hunter;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Prisoner;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WanderingAlchemist;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Salamander;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkPortal;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Bard;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Cartographer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Gambler;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RelicTrader;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Tamer;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;

/**
 * Where the fork's NPCs, oath altars, the Volcanic Rifts and the Echoes of the past
 * live in the dungeon, and how you travel in and out of the fork's side areas.
 * Side areas use branch 2 and 4-7 (zones, see ForkZones) and 3 (Echoes); SPD uses 0 and 1.
 */
public class ForkWorld {

	//Dungeon.newLevel: levels for the fork's branches
	public static Level branchLevel( int depth, int branch ){
		if (branch == EchoLevel.BRANCH) return new EchoLevel();
		Zone z = ForkZones.ofBranch(branch);
		if (z != null) return z.newLevel();
		return new DeadEndLevel();
	}

	//Level.activateTransition, before anything else: ways that are closed. True = stay put.
	public static boolean blocked( Hero hero, LevelTransition transition ){
		Zone z = ForkZones.current();
		//the way back from an alternate path's first floor caved in behind you
		if (z != null && Dungeon.depth == z.entryDepth() && ForkQuests.get(z.id + "_door") > 0
				&& hero.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.Amulet.class) == null
				&& (transition.type == LevelTransition.Type.REGULAR_ENTRANCE
					|| transition.type == LevelTransition.Type.BRANCH_ENTRANCE
					|| transition.type == LevelTransition.Type.SURFACE)){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(
					com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(ZoneGates.class, "no_way_back"));
			return true;
		}
		return false;
	}

	//Level.activateTransition: trips into and out of the fork's side areas
	public static boolean activate( Hero hero, LevelTransition transition ){
		if (Dungeon.branch == 0 && transition.destBranch >= 2){
			Zone z = ForkZones.ofBranch(transition.destBranch);
			if (z != null){
				//an alternate path: a one-way trip that replaces this region's next two floors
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
		if (Dungeon.branch == 0){
			Zone z = ForkZones.forRegion(Dungeon.depth);
			if (z != null && z.on()){
				//the normal stairs down from the floor with the way in: the alternate path closes
				if (transition.type == LevelTransition.Type.REGULAR_EXIT && Dungeon.depth == z.doorDepth){
					ZoneGates.seal(Dungeon.level, z);
				}
				//the boss floor's stairs up lead back into the alternate path you came through
				if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE && z.taken()
						&& Dungeon.depth == z.bossDepth() && z.entryDepth() + 1 == Dungeon.depth - 1){
					go(Dungeon.depth - 1, z.branch, -2);
					return true;
				}
			}
			return false;
		}
		if (Dungeon.branch >= 2){
			Zone z = ForkZones.current();
			boolean up = transition.type == LevelTransition.Type.REGULAR_ENTRANCE
					|| transition.type == LevelTransition.Type.BRANCH_ENTRANCE
					|| transition.type == LevelTransition.Type.SURFACE; //rooms on depth 1 make a surface exit
			//a zone's way back only opens on the ascent with the Amulet, or on dev menu trips (which have no way in)
			if (up && z != null && Dungeon.depth == z.entryDepth() && ForkQuests.get(z.id + "_door") > 0){
				go(ForkQuests.get(z.id + "_door"), 0, ForkQuests.get(z.id + "_lock"));
				return true;
			}
			boolean leaving = up && (Dungeon.branch == EchoLevel.BRANCH
					|| (z != null && Dungeon.depth == z.entryDepth()));
			if (leaving && ForkQuests.returnDepth > 0){
				go(ForkQuests.returnDepth, ForkQuests.returnBranch, ForkQuests.returnPos);
				return true;
			}
			if (z != null && transition.type == LevelTransition.Type.REGULAR_EXIT && z.isLastFloor()){
				//an alternate path comes out on the region's boss floor
				go(Dungeon.depth + 1, 0, -1);
				return true;
			}
		}
		return false;
	}

	//InterlevelScene.fall: which branch you land on when you fall to the next floor
	public static int fallBranch(){
		if (Dungeon.branch == 0){
			//falling off the floor with the way in counts as taking the normal path
			Zone z = ForkZones.forDepth(Dungeon.depth);
			if (z != null && z.on() && Dungeon.level != null) ZoneGates.seal(Dungeon.level, z);
			return 0;
		}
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
	//also runs on the alternate paths' floors (main == false), so the NPCs of the floors they replace still show up
	public static void decorate( Level level ){
		if (!(level instanceof RegularLevel) || Dungeon.bossLevel()) return;
		boolean main = Dungeon.branch == 0;
		if (!main && ForkZones.current() == null) return;
		int depth = Dungeon.depth;
		int entrance = level.entrance();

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

		if (ForkQuests.present(Npc.ASH)){
			for (int v = 1; v <= 3; v++){
				if (depth == ForkQuests.get("floor_ash_" + v)){
					SisterAsh a = new SisterAsh();
					a.visit = v;
					place(level, a, QuestNPC.freeCell(level, entrance, 6));
				}
			}
		}
		if (ForkQuests.present(Npc.HUNTER)){
			for (int v = 1; v <= 5; v++){
				if (depth == ForkQuests.get("floor_hunter_" + v)){
					Hunter h = new Hunter();
					h.visit = v;
					place(level, h, QuestNPC.freeCell(level, entrance, 6));
				}
			}
		}
		if (ForkQuests.present(Npc.PRISONER) && depth == ForkQuests.get("floor_prisoner")){
			Prisoner.place(level);
		}
		if (ForkQuests.present(Npc.ADVENTURER) && depth == ForkQuests.get("floor_adventurer")){
			LostAdventurer a = new LostAdventurer();
			a.HP = a.HT = 30 + 2*depth;
			//far from the stairs down, so the escort means something
			int cell = -1;
			for (int tries = 0; tries < 100; tries++){
				int c = QuestNPC.freeCell(level, level.exit(), 12);
				if (c >= 0){ cell = c; break; }
			}
			place(level, a, cell >= 0 ? cell : QuestNPC.freeCell(level, entrance, 4));
		}
		if (ForkQuests.present(Npc.ALCHEMIST) && depth == ForkQuests.get("floor_alchemist")){
			place(level, new WanderingAlchemist(), QuestNPC.freeCell(level, entrance, 5));
		}
		if (ForkQuests.present(Npc.CHRONICLER) && depth == ForkQuests.get("floor_chronicler")){
			place(level, new Chronicler(), QuestNPC.freeCell(level, entrance, 5));
		}
		if (ForkQuests.present(Npc.ECHO)){
			FallenEcho.placeIfBones(level);
		}

		//each region's alternate path: a locked way in on the region's second floor
		Zone zone = ForkZones.forDepth(depth);
		if (main && zone != null && zone.on() && ForkQuests.get(zone.id + "_door") == 0 && !zone.taken()){
			ZoneGates.place(level, zone, false);
		}

		//the newer NPCs
		if (ForkQuests.present(Npc.GAMBLER) && depth == ForkQuests.get("floor_gambler")){
			place(level, new Gambler(), QuestNPC.freeCell(level, entrance, 5));
		}
		if (ForkQuests.present(Npc.CARTOGRAPHER) && depth == ForkQuests.get("floor_cartographer")){
			place(level, new Cartographer(), QuestNPC.freeCell(level, entrance, 3));
		}
		if (ForkQuests.present(Npc.TAMER) && depth == ForkQuests.get("floor_tamer")){
			place(level, new Tamer(), QuestNPC.freeCell(level, entrance, 4));
		}
		if (ForkQuests.present(Npc.BARD) && depth == ForkQuests.get("floor_bard")){
			place(level, new Bard(), QuestNPC.freeCell(level, entrance, 4));
		}
		if (ForkQuests.present(Npc.RELIC_TRADER) && depth == ForkQuests.get("floor_relic_trader")){
			place(level, new RelicTrader(), QuestNPC.freeCell(level, entrance, 5));
		}

		//echo portals for the regions after the prison, once the Chronicler's quest is on
		if (main && ForkQuests.get("chronicler") >= 1 && depth > 10){
			int bossDepth = ((depth - 1) / 5 + 1) * 5;
			if (ForkQuests.get("echo_portal_" + bossDepth) == 0){
				openEchoPortal(level, QuestNPC.freeCell(level, entrance, 6), bossDepth, false);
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

	private static void place( Level level, Mob npc, int cell ){
		if (cell < 0) return;
		npc.pos = cell;
		level.mobs.add(npc);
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
