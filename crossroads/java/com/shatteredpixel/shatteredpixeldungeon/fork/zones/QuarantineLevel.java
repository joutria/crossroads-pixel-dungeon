package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GuardDog;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MadAlchemist;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ConfusionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ToxicTrap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The Quarantine Ward, off the prison: gas grates that puff toxic and paralytic gas,
 * infected patients that burst into gas when they die, mad alchemists and guard dogs.
 * The Plague Doctor waits by the way out of the second floor.
 */
public class QuarantineLevel extends ZoneLevel {

	{
		color1 = 0x5d6b3a;
		color2 = 0x88a65a;
	}

	@Override
	public ForkZones.Zone zone() {
		return ForkZones.Zone.QUARANTINE;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.PRISON_TENSE, true);
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_PRISON;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = super.initRooms();
		if (GasControl.on()) rooms.add(new GasControlRoom());
		return rooms;
	}

	@Override
	protected Painter painter() {
		return new PrisonPainter()
				.setWater(0.15f, 4)
				.setGrass(0.10f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{ ToxicTrap.class, ConfusionTrap.class, PoisonDartTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{ 3, 2, 2 };
	}

	@Override
	public Mob createMob() {
		switch (Random.Int(10)){
			case 0: case 1: case 2: case 3: return new InfectedPatient();
			case 4: case 5: return new MadAlchemist();
			case 6: case 7: return new GuardDog();
			default: return new Skeleton();
		}
	}

	@Override
	protected void decorateZone() {
		int vents = 4 + Random.Int(3);
		for (int i = 0; i < vents; i++){
			int cell = freeFloor(5);
			if (cell < 0) continue;
			map[cell] = Terrain.EMPTY_SP;
			Blob.seed(cell, 1, GasVent.class, this);
		}
	}

	@Override
	protected Mob createBoss() {
		return new PlagueDoctor();
	}
}
