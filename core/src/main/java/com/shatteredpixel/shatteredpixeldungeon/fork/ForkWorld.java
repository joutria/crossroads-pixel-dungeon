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

	//Level.activateTransition: trips into and out of the fork's side areas
	public static boolean activate( Hero hero, LevelTransition transition ){
		if (Dungeon.branch == 0 && transition.destBranch >= 2){
			ForkQuests.returnDepth = Dungeon.depth;
			ForkQuests.returnBranch = 0;
			ForkQuests.returnPos = transition.cell();
			Zone z = ForkZones.ofBranch(transition.destBranch);
			if (z != null && ForkQuests.get(z.id) == 0){
				ForkQuests.set(z.id, 1);
				ForkQuests.log(z.id, Dungeon.depth);
			}
			go(transition.destDepth, transition.destBranch, -1);
			return true;
		}
		if (Dungeon.branch >= 2){
			Zone z = ForkZones.current();
			boolean up = transition.type == LevelTransition.Type.REGULAR_ENTRANCE
					|| transition.type == LevelTransition.Type.BRANCH_ENTRANCE
					|| transition.type == LevelTransition.Type.SURFACE; //rooms on depth 1 make a surface exit
			boolean leaving = up
					&& (Dungeon.branch == EchoLevel.BRANCH || (z != null && Dungeon.depth == z.entryDepth()));
			if (leaving && ForkQuests.returnDepth > 0){
				go(ForkQuests.returnDepth, ForkQuests.returnBranch, ForkQuests.returnPos);
				return true;
			}
			if (z != null && transition.type == LevelTransition.Type.REGULAR_EXIT && z.isLastFloor()){
				//a zone comes out one floor below where you went in
				go(Dungeon.depth, 0, -1);
				return true;
			}
		}
		return false;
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
	public static void decorate( Level level ){
		if (!(level instanceof RegularLevel) || Dungeon.branch != 0 || Dungeon.bossLevel()) return;
		int depth = Dungeon.depth;
		int entrance = level.entrance();

		if (Oaths.on() && depth % 5 == 1){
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

		//each region's zone opens from one of its floors (avoiding the floor with the blacksmith's or vault's way down, unless it is the last chance)
		Zone zone = ForkZones.forDepth(depth);
		if (zone != null && zone.on() && zone.entryDepth() == 0 && depth >= ForkQuests.get("floor_" + zone.id)
				&& (depth >= zone.maxDepth || !hasBranchExit(level))){
			int cell = crackCell(level);
			//last chance in the region: any free cell will do
			if (cell < 0 && depth >= zone.maxDepth) cell = QuestNPC.freeCell(level, level.entrance(), 4);
			if (cell >= 0){
				openZone(level, zone, cell, false);
			}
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
		if (ForkQuests.get("chronicler") >= 1 && depth > 10){
			int bossDepth = ((depth - 1) / 5 + 1) * 5;
			if (ForkQuests.get("echo_portal_" + bossDepth) == 0){
				openEchoPortal(level, QuestNPC.freeCell(level, entrance, 6), bossDepth, false);
			}
		}

		//salamanders on the normal path through the caves
		if (ForkSettings.on(ForkSettings.Feature.ZONE_ENEMIES) && depth >= 11 && depth <= 14 && Random.Int(2) == 0){
			int cell = QuestNPC.freeCell(level, entrance, 8);
			if (cell >= 0){
				Salamander s = new Salamander();
				s.pos = cell;
				level.mobs.add(s);
			}
		}
	}

	//puts a zone's entrance on a cell of the level
	public static void openZone( Level level, Zone zone, int cell, boolean live ){
		ForkQuests.set(zone.id + "_depth", Dungeon.depth);
		if (level.map[cell] != Terrain.EMPTY_SP){
			Level.set(cell, Terrain.EMPTY_SP, level);
		}
		level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.BRANCH_EXIT,
				Dungeon.depth, zone.branch, LevelTransition.Type.BRANCH_ENTRANCE));
		ForkZones.markEntrance(zone, cell, level);
		if (live){
			GameScene.updateMap(cell);
			GameScene.add(level.blobs.get(zone.portal));
		}
	}

	//level.getTransition(type) falls back to the entrance, so look for the type itself
	private static boolean hasBranchExit( Level level ){
		for (LevelTransition t : level.transitions){
			if (t.type == LevelTransition.Type.BRANCH_EXIT) return true;
		}
		return false;
	}

	private static void place( Level level, Mob npc, int cell ){
		if (cell < 0) return;
		npc.pos = cell;
		level.mobs.add(npc);
	}

	//a floor cell next to a wall, for the hot crack
	private static int crackCell( Level level ){
		for (int tries = 0; tries < 500; tries++){
			int c = QuestNPC.freeCell(level, level.entrance(), 6);
			if (c < 0 || level.map[c] != Terrain.EMPTY) continue;
			if (level.distance(c, level.exit()) < 4) continue;
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS4){
				if (level.map[c + n] == Terrain.WALL){
					return c;
				}
			}
		}
		return -1;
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
