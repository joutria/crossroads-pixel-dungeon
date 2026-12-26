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

package com.shatteredpixel.shatteredpixeldungeon.fork.seasons;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Living;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.Dig;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletVoice;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * What each holiday (Season) leaves in the dungeon. Everything goes on new floors, so runs already in progress get it from
 * their next floor on, and what was found stays after the holiday. Called from fork/items/Extras.
 */
public class Seasons {

	public static final int PRESENTS = 9, EGGS = 3, CANDLES = 5, DANCERS = 5;

	//for the dev menu
	public static ArrayList<Class<?>> all(){
		return new ArrayList<>(Arrays.asList(SeasonItems.WrappedPresent.class, SeasonItems.Coal.class, SeasonItems.Candle.class,
				SeasonItems.OldYearDoll.class, SeasonItems.Firecrackers.class, SeasonItems.Cornstarch.class,
				SeasonItems.PaintedEgg.class, SeasonItems.Sweet.class, SeasonItems.Mask.class,
				WorldItems.Beans.class, WorldItems.Cookies.class, WorldItems.Sprouts.class, WorldItems.Powder.class,
				WorldItems.Water.class, WorldItems.Flowers.class, WorldItems.Kite.class, WorldItems.Daisies.class,
				WorldItems.Mooncake.class, WorldItems.Lamp.class, WorldItems.Petals.class, WorldItems.Top.class));
	}

	//------------------------------------------------------------------
	// new floors

	//Extras.place, when a floor with rooms is made. Dungeon.level is still the floor before
	public static void place( Level level ){
		if (Dungeon.hero == null || !Living.mainFloor(level)) return;
		ArrayList<Season> now = Season.active();
		if (now.isEmpty()) return;
		//its own dice: the rest of the floor is the same with or without a holiday
		Random.pushGenerator(Dungeon.seedCurDepth() + 26121);
		try {
			for (Season s : now) place(s, level);
		} finally {
			Random.popGenerator();
		}
	}

	private static void place( Season s, Level level ){
		switch (s){
			case CHRISTMAS:
				int given = ForkQuests.get("season_presents");
				if (given < PRESENTS && leave(level, new SeasonItems.WrappedPresent().from(Living.region()))){
					ForkQuests.set("season_presents", given + 1);
				}
				break;
			case CANDLES:
				if (due(s)) drop(s, level, new SeasonItems.Candle().quantity(CANDLES));
				break;
			case NEW_YEAR:
				if (due(s)) drop(s, level, new SeasonItems.OldYearDoll());
				break;
			case LUNAR:
				if (due(s)) drop(s, level, new SeasonItems.Firecrackers().quantity(3));
				break;
			case HALLOWEEN:
				if (due(s)) drop(s, level, new SeasonItems.Mask());
				break;
			case CARNIVAL:
				if (due(s)) drop(s, level, new SeasonItems.Cornstarch().quantity(2));
				else if (ForkQuests.get("season_parade") == 0 && parade(level)) ForkQuests.set("season_parade", 1);
				break;
			case EASTER:
				eggs(level);
				break;
			case APRIL_FOOLS:
				//that day the pasty is a chocolate Amulet
				if (ForkQuests.get("season_prank") == 0 && leave(level, new Pasty())){
					ForkQuests.set("season_prank", ForkRegions.displayDepth());
				}
				break;
			case KINGS:
				if (ForkQuests.get("season_kings") == 0 && kings(level)) ForkQuests.set("season_kings", 1);
				break;
			case INDEPENDENCE:
				if (due(s) && tejo(level)) done(s);
				break;
			case FRIENDSHIP:
				if (leave(level, new SeasonItems.Sweet())) ForkQuests.set("season_friend", Living.region() + 1);
				break;
			case SETSUBUN:
				if (due(s)) drop(s, level, new WorldItems.Beans().quantity(3));
				break;
			case EID:
				if (due(s)) drop(s, level, new WorldItems.Cookies().quantity(2));
				break;
			case NOWRUZ:
				if (due(s)) drop(s, level, new WorldItems.Sprouts());
				break;
			case HOLI:
				if (due(s)) drop(s, level, new WorldItems.Powder().quantity(2));
				break;
			case SONGKRAN:
				if (due(s)) drop(s, level, new WorldItems.Water().quantity(2));
				break;
			case MIDSUMMER:
				if (due(s)) drop(s, level, new WorldItems.Flowers());
				break;
			case MATARIKI:
				if (due(s)) drop(s, level, new WorldItems.Kite());
				break;
			case ENKUTATASH:
				if (due(s)) drop(s, level, new WorldItems.Daisies().quantity(2));
				break;
			case MID_AUTUMN:
				if (due(s)) drop(s, level, new WorldItems.Mooncake().quantity(2));
				break;
			case DIWALI:
				if (due(s)) drop(s, level, new WorldItems.Lamp().quantity(2));
				break;
			case DAY_OF_DEAD:
				if (due(s)) drop(s, level, new WorldItems.Petals().quantity(2));
				break;
			case HANUKKAH:
				if (due(s)) drop(s, level, new WorldItems.Top().quantity(3));
				break;
			default: //these only have their food
		}
	}

