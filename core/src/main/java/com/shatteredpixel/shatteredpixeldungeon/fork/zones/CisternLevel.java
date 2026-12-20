package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Leech;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MudSlug;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.SewerPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * The Flooded Cisterns, off the sewers: mostly deep water, with currents that drag you
 * along, electric eels, leeches and mud slugs. The Eel Mother waits in the water near
 * the way out of the second floor.
 */
public class CisternLevel extends ZoneLevel {

	{
		color1 = 0x3c5f76;
		color2 = 0x59a0c4;
	}

	@Override
	public ForkZones.Zone zone() {
		return ForkZones.Zone.CISTERNS;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.SEWERS_TENSE, true);
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	protected Painter painter() {
		return new SewerPainter()
				.setWater(0.75f, 6)
				.setGrass(0.1f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{ ShockingTrap.class, WornDartTrap.class, AlarmTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{ 3, 2, 1 };
	}

	@Override
	public Mob createMob() {
		switch (Random.Int(10)){
			case 0: case 1: case 2: case 3: return new Leech();
			case 4: case 5: case 6: return new MudSlug();
			default: return new Crab();
		}
	}

	@Override
	protected void decorateZone() {
		//currents: at most 3 small patches (up to 7 tiles each), never next to the entrance
		Current current = null;
		boolean[] used = new boolean[length()];
		for (int patch = 0; patch < 3; patch++){
			int start = -1;
			for (int tries = 0; tries < 60 && start == -1; tries++){
				int c = Random.Int(length());
				if (map[c] == Terrain.WATER && !used[c] && distance(c, entrance()) > 4) start = c;
			}
			if (start == -1) break;
			java.util.ArrayList<Integer> open = new java.util.ArrayList<>();
			open.add(start);
			used[start] = true;
			int size = 0, max = Random.IntRange(4, 7);
			while (!open.isEmpty() && size < max){
				int c = open.remove(Random.Int(open.size()));
				current = Blob.seed(c, 1, Current.class, this);
				size++;
				for (int n : PathFinder.NEIGHBOURS4){
					int nc = c + n;
					if (insideMap(nc) && !used[nc] && map[nc] == Terrain.WATER && distance(nc, entrance()) > 4){
						used[nc] = true;
						open.add(nc);
					}
				}
			}
		}
	}

	@Override
	protected void createMobs() {
		super.createMobs();
		//the Eel Mother lives in the water, so she gets a pool around her
		for (Mob m : mobs){
			if (m instanceof EelMother){
				for (int c = 0; c < length(); c++){
					if (distance(c, m.pos) <= 2 && insideMap(c) && !solid[c] && !pit[c]
							&& !com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC.onTransition(this, c) && map[c] != Terrain.DOOR && map[c] != Terrain.OPEN_DOOR){
						Level.set(c, Terrain.WATER, this);
					}
				}
			}
		}
		//eels swim in the pools
		for (int n = 0; n < 5; n++){
			for (int tries = 0; tries < 50; tries++){
				int c = Random.Int(length());
				if (map[c] == Terrain.WATER && findMob(c) == null && distance(c, entrance()) > 5){
					ElectricEel e = new ElectricEel();
					e.pos = c;
					mobs.add(e);
					break;
				}
			}
		}
	}

	@Override
	protected Mob createBoss() {
		return new EelMother();
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get(CisternLevel.class, "water_name");
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.WATER) return Messages.get(CisternLevel.class, "water_desc");
		return super.tileDesc(tile);
	}
}
