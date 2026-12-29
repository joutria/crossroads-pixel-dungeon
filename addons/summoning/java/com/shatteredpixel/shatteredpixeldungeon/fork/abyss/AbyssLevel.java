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

package com.shatteredpixel.shatteredpixeldungeon.fork.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneHelper;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.HallsPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BlazingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisarmingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WeakeningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

/** A floor of the Abyss: dark, made of ash, with the shadows of things that died above and some visitors from the last regions. */
public class AbyssLevel extends RegularLevel {

	private final ArrayList<Class<? extends Mob>> rotation = new ArrayList<>();

	{
		color1 = 0x2a2535;
		color2 = 0x8a80a0;
		viewDistance = Math.min(4, viewDistance);
	}

	@Override
	public void playLevelMusic(){
		Music.INSTANCE.playTracks(HallsLevel.HALLS_TRACK_LIST, HallsLevel.HALLS_TRACK_CHANCES, false);
	}

	@Override
	public String tilesTex(){
		return "custom/mods/tiles_abyss.png";
	}

	@Override
	public String waterTex(){
		return "custom/mods/water_abyss.png";
	}

	@Override
	public void create(){
		addItemToSpawn(new Torch());
		super.create();
	}

	@Override
	protected int standardRooms( boolean forceMax ){
		return forceMax ? 8 : 6 + Random.chances(new float[]{2, 1});
	}

	@Override
	protected int specialRooms( boolean forceMax ){
		return forceMax ? 3 : 1 + Random.chances(new float[]{1, 3, 1});
	}

	@Override
	protected Painter painter(){
		return new HallsPainter()
				.setWater(feeling == Feeling.WATER ? 0.70f : 0.20f, 5)
				.setGrass(feeling == Feeling.GRASS ? 0.60f : 0.15f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses(){
		return new Class[]{ FrostTrap.class, StormTrap.class, CorrosionTrap.class, BlazingTrap.class, DisintegrationTrap.class,
				RockfallTrap.class, FlashingTrap.class, GuardianTrap.class, WeakeningTrap.class,
				DisarmingTrap.class, SummoningTrap.class, WarpingTrap.class, CursingTrap.class, GrimTrap.class, DistortionTrap.class };
	}

	@Override
	protected float[] trapChances(){
		return new float[]{ 2, 2, 2, 2, 2,
				2, 2, 2, 2,
				1, 1, 1, 1, 1, 1 };
	}

	@Override
	public Mob createMob(){
		//one in four comes from the regions just above
		if (Random.Int(4) == 0){
			Region r = Random.Int(2) == 0 ? Region.GUTS : Region.NECRO;
			return Reflection.newInstance(r.spawns[Random.Int(r.spawns.length)].cls);
		}
		if (rotation.isEmpty()) rotation.addAll(AbyssMobs.rotation(Abyss.floor()));
		return Reflection.newInstance(rotation.remove(rotation.size() - 1));
	}

	@Override
	protected void createMobs(){
		super.createMobs();
		if (Abyss.guarded(Dungeon.depth)){
			int cell = ZoneHelper.nearExit(this);
			if (cell >= 0){
				AbyssNightmare boss = new AbyssNightmare();
				boss.setHome(cell);
				mobs.add(boss);
			}
		} else if (Random.Int(3) == 0){
			int cell = QuestNPC.freeCell(this, entrance(), 10);
			if (cell >= 0 && Placement.leavesWayOpen(this, cell)){
				AbyssSpawner s = new AbyssSpawner();
				s.pos = cell;
				mobs.add(s);
			}
		}
		//enemies that never move must not plug a corridor
		for (Mob m : mobs.toArray(new Mob[0])){
			if (!(m instanceof RegionMob) || !Char.hasProp(m, Char.Property.IMMOVABLE) || Placement.leavesWayOpen(this, m.pos)) continue;
			mobs.remove(m);
		}
	}

	//fork: locked rooms keep their keys; only locks without a key on the floor get opened
	@Override
	protected void createItems(){
		super.createItems();
		ZoneHelper.fixLocks(this);
	}

	//floors saved before keys worked off the main path get their keyless locks opened once
	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		if (!bundle.getBoolean(ZoneHelper.LOCKS_CHECKED)) ZoneHelper.fixLocks(this);
	}

	@Override
	public String tileName( int tile ){
		switch (tile){
			case Terrain.WATER:      return Messages.get(AbyssLevel.class, "water_name");
			case Terrain.GRASS:
			case Terrain.HIGH_GRASS: return Messages.get(AbyssLevel.class, "grass_name");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:  return Messages.get(AbyssLevel.class, "statue_name");
			default:                 return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc( int tile ){
		switch (tile){
			case Terrain.WATER:      return Messages.get(AbyssLevel.class, "water_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:  return Messages.get(AbyssLevel.class, "statue_desc");
			case Terrain.ENTRANCE:   return Messages.get(AbyssLevel.class, "entrance_desc");
			case Terrain.EXIT:       return Messages.get(AbyssLevel.class, "exit_desc");
			default:                 return super.tileDesc(tile);
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(ZoneHelper.LOCKS_CHECKED, true);
	}
}
