package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CaveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BlazingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The Volcanic Rifts: an optional 2-floor zone that opens from a hot crack on one caves floor.
 * Water here is lava; fire vents blast every few turns; salamanders, ash bats and fire
 * elementals live here, and the Magma Colossus waits by the way out of the second floor.
 * Floor 1 sits at the crack's depth on branch 2, floor 2 one depth lower.
 */
public class VolcanicLevel extends CavesLevel {

	public static final int BRANCH = 2;
	public static final String LAVA_TEX = "custom/water_lava.png";

	{
		color1 = 0x5a2a12;
		color2 = 0xff7a1a;
	}

	public static boolean isLastFloor(){
		return Dungeon.branch == BRANCH && Dungeon.depth == ForkQuests.get("volcanic_depth") + 1;
	}

	@Override
	public String waterTex() {
		return LAVA_TEX;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.CAVES_TENSE, true);
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = new ArrayList<>();
		rooms.add(roomEntrance = EntranceRoom.createEntrance());
		rooms.add(roomExit = ExitRoom.createExit());
		int standards = 7;
		for (int i = 0; i < standards; i++){
			StandardRoom s = Random.Int(3) == 0 ? StandardRoom.createRoom() : new CaveRoom();
			if (!s.setSizeCat(standards - i)) s.setSizeCat();
			i += s.sizeFactor() - 1;
			rooms.add(s);
		}
		return rooms;
	}

	@Override
	protected Painter painter() {
		return new CavesPainter()
				.setWater(0.35f, 5)
				.setGrass(0f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{ BurningTrap.class, BlazingTrap.class, ExplosiveTrap.class, RockfallTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{ 4, 2, 1, 2 };
	}

	@Override
	public Mob createMob() {
		switch (Random.Int(10)){
			case 0: case 1: case 2: case 3: return new Salamander();
			case 4: case 5: case 6: return new AshBat();
			default: return new Elemental.FireElemental();
		}
	}

	@Override
	protected void createMobs() {
		//every water cell is lava here
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.WATER){
				Blob.seed(i, 1, Lava.class, this);
			}
		}
		//a few fire vents, away from the stairs
		int vents = 3 + Random.Int(3);
		for (int tries = 0; vents > 0 && tries < 200; tries++){
			int cell = QuestNPC.freeCell(this, entrance(), 5);
			if (cell >= 0 && (map[cell] == Terrain.EMPTY || map[cell] == Terrain.EMPTY_DECO)){
				map[cell] = Terrain.EMPTY_SP;
				Blob.seed(cell, 1, Vent.class, this);
				vents--;
			}
		}
		super.createMobs();

		//the Magma Colossus guards the way out of the second floor
		if (Dungeon.depth == ForkQuests.get("volcanic_depth") + 1 && ForkQuests.get("volcanic") < 2){
			int exit = exit();
			int best = -1;
			for (int tries = 0; tries < 200; tries++){
				int cell = QuestNPC.freeCell(this, -1, 0);
				if (cell < 0) continue;
				int d = distance(cell, exit);
				if (d >= 2 && d <= 4){
					best = cell;
					break;
				}
			}
			if (best < 0) best = QuestNPC.freeNeighbour(this, exit);
			if (best >= 0){
				MagmaColossus boss = new MagmaColossus();
				boss.pos = best;
				mobs.add(boss);
			}
		}
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get(VolcanicLevel.class, "lava_name");
		if (tile == Terrain.EMPTY_DECO) return Messages.get(VolcanicLevel.class, "rock_name");
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.WATER) return Messages.get(VolcanicLevel.class, LavaWalk.brimstoneFound() ? "lava_desc" : "lava_desc_gentle");
		if (tile == Terrain.EMPTY_DECO) return Messages.get(VolcanicLevel.class, "rock_desc");
		return super.tileDesc(tile);
	}

	//keys do not work on branch floors
	@Override
	protected void createItems() {
		super.createItems();
		ZoneHelper.fixLocks(this);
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
