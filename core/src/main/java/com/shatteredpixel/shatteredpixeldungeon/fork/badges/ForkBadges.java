package com.shatteredpixel.shatteredpixeldungeon.fork.badges;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Badges.Badge;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.Captive;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.Dragon;
import com.shatteredpixel.shatteredpixeldungeon.fork.farewell.Farewell;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gauntlet;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Mercenary;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.UniqueGrowth;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Missions;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionBoss;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletVoice;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.TrinketSkill;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.EnumSet;

/**
 * When the fork's own badges are earned. Almost all are read from what the run already remembers, every few turns,
 * so a run that was under way before a badge existed gets it too. The few that leave no trace call
 * {@link Badges#validateFork} where they happen.
 */
public class ForkBadges {

	private static final int EVERY = 5;
	private static int wait = 0;

	//Living.tick: every turn of the hero
	public static void tick( Hero hero ){
		if (++wait < EVERY) return;
		wait = 0;
		if (Tutorial.in() || Farewell.in()) return;
		Badges.validateFork(earned(hero));
	}

	public static EnumSet<Badge> earned( Hero hero ){
		EnumSet<Badge> all = EnumSet.noneOf(Badge.class);

		//--- paths ---
		for (Zone z : Zone.values()){
			if (z.taken()){
				all.add(Badge.ZONE_FOUND);
				all.add(Badge.valueOf(FOUND_ZONE + z.name()));
			}
			if (z.bossBeaten()) all.add(Badge.ZONE_BOSS);
		}
		for (int code : Dungeon.generatedLevels){
			int branch = RouteMap.branch(code);
			if (ForkRegions.isRegionBranch(branch)){
				all.add(Badge.REGION_FOUND);
				all.add(Badge.valueOf(FOUND_REGION + Region.of(ForkRegions.regionOf(branch)).name()));
			} else if (Abyss.is(branch)){
				int floor = Abyss.floor(RouteMap.depth(code));
				all.add(Badge.ABYSS_1);
				if (floor >= 5)  all.add(Badge.ABYSS_2);
				if (floor >= 10) all.add(Badge.ABYSS_3);
			}
		}
		for (Region r : Region.values()) if (RegionBoss.beaten(r)) all.add(Badge.REGION_BOSS);
		for (int d = 5; d <= 25; d += 5){
			if (ForkQuests.get("rival_" + d) >= 2) all.add(Badge.RIVAL_BOSS_SLAIN);
			if (ForkQuests.get("echo_" + d) >= 2)  all.add(Badge.ECHO_BOSS_SLAIN);
		}

		//--- people ---
		int people = AmuletVoice.helped().size();
		if (people >= 1) all.add(Badge.PEOPLE_1);
		if (people >= 3) all.add(Badge.PEOPLE_2);
		if (Missions.errandDelivered()) all.add(Badge.ERRAND_DONE);
		if (Missions.state() == Missions.REFUSED || Missions.state() == Missions.ACCEPTED) all.add(Badge.MISSION_DONE);
		if (!ForkQuests.keys("oath_done_").isEmpty()) all.add(Badge.OATH_KEPT);

		//--- allies ---
		int allies = 0;
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment != Char.Alignment.ALLY || !m.isAlive()) continue;
			if (m.buff(Captive.Freed.class) != null) all.add(Badge.CAPTIVE_FREED);
			if (m instanceof Mercenary) all.add(Badge.MERCENARY_HIRED);
			if (m instanceof Dragon) all.add(Badge.DRAGON_ALLY);
			AllyProgress.AllyData data = m.buff(AllyProgress.AllyData.class);
			if (data == null) continue;
			allies++;
			all.add(Badge.ALLY_1);
			if (data.lvl >= 5) all.add(Badge.ALLY_2);
			if (data.lvl >= AllyProgress.MAX_LEVEL) all.add(Badge.ALLY_3);
			if (data.collar != null && data.barding != null && data.charm != null) all.add(Badge.ALLY_GEARED);
		}
		if (allies >= 3) all.add(Badge.ALLY_PACK);

		//--- gear ---
		for (Item item : hero.belongings){
			if (item instanceof Gauntlet) all.add(Badge.GAUNTLET_FORGED);
			else if (Sockets.used(item) > 0){
				all.add(Badge.GEM_SOCKETED);
				for (Gem.Kind k : Gem.Kind.values()) if (Sockets.resonates(item, k)) all.add(Badge.GEM_RESONANCE);
			}
			if (item instanceof Uniques.Unique){
				all.add(Badge.UNIQUE_FOUND);
				if (UniqueGrowth.rank(item) >= UniqueGrowth.MILESTONES.length) all.add(Badge.UNIQUE_GROWN);
			}
		}
		//only at +3, when it is already an ability
		for (Trinket t : TrinketSkill.all(hero)) if (t.reforged) all.add(Badge.TRINKET_REFORGED);
		return all;
	}

	//--- badges that take several runs: one hidden badge per place ---

	private static final String FOUND_ZONE = "ZONE_FOUND_", FOUND_REGION = "REGION_FOUND_";

	public static String[] parts( Badge badge ){
		if (badge == Badge.ALL_ZONES)   return names(FOUND_ZONE, Zone.values());
		if (badge == Badge.ALL_REGIONS) return names(FOUND_REGION, Region.values());
		return null;
	}

	//the name of the i-th of those places
	public static String partName( Badge badge, int i ){
		return badge == Badge.ALL_ZONES
				? Messages.titleCase(Messages.get(ForkZones.class, "name_" + Zone.values()[i].id))
				: Messages.get(RouteMap.class, "region_" + (i + 1));
	}

	private static String[] names( String start, Enum<?>[] places ){
		String[] names = new String[places.length];
		for (int i = 0; i < names.length; i++) names[i] = start + places[i].name();
		return names;
	}
}
