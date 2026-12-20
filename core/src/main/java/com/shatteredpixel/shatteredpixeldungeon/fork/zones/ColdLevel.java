package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Gargoyle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CityPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlockTrap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

/**
 * The Cold Vaults, off the dwarven city: the dwarves' frozen storerooms. Patches of slippery
 * ice make you slide, fire melts them into water. Frost wraiths, frost elementals and
 * gargoyles live here, and the Cold Guardian waits by the way out of the second floor.
 */
public class ColdLevel extends ZoneLevel {

	{
		color1 = 0x5a7a8c;
		color2 = 0xbfe6ff;
	}

	@Override
	public ForkZones.Zone zone() {
		return ForkZones.Zone.COLD;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.CITY_TENSE, true);
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	protected Painter painter() {
		return new CityPainter()
				.setWater(0.20f, 4)
				.setGrass(0f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{ ChillingTrap.class, FrostTrap.class, FlockTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{ 3, 1, 2 };
	}

	@Override
	public Mob createMob() {
		switch (Random.Int(10)){
			case 0: case 1: case 2: case 3: return new FrostWraith();
			case 4: case 5: case 6: return new Elemental.FrostElemental();
			case 7: case 8: return new Gargoyle();
			default: return new Golem();
		}
	}

	@Override
	protected void decorateZone() {
		//water is frozen, and patches of the floor are iced over for good
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.WATER || (map[i] == Terrain.EMPTY && Random.Int(4) == 0)){
				Blob.seed(i, SlipperyIce.PERMANENT, SlipperyIce.class, this);
			}
		}
	}

	@Override
	protected Mob createBoss() {
		return new FrostGuardian();
	}
}