	//once per region
	private static boolean due( Season s ){
		return ForkQuests.get("season_" + s.id()) != Living.region() + 1;
	}

	private static void done( Season s ){
		ForkQuests.set("season_" + s.id(), Living.region() + 1);
	}

	//festive things are few, so none may end up behind a secret door or in a room that needs a key
	private static boolean leave( Level level, Item item ){
		//beside the stairs only if the rest of the floor is behind a secret door
		return leave(level, item, 4) || leave(level, item, 1);
	}

	private static boolean leave( Level level, Item item, int away ){
		boolean[] reach = Placement.reachable(level);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < level.length(); c++){
			int t = level.map[c];
			if ((t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS || t == Terrain.EMPTY_SP)
					&& reach[c] && level.passable[c] && level.heaps.get(c) == null && level.traps.get(c) == null
					&& level.plants.get(c) == null && level.findMob(c) == null && level.distance(c, level.entrance()) >= away
					&& !QuestNPC.onTransition(level, c) && !Placement.inSpecialRoom(level, c)) cells.add(c);
		}
		if (cells.isEmpty()) return false;
		level.drop(item, Random.element(cells));
		return true;
	}

	private static void drop( Season s, Level level, Item item ){
		if (leave(level, item)) done(s);
	}

	//three in each region, spread over the floors it has left
	private static void eggs( Level level ){
		int region = Living.region() + 1;
		if (ForkQuests.get("season_egg_region") != region){
			ForkQuests.set("season_egg_region", region);
			ForkQuests.set("season_eggs", 0);
		}
		int hidden = ForkQuests.get("season_eggs"), floors = Math.max(1, 5 - Living.floorInRegion());
		int here = (EGGS - hidden + floors - 1) / floors;
		for (int i = 0; i < here; i++){
			boolean[] reach = Placement.reachable(level);
			ArrayList<Integer> grass = new ArrayList<>();
			for (int c = 0; c < level.length(); c++){
				if (level.map[c] == Terrain.HIGH_GRASS && reach[c] && level.heaps.get(c) == null && level.findMob(c) == null) grass.add(c);
			}
			Item egg = new SeasonItems.PaintedEgg();
			if (!grass.isEmpty()) level.drop(egg, Random.element(grass));
			else if (!leave(level, egg)) return;
			ForkQuests.set("season_eggs", ++hidden);
		}
	}

	private static void put( Level level, Mob mob, int cell ){
		mob.pos = cell;
		level.mobs.add(mob);
	}

	//they stand together, with room to walk around them
	private static boolean kings( Level level ){
		int middle = QuestNPC.freeCell(level, level.entrance(), 5);
		if (middle < 0) return false;
		ArrayList<Integer> cells = near(level, middle, 3);
		if (cells.size() < 3) return false;
		for (int i = 0; i < 3; i++) put(level, new SeasonProps.King().who(i), cells.get(i));
		return true;
	}

	private static boolean parade( Level level ){
		int middle = QuestNPC.freeCell(level, level.entrance(), 6);
		if (middle < 0) return false;
		ArrayList<Integer> cells = near(level, middle, DANCERS);
		for (int c : cells) put(level, new SeasonProps.Dancer().dressed(Random.Int(2)), c);
		return !cells.isEmpty();
	}

	//free cells around another, itself first, where nobody would block the way
	private static ArrayList<Integer> near( Level level, int middle, int count ){
		ArrayList<Integer> cells = new ArrayList<>();
		cells.add(middle);
		for (int r = 1; r <= 3 && cells.size() < count; r++){
			for (int dy = -r; dy <= r; dy++) for (int dx = -r; dx <= r; dx++){
				if (Math.max(Math.abs(dx), Math.abs(dy)) != r || cells.size() >= count) continue;
				int c = middle + dx + dy * level.width();
				if (level.insideMap(c) && level.distance(c, middle) == r && free(level, c)) cells.add(c);
			}
		}
		return cells;
	}

	private static boolean free( Level level, int c ){
		return level.passable[c] && !level.solid[c] && !level.avoid[c] && level.findMob(c) == null && level.heaps.get(c) == null
				&& level.map[c] != Terrain.DOOR && !QuestNPC.onTransition(level, c) && Placement.good(level, c);
	}

	//the board hangs on a wall and the player stands beside it
	private static boolean tejo( Level level ){
		ArrayList<Integer> walls = Dig.faces(level, 1);
		if (walls.isEmpty()) return false;
		int board = walls.get(0), below = board + level.width();
		put(level, new SeasonProps.Board(), board);
		for (int c : new int[]{ below + 1, below - 1 }){
			if (!free(level, c)) continue;
			put(level, new SeasonProps.TejoPlayer(), c);
			break;
		}
		return true;
	}

	//------------------------------------------------------------------
	// during the run

	//Extras.floorEntered: the first visit to a floor
	public static void floorEntered(){
		if (Dungeon.hero == null || !Living.mainFloor(Dungeon.level)) return;
		//the friend tells who they are once the region is behind, holiday or not
		int friend = ForkQuests.get("season_friend");
		if (friend != 0 && friend <= Living.region()){
			ForkQuests.set("season_friend", 0);
			ArrayList<String> helped = AmuletVoice.helped();
			GLog.p(Messages.get(Seasons.class, "friend", Messages.get(Seasons.class, "friend_" + (helped.isEmpty() ? "nobody" : Random.element(helped)))));
		}
		for (Season s : Season.active()){
			if (ForkQuests.get("season_said_" + s.id()) != 0) continue;
			ForkQuests.set("season_said_" + s.id(), 1);
			GLog.p(Messages.get(Seasons.class, "today", s.title()));
		}
		if (ForkQuests.get("season_prank") == ForkRegions.displayDepth()) GLog.w(Messages.get(Seasons.class, "prank"));
	}

	//Extras.mobDied
	public static void mobDied( Mob mob ){
		if (Char.hasProp(mob, Char.Property.BOSS) && (Dungeon.bossLevel() || ForkRegions.bossFloor())){
			ForkQuests.set("season_boss_" + Living.region(), 1);
		}
	}

	static boolean bossBeaten( int region ){
		return Living.region() > region || ForkQuests.get("season_boss_" + region) != 0;
	}

	//MasterThievesArmband: something was stolen from a shop
	public static void shopRobbed(){
		ForkQuests.set("season_naughty", 1);
	}

	//Extras.attackProc
	public static void heroAttacked( Hero hero, Char enemy ){
		SeasonItems.Masked m = hero.buff(SeasonItems.Masked.class);
		if (m != null && m.fools(enemy)) m.drop();
	}

	//ForkHooks.mobDamaged: spells, bombs and thrown things give the mask away as well as blows
	public static void mobDamaged( Mob mob, Object src ){
		if (Dungeon.hero == null || src instanceof Buff || src instanceof Blob || src instanceof Mob) return;
		heroAttacked(Dungeon.hero, mob);
	}

	//Mob.act: who takes the hero for one of theirs
	public static Char filterEnemy( Mob mob, Char chosen ){
		if (!(chosen instanceof Hero)) return chosen;
		SeasonItems.Masked m = chosen.buff(SeasonItems.Masked.class);
		return m != null && m.fools(mob) ? null : chosen;
	}

	//Brazier.isLit: near a candle somebody left on the floor
	public static boolean candleLit( Level level, int cell ){
		SeasonProps.CandleLight light = (SeasonProps.CandleLight) level.blobs.get(SeasonProps.CandleLight.class);
		return light != null && light.reaches(level, cell);
	}

	//every enemy that can hear it comes to look
	static void noise( int cell, int far ){
		PathFinder.buildDistanceMap(cell, Dungeon.level.passable, far);
		int[] heard = PathFinder.distance.clone();
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment == Char.Alignment.ENEMY && heard[m.pos] != Integer.MAX_VALUE) m.beckon(cell);
		}
	}
}
