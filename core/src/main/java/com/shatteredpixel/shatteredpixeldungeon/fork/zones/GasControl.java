package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ToxicGasRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Every floor with vents that never close (the Quarantine Ward, and SPD's toxic gas rooms) has a control
 * room: beat its keeper and the panel shuts all of the floor's vents for good.
 * New floors get a GasControlRoom from the level builder. Floors saved before this existed get one dug
 * into solid rock when they are loaded (see ensure, called from ForkWorld.retrofit).
 */
public class GasControl {

	//the blobs that keep making gas forever
	private static final Class<?>[] SOURCES = { GasVent.class, ToxicGasRoom.ToxicGasSeed.class };

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.GAS_CONTROL);
	}

	public static boolean hasGas( Level level ){
		for (Class<?> c : SOURCES){
			if (ForkBlobs.live(level.blobs.get(c))) return true;
		}
		return false;
	}

	public static GasPanel panel( Level level ){
		for (Mob m : level.mobs) if (m instanceof GasPanel) return (GasPanel) m;
		return null;
	}

	//the panel goes in the middle of the wall across from the door, with the keeper in front of it
	static void furnish( Level level, int left, int top, int right, int bottom, Point door ){
		int midX = (left + right) / 2, midY = (top + bottom) / 2;
		int x = midX, y = midY, dx = 0, dy = 0;
		if (door.x < left)        { x = right;  dx = -1; }
		else if (door.x > right)  { x = left;   dx = 1; }
		else if (door.y < top)    { y = bottom; dy = -1; }
		else                      { y = top;    dy = 1; }
		int cell = level.pointToCell(new Point(x, y));
		add(level, cell, level.pointToCell(new Point(x + dx, y + dy)));
	}

	private static void add( Level level, int panelCell, int keeperCell ){
		GasPanel panel = new GasPanel();
		panel.pos = panelCell;
		level.mobs.add(panel);
		GasKeeper keeper = new GasKeeper();
		keeper.pos = keeper.post = keeperCell;
		level.mobs.add(keeper);
	}

	//ForkWorld.retrofit, for new and saved floors: adds the control room only if the floor needs one and has none
	public static void ensure( Level level ){
		if (!on() || !(level instanceof RegularLevel) || Dungeon.bossLevel()) return;
		if (!hasGas(level) || panel(level) != null) return;
		for (int size = 7; size >= 5; size--){
			int[] room = dig(level, size);
			if (room == null) continue;
			furnish(level, room[0] + 1, room[1] + 1, room[0] + size - 2, room[1] + size - 2, level.cellToPoint(room[2]));
			return;
		}
		//no solid rock left to dig into: the panel stands out in the open
		int cell = QuestNPC.freeCell(level, level.entrance(), 6);
		if (cell < 0) return;
		int keeper = QuestNPC.freeNeighbour(level, cell);
		if (keeper >= 0) add(level, cell, keeper);
	}

	//digs a square room (size counts its walls) into solid rock, with a door onto a place the hero can walk to.
	//Gives its left and top walls and its door, or null if there is no room for it
	public static int[] dig( Level level, int size ){
		int w = level.width(), h = level.height();
		boolean[] rock = rock(level);
		boolean[] reach = Placement.reachable(level);
		ArrayList<int[]> spots = new ArrayList<>(); //left, top, door
		for (int top = 0; top + size <= h; top++){
			for (int left = 0; left + size <= w; left++){
				if (!solid(rock, w, left, top, size)) continue;
				for (int i = 1; i < size - 1; i++){
					int[] doors = { left + i + top*w, left + i + (top+size-1)*w, left + (top+i)*w, left + size-1 + (top+i)*w };
					int[] out = { -w, w, -1, 1 };
					for (int side = 0; side < 4; side++){
						if (level.insideMap(doors[side]) && opensTo(level, reach, doors[side] + out[side])){
							spots.add(new int[]{ left, top, doors[side] });
						}
					}
				}
			}
		}
		if (spots.isEmpty()) return null;
		int[] spot = Random.element(spots);
		int left = spot[0], top = spot[1];
		for (int y = top + 1; y < top + size - 1; y++){
			for (int x = left + 1; x < left + size - 1; x++) Level.set(x + y*w, Terrain.EMPTY_SP, level);
		}
		Level.set(spot[2], Terrain.DOOR, level);
		level.buildFlagMaps();
		level.cleanWalls();
		return spot;
	}

	//plain rock: walls that are not drawn as something else
	public static boolean[] rock( Level level ){
		int w = level.width(), h = level.height();
		boolean[] rock = new boolean[level.length()];
		for (int i = 0; i < rock.length; i++) rock[i] = level.map[i] == Terrain.WALL || level.map[i] == Terrain.WALL_DECO;
		//walls that are drawn as something else stay as they are
		ArrayList<CustomTilemap> drawn = new ArrayList<>(level.customTiles);
		drawn.addAll(level.customWalls);
		for (CustomTilemap t : drawn){
			for (int y = Math.max(0, t.tileY); y < Math.min(h, t.tileY + t.tileH); y++){
				for (int x = Math.max(0, t.tileX); x < Math.min(w, t.tileX + t.tileW); x++) rock[x + y*w] = false;
			}
		}
		return rock;
	}

	private static boolean solid( boolean[] rock, int w, int left, int top, int size ){
		for (int y = top; y < top + size; y++){
			for (int x = left; x < left + size; x++) if (!rock[x + y*w]) return false;
		}
		return true;
	}

	//plain floor the hero can walk to, outside of vaults, shops and the like
	public static boolean opensTo( Level level, boolean[] reach, int cell ){
		if (!level.insideMap(cell) || !reach[cell] || !level.passable[cell]) return false;
		int t = level.map[cell];
		if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || QuestNPC.onTransition(level, cell)) return false;
		if (level.traps.get(cell) != null || level.plants.get(cell) != null || level.heaps.get(cell) != null) return false;
		Mob m = level.findMob(cell);
		if (m instanceof QuestNPC) return false;
		return !Placement.inSpecialRoom(level, cell);
	}

	//Placement.onSwitch: tells you once per floor that the gas can be shut off
	public static void onSwitch( Level level ){
		GasPanel panel = panel(level);
		if (panel == null || panel.told || !hasGas(level)) return;
		panel.told = true;
		GLog.w(Messages.get(GasControl.class, "hint"));
	}

	//shuts every vent of the floor for good and clears the gas they left
	public static void shut( Level level ){
		for (Class<?> c : SOURCES){
			Blob b = level.blobs.get(c);
			if (!ForkBlobs.live(b)) continue;
			for (int i = 0; i < level.length(); i++){
				if (b.cur[i] <= 0) continue;
				Level.set(i, Terrain.INACTIVE_TRAP, level);
				level.setTrap(new ToxicGasRoom.ToxicVent().reveal(), i); //a closed grate, see closedVent
				if (level.heroFOV[i]) CellEmitter.get(i).burst(Speck.factory(Speck.STEAM), 4);
			}
			b.fullyClear();
		}
		for (Class<?> c : new Class<?>[]{ ToxicGas.class, ParalyticGas.class }){
			Blob b = level.blobs.get(c);
			if (b != null) b.fullyClear();
		}
		com.shatteredpixel.shatteredpixeldungeon.fork.badges.BadgeGrants.validateStory(com.shatteredpixel.shatteredpixeldungeon.Badges.Badge.GAS_SHUT);
		GameScene.updateFog();
	}

	//ToxicVent.name and desc: its grate no longer gives off gas
	public static boolean closedVent( ToxicGasRoom.ToxicVent vent ){
		return Dungeon.level != null && Dungeon.level.traps.get(vent.pos) == vent
				&& ForkBlobs.at(ToxicGasRoom.ToxicGasSeed.class, vent.pos) == 0;
	}
}
