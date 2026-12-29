package com.shatteredpixel.shatteredpixeldungeon.fork.badges;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Badges.Badge;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Locale;

import static com.shatteredpixel.shatteredpixeldungeon.Badges.Badge.*;

/**
 * Where each badge sits in the sky of the journal, and which ones it is joined to. Drawn by {@link BadgeSky}.
 *
 * A new badge only needs a star() line here. One without it still shows up, in the corner of the unnamed stars.
 * Links are only a guide: any badge can be earned in any order, exactly as before.
 */
public class SkyMap {

	//distance between stars, and size of the square of sky each constellation gets
	public static final int UNIT = 23, CELL_W = 142, CELL_H = 156;
	public static final int COLS = 3, ROWS = 5;

	public enum Constellation {
		HEART     ( 0, 0, 0xFF8FB8 ),
		AMULET    ( 1, 0, 0xFFD75E ),
		SKULL     ( 2, 0, 0xB9BECF ),
		WOLF      ( 0, 1, 0x8FE08A ),
		CROWN     ( 1, 1, 0xFF9A6A ),
		CROSSROADS( 2, 1, 0xC79BFF ),
		COLOSSUS  ( 0, 2, 0xE8B07A ),
		THRESHOLD ( 1, 2, 0xFFFFFF ),
		SWORD     ( 2, 2, 0x7FC8FF ),
		CAULDRON  ( 0, 3, 0x7FE8C8 ),
		HAMMER    ( 1, 3, 0xFFB454 ),
		KEY       ( 2, 3, 0xFFE27A ),
		BOOK      ( 0, 4, 0xE0C8A0 ),
		HOURGLASS ( 1, 4, 0x9FB8FF ),
		UNNAMED   ( 2, 4, 0xA0A8B8 );

		public final int col, row, color;
		public final ArrayList<Star> stars = new ArrayList<>();

		Constellation( int col, int row, int color ){
			this.col = col;
			this.row = row;
			this.color = color;
		}

		public String title(){
			return Messages.get(SkyMap.class, name().toLowerCase(Locale.ENGLISH));
		}

		public float centerX(){ return (col + 0.5f) * CELL_W; }
		public float centerY(){ return (row + 0.5f) * CELL_H; }

		//the name is written under the drawing
		public float nameY(){ return centerY() + 2.8f * UNIT; }

		public int unlocked(){
			int n = 0;
			for (Star s : stars) if (Badges.isUnlocked(s.badge)) n++;
			return n;
		}
	}

	public static class Star {
		public final Badge badge;
		public final Constellation in;
		public final float x, y; //center, in the sky
		public final ArrayList<Star> links = new ArrayList<>();
		//the first star of its constellation, which is always in sight
		public final boolean first;

		private Star( Badge badge, Constellation in, float x, float y ){
			this.badge = badge;
			this.in = in;
			this.x = Math.round(in.centerX() + x * UNIT);
			this.y = Math.round(in.centerY() + y * UNIT);
			first = in.stars.isEmpty();
			in.stars.add(this);
		}

		//what a locked badge is shows once a star next to it shines
		public boolean revealed(){
			if (first || Badges.isUnlocked(badge)) return true;
			for (Star s : links) if (Badges.isUnlocked(s.badge)) return true;
			return false;
		}
	}

	private static final EnumMap<Badge, Star> STARS = new EnumMap<>(Badge.class);
	//faint paths between constellations, just for the drawing
	public static final ArrayList<Star[]> PATHS = new ArrayList<>();

	public static Star of( Badge badge ){
		return STARS.get(badge);
	}

	private static Constellation drawing;

	private static void star( Badge badge, double x, double y, Badge... links ){
		Star s = new Star(badge, drawing, (float) x, (float) y);
		STARS.put(badge, s);
		for (Badge b : links) join(b, badge);
	}

	private static void join( Badge a, Badge b ){
		STARS.get(a).links.add(STARS.get(b));
		STARS.get(b).links.add(STARS.get(a));
	}

	private static void path( Badge a, Badge b ){
		PATHS.add(new Star[]{ STARS.get(a), STARS.get(b) });
	}

