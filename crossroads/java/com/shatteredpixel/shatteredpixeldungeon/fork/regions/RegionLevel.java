package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.lore.Expedition;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.SlipperyIce;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneHelper;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CityPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.HallsPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;

/**
 * A floor of one of the fork's new regions (see ForkRegions). It is laid out with the
 * painter of the SPD region it sits before, wears the region's own tile sheet, plays that
 * SPD region's music, and spawns the region's enemies.
 */
public class RegionLevel extends RegularLevel {

	private final ArrayList<Class<? extends Mob>> rotation = new ArrayList<>();

	{
		Region r = region();
		if (r != null){
			color1 = r.color1;
			color2 = r.color2;
		}
	}

	public Region region(){
		return ForkRegions.current();
	}

	protected int floor(){
		return ForkRegions.floorOf(Dungeon.depth);
	}

	@Override
	public void playLevelMusic() {
		Region r = region();
		if (r == null) return;
		Music.INSTANCE.playTracks(r.tracks(), r.trackChances(), false);
	}

	@Override
	public String tilesTex() {
		return region().tilesTex();
	}

	@Override
	public String waterTex() {
		return region().waterTex();
	}

	@Override
	protected int standardRooms( boolean forceMax ) {
		if (forceMax) return 6;
		return 5 + Random.chances(new float[]{1, 1});
	}

	@Override
	protected int specialRooms( boolean forceMax ) {
		if (forceMax) return 3;
		return 1 + Random.chances(new float[]{1, 3, 1});
	}

	@Override
	protected Painter painter() {
		RegularPainter p;
		switch (region().base){
			case PRISON: p = new PrisonPainter(); break;
			case CAVES:  p = new CavesPainter(); break;
			case CITY:   p = new CityPainter(); break;
			default:     p = new HallsPainter(); break;
		}
		return p.setWater(feeling == Feeling.WATER ? 0.80f : 0.25f, 5)
				.setGrass(feeling == Feeling.GRASS ? 0.70f : 0.15f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return region().traps;
	}

	@Override
	protected float[] trapChances() {
		return region().trapChances;
	}

	//the region's own enemies, weighted, the tougher ones only from a later floor on
	public static final int MID_EVERY = 12;

	@Override
	public Mob createMob() {
		//now and then a mid-tier enemy
		Class<? extends Mob>[] mids = region().mids;
		if (mids.length > 0 && Random.Int(MID_EVERY) == 0){
			return Reflection.newInstance(Random.element(mids));
		}
		if (rotation.isEmpty()){
			int f = floor();
			for (Region.Spawn s : region().spawns){
				if (s.fromFloor > f) continue;
				for (int i = 0; i < s.weight; i++) rotation.add(s.cls);
			}
			Collections.shuffle(rotation, new java.util.Random(Random.Long()));
		}
		return Reflection.newInstance(rotation.remove(0));
	}

	//keys only work on the main path, so these floors get plain chests and no keys
	@Override
	protected void createItems() {
		super.createItems();
		ZoneHelper.fixLocks(this);
		//a page of the surveyor's log, with a generator of its own so the rest of the floor stays the same
		if (Expedition.on() && floor() < 5){
			Random.pushGenerator(Expedition.seed());
			Expedition.drop(this, region(), floor());
			Random.popGenerator();
		}
	}

	@Override
	protected void createMobs() {
		decorateRegion();
		if (floor() == 1) ShopRescue.setup(this, region());
		super.createMobs();
		//enemies that never move must not plug a corridor
		for (Mob m : mobs.toArray(new Mob[0])){
			if (!(m instanceof RegionMob) || !Char.hasProp(m, Char.Property.IMMOVABLE) || Placement.leavesWayOpen(this, m.pos)) continue;
			int cell = QuestNPC.freeCell(this, entrance(), 8);
			if (cell >= 0 && Placement.leavesWayOpen(this, cell)) m.pos = cell;
			else mobs.remove(m);
		}
	}

	//a touch of the region's element on the floor
	protected void decorateRegion(){
		RegionDecor.decorate(this, region());
		if (region() == Region.ICE){
			int patches = 3 + Random.Int(3);
			for (int n = 0; n < patches; n++){
				int c = randomRespawnCell(null);
				if (c < 0) continue;
				for (int i : com.watabou.utils.PathFinder.NEIGHBOURS9){
					int cell = c + i;
					if (insideMap(cell) && map[cell] == Terrain.EMPTY && Random.Int(3) > 0){
						Blob.seed(cell, SlipperyIce.PERMANENT, SlipperyIce.class, this);
					}
				}
			}
		}
	}

	//fork: floors saved before keys worked off the main path get their keyless locks opened once
	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle(bundle);
		if (!bundle.getBoolean(com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneHelper.LOCKS_CHECKED)) com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneHelper.fixLocks(this);
	}

	@Override
	public void storeInBundle( com.watabou.utils.Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneHelper.LOCKS_CHECKED, true);
	}
}
