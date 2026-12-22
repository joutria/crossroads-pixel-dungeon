package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Base for the newer zones. They extend RegularLevel directly, with their region's look,
 * so none of the region's own quests (ghost, wandmaker, imp) can spawn in a zone.
 * Each zone adds its terrain, its enemies and its mini boss on the second floor.
 */
public abstract class ZoneLevel extends RegularLevel {

	public abstract ForkZones.Zone zone();

	//the zone's own terrain features, before the enemies are placed
	protected abstract void decorateZone();

	protected abstract Mob createBoss();

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = new ArrayList<>();
		rooms.add(roomEntrance = EntranceRoom.createEntrance());
		rooms.add(roomExit = ExitRoom.createExit());
		int standards = 7;
		for (int i = 0; i < standards; i++){
			StandardRoom s = StandardRoom.createRoom();
			if (!s.setSizeCat(standards - i)) s.setSizeCat();
			i += s.sizeFactor() - 1;
			rooms.add(s);
		}
		return rooms;
	}

	@Override
	protected int specialRooms( boolean forceMax ) {
		return 0;
	}

	//SPD keys only work on the main path (branch 0), and a zone floor shares its depth with a main floor,
	//so locked and crystal chests here could never be opened and their keys would show up on the wrong
	//floor in the journal. Zone floors get plain chests instead, and no keys.
	@Override
	protected void createItems() {
		super.createItems();
		ZoneHelper.fixLocks(this);
	}

	@Override
	protected void createMobs() {
		decorateZone();
		super.createMobs();
		ZoneHelper.placeBoss(this, zone(), createBoss());
	}

	//random free floor cells away from the entrance, for vents, braziers and the like
	protected int freeFloor( int minDistFromEntrance ){
		for (int tries = 0; tries < 200; tries++){
			int cell = QuestNPC.freeCell(this, entrance(), minDistFromEntrance);
			if (cell >= 0 && (map[cell] == Terrain.EMPTY || map[cell] == Terrain.EMPTY_DECO)) return cell;
		}
		return -1;
	}

	protected static boolean chance( int oneIn ){
		return Random.Int(oneIn) == 0;
	}

	//fork: floors saved before keys worked off the main path get their keyless locks opened once
	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle(bundle);
		if (!bundle.getBoolean(ZoneHelper.LOCKS_CHECKED)) ZoneHelper.fixLocks(this);
	}

	@Override
	public void storeInBundle( com.watabou.utils.Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ZoneHelper.LOCKS_CHECKED, true);
	}
}