	static {
		//the start: who goes down the stairs
		drawing = Constellation.THRESHOLD;
		star(TUTORIAL,           0,    0);
		star(UNLOCK_MAGE,        0,   -1.8, TUTORIAL);
		star(UNLOCK_ROGUE,       1.75,-0.5, TUTORIAL);
		star(UNLOCK_HUNTRESS,    1.1,  1.5, TUTORIAL);
		star(UNLOCK_DUELIST,    -1.1,  1.5, TUTORIAL);
		star(UNLOCK_CLERIC,     -1.75,-0.5, TUTORIAL);

		//fighting
		drawing = Constellation.SWORD;
		star(MONSTERS_SLAIN_1,  -2,    1.9);
		star(MONSTERS_SLAIN_2,  -1,    0.9, MONSTERS_SLAIN_1);
		star(MONSTERS_SLAIN_3,   0,   -0.1, MONSTERS_SLAIN_2);
		star(MONSTERS_SLAIN_4,   1,   -1.1, MONSTERS_SLAIN_3);
		star(MONSTERS_SLAIN_5,   2,   -2.1, MONSTERS_SLAIN_4);
		star(NO_MONSTERS_SLAIN, -1,    2.35, MONSTERS_SLAIN_1);
		star(ENEMY_HAZARDS,     -1.75, 0.1, MONSTERS_SLAIN_2);
		star(GRIM_WEAPON,       -2.4, -0.65, ENEMY_HAZARDS);
		star(PIRANHAS,          -0.2,  1.65, MONSTERS_SLAIN_2);
		star(MASTERY_COMBO,      0.6,  2.35, PIRANHAS);
		star(ALL_RARE_ENEMIES,   2.2, -0.9, MONSTERS_SLAIN_5);

		//bosses
		drawing = Constellation.CROWN;
		star(BOSS_SLAIN_1,      -2,    1.3);
		star(BOSS_SLAIN_2,      -0.7,  1.5, BOSS_SLAIN_1);
		star(BOSS_SLAIN_3,       0.7,  1.5, BOSS_SLAIN_2);
		star(BOSS_SLAIN_4,       2,    1.3, BOSS_SLAIN_3);
		star(BOSS_CHALLENGE_1,  -2.3, -0.7, BOSS_SLAIN_1);
		star(BOSS_CHALLENGE_2,  -0.95, 0.1, BOSS_SLAIN_2, BOSS_CHALLENGE_1);
		star(BOSS_CHALLENGE_3,   0.95, 0.1, BOSS_SLAIN_3);
		star(BOSS_CHALLENGE_4,   2.3, -0.7, BOSS_SLAIN_4, BOSS_CHALLENGE_3);
		star(BOSS_CHALLENGE_5,   0,   -1.9, BOSS_CHALLENGE_2, BOSS_CHALLENGE_3);
		star(BOSS_SLAIN_REMAINS,         -1.6, 2.3, BOSS_SLAIN_1);
		star(BOSS_SLAIN_1_ALL_CLASSES,    0,   2.35, BOSS_SLAIN_REMAINS);
		star(BOSS_SLAIN_3_ALL_SUBCLASSES, 1.6, 2.3, BOSS_SLAIN_3, BOSS_SLAIN_1_ALL_CLASSES);

		//ways to die
		drawing = Constellation.SKULL;
		star(DEATH_FROM_FIRE,   -1.1, -2.1);
		star(DEATH_FROM_GAS,     1.1, -2.1, DEATH_FROM_FIRE);
		star(DEATH_FROM_POISON,  2.2, -0.9, DEATH_FROM_GAS);
		star(DEATH_FROM_ENEMY_MAGIC,     1.8,  0.6, DEATH_FROM_POISON);
		star(DEATH_FROM_FRIENDLY_MAGIC,  1.1,  1.8, DEATH_FROM_ENEMY_MAGIC);
		star(DEATH_FROM_SACRIFICE,       0,    2.1, DEATH_FROM_FRIENDLY_MAGIC);
		star(DEATH_FROM_GRIM_TRAP,      -1.1,  1.8, DEATH_FROM_SACRIFICE);
		star(DEATH_FROM_FALLING,        -1.8,  0.6, DEATH_FROM_GRIM_TRAP);
		star(DEATH_FROM_HUNGER,         -2.2, -0.9, DEATH_FROM_FALLING, DEATH_FROM_FIRE);
		star(DEATH_FROM_ALL,     0,    0,   DEATH_FROM_SACRIFICE);

		//gear
		drawing = Constellation.HAMMER;
		star(ITEM_LEVEL_1,       0,    2.3);
		star(ITEM_LEVEL_2,       0,    1.4, ITEM_LEVEL_1);
		star(ITEM_LEVEL_3,       0,    0.5, ITEM_LEVEL_2);
		star(ITEM_LEVEL_4,       0,   -0.5, ITEM_LEVEL_3);
		star(ITEM_LEVEL_5,       0,   -1.8, ITEM_LEVEL_4);
		star(UNIQUE_FOUND,      -1.1, -0.5, ITEM_LEVEL_4);
		star(UNIQUE_GROWN,      -2.2, -0.5, UNIQUE_FOUND);
		star(TRINKET_REFORGED,  -1.7, -1.8, UNIQUE_GROWN, ITEM_LEVEL_5);
		star(GEM_SOCKETED,       1.1, -0.5, ITEM_LEVEL_4);
		star(GEM_RESONANCE,      2.2, -0.5, GEM_SOCKETED);
		star(GAUNTLET_FORGED,    2.2, -1.8, GEM_RESONANCE);
		star(GAUNTLET_SNAP,      1.1, -1.8, GAUNTLET_FORGED, ITEM_LEVEL_5);

		//the pot and the table
		drawing = Constellation.CAULDRON;
		star(ITEMS_CRAFTED_1,   -0.6,  2.1);
		star(ITEMS_CRAFTED_2,   -1.7,  1.4, ITEMS_CRAFTED_1);
		star(ITEMS_CRAFTED_3,   -2.2,  0.3, ITEMS_CRAFTED_2);
		star(ITEMS_CRAFTED_4,   -1.9, -0.8, ITEMS_CRAFTED_3);
		star(ITEMS_CRAFTED_5,   -0.7, -0.6, ITEMS_CRAFTED_4);
		star(FOOD_EATEN_1,       0.6,  2.1, ITEMS_CRAFTED_1);
		star(FOOD_EATEN_2,       1.7,  1.4, FOOD_EATEN_1);
		star(FOOD_EATEN_3,       2.2,  0.3, FOOD_EATEN_2);
		star(FOOD_EATEN_4,       1.9, -0.8, FOOD_EATEN_3);
		star(FOOD_EATEN_5,       0.7, -0.6, FOOD_EATEN_4, ITEMS_CRAFTED_5);
		star(CATALOG_POTIONS_SCROLLS, -0.1, -2, ITEMS_CRAFTED_5);

		//the hero grows
		drawing = Constellation.COLOSSUS;
		star(LEVEL_REACHED_1,   -0.9,  2.3);
		star(LEVEL_REACHED_2,    0,    1.2, LEVEL_REACHED_1);
		star(LEVEL_REACHED_3,    0,    0,   LEVEL_REACHED_2);
		star(LEVEL_REACHED_4,    0,   -1.1, LEVEL_REACHED_3);
		star(LEVEL_REACHED_5,    0,   -2.2, LEVEL_REACHED_4);
		star(STRENGTH_ATTAINED_1, 0.9, 2.3, LEVEL_REACHED_2);
		star(STRENGTH_ATTAINED_2, 1.1, -0.2, LEVEL_REACHED_3, STRENGTH_ATTAINED_1);
		star(STRENGTH_ATTAINED_3, 2.1, -0.7, STRENGTH_ATTAINED_2);
		star(STRENGTH_ATTAINED_4, 2.3, -1.7, STRENGTH_ATTAINED_3);
		star(STRENGTH_ATTAINED_5, 1.4, -2.3, STRENGTH_ATTAINED_4);
		star(MANY_BUFFS,         -1.4,  0.2, LEVEL_REACHED_3);

		//knowledge
		drawing = Constellation.BOOK;
		star(RESEARCHER_1,       0,    1.7);
		star(RESEARCHER_2,      -2,    1.1, RESEARCHER_1);
		star(RESEARCHER_3,      -2,   -1.2, RESEARCHER_2);
		star(RESEARCHER_4,       0,   -0.6, RESEARCHER_3, RESEARCHER_1);
		star(RESEARCHER_5,       0,   -1.9, RESEARCHER_4);
		star(CATALOG_ONE_EQUIPMENT, 2, 1.1, RESEARCHER_1);
		star(RODNEY,             2,   -1.2, CATALOG_ONE_EQUIPMENT, RESEARCHER_4);

		//time spent below
		drawing = Constellation.HOURGLASS;
		star(GAMES_PLAYED_1,     0,    0);
		star(GAMES_PLAYED_2,    -0.9, -1,   GAMES_PLAYED_1);
		star(GAMES_PLAYED_3,    -1.8, -2,   GAMES_PLAYED_2);
		star(GAMES_PLAYED_4,     0,   -2.2, GAMES_PLAYED_3);
		star(GAMES_PLAYED_5,     1.8, -2,   GAMES_PLAYED_4, GAMES_PLAYED_1);
		star(HIGH_SCORE_1,       0.9,  1,   GAMES_PLAYED_1);
		star(HIGH_SCORE_2,       1.8,  2,   HIGH_SCORE_1);
		star(HIGH_SCORE_3,       0,    2.2, HIGH_SCORE_2);
		star(HIGH_SCORE_4,      -1.8,  2,   HIGH_SCORE_3);
		star(HIGH_SCORE_5,      -0.9,  1,   HIGH_SCORE_4, GAMES_PLAYED_1);

		//treasure
		drawing = Constellation.KEY;
		star(GOLD_COLLECTED_1,   1.9,  1.9);
		star(GOLD_COLLECTED_2,   0.9,  0.9, GOLD_COLLECTED_1);
		star(GOLD_COLLECTED_3,  -0.1, -0.1, GOLD_COLLECTED_2);
		star(GOLD_COLLECTED_4,   0,   -1.5, GOLD_COLLECTED_3);
		star(GOLD_COLLECTED_5,  -1.4, -1.6, GOLD_COLLECTED_4);
		star(ALL_BAGS_BOUGHT,   -1.5, -0.2, GOLD_COLLECTED_3, GOLD_COLLECTED_5);

		//victory
		drawing = Constellation.AMULET;
		star(VICTORY,            0,    2.1);
		star(HAPPY_END,          0,    0.7, VICTORY);
		star(PACIFIST_ASCENT,    0,   -0.7, HAPPY_END);
		star(HAPPY_END_REMAINS,  0,   -2.1, PACIFIST_ASCENT);
		star(CHAMPION_1,        -1.5,  1.4, VICTORY);
		star(CHAMPION_2,        -2.2,  0,   CHAMPION_1);
		star(CHAMPION_3,        -1.5, -1.4, CHAMPION_2, HAPPY_END_REMAINS);
		star(VICTORY_RANDOM,     1.5,  1.4, VICTORY);
		star(VICTORY_ALL_CLASSES, 2.2, 0,   VICTORY_RANDOM);
		star(TAKING_THE_MICK,    1.5, -1.4, VICTORY_ALL_CLASSES, HAPPY_END_REMAINS);

		//the people below and the story
		drawing = Constellation.HEART;
		star(PEOPLE_1,           0,    2.2);
		star(OATH_KEPT,          0,    0.9, PEOPLE_1);
		star(PEOPLE_2,          -1.2,  1.2, PEOPLE_1);
		star(SAVED_ALL_RUN,     -2.2,  0,   PEOPLE_2);
		star(SAVED_EVERYONE,    -1.4, -1.6, SAVED_ALL_RUN);
		star(ERRAND_DONE,        1.2,  1.2, PEOPLE_1);
		star(MISSION_DONE,       2.2,  0,   ERRAND_DONE);
		star(ENDING_SURFACE,     1.4, -1.6, MISSION_DONE);
		star(ENDING_USED,        0.9, -0.3, MISSION_DONE);
		star(ALL_HEROES_HOME,    0,   -0.9, ENDING_USED, ENDING_SURFACE, SAVED_EVERYONE);

		//allies
		drawing = Constellation.WOLF;
		star(ALLY_1,             0,    0);
		star(ALLY_2,            -1,   -0.8, ALLY_1);
		star(ALLY_3,            -1,   -2,   ALLY_2);
		star(DRAGON_ALLY,       -2.2, -0.8, ALLY_2, ALLY_3);
		star(ALLY_GEARED,       -0.7,  1.6, ALLY_1);
		star(CAPTIVE_FREED,      1.3,  0.1, ALLY_1);
		star(MERCENARY_HIRED,    1.4,  1.6, CAPTIVE_FREED);
		star(ALLY_PACK,          2.3, -0.9, CAPTIVE_FREED);

		//the other paths
		drawing = Constellation.CROSSROADS;
		star(ZONE_FOUND,         0,    0);
		star(GAS_SHUT,          -1.1,  1,   ZONE_FOUND);
		star(ZONE_BOSS,         -1.1, -0.1, ZONE_FOUND);
		star(ALL_ZONES,         -2.3, -0.1, ZONE_BOSS);
		star(TEMPLE_CLEARED,     0,   -1.1, ZONE_FOUND);
		star(RIVAL_BOSS_SLAIN,   0,   -2.3, TEMPLE_CLEARED);
		star(ECHO_BOSS_SLAIN,    1.2, -1.7, TEMPLE_CLEARED);
		star(REGION_FOUND,       1.1,  0.1, ZONE_FOUND);
		star(REGION_BOSS,        2.3,  0.1, REGION_FOUND);
		star(ALL_REGIONS,        2.1,  1.3, REGION_BOSS);
		star(ABYSS_1,            0,    1.2, ZONE_FOUND);
		star(ABYSS_2,            0,    2.3, ABYSS_1);
		star(ABYSS_3,            1.1,  2.3, ABYSS_2);

		//whatever was forgotten above
		drawing = Constellation.UNNAMED;
		int i = 0;
		for (Badge b : EnumSet.allOf(Badge.class)){
			if (b.type == Badges.BadgeType.HIDDEN || STARS.containsKey(b)) continue;
			star(b, i % 5 - 2, i / 5 % 5 - 2);
			if (i % 5 > 0) join(drawing.stars.get(i - 1).badge, b);
			i++;
		}

		path(UNLOCK_CLERIC, STRENGTH_ATTAINED_2);
		path(UNLOCK_ROGUE, GRIM_WEAPON);
		path(UNLOCK_MAGE, BOSS_SLAIN_1_ALL_CLASSES);
		path(UNLOCK_DUELIST, TRINKET_REFORGED);
		path(BOSS_CHALLENGE_5, VICTORY);
		path(BOSS_CHALLENGE_1, ALLY_PACK);
		path(BOSS_CHALLENGE_4, ALL_ZONES);
		path(ALLY_3, PEOPLE_1);
		path(RIVAL_BOSS_SLAIN, DEATH_FROM_SACRIFICE);
		path(MISSION_DONE, CHAMPION_2);
		path(VICTORY_ALL_CLASSES, DEATH_FROM_HUNGER);
		path(ALLY_GEARED, LEVEL_REACHED_5);
		path(ABYSS_3, MONSTERS_SLAIN_5);
		path(LEVEL_REACHED_1, CATALOG_POTIONS_SCROLLS);
		path(FOOD_EATEN_3, UNIQUE_GROWN);
		path(GEM_RESONANCE, GOLD_COLLECTED_5);
		path(MASTERY_COMBO, GOLD_COLLECTED_4);
		path(ITEMS_CRAFTED_1, RESEARCHER_5);
		path(ITEM_LEVEL_1, GAMES_PLAYED_4);
		path(RODNEY, GAMES_PLAYED_3);
	}
}
