package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.CapturedShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Where the fork may put characters that never move: somewhere the hero can walk to from the stairs
 * without a key or a secret door, and never in a spot that closes off part of the floor.
 * Floors saved before this rule are put right when the hero enters them.
 */
public class Placement {

	//the last floor looked at, so a run of tries only floods the map once
	private static int[] seenMap;
	private static int seenHash;
	private static boolean[] seenReach;

	private static boolean walkable( Level level, int cell ){
		return (level.passable[cell] || level.avoid[cell]) && !level.pit[cell];
	}

	//cells the hero can walk to from the stairs up, without keys, secret doors or fire
	public static synchronized boolean[] reachable( Level level ){
		int hash = Arrays.hashCode(level.map);
		if (seenMap == level.map && seenHash == hash) return seenReach;
		boolean[] reach = new boolean[level.length()];
		if (!level.transitions.isEmpty()){
			ArrayDeque<Integer> queue = new ArrayDeque<>();
			int start = level.getTransition(null).cell();
			reach[start] = true;
			queue.add(start);
			while (!queue.isEmpty()){
				int cell = queue.poll();
				for (int n : PathFinder.NEIGHBOURS8){
					int c = cell + n;
					if (c < 0 || c >= reach.length || reach[c] || !walkable(level, c)) continue;
					//doors can't be crossed diagonally
					if (Math.abs(n) != 1 && Math.abs(n) != level.width() && (isDoor(level, c) || isDoor(level, cell))) continue;
					reach[c] = true;
					queue.add(c);
				}
			}
		}
		seenMap = level.map;
		seenHash = hash;
		seenReach = reach;
		return reach;
	}

	private static boolean isDoor( Level level, int cell ){
		return level.map[cell] == Terrain.DOOR || level.map[cell] == Terrain.OPEN_DOOR;
	}

	//true if something standing here for good leaves every way around it open: the free cells around
	//it all touch each other, so nobody ever needs this one to get through
	public static boolean leavesWayOpen( Level level, int cell ){
		int w = level.width();
		int[] ring = { cell-w-1, cell-w, cell-w+1, cell+1, cell+w+1, cell+w, cell+w-1, cell-1 };
		boolean[] free = new boolean[8];
		int count = 0, first = -1;
		for (int i = 0; i < 8; i++){
			int c = ring[i];
			if (c < 0 || c >= level.length()) continue;
			Mob m = level.findMob(c);
			free[i] = walkable(level, c) && (m == null || !Char.hasProp(m, Char.Property.IMMOVABLE));
			//a door can only be used straight on, so nobody may stand right in front of one
			if (free[i] && i % 2 == 1 && isDoor(level, c)) return false;
			if (free[i]){ count++; first = i; }
		}
		if (count == 0) return false;
		boolean[] seen = new boolean[8];
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add(first);
		seen[first] = true;
		int found = 0;
		while (!queue.isEmpty()){
			int i = queue.poll();
			found++;
			for (int j = 0; j < 8; j++){
				if (!free[j] || seen[j] || !level.adjacent(ring[i], ring[j])) continue;
				boolean straight = ring[i] - ring[j] == 1 || ring[j] - ring[i] == 1
						|| Math.abs(ring[i] - ring[j]) == w;
				if (straight || !isDoor(level, ring[i]) && !isDoor(level, ring[j])){
					seen[j] = true;
					queue.add(j);
				}
			}
		}
		return found == count;
	}

	public static boolean good( Level level, int cell ){
		return reachable(level)[cell] && leavesWayOpen(level, cell);
	}

	//shops, vaults, trap rooms and the like are no place for a quest giver
	public static boolean inSpecialRoom( Level level, int cell ){
		if (!(level instanceof RegularLevel)) return false;
		Room r = ((RegularLevel) level).room(cell);
		return r instanceof SpecialRoom;
	}

	//Mob.restoreAllies: the closest cell nobody stands on that can be walked to from here; here if there is none
	public static int nearestFree( Level level, int from ){
		boolean[] seen = new boolean[level.length()];
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		seen[from] = true;
		queue.add(from);
		while (!queue.isEmpty()){
			int cell = queue.poll();
			for (int n : PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (!level.insideMap(c) || seen[c] || !level.passable[c] || level.solid[c] || level.avoid[c]) continue;
				seen[c] = true;
				if (level.findMob(c) == null && c != Dungeon.hero.pos) return c;
				queue.add(c);
			}
		}
		return from;
	}

