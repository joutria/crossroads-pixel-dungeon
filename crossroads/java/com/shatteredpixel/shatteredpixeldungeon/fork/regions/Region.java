package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.watabou.utils.Reflection;

/**
 * The five new regions. Each borrows the layout rules of the SPD region it sits before
 * (so its tile sheet, a recolour of that region's, lines up with SPD's painters), keeps that
 * region's music, and brings its own enemies and boss. Art: Remixed Dungeon (GPL-3.0, NYRDS).
 */
public enum Region {

	SPIDERS ( 1, "spiders",  Base.PRISON, 0x4a3a1e, 0x7a6a3a,
			new Spawn[]{ s(SpiderServant.class, 6, 1), s(SpiderEgg.class, 2, 1), s(SpiderGuard.class, 3, 1), s(SpiderBomber.class, 3, 2), s(SpiderMind.class, 2, 2) },
			new Class[]{ SpiderElite.class },
			SpiderQueen.class,
			new Class[]{ PoisonDartTrap.class, ToxicTrap.class, GrippingTrap.class, AlarmTrap.class, FlockTrap.class, SummoningTrap.class },
			new float[]{ 4, 4, 3, 2, 1, 1 } ),

	EARTH   ( 2, "earth",    Base.CAVES,  0x4a3c28, 0x8a6a3a,
			new Spawn[]{ s(RockSnail.class, 4, 1), s(EarthSpirit.class, 5, 1), s(DeepSnail.class, 3, 1), s(CrystalSentry.class, 2, 2), s(BurrowWorm.class, 3, 2) },
			new Class[]{ MagmaElemental.class },
			PrimalGolem.class,
			new Class[]{ RockfallTrap.class, GrippingTrap.class, CorrosionTrap.class, ShockingTrap.class, PitfallTrap.class, GeyserTrap.class },
			new float[]{ 4, 3, 2, 2, 1, 1 } ),

	ICE     ( 3, "ice",      Base.CITY,   0x2a4a6a, 0x9ad0f0,
			new Spawn[]{ s(FrostKobold.class, 5, 1), s(ColdSpirit.class, 3, 1), s(BlizzardSpirit.class, 3, 1), s(KoboldIcemancer.class, 3, 2), s(IceElemental.class, 2, 3) },
			new Class[]{ FrostWraith.class },
			IceGuardian.class,
			new Class[]{ ChillingTrap.class, FrostTrap.class, ShockingTrap.class, GrippingTrap.class, FlockTrap.class, DisarmingTrap.class },
			new float[]{ 5, 3, 2, 2, 1, 1 } ),

	NECRO   ( 4, "necro",    Base.HALLS,  0x2a3a2a, 0x7a9a6a,
			new Spawn[]{ s(Zombie.class, 5, 1), s(EnslavedSoul.class, 3, 1), s(SkeletonWarrior.class, 4, 1), s(Deathling.class, 2, 1), s(ExplodingSkull.class, 2, 2), s(DeathKnight.class, 3, 2), s(ZombieGnoll.class, 2, 3) },
			new Class[]{ Shade.class },
			Lich.class,
			new Class[]{ CursingTrap.class, WeakeningTrap.class, DisintegrationTrap.class, SummoningTrap.class, GrimTrap.class, AlarmTrap.class },
			new float[]{ 4, 4, 2, 2, 1, 1 } ),

	GUTS    ( 5, "guts",     Base.HALLS,  0x5a1a1a, 0xc04a4a,
			new Spawn[]{ s(YogsTeeth.class, 4, 1), s(Nightmare.class, 4, 1), s(SpiritOfPain.class, 3, 1), s(GutWraith.class, 3, 1), s(DreadKnight.class, 3, 2), s(YogsBrain.class, 2, 3), s(YogsEye.class, 2, 2) },
			new Class[]{ RottingFist.class, BurningFist.class },
			YogsHeart.class,
			new Class[]{ DisintegrationTrap.class, GrimTrap.class, CorrosionTrap.class, BlazingTrap.class, WarpingTrap.class, CursingTrap.class },
			new float[]{ 3, 2, 3, 3, 2, 2 } );

	public enum Base { PRISON, CAVES, CITY, HALLS }

	public static class Spawn {
		public final Class<? extends Mob> cls;
		public final int weight;
		public final int fromFloor;
		Spawn( Class<? extends Mob> cls, int weight, int fromFloor ){
			this.cls = cls;
			this.weight = weight;
			this.fromFloor = fromFloor;
		}
	}

	private static Spawn s( Class<? extends Mob> cls, int weight, int fromFloor ){
		return new Spawn(cls, weight, fromFloor);
	}

	public final int index;
	public final String id;
	public final Base base;
	public final int color1, color2;
	public final Spawn[] spawns;
	//mid-tier enemies: about one in every twelve that spawn
	public final Class<? extends Mob>[] mids;
	public final Class<? extends Mob> boss;
	public final Class<?>[] traps;
	public final float[] trapChances;

	Region( int index, String id, Base base, int color1, int color2, Spawn[] spawns,
			Class<? extends Mob>[] mids, Class<? extends Mob> boss, Class<?>[] traps, float[] trapChances ){
		this.index = index;
		this.id = id;
		this.base = base;
		this.color1 = color1;
		this.color2 = color2;
		this.spawns = spawns;
		this.mids = mids;
		this.boss = boss;
		this.traps = traps;
		this.trapChances = trapChances;
	}

	public static Region of( int index ){
		for (Region r : values()) if (r.index == index) return r;
		return null;
	}

	public RegionLevel newLevel( boolean bossFloor ){
		RegionLevel l = bossFloor ? new RegionBossLevel() : new RegionLevel();
		return l;
	}

	public String tilesTex(){
		return "custom/tiles_region_" + id + ".png";
	}

	public String waterTex(){
		return "custom/water_region_" + id + ".png";
	}

	public String[] tracks(){
		switch (base){
			case PRISON: return PrisonLevel.PRISON_TRACK_LIST;
			case CAVES:  return CavesLevel.CAVES_TRACK_LIST;
			case CITY:   return CityLevel.CITY_TRACK_LIST;
			default:     return HallsLevel.HALLS_TRACK_LIST;
		}
	}

	public float[] trackChances(){
		switch (base){
			case PRISON: return PrisonLevel.PRISON_TRACK_CHANCES;
			case CAVES:  return CavesLevel.CAVES_TRACK_CHANCES;
			case CITY:   return CityLevel.CITY_TRACK_CHANCES;
			default:     return HallsLevel.HALLS_TRACK_CHANCES;
		}
	}

	public String bossMusic(){
		switch (base){
			case PRISON: return Assets.Music.PRISON_BOSS;
			case CAVES:  return Assets.Music.CAVES_BOSS;
			case CITY:   return Assets.Music.CITY_BOSS;
			default:     return Assets.Music.HALLS_BOSS;
		}
	}

	public Mob newBoss(){
		return Reflection.newInstance(boss);
	}
}
