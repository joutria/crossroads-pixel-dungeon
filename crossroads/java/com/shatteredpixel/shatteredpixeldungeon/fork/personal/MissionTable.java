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


package com.shatteredpixel.shatteredpixeldungeon.fork.personal;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Task.Kind;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Task.Want;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RotHeartSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShamanSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite;

import java.util.EnumMap;
import java.util.HashMap;

/** The three chapters of every hero's mission, the errand of whoever sees them off, and what they carry from home. */
public class MissionTable {

	private static final EnumMap<HeroClass, Task[]> CHAPTERS = new EnumMap<>(HeroClass.class);
	private static final EnumMap<HeroClass, Task> ERRANDS = new EnumMap<>(HeroClass.class);
	private static final EnumMap<HeroClass, Integer> KEEPSAKES = new EnumMap<>(HeroClass.class);
	private static final HashMap<String, Task> BY_ID = new HashMap<>();

	//floors as shown to the player
	private static final int[] FROM = { 2, 11, 22 };

	private static Task find( int times, int image ){ return new Task("", Kind.FIND).times(times).image(image); }
	private static Task box( int image ){ return new Task("", Kind.BOX).image(image); }
	private static Task offer( Want want, int n ){ return new Task("", Kind.OFFER).want(want, n); }
	private static Task vigil(){ return new Task("", Kind.VIGIL).amount(25); }
	private static Task calm( int turns ){ return new Task("", Kind.CALM).amount(turns); }
	private static Task riddle( int questions ){ return new Task("", Kind.RIDDLE).amount(questions); }
	private static Task rescue( Class<? extends CharSprite> look ){ return new Task("", Kind.RESCUE).look(look); }

	private static void hero( HeroClass cls, int keepsake, Task one, Task two, Task three ){
		KEEPSAKES.put(cls, keepsake);
		Task[] all = { one, two, three };
		for (int i = 0; i < all.length; i++) all[i] = named(Missions.id(cls) + (i + 1), all[i].from(FROM[i]));
		CHAPTERS.put(cls, all);
	}

	private static void errand( HeroClass cls, int from, Task t ){
		ERRANDS.put(cls, named("errand_" + Missions.id(cls), t.from(from)));
	}

	private static Task named( String id, Task t ){
		Task n = new Task(id, t);
		BY_ID.put(id, n);
		return n;
	}

