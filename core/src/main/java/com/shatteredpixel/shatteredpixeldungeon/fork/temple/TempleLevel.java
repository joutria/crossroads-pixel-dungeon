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

package com.shatteredpixel.shatteredpixeldungeon.fork.temple;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * The temple of riddles, from ARranged Pixel Dungeon (by Hoto-Mocha): six chambers drawn from twelve kinds,
 * two by two on the way from the stairs to the treasure hall, where a reward waits to be picked.
 * It lies beside a floor of the normal path (branch 8), is always optional and can be left at any time:
 * by the stairs at either end, or with the thread every visitor gets (TempleThread).
 */
public class TempleLevel extends Level {

	public static final int BRANCH = 8;

	static final int SIZE = Chambers.SIZE; //a chamber without its walls
	private static final int COLS = 2, ROWS = 3, TOP_HALL = 5, BOTTOM_HALL = 3;
	private static final int W = COLS*(SIZE + 1) + 1;
	private static final int H = TOP_HALL + 1 + ROWS*(SIZE + 1) + 1 + BOTTOM_HALL + 1;

	private int[] plates = new int[0]; //where the stone blocks go
	private int blockRoom = -1; //centre of the chamber with the stone blocks

	{
		color1 = 0x64bb4c;
		color2 = 0x569545;
	}

	@Override
	public void playLevelMusic(){
		Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
	}

	@Override
	public String tilesTex(){
		return "custom/mods/tiles_temple.png";
	}

	@Override
	public String waterTex(){
		return "custom/mods/water_temple.png";
	}

	@Override
	protected boolean build(){
		setSize(W, H);
		transitions.clear();
		mobs.clear();
		heaps.clear();
		traps.clear();
		blobs.clear();
		plates = new int[0];
		blockRoom = -1;
		Painter.fill(this, 0, 0, W, H, Terrain.WALL);
		Painter.fill(this, 1, 1, W - 2, TOP_HALL, Terrain.EMPTY_SP);
		Painter.fill(this, 1, H - 1 - BOTTOM_HALL, W - 2, BOTTOM_HALL, Terrain.EMPTY);
		for (int x = 4; x < W - 3; x += 7){
			if (Math.abs(x - W/2) < 2) continue;
			map[x + 2*W] = Terrain.STATUE_SP;
			map[x + 4*W] = Terrain.STATUE_SP;
		}

		ArrayList<Chambers.Kind> kinds = Chambers.draw(COLS*ROWS);
		for (int y = 0; y < ROWS; y++){
			for (int x = 0; x < COLS; x++){
				int left = x*(SIZE + 1), top = TOP_HALL + 1 + y*(SIZE + 1);
				int center = left + 1 + SIZE/2 + (top + 1 + SIZE/2)*W;
				int half = SIZE/2 + 1;
				new Chambers(this, center).build(kinds.remove(kinds.size() - 1));
				map[center - half*W] = Terrain.DOOR;
				map[center + half*W] = Terrain.DOOR;
				if (x > 0) map[center - half] = Terrain.DOOR;
			}
		}

		int in = W/2 + (H - 3)*W;
		map[in] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, in, LevelTransition.Type.REGULAR_ENTRANCE));
		//a second way out next to the treasure, so nobody has to walk back
		int out = W/2 + 2*W;
		map[out] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, out, LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth, 0, LevelTransition.Type.BRANCH_EXIT));
		int treasure = W/2 + 4*W;
		map[treasure] = Terrain.PEDESTAL;
		drop(new TempleTreasure(), treasure);
		return true;
	}

	void setBlocks( int center, int[] plates ){
		blockRoom = center;
		this.plates = plates;
	}

	boolean inBlockRoom( int cell ){
		if (blockRoom < 0) return false;
		return Math.abs(cell % W - blockRoom % W) <= Chambers.YARD && Math.abs(cell / W - blockRoom / W) <= Chambers.YARD;
	}

	//StoneBlock, after each push
	void blockMoved(){
		if (plates.length == 0) return;
		for (int p : plates) if (!(findMob(p) instanceof StoneBlock)) return;
		plates = new int[0];
		for (Mob m : mobs) if (m instanceof StoneBlock) ((StoneBlock) m).set = true;
		Sample.INSTANCE.play(Assets.Sounds.SECRET);
		GLog.p(Messages.get(TempleLevel.class, "blocks_done"));
		for (int i = 0; i < 2; i++) drop(Chambers.goodPrize(), blockRoom).sprite.drop();
		com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.blocksSolved(blockRoom);
	}

	//the thread puts the blocks back, in case one ended up in a corner
	void resetBlocks(){
		if (plates.length == 0) return;
		for (Mob m : mobs.toArray(new Mob[0])) if (m instanceof StoneBlock) ((StoneBlock) m).goHome();
	}

	public boolean blocksSolved(){
		return blockRoom >= 0 && plates.length == 0;
	}

	int hall(){
		return entrance() - width();
	}

	@Override
	protected void createMobs(){}

	@Override
	protected void createItems(){}

	@Override
	public Mob createMob(){
		return null;
	}

	@Override
	public Actor addRespawner(){
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ){
		return hall();
	}

	@Override
	public String tileName( int tile ){
		switch (tile){
			case Terrain.WATER:     return Messages.get(TempleLevel.class, "water_name");
			case Terrain.STATUE:
			case Terrain.STATUE_SP: return Messages.get(TempleLevel.class, "statue_name");
			default:                return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc( int tile ){
		switch (tile){
			case Terrain.ENTRANCE:  return Messages.get(TempleLevel.class, "entrance_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP: return Messages.get(TempleLevel.class, "statue_desc");
			default:                return super.tileDesc(tile);
		}
	}

	private static final String PLATES = "plates", ROOM = "block_room";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(PLATES, plates);
		bundle.put(ROOM, blockRoom);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		plates = bundle.getIntArray(PLATES);
		if (plates == null) plates = new int[0];
		blockRoom = bundle.getInt(ROOM);
	}
}
