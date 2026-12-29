package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Shade;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.SoulEater;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.HallsPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

/**
 * The Veil, off the demon halls: almost total darkness. Walk up to a brazier to light it
 * and see around it; shadows put them out again. Shades, veil stalkers and soul eaters
 * live here, and the Lord of Shadows waits by the way out of the second floor.
 */
public class VeilLevel extends ZoneLevel {

	{
		color1 = 0x1a1026;
		color2 = 0x6b3fa0;
		viewDistance = 2;
	}

	@Override
	public ForkZones.Zone zone() {
		return ForkZones.Zone.VEIL;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.HALLS_TENSE, true);
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_HALLS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HALLS;
	}

	@Override
	protected Painter painter() {
		return new HallsPainter()
				.setWater(0.10f, 4)
				.setGrass(0.05f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{ CursingTrap.class, GrimTrap.class, DisintegrationTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{ 2, 1, 1 };
	}

	@Override
	public Mob createMob() {
		switch (Random.Int(10)){
			case 0: case 1: case 2: return new Shade();
			case 3: case 4: case 5: return new VeilStalker();
			case 6: case 7: return new SoulEater();
			case 8: return new Succubus();
			default: return new Eye();
		}
	}

	@Override
	protected void decorateZone() {
		int braziers = 8 + Random.Int(4);
		for (int i = 0; i < braziers; i++){
			int cell = freeFloor(2);
			if (cell < 0) continue;
			map[cell] = Terrain.EMPTY_SP;
			Blob.seed(cell, 1, Brazier.class, this);
		}
		//one burning by the entrance, so you aren't blind from the first step
		int first = -1;
		for (int tries = 0; tries < 100 && first < 0; tries++){
			int c = com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC.freeCell(this, -1, 0);
			if (c >= 0 && distance(c, entrance()) <= 2 && map[c] == Terrain.EMPTY) first = c;
		}
		if (first >= 0){
			map[first] = Terrain.EMPTY_SP;
			Blob.seed(first, 1, Brazier.Lit.class, this);
		}
	}

	@Override
	protected Mob createBoss() {
		return new ShadowLord();
	}
}
