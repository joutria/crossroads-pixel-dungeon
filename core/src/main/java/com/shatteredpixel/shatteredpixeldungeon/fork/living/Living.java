package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.watabou.utils.Random;

/**
 * The living dungeon: weather, floor events, changes after each boss, enemies that use loot, light
 * and shadow, a rival and factions. This class only passes the game's hooks on to each system, and
 * answers where on the way down the hero is.
 */
public class Living {

	//0-9: every region of the descent counts, old or new
	public static int region(){
		return (ForkRegions.displayDepth() - 1) / 5;
	}

	//1-5 inside its region
	public static int floorInRegion(){
		return (ForkRegions.displayDepth() - 1) % 5 + 1;
	}

	public static int lastRegion(){
		return ForkRegions.on() ? 9 : 4;
	}

	//an ordinary floor of the way down: no boss, no side area
	public static boolean mainFloor( Level level ){
		return level instanceof RegularLevel && (Dungeon.branch == 0 || ForkRegions.inRegion())
				&& !Dungeon.bossLevel() && !ForkRegions.bossFloor() && Dungeon.depth < 26 + ForkRegions.REGIONS;
	}

	public static String floorKey( String what ){
		return what + "_" + Dungeon.branch + "_" + Dungeon.depth;
	}

	//something decided once per run and region, the same every time it is asked
	public static void pushSeed( int salt ){
		Random.pushGenerator(Dungeon.seed + 7349L * salt);
	}

	//ForkFloor.decorate: new floors only
	public static void decorate( Level level ){
		if (!mainFloor(level)) return;
		LootBearer.place(level);
		FloorEvents.place(level);
		Rival.place(level);
		Factions.place(level);
	}

	//Dungeon.switchLevel, before the floor's actors start: new floors and floors from older saves
	public static void onSwitch( Level level ){
		Rival.sendStraysAway(level); //on any floor, they also followed into side areas
		if (!mainFloor(level)) return;
		LightSpots.place(level);
		BossLegacy.freeze(level);
	}

	//every hero turn, from DayNight
	public static void tick( Hero hero ){
		if (Dungeon.level == null || !hero.isAlive()) return;
		com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths.checkPenance(hero);
		FloorWeather.tick(hero);
		FloorEvents.tick(hero);
		BossLegacy.tick(hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.UniqueGrowth.catchUp(hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.badges.ForkBadges.tick(hero);
	}

	//first visit to a floor
	public static void floorEntered(){
		FloorEvents.announce();
		BossLegacy.announce();
		Rival.announce();
	}

	//Mob.damage, after the damage is dealt
	public static void mobDamaged( Mob mob, Object src ){
		BeastBait.Lured lured = mob.buff(BeastBait.Lured.class);
		if (lured != null && !(lured.poisoned && src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison)) lured.detach();
		Peaceful peace = Peaceful.of(mob);
		if (peace != null) peace.provoke();
	}

	//Mob.die
	public static void mobDied( Mob mob, Object cause ){
		boolean fell = cause == com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm.class;
		LootBearer.died(mob);
		if (!fell) Factions.killed(mob);
		if (!fell) Masteries.killed(mob, cause);
		if (!fell) com.shatteredpixel.shatteredpixeldungeon.fork.fate.UniqueGrowth.killed(mob, cause);
		BossLegacy.bossKilled(mob);
	}

	//Char.attack: physical damage about to be dealt
	public static float damageMulti( Char attacker, Char defender ){
		return BossLegacy.damageMulti(attacker) * LightSpots.damageMulti(attacker);
	}

	//Char.damage
	public static float takenMulti( Char ch, Object src ){
		return LightSpots.takenMulti(ch, src);
	}

	//Item.onThrow
	public static void itemThrown( Item item, int cell ){
		BeastBait.thrown(item, cell);
	}

	//Hunger.act: below 1 means hunger comes slower
	public static float hungerMulti(){
		float m = BigFloors.hungerMulti();
		if (BossLegacy.is(BossLegacy.Change.WINTER)) m *= 1.25f;
		return m;
	}

	static int get( String key ){
		return ForkQuests.get(key);
	}

	static void set( String key, int value ){
		ForkQuests.set(key, value);
	}
}