	//older versions could leave a barrel in the same cell as an enemy
	private static void unstack( Level level ){
		HashSet<Integer> taken = new HashSet<>();
		for (Mob m : level.mobs){
			//somebody standing where you arrive. SPD only looks for room right next to you, and never moves the ones
			//that can't walk, so a flock of sheep on the stairs or a quest character would share your cell
			if (m.pos == Dungeon.hero.pos) m.pos = nearestFree(level, m.pos);
			if (Char.hasProp(m, Char.Property.IMMOVABLE)) taken.add(m.pos);
		}
		for (Mob m : level.mobs.toArray(new Mob[0])){
			if (Char.hasProp(m, Char.Property.IMMOVABLE) || m.pos < 0 || taken.add(m.pos)) continue;
			m.pos = nearestFree(level, m.pos);
			taken.add(m.pos);
		}
	}

	//Tengu's bombs, fire and shockers are tied to cells of the floor he is on, but they ride on the hero:
	//on any other floor those cells mean nothing, or don't exist, and the game would stop
	private static void dropTenguTraps( Level level ){
		if (level instanceof PrisonBossLevel) return;
		for (Mob m : level.mobs) if (m instanceof Tengu) return;
		for (Buff b : Dungeon.hero.buffs().toArray(new Buff[0])){
			if (b instanceof Tengu.BombAbility || b instanceof Tengu.FireAbility || b instanceof Tengu.ShockerAbility) b.detach();
		}
	}

	//Dungeon.switchLevel, before the floor's actors start: puts right what older versions left on a floor
	public static void onSwitch( Level level ){
		dropTenguTraps(level);
		unstack(level);
		if (!(level instanceof RegularLevel) || Dungeon.bossLevel()) return;
		if (Dungeon.branch == 0) ZoneGates.repair(level);
		com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasControl.onSwitch(level);
		com.shatteredpixel.shatteredpixeldungeon.fork.zones.LavaWalk.onSwitch(level);
		boolean moved = false;
		for (Mob m : level.mobs.toArray(new Mob[0])){
			boolean npc = m instanceof QuestNPC && !(m instanceof PetDisplay) && !(m instanceof ZoneGates.Altar)
					&& !(m instanceof com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasPanel)
					&& !(m instanceof CapturedShopkeeper)
					&& !(m instanceof com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodProps.Prop)
					&& !(m instanceof Tamer && inSpecialRoom(level, m.pos));
			boolean lost = m instanceof LostAdventurer && !((LostAdventurer) m).escorting;
			if (!npc && !lost || good(level, m.pos)) continue;
			//look with them already gone, or the new spot could block the one they leave
			int before = m.pos;
			m.pos = -1;
			int cell = nearHero(level);
			m.pos = cell < 0 ? before : cell;
			moved |= cell >= 0;
		}
		if (moved) GLog.i(Messages.get(Placement.class, "moved"));
	}

	//a good cell close to the hero, or anywhere good if there is none
	public static int nearHero( Level level ){
		int hero = Dungeon.hero.pos;
		for (int range = 4; range <= 12; range += 4){
			for (int tries = 0; tries < 40; tries++){
				int c = QuestNPC.freeCell(level, hero, 2);
				if (c >= 0 && level.distance(c, hero) <= range && good(level, c)) return c;
			}
		}
		int c = QuestNPC.freeCell(level, hero, 2);
		return c >= 0 && good(level, c) ? c : -1;
	}

	//a free cell right in front of the hero to drop something on; the hero's own cell if there is none
	public static int inFrontOfHero( Level level ){
		int hero = Dungeon.hero.pos;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = hero + n;
			if (level.insideMap(c) && level.passable[c] && !level.avoid[c] && level.heaps.get(c) == null
					&& !isDoor(level, c) && !QuestNPC.onTransition(level, c)) return c;
		}
		return hero;
	}
}
