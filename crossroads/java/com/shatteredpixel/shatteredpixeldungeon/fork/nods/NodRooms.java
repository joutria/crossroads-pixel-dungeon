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

package com.shatteredpixel.shatteredpixeldungeon.fork.nods;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorEvents;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Living;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasControl;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasVent;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Where each challenge of Nods is put when a floor is made, and what keeps them going. */
class NodRooms {

	//------------------------------------------------------------------
	// helpers

	//adds somebody to a floor that is still being made
	private static <T extends Mob> T put( Level level, T mob, int cell ){
		mob.pos = cell;
		level.mobs.add(mob);
		return mob;
	}

	private static int free( Level level, int minDist ){
		return QuestNPC.freeCell(level, level.entrance(), minDist);
	}

	private static boolean stand( Level level, Mob mob, int minDist ){
		int cell = free(level, minDist);
		if (cell < 0) return false;
		put(level, mob, cell);
		return true;
	}

	//a free cell of the current floor, so many steps from another; -1 if there is none
	static int around( int from, int min, int max ){
		PathFinder.buildDistanceMap(from, Dungeon.level.passable, max);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < PathFinder.distance.length; c++){
			int d = PathFinder.distance[c];
			if (d == Integer.MAX_VALUE || d < min || !Dungeon.level.passable[c] || Actor.findChar(c) != null
					|| QuestNPC.onTransition(Dungeon.level, c) || Dungeon.level.map[c] == Terrain.DOOR) continue;
			cells.add(c);
		}
		return cells.isEmpty() ? min > 1 ? around(from, 1, max) : -1 : Random.element(cells);
	}

	static boolean appear( Mob mob, int cell ){
		if (cell < 0) return false;
		mob.pos = cell;
		GameScene.add(mob, 1f);
		Dungeon.level.occupyCell(mob);
		if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 6);
		return true;
	}

	//one of the floor's own enemies comes out here, already awake
	static void release( int cell, String line ){
		Mob mob = Dungeon.level.createMob();
		int c = Actor.findChar(cell) == null ? cell : QuestNPC.freeNeighbour(Dungeon.level, cell);
		if (!appear(mob, c)) return;
		mob.beckon(Dungeon.hero.pos);
		GLog.w(Messages.get(Nods.class, line));
	}

	static void remove( Mob mob ){
		mob.destroy();
		if (mob.sprite != null) mob.sprite.killAndErase();
	}

	//the bonfire: the floor fills up again, with nothing to gain from it
	static void repopulate(){
		Level level = Dungeon.level;
		for (int n = level.mobLimit() - level.mobCount(); n > 0; n--){
			Mob mob = level.createMob();
			int cell = level.randomRespawnCell(mob);
			if (cell < 0 || level.distance(cell, Dungeon.hero.pos) < 6 || !appear(mob, cell)) continue;
			Buff.affect(mob, FloorEvents.Brood.class);
			mob.state = mob.WANDERING;
		}
	}

	//------------------------------------------------------------------
	// every new floor

	static void everyFloor( Level level ){
		//a machine by every shop once the cola is in this run
		if (Nods.Nod.COLA.state() > Nods.OUT && Nods.Nod.COLA.target() <= ForkRegions.displayDepth() && shop(level)){
			int cell = free(level, 3);
			if (cell >= 0) put(level, new NodProps.ColaMachine(), cell);
		}
		//a bonfire in each region after the first
		if (Nods.Nod.FLASK.state() == Nods.WON && Living.floorInRegion() == 2) stand(level, new NodProps.Bonfire(), 6);
		//a dragon pig in each region until the egg turns up
		if (Nods.Nod.EMERALD.open() && Living.region() >= Nods.Nod.EMERALD.region
				&& ForkQuests.get("pig_region") != Living.region() + 1 && (Living.floorInRegion() >= 3 || Random.Int(3) == 0)){
			if (stand(level, new NodMobs.DragonPig(), 8)) ForkQuests.set("pig_region", Living.region() + 1);
		}
		//a race for the cacao, as long as this run is owed one: a new hourglass each region, and one for each race won
		if (NodRelics.Cacao.due() > 0 && ForkQuests.get("cacao_glass") != Living.region() + 1 && ForkRegions.displayDepth() > 1 && (Living.floorInRegion() >= 3 || Random.Int(2) == 0)){
			if (stand(level, new NodProps.Hourglass(), 4)) ForkQuests.set("cacao_glass", Living.region() + 1);
		}
	}

	private static boolean shop( Level level ){
		return level instanceof RegularLevel && ((RegularLevel) level).room(ShopRoom.class) != null;
	}

	//Nods.turn
	static void turn( Hero hero ){
		//leaving the floor of the seal starts its waves over
		int arena = ForkQuests.get("gfb_floor");
		if (arena != 0 && arena != NodRelics.Race.here() && arena > 0) ForkQuests.set("gfb_floor", -1);
	}

	//Nods.mobDied
	static void mobDied( Mob mob ){
		if (mob instanceof NodMobs.MazeGhost || ForkQuests.get("cake_floor") == 0) return;
		if (ForkQuests.get("cake_floor") == NodRelics.Race.here()) NodProps.GoatLady.failed();
	}

	//------------------------------------------------------------------
	// one challenge. False if the floor has no room for it

	static boolean place( Nods.Nod nod, Level level ){
		switch (nod){
			case MUSHROOM: return blocks(level);
			case CHICKEN:  return cracks(level);
			case ARROW:    return stand(level, new NodProps.RetiredGuard(), 5);
			case BOX:      return box(level);
			case CROWBAR:  return lab(level);
			case PIECE:    return piece(level);
			case PILL:     return maze(level);
			case PASS:     return suspects(level);
			case FLASK:    return bonfire(level);
			case CAKE:     return ForkQuests.get("cake_floor") == 0 && stand(level, new NodProps.GoatLady(), 5);
			case PICK:     return veins(level);
			case SHOUT:    return words(level);
			case WHIP:     return stand(level, new NodMobs.Vampire(), 8);
			case HAT:      return stand(level, new NodMobs.HatMage(), 8);
			case SWORD:    return stone(level);
			case BUSTER:   return stand(level, new NodMobs.ExSoldier(), 8);
			case GFB:      return stand(level, new NodProps.Seal(), 8);
			//these have no floor of their own: shops, barrels, pigs, the temple and the rivals
			default:       return false;
		}
	}

	private static boolean blocks( Level level ){
		ArrayList<Integer> cells = Dig.faces(level, 3);
		if (cells.size() < 3) return false;
		for (int i = 0; i < 3; i++) put(level, new NodProps.QuestionBlock(), cells.get(i)).holds = i;
		return true;
	}

	private static boolean cracks( Level level ){
		ArrayList<Integer> cells = Dig.faces(level, 1);
		if (cells.isEmpty()) return false;
		put(level, new NodProps.CrackedWall(), cells.get(0));
		return true;
	}

	private static boolean box( Level level ){
		Dig room = Dig.room(level, 5);
		if (room == null) return false;
		level.drop(new NodItems.CardboardBox(), room.at(room.doorU() < 2 ? 4 : 0, 4));
		put(level, new NodMobs.Watchman(), room.at(1, 2));
		put(level, new NodMobs.Watchman(), room.at(3, 3));
		return true;
	}

	private static boolean lab( Level level ){
		Dig room = Dig.room(level, 5);
		if (room == null) return false;
		for (int[] c : new int[][]{ {0, 0}, {4, 0}, {0, 4}, {4, 4} }){
			//never right behind the door
			if (c[1] > 0 || c[0] != room.doorU()) Level.set(room.at(c[0], c[1]), Terrain.STATUE_SP, level);
		}
		for (int[] c : new int[][]{ {1, 3}, {3, 3}, {2, 4} }) put(level, new NodMobs.LabBeast(), room.at(c[0], c[1]));
		Blob.seed(room.at(2, 2), 1, GasVent.class, level);
		GasControl.ensure(level);
		return true;
	}

	//two gaps in the row farthest from the door, and two loose blocks that can always be pushed into them
	private static final int[][][] LAYOUTS = { {{0, 4}, {1, 3}}, {{1, 4}, {1, 3}}, {{0, 2}, {1, 3}}, {{2, 4}, {1, 3}} };

	private static boolean piece( Level level ){
		Dig room = Dig.room(level, 5);
		if (room == null) return false;
		int[][] layout = Random.element(LAYOUTS);
		int[] gaps = { room.at(layout[0][0], 4), room.at(layout[0][1], 4) };
		for (int u = 0; u < 5; u++){
			int cell = room.at(u, 4);
			if (cell == gaps[0] || cell == gaps[1]) Level.set(cell, Terrain.EMPTY, level);
			else block(level, room, gaps, cell, true);
		}
		for (int u : layout[1]) block(level, room, gaps, room.at(u, 2), false);
		return true;
	}

	private static void block( Level level, Dig room, int[] gaps, int cell, boolean fixed ){
		NodProps.PieceBlock b = put(level, new NodProps.PieceBlock(), cell);
		b.fixed = fixed;
		b.home = fixed ? -1 : cell;
		b.gaps = gaps;
		b.room = room.bounds();
		b.frame = fixed ? NodProps.PIECE_FIXED : NodProps.PIECE;
	}

	private static boolean maze( Level level ){
		Dig room = Dig.room(level, 7);
		if (room == null) return false;
		for (int u = 1; u < 7; u += 2) for (int v = 1; v < 7; v += 2) Level.set(room.at(u, v), Terrain.WALL, level);
		level.buildFlagMaps();
		level.cleanWalls();
		for (int[] c : new int[][]{ {0, 0}, {6, 0}, {0, 6}, {6, 6} }) level.drop(new Dot(), room.at(c[0], c[1]));
		int i = 0;
		for (int[] c : new int[][]{ {2, 2}, {4, 2}, {2, 4}, {4, 4} }){
			NodMobs.MazeGhost g = put(level, new NodMobs.MazeGhost(), room.at(c[0], c[1]));
			g.colour = i++;
			g.room = room.bounds();
		}
		return true;
	}

	private static boolean suspects( Level level ){
		int first = free(level, 6);
		if (first < 0) return false;
		ArrayList<Integer> cells = new ArrayList<>();
		cells.add(first);
		int w = level.width();
		for (int d = 1; d <= 3 && cells.size() < 3; d++){
			for (int c = 0; c < level.length() && cells.size() < 3; c++){
				if (level.distance(first, c) != d || !level.insideMap(c) || !level.passable[c] || level.avoid[c]) continue;
				boolean apart = true;
				for (int o : cells) apart &= level.distance(o, c) >= 2;
				if (apart && level.findMob(c) == null && level.heaps.get(c) == null && level.map[c] != Terrain.DOOR
						&& !QuestNPC.onTransition(level, c) && Placement.good(level, c)) cells.add(c);
			}
		}
		if (cells.size() < 3) return false;
		int[] about = new int[3];
		boolean[] blames = new boolean[3];
		int liar;
		do {
			liar = Random.Int(3);
			for (int i = 0; i < 3; i++){
				about[i] = (i + 1 + Random.Int(2)) % 3;
				blames[i] = i == liar || about[i] == liar;
			}
		} while (!NodProps.Suspect.solvable(about, blames));
		for (int i = 0; i < 3; i++){
			NodProps.Suspect s = put(level, new NodProps.Suspect(), cells.get(i));
			s.who = i;
			s.liar = liar;
			s.about = about[i];
			s.blames = blames[i];
		}
		return true;
	}

	private static boolean bonfire( Level level ){
		int cell = free(level, 8);
		if (cell < 0) return false;
		put(level, new NodProps.Bonfire(), cell);
		int by = QuestNPC.freeNeighbour(level, cell);
		put(level, new NodMobs.HollowKnight(), by < 0 ? free(level, 8) : by);
		return true;
	}

	private static boolean veins( Level level ){
		ArrayList<Integer> cells = Dig.faces(level, NodProps.Vein.NEEDED);
		if (cells.size() < NodProps.Vein.NEEDED) return false;
		for (int c : cells) put(level, new NodProps.Vein(), c);
		return true;
	}

	//three walls on three floors: reading one brings the next (WordWall)
	private static boolean words( Level level ){
		for (int cell : Dig.faces(level, 4)){
			int below = cell + level.width();
			if (level.findMob(below) != null) continue;
			put(level, new NodProps.WordWall(), cell);
			put(level, new NodMobs.Sleeper(), below);
			return true;
		}
		return false;
	}

	private static boolean stone( Level level ){
		Dig room = Dig.room(level, 5);
		if (room == null) return false;
		put(level, new NodProps.SwordStone(), room.at(2, 3));
		put(level, new NodMobs.StoneGuard(), room.at(1, 2));
		put(level, new NodMobs.StoneGuard(), room.at(3, 2));
		return true;
	}

	//------------------------------------------------------------------

	/** One in each corner of the maze. While it lasts, the ghosts are the ones who run. */
	public static class Dot extends Item {

		public static final float SCARE = 8f;

		{
			image = ForkItemSprites.NOD_DOT;
			unique = true;
			bones = false;
		}

		@Override
		public boolean doPickUp( Hero hero, int pos ){
			int left = -1; //this one is still in its heap
			for (Heap h : Dungeon.level.heaps.valueList()) if (h.peek() instanceof Dot) left++;
			ArrayList<Mob> ghosts = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs) if (m instanceof NodMobs.MazeGhost) ghosts.add(m);
			Sample.INSTANCE.play(Assets.Sounds.EAT, 1f, 1.5f);
			if (left <= 0){
				for (Mob m : ghosts){
					m.destroy();
					m.sprite.die();
				}
				//next to it, since the hero is about to empty this heap
				int by = QuestNPC.freeNeighbour(Dungeon.level, pos);
				Nods.win(Nods.Nod.PILL, by < 0 ? pos : by);
			} else {
				for (Mob m : ghosts) Buff.prolong(m, Terror.class, SCARE).object = hero.id();
				GLog.i(Messages.get(this, "left", left));
			}
			hero.spendAndNext(1f);
			return true;
		}

		@Override
		public boolean isUpgradable(){
			return false;
		}

		@Override
		public boolean isIdentified(){
			return true;
		}
	}

}