	static {
		hero(HeroClass.WARRIOR, ItemSpriteSheet.ARTIFACT_HORN1,
				find(3, ItemSpriteSheet.SEAL_SHARD),
				offer(Want.FOOD, 1).look(MissionSprites.Soldier.class),
				vigil().look(MissionSprites.Banner.class).thing());
		hero(HeroClass.MAGE, ItemSpriteSheet.PARCHMENT_SCRAP,
				find(3, ItemSpriteSheet.TORN_PAGE),
				riddle(3).image(ItemSpriteSheet.MASTERY),
				offer(Want.SCROLL, 2).look(MissionSprites.Scribe.class));
		hero(HeroClass.ROGUE, ItemSpriteSheet.GUIDE_PAGE,
				offer(Want.GOLD, 1).look(MissionSprites.Villager.class),
				box(ItemSpriteSheet.LOCKED_CHEST),
				vigil().image(ItemSpriteSheet.EMBER));
		hero(HeroClass.HUNTRESS, ItemSpriteSheet.PETAL,
				offer(Want.SEED, 1).times(3).image(ItemSpriteSheet.PETRIFIED_SEED),
				calm(20).image(ItemSpriteSheet.MOSSY_CLUMP),
				vigil().look(RotHeartSprite.class).thing());
		hero(HeroClass.DUELIST, ItemSpriteSheet.SUNDIAL,
				rescue(MissionSprites.Villager.class),
				calm(20).image(ItemSpriteSheet.TOMB),
				rescue(MissionSprites.Woman.class));
		hero(HeroClass.CLERIC, ItemSpriteSheet.RING_DIAMOND,
				calm(12).times(3).image(ItemSpriteSheet.CANDLE),
				offer(Want.FOOD, 1).look(MissionSprites.Pilgrim.class),
				riddle(3).look(NpcSprites.Altar.class).thing());
		hero(HeroClass.SORCERESS, ItemSpriteSheet.CLOAK_SCRAP,
				find(3, ItemSpriteSheet.SEED_SORROWMOSS),
				riddle(3).image(ItemSpriteSheet.HONEYPOT),
				offer(Want.HEALING, 1).look(MissionSprites.Patient.class));
		hero(HeroClass.EXILE, ItemSpriteSheet.WORN_KEY,
				offer(Want.FOOD, 1).look(NpcSprites.Prisoner.class),
				rescue(MissionSprites.Woman.class),
				calm(25).image(ItemSpriteSheet.EMBER));
		hero(HeroClass.NECROMANCER, ItemSpriteSheet.RING_TOPAZ,
				find(3, ItemSpriteSheet.PARCHMENT_SCRAP),
				calm(20).image(ItemSpriteSheet.TOMB),
				riddle(3).look(GhostSprite.class));
		hero(HeroClass.ELF, ForkItemSprites.FORK_WHISTLE,
				find(3, ItemSpriteSheet.STONE_SHOCK),
				riddle(3).look(NpcSprites.Altar.class).thing(),
				calm(25).image(ItemSpriteSheet.MOSSY_CLUMP));
		hero(HeroClass.GNOLL, ForkItemSprites.FORK_UNIQUE_RAT_FANG,
				offer(Want.FOOD, 1).times(2).look(GnollSprite.class),
				rescue(ShamanSprite.Purple.class),
				vigil().image(ForkItemSprites.FORK_WAR_HORN));
		hero(HeroClass.DOCTOR, ItemSpriteSheet.GUIDE_PAGE,
				riddle(1).times(3).look(MissionSprites.Patient.class),
				offer(Want.HEALING, 1).look(MissionSprites.Villager.class),
				rescue(MissionSprites.Patient.class));
		hero(HeroClass.HIGH_PRIEST, ForkItemSprites.FORK_NECKLACE,
				find(3, ItemSpriteSheet.RING_ONYX),
				calm(20).image(ItemSpriteSheet.TOMB),
				offer(Want.SCROLL, 1).look(NpcSprites.Altar.class).thing());
		hero(HeroClass.TIME_SHIFTER, ItemSpriteSheet.GUIDE_PAGE,
				find(3, ForkItemSprites.FORK_REMAINS_WATCH),
				calm(20).image(ItemSpriteSheet.SUNDIAL),
				riddle(3).look(MissionSprites.Timekeeper.class));
		hero(HeroClass.DEVOURER, ItemSpriteSheet.GUIDE_PAGE,
				find(3, ItemSpriteSheet.TORN_PAGE),
				offer(Want.FOOD, 1).look(MissionSprites.Villager.class),
				calm(20).image(ItemSpriteSheet.RATION));
		hero(HeroClass.CONJURER, ItemSpriteSheet.CLOAK_SCRAP,
				calm(10).times(3).look(MissionSprites.Spirit.class),
				riddle(3).look(MissionSprites.Spirit.class),
				rescue(MissionSprites.Spirit.class));
		hero(HeroClass.RAT_KING, ItemSpriteSheet.GUIDE_PAGE,
				offer(Want.FOOD, 1).times(3).look(RatSprite.class),
				box(ItemSpriteSheet.CRYSTAL_CHEST),
				vigil().image(ItemSpriteSheet.CROWN));

		errand(HeroClass.WARRIOR, 3, find(1, ItemSpriteSheet.RING_GARNET));
		errand(HeroClass.MAGE, 4, box(ItemSpriteSheet.CHEST));
		errand(HeroClass.ROGUE, 2, find(1, ItemSpriteSheet.POUCH));
		errand(HeroClass.HUNTRESS, 4, find(1, ItemSpriteSheet.SEED_SUNGRASS));
		errand(HeroClass.DUELIST, 7, vigil().amount(17).image(ItemSpriteSheet.LONGSWORD));
		errand(HeroClass.CLERIC, 12, offer(Want.FOOD, 1).look(MissionSprites.Soldier.class));
		errand(HeroClass.SORCERESS, 6, box(ItemSpriteSheet.POTION_JADE));
		errand(HeroClass.EXILE, 3, find(1, ForkItemSprites.FORK_CLUB));
		errand(HeroClass.NECROMANCER, 4, calm(15).look(SkeletonSprite.class));
		errand(HeroClass.ELF, 3, find(1, ItemSpriteSheet.NOISEMAKER));
		errand(HeroClass.GNOLL, 3, find(1, ForkItemSprites.FORK_NECKLACE));
		errand(HeroClass.DOCTOR, 6, box(ItemSpriteSheet.CHEST));
		errand(HeroClass.TIME_SHIFTER, 4, find(1, ItemSpriteSheet.CHEST));
		errand(HeroClass.DEVOURER, 3, find(1, ItemSpriteSheet.BERRY));
		errand(HeroClass.HIGH_PRIEST, 6, find(1, ItemSpriteSheet.CANDLE));
		errand(HeroClass.RAT_KING, 4, box(ItemSpriteSheet.PUMPKIN_PIE));
	}

	public static Task[] chapters( HeroClass cls ){
		return CHAPTERS.get(cls);
	}

	//null if nobody gives this hero an errand
	public static Task errand( HeroClass cls ){
		return ERRANDS.get(cls);
	}

	public static int keepsakeImage( HeroClass cls ){
		Integer i = KEEPSAKES.get(cls);
		return i == null ? ItemSpriteSheet.MASTERY : i;
	}

	public static Task byId( String id ){
		return BY_ID.get(id);
	}
}
