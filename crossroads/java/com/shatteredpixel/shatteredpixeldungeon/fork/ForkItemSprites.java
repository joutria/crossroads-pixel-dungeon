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

package com.shatteredpixel.shatteredpixeldungeon.fork;

//Our item sprites: the pictures in custom/items_custom.png, beyond SPD's CUSTOM_THRESHOLD.
//They used to be written inside SPD's ItemSpriteSheet; living here, SPD's file keeps a single line
//(the call to assign) and an SPD update never touches them. A new picture gets its number here and
//its size in assign(), like ItemSpriteSheet does for SPD's own.
public class ForkItemSprites {

	//SPD's ItemSpriteSheet.CUSTOM_THRESHOLD. A constant here, so that these numbers are known before
	//either class is loaded, whichever loads first (ItemSpriteSheet calls assign() while it is loading)
	private static final int CUSTOM_THRESHOLD = 10_000;

	public interface Rect { void assign( int item, int width, int height ); }

	//fork: restored wands, row 1 of custom/items_custom.png
	private static final int FORK_WANDS         = CUSTOM_THRESHOLD;
	public static final int WAND_BLINK          = FORK_WANDS+0;
	public static final int WAND_FLOCK          = FORK_WANDS+1;
	public static final int WAND_TELEPORTATION  = FORK_WANDS+2;
	public static final int WAND_AVALANCHE      = FORK_WANDS+3;

	//fork: Darkest PD artifacts, row 2 of custom/items_custom.png
	private static final int FORK_DARKEST         = CUSTOM_THRESHOLD+16;
	public static final int DARKEST_CLOAK_SHEEP     = FORK_DARKEST+0;
	public static final int DARKEST_CRACKED_COIN    = FORK_DARKEST+1;
	public static final int DARKEST_EYE_LEFT        = FORK_DARKEST+2;
	public static final int DARKEST_EYE_RIGHT       = FORK_DARKEST+3;
	public static final int DARKEST_EYES_ELDER      = FORK_DARKEST+4;
	public static final int DARKEST_GOLD_STATUE     = FORK_DARKEST+5;
	public static final int DARKEST_HAND_ELDER      = FORK_DARKEST+6;
	public static final int DARKEST_HANDLE_ABYSS    = FORK_DARKEST+7;
	public static final int DARKEST_HEART_SATAN     = FORK_DARKEST+8;
	public static final int DARKEST_MANIFOLD_SHIELD = FORK_DARKEST+9;
	public static final int DARKEST_HAND_MIDAS      = FORK_DARKEST+10;
	public static final int DARKEST_DAGGER          = FORK_DARKEST+11;
	public static final int DARKEST_LANTERN         = FORK_DARKEST+12;

	//fork: restored consumables and relics, row 3 of custom/items_custom.png
	private static final int FORK_MISC            = CUSTOM_THRESHOLD+32;
	public static final int FORK_POTION_MIGHT       = FORK_MISC+0;
	public static final int FORK_SCROLL_INFUSION    = FORK_MISC+1;
	public static final int FORK_RELIC              = FORK_MISC+2;
	public static final int FORK_BLESSING_OIL       = FORK_MISC+3;
	public static final int FORK_ECHO_SHARD         = FORK_MISC+4;

	//fork: gems, fish and the fishing rod (ideas from FATE), row 4 of custom/items_custom.png
	private static final int FORK_FATE            = CUSTOM_THRESHOLD+48;
	public static final int FORK_GEM_RUBY           = FORK_FATE+0;
	public static final int FORK_GEM_SAPPHIRE       = FORK_FATE+1;
	public static final int FORK_GEM_EMERALD        = FORK_FATE+2;
	public static final int FORK_GEM_TOPAZ          = FORK_FATE+3;
	public static final int FORK_GEM_AMETHYST       = FORK_FATE+4;
	public static final int FORK_FISH_RIVER         = FORK_FATE+5;
	public static final int FORK_FISH_ARMORED       = FORK_FATE+6;
	public static final int FORK_FISH_NIGHT         = FORK_FATE+7;
	public static final int FORK_FISH_LAVA          = FORK_FATE+8;
	public static final int FORK_FISH_GOLDEN        = FORK_FATE+9;
	public static final int FORK_FISHING_ROD        = FORK_FATE+10;
	public static final int FORK_FISH_CAVE          = FORK_FATE+11;

	//fork: unique items (idea from FATE), row 5 of custom/items_custom.png, same sizes as their base sprites
	private static final int FORK_UNIQUES         = CUSTOM_THRESHOLD+64;
	public static final int FORK_UNIQUE_RAT_FANG      = FORK_UNIQUES+0;
	public static final int FORK_UNIQUE_WINTER_SPEAR  = FORK_UNIQUES+1;
	public static final int FORK_UNIQUE_DAWN_BLADE    = FORK_UNIQUES+2;
	public static final int FORK_UNIQUE_BONEBREAKER   = FORK_UNIQUES+3;
	public static final int FORK_UNIQUE_WHISPER       = FORK_UNIQUES+4;
	public static final int FORK_UNIQUE_REAPER        = FORK_UNIQUES+5;
	public static final int FORK_UNIQUE_KINGS_HAMMER  = FORK_UNIQUES+6;
	public static final int FORK_UNIQUE_YOGS_EDGE     = FORK_UNIQUES+7;
	public static final int FORK_UNIQUE_THIEF_CLOAK   = FORK_UNIQUES+8;
	public static final int FORK_UNIQUE_THORN_MAIL    = FORK_UNIQUES+9;
	public static final int FORK_UNIQUE_DRAGON_SCALES = FORK_UNIQUES+10;
	public static final int FORK_UNIQUE_DWARVEN_WALL  = FORK_UNIQUES+11;

	//fork: items of the borrowed classes (Darkest PD and Remixed PD art), row 6 of custom/items_custom.png
	private static final int FORK_CLASSES         = CUSTOM_THRESHOLD+80;
	public static final int FORK_SORCERESS_STAFF  = FORK_CLASSES+0;
	public static final int FORK_SALT             = FORK_CLASSES+1;
	public static final int FORK_FLASK            = FORK_CLASSES+2;
	public static final int FORK_ARMOR_SORCERESS  = FORK_CLASSES+3;
	public static final int FORK_SHORT_SPEAR      = FORK_CLASSES+4;
	public static final int FORK_FLY_CUTTER       = FORK_CLASSES+5;
	public static final int FORK_GOURD            = FORK_CLASSES+6;
	public static final int FORK_ARMOR_EXILE      = FORK_CLASSES+7;
	public static final int FORK_ELVEN_BOW        = FORK_CLASSES+8;
	public static final int FORK_ELVEN_DAGGER     = FORK_CLASSES+9;
	public static final int FORK_ARMOR_ELF        = FORK_CLASSES+10;
	public static final int FORK_GRIMOIRE         = FORK_CLASSES+11;
	public static final int FORK_ARMOR_NECROMANCER= FORK_CLASSES+12;
	public static final int FORK_REMAINS_FLASK    = FORK_CLASSES+13;
	public static final int FORK_REMAINS_GOURD    = FORK_CLASSES+14;
	public static final int FORK_REMAINS_PAGE     = FORK_CLASSES+15;
	public static final int FORK_REMAINS_BOW      = FORK_CLASSES+16;

	//fork: the command whistle for allies, row 6 col 1 of custom/items_custom.png
	public static final int FORK_WHISTLE          = FORK_CLASSES+17;
	public static final int FORK_ALLY_COLLAR      = FORK_CLASSES+18;
	public static final int FORK_ALLY_BARDING     = FORK_CLASSES+19;
	public static final int FORK_ALLY_CHARM       = FORK_CLASSES+20;

	//fork: items from Renewed PD and Summoning PD, rows 7 and 8 of custom/items_custom.png
	private static final int FORK_MODS            = CUSTOM_THRESHOLD+112;
	public static final int FORK_FALX = FORK_MODS+0;
	public static final int FORK_CUTLASS = FORK_MODS+1;
	public static final int FORK_BRANDISTOCK = FORK_MODS+2;
	public static final int FORK_BRANDISTOCK_RETRACTED = FORK_MODS+3;
	public static final int FORK_SPIKED_KNUCKLES = FORK_MODS+4;
	public static final int FORK_DWARVEN_AXE = FORK_MODS+5;
	public static final int FORK_CLUB = FORK_MODS+6;
	public static final int FORK_GUANDAO = FORK_MODS+7;
	public static final int FORK_WAND_STARS = FORK_MODS+8;
	public static final int FORK_WAND_CONJURATION = FORK_MODS+9;
	public static final int FORK_WAND_REFLECTION = FORK_MODS+10;
	public static final int FORK_WAND_CRYSTAL = FORK_MODS+11;
	public static final int FORK_WAND_STENCH = FORK_MODS+12;
	public static final int FORK_BOMB_WEB = FORK_MODS+13;
	public static final int FORK_BOMB_SHOCK = FORK_MODS+14;
	public static final int FORK_BOMB_DIZZY = FORK_MODS+15;
	public static final int FORK_BOMB_DEMOLITION = FORK_MODS+16;
	public static final int FORK_HELM_GUARD = FORK_MODS+17;
	public static final int FORK_HELM_HORNED = FORK_MODS+18;
	public static final int FORK_HELM_COIF = FORK_MODS+19;
	public static final int FORK_HELM_HOOD = FORK_MODS+20;
	public static final int FORK_HELM_SAGE = FORK_MODS+21;
	public static final int FORK_HELM_HEADDRESS = FORK_MODS+22;
	public static final int FORK_HELM_CIRCLET = FORK_MODS+23;
	public static final int FORK_HELM_CROWN = FORK_MODS+24;
	public static final int FORK_HELMET_HOLDER = FORK_MODS+25;
	public static final int FORK_SHIELD_HOLDER = FORK_MODS+26;
	public static final int FORK_SHIELD_BUCKLER = FORK_MODS+27;
	public static final int FORK_SHIELD_BRACED = FORK_MODS+28;
	public static final int FORK_SHIELD_ROYAL = FORK_MODS+29;
	public static final int FORK_SHIELD_RUNE = FORK_MODS+30;
	public static final int FORK_SHIELD_CHAOS = FORK_MODS+31;
	public static final int FORK_STAFF_CRAB = FORK_MODS+36;
	public static final int FORK_STAFF_RAT = FORK_MODS+37;
	public static final int FORK_STAFF_SLIME = FORK_MODS+38;
	public static final int FORK_STAFF_SHEEP = FORK_MODS+39;
	public static final int FORK_STAFF_SKELETON = FORK_MODS+40;
	public static final int FORK_STAFF_GNOLL = FORK_MODS+41;
	public static final int FORK_STAFF_CHICKEN = FORK_MODS+42;
	public static final int FORK_STAFF_SENTRY = FORK_MODS+43;
	public static final int FORK_STAFF_WIZARD = FORK_MODS+44;
	public static final int FORK_STAFF_ROSE = FORK_MODS+45;
	public static final int FORK_STAFF_ROBOT = FORK_MODS+46;
	public static final int FORK_STAFF_FROST = FORK_MODS+47;
	public static final int FORK_STAFF_GOO = FORK_MODS+48;
	public static final int FORK_STAFF_IMP = FORK_MODS+49;
	public static final int FORK_STAFF_STORM = FORK_MODS+50;
	public static final int FORK_TOMAHAWK = FORK_MODS+51;
	public static final int FORK_WAR_HORN = FORK_MODS+52;
	public static final int FORK_ARMOR_GNOLL = FORK_MODS+53;
	public static final int FORK_REMAINS_HORN = FORK_MODS+54;
	public static final int FORK_BONE_SAW = FORK_MODS+55;
	public static final int FORK_DOCTOR_KIT = FORK_MODS+56;
	public static final int FORK_ARMOR_DOCTOR = FORK_MODS+57;
	public static final int FORK_REMAINS_VIAL = FORK_MODS+58;
	public static final int FORK_PILGRIM_STAFF = FORK_MODS+59;
	public static final int FORK_RELIQUARY = FORK_MODS+60;
	public static final int FORK_ARMOR_HIGH_PRIEST = FORK_MODS+61;
	public static final int FORK_REMAINS_RELIC = FORK_MODS+62;
	public static final int FORK_CONJURER_BOOK = FORK_MODS+63;
	public static final int FORK_ARMOR_CONJURER = FORK_MODS+64;
	public static final int FORK_REMAINS_BOOK = FORK_MODS+65;
	public static final int FORK_ROYAL_CROWN = FORK_MODS+66;
	public static final int FORK_ARMOR_RAT_KING = FORK_MODS+67;

	//fork: weapons for the families that had few, row 14 of custom/items_custom.png: SPD's own art in other colors
	private static final int FORK_WEAPONS         = CUSTOM_THRESHOLD+208;
	public static final int FORK_BUCKLER          = FORK_WEAPONS+0;
	public static final int FORK_KITE_SHIELD      = FORK_WEAPONS+1;
	public static final int FORK_STILETTO         = FORK_WEAPONS+2;
	public static final int FORK_RITUAL_DAGGER    = FORK_WEAPONS+3;
	public static final int FORK_BEARDED_AXE      = FORK_WEAPONS+4;
	public static final int FORK_PIKE             = FORK_WEAPONS+5;
	public static final int FORK_HALBERD          = FORK_WEAPONS+6;
	public static final int FORK_CLAWS            = FORK_WEAPONS+7;
	public static final int FORK_CHAIN            = FORK_WEAPONS+8;
	public static final int FORK_BARBED_WHIP      = FORK_WEAPONS+9;
	public static final int FORK_HAND_CROSSBOW    = FORK_WEAPONS+10;
	public static final int FORK_ARBALEST         = FORK_WEAPONS+11;

	//fork: results of our alchemy recipes, rows 15 and 16 of custom/items_custom.png: SPD's own art in other colors
	private static final int FORK_ALCHEMY         = CUSTOM_THRESHOLD+224;
	public static final int FORK_FISHER_STEW      = FORK_ALCHEMY+0;
	public static final int FORK_CAMP_FEAST       = FORK_ALCHEMY+1;
	public static final int FORK_CALM_TEA         = FORK_ALCHEMY+2;
	public static final int FORK_TREAT_CRAB       = FORK_ALCHEMY+3;
	public static final int FORK_TREAT_BAT        = FORK_ALCHEMY+4;
	public static final int FORK_TREAT_SALAMANDER = FORK_ALCHEMY+5;
	public static final int FORK_TREAT_SPIDER     = FORK_ALCHEMY+6;
	public static final int FORK_POISONED_BAIT    = FORK_ALCHEMY+7;
	public static final int FORK_OIL_FLASK        = FORK_ALCHEMY+8;
	public static final int FORK_PORTABLE_BARREL  = FORK_ALCHEMY+9;
	public static final int FORK_RANDOM_GEM       = FORK_ALCHEMY+10;
	public static final int FORK_PACT_SAP         = FORK_ALCHEMY+11;
	public static final int FORK_BLADE_OIL        = FORK_ALCHEMY+12; //5, in the order of Gem.Kind
	public static final int FORK_HOLY_WATER       = FORK_ALCHEMY+17;
	public static final int FORK_WEATHER_BOTTLE   = FORK_ALCHEMY+18; //3: humid, dry, fog

	//from ARranged, Cursed and Magic Ling, see tools/sprites/more_mods_icons.py; slots 245-253 are free
	private static final int FORK_MORE_MODS       = CUSTOM_THRESHOLD+256;
	public static final int FORK_BOOK_MAGIC            = FORK_MORE_MODS+0;
	public static final int FORK_BOOK_FIRE             = FORK_MORE_MODS+1;
	public static final int FORK_BOOK_FROST            = FORK_MORE_MODS+2;
	public static final int FORK_BOOK_THUNDER          = FORK_MORE_MODS+3;
	public static final int FORK_BOOK_DISINTEGRATION   = FORK_MORE_MODS+4;
	public static final int FORK_BOOK_LIGHT            = FORK_MORE_MODS+5;
	public static final int FORK_BOOK_CORROSION        = FORK_MORE_MODS+6;
	public static final int FORK_BOOK_EARTH            = FORK_MORE_MODS+7;
	public static final int FORK_BOOK_BLAST            = FORK_MORE_MODS+8;
	public static final int FORK_BOOK_CORRUPTION       = FORK_MORE_MODS+9;
	public static final int FORK_BOOK_WARDING          = FORK_MORE_MODS+10;
	public static final int FORK_BOOK_REGROWTH         = FORK_MORE_MODS+11;
	public static final int FORK_BOOK_TRANSFUSION      = FORK_MORE_MODS+12;
	public static final int FORK_VINE_ROPE             = FORK_MORE_MODS+13;
	public static final int FORK_BARRICADE             = FORK_MORE_MODS+14;
	public static final int FORK_XRAY                  = FORK_MORE_MODS+15;
	public static final int FORK_EVOLUTION             = FORK_MORE_MODS+16;
	public static final int FORK_COMPASS               = FORK_MORE_MODS+17;
	public static final int FORK_CRYSTAL_BALL          = FORK_MORE_MODS+18;
	public static final int FORK_BROKEN_GLASS          = FORK_MORE_MODS+19;
	public static final int FORK_SUSPICIOUS_KEY        = FORK_MORE_MODS+20;
	public static final int FORK_PINK_GEM              = FORK_MORE_MODS+21;
	public static final int FORK_NECKLACE              = FORK_MORE_MODS+22;
	public static final int FORK_GRINDSTONE            = FORK_MORE_MODS+23;
	public static final int FORK_LUCKY_GLOVE           = FORK_MORE_MODS+24;
	public static final int FORK_KILLER_EYE            = FORK_MORE_MODS+25;
	public static final int FORK_NEW_STEM              = FORK_MORE_MODS+26;
	public static final int FORK_MONOCULAR             = FORK_MORE_MODS+27;
	public static final int FORK_SHARED_SORROW         = FORK_MORE_MODS+28;
	public static final int FORK_FATE_DIE              = FORK_MORE_MODS+29;
	public static final int FORK_FINE_RECIPE           = FORK_MORE_MODS+30;
	public static final int FORK_STABBING_SWORD        = FORK_MORE_MODS+31;
	public static final int FORK_SHIELD_THORNS         = FORK_MORE_MODS+32;
	public static final int FORK_SHIELD_MIDAS          = FORK_MORE_MODS+33;
	public static final int FORK_SHIELD_MIRROR         = FORK_MORE_MODS+34;
	public static final int FORK_SHIELD_PLAGUE         = FORK_MORE_MODS+35;
	public static final int FORK_SHIELD_SORCERER       = FORK_MORE_MODS+36;
	public static final int FORK_SHIELD_PANIC          = FORK_MORE_MODS+37;
	public static final int FORK_SHIELD_TITAN          = FORK_MORE_MODS+38;
	public static final int FORK_PARRYING_DAGGER       = FORK_MORE_MODS+39;
	public static final int FORK_WAND_ACID             = FORK_MORE_MODS+40;
	public static final int FORK_WAND_LIFE_DRAIN       = FORK_MORE_MODS+41;
	public static final int FORK_WAND_BINDING          = FORK_MORE_MODS+42;
	public static final int FORK_WAND_VOLTAGE          = FORK_MORE_MODS+43;
	public static final int FORK_WAND_THORNVINE        = FORK_MORE_MODS+44;
	public static final int FORK_WAND_CHAOS            = FORK_MORE_MODS+45;
	public static final int FORK_CUP_SUFFERING         = FORK_MORE_MODS+46;
	public static final int FORK_GARB_RETRIBUTION      = FORK_MORE_MODS+47;
	public static final int FORK_TOME_GREED            = FORK_MORE_MODS+48;
	public static final int FORK_PENDANT_FIRE          = FORK_MORE_MODS+49;
	public static final int FORK_PENDANT_WATER         = FORK_MORE_MODS+50;
	public static final int FORK_PENDANT_POISON        = FORK_MORE_MODS+51;
	public static final int FORK_PENDANT_ICE           = FORK_MORE_MODS+52;
	public static final int FORK_PENDANT_SHADOW        = FORK_MORE_MODS+53;
	public static final int FORK_UNIQUE_THONOTH        = FORK_MORE_MODS+54;
	public static final int FORK_UNIQUE_LORSION        = FORK_MORE_MODS+55;
	public static final int FORK_UNIQUE_MARACAR        = FORK_MORE_MODS+56;
	public static final int FORK_UNIQUE_NEPTUNE        = FORK_MORE_MODS+57;
	public static final int FORK_UNIQUE_NAHU           = FORK_MORE_MODS+58;

	//fork: the token pouch and its icon for tabs, at the end of custom/items_custom.png
	public static final int FORK_TOKEN_POUCH      = CUSTOM_THRESHOLD+254;
	public static final int FORK_TOKEN_ICON       = CUSTOM_THRESHOLD+255;

	//fork: the items that wink at famous games (fork/nods)
	private static final int FORK_NODS            = CUSTOM_THRESHOLD+315;
	public static final int NOD_MUSHROOM          = FORK_NODS+0;
	public static final int NOD_CHICKEN           = FORK_NODS+1;
	public static final int NOD_COLA              = FORK_NODS+2;
	public static final int NOD_CAP               = FORK_NODS+3;
	public static final int NOD_BALL              = FORK_NODS+4;
	public static final int NOD_ARROW             = FORK_NODS+5;
	public static final int NOD_BOX               = FORK_NODS+6;
	public static final int NOD_CROWBAR           = FORK_NODS+7;
	public static final int NOD_PIECE             = FORK_NODS+8;
	public static final int NOD_PILL              = FORK_NODS+9;
	public static final int NOD_CUBE              = FORK_NODS+10;
	public static final int NOD_PASS              = FORK_NODS+11;
	public static final int NOD_FLASK             = FORK_NODS+12;
	public static final int NOD_FLASK_EMPTY       = FORK_NODS+13;
	public static final int NOD_CAKE              = FORK_NODS+14;
	public static final int NOD_PICK              = FORK_NODS+15;
	public static final int NOD_SHOUT             = FORK_NODS+16;
	public static final int NOD_WHIP              = FORK_NODS+17;
	public static final int NOD_HAT               = FORK_NODS+18;
	public static final int NOD_DONGFUS           = FORK_NODS+19;
	public static final int NOD_SWORD             = FORK_NODS+20;
	public static final int NOD_BUSTER            = FORK_NODS+21;
	public static final int NOD_CANNON            = FORK_NODS+22;
	public static final int NOD_GFB               = FORK_NODS+23;
	public static final int NOD_ROPE              = FORK_NODS+24; //two and three strands follow
	public static final int NOD_CACAO             = FORK_NODS+27;
	public static final int NOD_CACAO_GOLD        = FORK_NODS+28;
	public static final int NOD_OCHRE             = FORK_NODS+29;
	public static final int NOD_ZENITH            = FORK_NODS+30;
	public static final int NOD_DOT               = FORK_NODS+31;
	public static final int FORK_PENDANT_FIVE     = FORK_NODS+32;
	public static final int FORK_GAUNTLET         = FORK_NODS+33;
	public static final int FORK_RADIANT_ANKH     = FORK_NODS+34;

	//fork: time shifter. The slots before these are free for the updates made at the same time
	public static final int FORK_TIME = CUSTOM_THRESHOLD+400;
	public static final int FORK_MINUTE_HAND        = FORK_TIME;
	public static final int FORK_SLOW               = FORK_TIME+1;
	public static final int FORK_REWIND             = FORK_TIME+2;
	public static final int FORK_SAND               = FORK_TIME+3;
	public static final int FORK_ARMOR_TIME_SHIFTER = FORK_TIME+4;
	public static final int FORK_REMAINS_WATCH      = FORK_TIME+5;
	public static final int FORK_MINUTE_HAND_TOCK   = FORK_TIME+6;

	//fork: what the holidays leave (fork/seasons)
	private static final int FORK_SEASONS = CUSTOM_THRESHOLD+416;
	public static final int SEASON_PRESENT      = FORK_SEASONS+0;
	public static final int SEASON_COAL         = FORK_SEASONS+1;
	public static final int SEASON_CANDLE       = FORK_SEASONS+2;
	public static final int SEASON_DOLL         = FORK_SEASONS+3;
	public static final int SEASON_FIRECRACKERS = FORK_SEASONS+4;
	public static final int SEASON_CORNSTARCH   = FORK_SEASONS+5;
	public static final int SEASON_EGG          = FORK_SEASONS+6;
	public static final int SEASON_SWEET        = FORK_SEASONS+7;
	public static final int SEASON_MASK         = FORK_SEASONS+8;
	public static final int SEASON_CALENDAR     = FORK_SEASONS+9;
	public static final int SEASON_BEANS        = FORK_SEASONS+10;
	public static final int SEASON_COOKIES      = FORK_SEASONS+11;
	public static final int SEASON_SPROUTS      = FORK_SEASONS+12;
	public static final int SEASON_POWDER       = FORK_SEASONS+13;
	public static final int SEASON_WATER        = FORK_SEASONS+14;
	public static final int SEASON_FLOWERS      = FORK_SEASONS+15;
	public static final int SEASON_KITE         = FORK_SEASONS+16;
	public static final int SEASON_DAISIES      = FORK_SEASONS+17;
	public static final int SEASON_MOONCAKE     = FORK_SEASONS+18;
	public static final int SEASON_LAMP         = FORK_SEASONS+19;
	public static final int SEASON_PETALS       = FORK_SEASONS+20;
	public static final int SEASON_TOP          = FORK_SEASONS+21;
	//Santa's workshop: the arrows of the elf look, and its bell
	private static final int FORK_WORKSHOP = CUSTOM_THRESHOLD+438;
	public static final int WORKSHOP_CANE       = FORK_WORKSHOP+0;
	public static final int WORKSHOP_BELL       = FORK_WORKSHOP+1;

	//Lantern Night (fork/lantern), row 29 of custom/items_custom.png
	//the Devourer: fork/classes/devour. The powers go in the order of BossPower.Boss
	private static final int FORK_DEVOUR = CUSTOM_THRESHOLD+463;
	public static final int FORK_BELLY          = FORK_DEVOUR;
	public static final int FORK_REMAINS_FOOD   = FORK_DEVOUR+1;
	public static final int FORK_REMAINS_BAD    = FORK_DEVOUR+2;
	public static final int FORK_REMAINS_BOSS   = FORK_DEVOUR+3;
	public static final int FORK_SWALLOW        = FORK_DEVOUR+4;
	public static final int FORK_ARMOR_DEVOURER = FORK_DEVOUR+5;
	public static final int FORK_REMAINS_BONE   = FORK_DEVOUR+6;
	public static final int FORK_BOSS_POWERS    = FORK_DEVOUR+7;

	private static final int FORK_LANTERN = CUSTOM_THRESHOLD+448;
	public static final int LANTERN_RED              = FORK_LANTERN+0;
	public static final int LANTERN_PAPER            = FORK_LANTERN+1;
	public static final int LANTERN_OIL              = FORK_LANTERN+2;
	public static final int LANTERN_ENVELOPE         = FORK_LANTERN+3;
	public static final int LANTERN_FLOUR            = FORK_LANTERN+4;
	public static final int LANTERN_PORK             = FORK_LANTERN+5;
	public static final int LANTERN_GREENS           = FORK_LANTERN+6;
	public static final int LANTERN_FISH             = FORK_LANTERN+7;
	public static final int LANTERN_SHRIMP           = FORK_LANTERN+8;
	public static final int LANTERN_SESAME           = FORK_LANTERN+9;
	public static final int LANTERN_DUMPLINGS        = FORK_LANTERN+10;
	public static final int LANTERN_GREEN_DUMPLINGS  = FORK_LANTERN+11;
	public static final int LANTERN_STEAMED_FISH     = FORK_LANTERN+12;
	public static final int LANTERN_SHRIMP_DUMPLINGS = FORK_LANTERN+13;
	public static final int LANTERN_RICE_BALLS       = FORK_LANTERN+14;

	//called once, by ItemSpriteSheet's static block, with its own assignItemRect
	public static void assign( Rect r ){
		if (com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.CUSTOM_THRESHOLD != CUSTOM_THRESHOLD){
			throw new IllegalStateException("ItemSpriteSheet.CUSTOM_THRESHOLD changed, update ForkItemSprites");
		}
		{
			for (int i = FORK_WANDS; i < FORK_WANDS+4; i++)
				r.assign(i, 14, 14);
		}
		{
			for (int i = FORK_DARKEST; i < FORK_DARKEST+16; i++)
				r.assign(i, 16, 16);
		}
		{
			for (int i = FORK_MISC; i < FORK_MISC+16; i++)
				r.assign(i, 16, 16);
		}
		{
			for (int i = FORK_FATE; i < FORK_FATE+16; i++)
				r.assign(i, 16, 16);
		}
		{
			r.assign(FORK_UNIQUE_RAT_FANG, 12, 13);
			r.assign(FORK_UNIQUE_WINTER_SPEAR, 16, 16);
			r.assign(FORK_UNIQUE_DAWN_BLADE, 14, 14);
			r.assign(FORK_UNIQUE_BONEBREAKER, 15, 15);
			r.assign(FORK_UNIQUE_WHISPER, 14, 15);
			r.assign(FORK_UNIQUE_REAPER, 14, 15);
			r.assign(FORK_UNIQUE_KINGS_HAMMER, 16, 16);
			r.assign(FORK_UNIQUE_YOGS_EDGE, 16, 16);
			r.assign(FORK_UNIQUE_THIEF_CLOAK, 14, 13);
			r.assign(FORK_UNIQUE_THORN_MAIL, 14, 12);
			r.assign(FORK_UNIQUE_DRAGON_SCALES, 14, 11);
			r.assign(FORK_UNIQUE_DWARVEN_WALL, 12, 12);
		}
		{
			r.assign(FORK_SORCERESS_STAFF, 15, 16);
			r.assign(FORK_SALT, 13, 7);
			r.assign(FORK_FLASK, 9, 16);
			r.assign(FORK_ARMOR_SORCERESS, 14, 14);
			r.assign(FORK_SHORT_SPEAR, 14, 14);
			r.assign(FORK_FLY_CUTTER, 11, 16);
			r.assign(FORK_GOURD, 15, 15);
			r.assign(FORK_ARMOR_EXILE, 15, 15);
			r.assign(FORK_ELVEN_BOW, 15, 15);
			r.assign(FORK_ELVEN_DAGGER, 13, 13);
			r.assign(FORK_ARMOR_ELF, 12, 15);
			r.assign(FORK_GRIMOIRE, 13, 16);
			r.assign(FORK_ARMOR_NECROMANCER, 12, 13);
			r.assign(FORK_REMAINS_FLASK, 9, 16);
			r.assign(FORK_REMAINS_GOURD, 15, 15);
			r.assign(FORK_REMAINS_PAGE, 11, 13);
			r.assign(FORK_REMAINS_BOW, 12, 9);
		}
		{
			r.assign(FORK_WHISTLE, 16, 16);
			r.assign(FORK_ALLY_COLLAR, 12, 12);
			r.assign(FORK_ALLY_BARDING, 14, 11);
			r.assign(FORK_ALLY_CHARM, 9, 13);
		}
		{
			r.assign(FORK_FALX, 10, 14);
			r.assign(FORK_CUTLASS, 14, 16);
			r.assign(FORK_BRANDISTOCK, 15, 14);
			r.assign(FORK_BRANDISTOCK_RETRACTED, 15, 14);
			r.assign(FORK_SPIKED_KNUCKLES, 15, 11);
			r.assign(FORK_DWARVEN_AXE, 15, 15);
			r.assign(FORK_CLUB, 14, 14);
			r.assign(FORK_GUANDAO, 16, 16);
			r.assign(FORK_WAND_STARS, 14, 14);
			r.assign(FORK_WAND_CONJURATION, 14, 14);
			r.assign(FORK_WAND_REFLECTION, 14, 14);
			r.assign(FORK_WAND_CRYSTAL, 14, 14);
			r.assign(FORK_WAND_STENCH, 14, 14);
			r.assign(FORK_BOMB_WEB, 14, 15);
			r.assign(FORK_BOMB_SHOCK, 9, 15);
			r.assign(FORK_BOMB_DIZZY, 11, 15);
			r.assign(FORK_BOMB_DEMOLITION, 9, 15);
			//helmets, shields and their empty slots; the chaos shield has five sizes
			r.assign(FORK_HELM_GUARD, 10, 13);
			r.assign(FORK_HELM_HORNED, 14, 13);
			r.assign(FORK_HELM_COIF, 13, 14);
			r.assign(FORK_HELM_HOOD, 14, 14);
			r.assign(FORK_HELM_SAGE, 14, 12);
			r.assign(FORK_HELM_HEADDRESS, 10, 13);
			r.assign(FORK_HELM_CIRCLET, 12, 6);
			r.assign(FORK_HELM_CROWN, 11, 10);
			r.assign(FORK_HELMET_HOLDER, 10, 12);
			r.assign(FORK_SHIELD_HOLDER, 10, 12);
			r.assign(FORK_SHIELD_BUCKLER, 10, 12);
			r.assign(FORK_SHIELD_BRACED, 12, 14);
			r.assign(FORK_SHIELD_ROYAL, 14, 14);
			r.assign(FORK_SHIELD_RUNE, 13, 13);
			r.assign(FORK_SHIELD_CHAOS, 9, 9);
			r.assign(FORK_SHIELD_CHAOS+1, 9, 11);
			r.assign(FORK_SHIELD_CHAOS+2, 11, 12);
			r.assign(FORK_SHIELD_CHAOS+3, 11, 12);
			r.assign(FORK_SHIELD_CHAOS+4, 13, 14);
			r.assign(FORK_STAFF_CRAB, 14, 14);
			r.assign(FORK_STAFF_RAT, 16, 16);
			r.assign(FORK_STAFF_SLIME, 14, 14);
			r.assign(FORK_STAFF_SHEEP, 16, 16);
			r.assign(FORK_STAFF_SKELETON, 15, 15);
			r.assign(FORK_STAFF_GNOLL, 16, 16);
			r.assign(FORK_STAFF_CHICKEN, 16, 16);
			r.assign(FORK_STAFF_SENTRY, 14, 14);
			r.assign(FORK_STAFF_WIZARD, 16, 16);
			r.assign(FORK_STAFF_ROSE, 14, 14);
			r.assign(FORK_STAFF_ROBOT, 16, 16);
			r.assign(FORK_STAFF_FROST, 15, 15);
			r.assign(FORK_STAFF_GOO, 16, 16);
			r.assign(FORK_STAFF_IMP, 16, 16);
			r.assign(FORK_STAFF_STORM, 15, 15);
			r.assign(FORK_TOMAHAWK, 12, 11);
			r.assign(FORK_WAR_HORN, 16, 16);
			r.assign(FORK_ARMOR_GNOLL, 12, 11);
			r.assign(FORK_REMAINS_HORN, 13, 13);
			r.assign(FORK_BONE_SAW, 13, 12);
			r.assign(FORK_DOCTOR_KIT, 16, 15);
			r.assign(FORK_ARMOR_DOCTOR, 12, 15);
			r.assign(FORK_REMAINS_VIAL, 12, 12);
			r.assign(FORK_PILGRIM_STAFF, 16, 16);
			r.assign(FORK_RELIQUARY, 13, 14);
			r.assign(FORK_ARMOR_HIGH_PRIEST, 15, 13);
			r.assign(FORK_REMAINS_RELIC, 12, 12);
			r.assign(FORK_CONJURER_BOOK, 13, 16);
			r.assign(FORK_ARMOR_CONJURER, 13, 15);
			r.assign(FORK_REMAINS_BOOK, 13, 16);
			r.assign(FORK_ROYAL_CROWN, 16, 13);
			r.assign(FORK_ARMOR_RAT_KING, 12, 6);
		}
		{
			r.assign(FORK_BUCKLER, 16, 16);
			r.assign(FORK_KITE_SHIELD, 16, 16);
			r.assign(FORK_STILETTO, 13, 14);
			r.assign(FORK_RITUAL_DAGGER, 14, 15);
			r.assign(FORK_BEARDED_AXE, 16, 16);
			r.assign(FORK_PIKE, 16, 16);
			r.assign(FORK_HALBERD, 16, 16);
			r.assign(FORK_CLAWS, 16, 16);
			r.assign(FORK_CHAIN, 14, 14);
			r.assign(FORK_BARBED_WHIP, 14, 14);
			r.assign(FORK_HAND_CROSSBOW, 15, 15);
			r.assign(FORK_ARBALEST, 15, 15);
		}
		{
			r.assign(FORK_ALCHEMY+0, 13, 7);
			r.assign(FORK_ALCHEMY+1, 16, 11);
			r.assign(FORK_ALCHEMY+2, 9, 11);
			r.assign(FORK_ALCHEMY+3, 16, 12);
			r.assign(FORK_ALCHEMY+4, 16, 12);
			r.assign(FORK_ALCHEMY+5, 16, 12);
			r.assign(FORK_ALCHEMY+6, 16, 12);
			r.assign(FORK_ALCHEMY+7, 15, 11);
			r.assign(FORK_ALCHEMY+8, 12, 14);
			r.assign(FORK_ALCHEMY+9, 12, 14);
			r.assign(FORK_ALCHEMY+10, 16, 13);
			r.assign(FORK_ALCHEMY+11, 12, 11);
			r.assign(FORK_ALCHEMY+12, 8, 15);
			r.assign(FORK_ALCHEMY+13, 8, 15);
			r.assign(FORK_ALCHEMY+14, 8, 15);
			r.assign(FORK_ALCHEMY+15, 8, 15);
			r.assign(FORK_ALCHEMY+16, 8, 15);
			r.assign(FORK_ALCHEMY+17, 7, 16);
			r.assign(FORK_ALCHEMY+18, 12, 14);
			r.assign(FORK_ALCHEMY+19, 12, 14);
			r.assign(FORK_ALCHEMY+20, 12, 14);
		}
		{
			r.assign(FORK_MORE_MODS+0, 12, 16);
			r.assign(FORK_MORE_MODS+1, 12, 16);
			r.assign(FORK_MORE_MODS+2, 12, 16);
			r.assign(FORK_MORE_MODS+3, 12, 16);
			r.assign(FORK_MORE_MODS+4, 12, 16);
			r.assign(FORK_MORE_MODS+5, 12, 16);
			r.assign(FORK_MORE_MODS+6, 12, 16);
			r.assign(FORK_MORE_MODS+7, 12, 16);
			r.assign(FORK_MORE_MODS+8, 12, 16);
			r.assign(FORK_MORE_MODS+9, 12, 16);
			r.assign(FORK_MORE_MODS+10, 12, 16);
			r.assign(FORK_MORE_MODS+11, 12, 16);
			r.assign(FORK_MORE_MODS+12, 12, 16);
			r.assign(FORK_MORE_MODS+13, 15, 16);
			r.assign(FORK_MORE_MODS+14, 8, 16);
			r.assign(FORK_MORE_MODS+15, 11, 11);
			r.assign(FORK_MORE_MODS+16, 10, 15);
			r.assign(FORK_MORE_MODS+17, 16, 11);
			r.assign(FORK_MORE_MODS+18, 12, 14);
			r.assign(FORK_MORE_MODS+19, 14, 14);
			r.assign(FORK_MORE_MODS+20, 8, 14);
			r.assign(FORK_MORE_MODS+21, 11, 9);
			r.assign(FORK_MORE_MODS+22, 14, 15);
			r.assign(FORK_MORE_MODS+23, 14, 11);
			r.assign(FORK_MORE_MODS+24, 14, 14);
			r.assign(FORK_MORE_MODS+25, 14, 14);
			r.assign(FORK_MORE_MODS+26, 12, 12);
			r.assign(FORK_MORE_MODS+27, 14, 9);
			r.assign(FORK_MORE_MODS+28, 12, 12);
			r.assign(FORK_MORE_MODS+29, 9, 13);
			r.assign(FORK_MORE_MODS+30, 12, 14);
			r.assign(FORK_MORE_MODS+31, 16, 16);
			r.assign(FORK_MORE_MODS+32, 12, 14);
			r.assign(FORK_MORE_MODS+33, 14, 16);
			r.assign(FORK_MORE_MODS+34, 14, 14);
			r.assign(FORK_MORE_MODS+35, 16, 16);
			r.assign(FORK_MORE_MODS+36, 16, 16);
			r.assign(FORK_MORE_MODS+37, 12, 16);
			r.assign(FORK_MORE_MODS+38, 14, 16);
			r.assign(FORK_MORE_MODS+39, 15, 16);
			r.assign(FORK_MORE_MODS+40, 14, 14);
			r.assign(FORK_MORE_MODS+41, 14, 14);
			r.assign(FORK_MORE_MODS+42, 16, 16);
			r.assign(FORK_MORE_MODS+43, 14, 14);
			r.assign(FORK_MORE_MODS+44, 14, 14);
			r.assign(FORK_MORE_MODS+45, 16, 16);
			r.assign(FORK_MORE_MODS+46, 12, 15);
			r.assign(FORK_MORE_MODS+47, 16, 14);
			r.assign(FORK_MORE_MODS+48, 13, 16);
			r.assign(FORK_MORE_MODS+49, 13, 15);
			r.assign(FORK_MORE_MODS+50, 13, 15);
			r.assign(FORK_MORE_MODS+51, 13, 15);
			r.assign(FORK_MORE_MODS+52, 13, 15);
			r.assign(FORK_MORE_MODS+53, 13, 15);
			r.assign(FORK_MORE_MODS+54, 15, 16);
			r.assign(FORK_MORE_MODS+55, 13, 16);
			r.assign(FORK_MORE_MODS+56, 16, 15);
			r.assign(FORK_MORE_MODS+57, 16, 16);
			r.assign(FORK_MORE_MODS+58, 14, 14);
		}
		{
			r.assign(FORK_TOKEN_POUCH, 14, 15);
			r.assign(FORK_TOKEN_ICON, 10, 10);
		}
		{
			r.assign(FORK_NODS+0, 14, 14);
			r.assign(FORK_NODS+1, 16, 15);
			r.assign(FORK_NODS+2, 9, 16);
			r.assign(FORK_NODS+3, 14, 13);
			r.assign(FORK_NODS+4, 16, 16);
			r.assign(FORK_NODS+5, 16, 16);
			r.assign(FORK_NODS+6, 14, 14);
			r.assign(FORK_NODS+7, 12, 16);
			r.assign(FORK_NODS+8, 16, 11);
			r.assign(FORK_NODS+9, 15, 12);
			r.assign(FORK_NODS+10, 16, 16);
			r.assign(FORK_NODS+11, 16, 14);
			r.assign(FORK_NODS+12, 12, 16);
			r.assign(FORK_NODS+13, 12, 16);
			r.assign(FORK_NODS+14, 16, 16);
			r.assign(FORK_NODS+15, 16, 15);
			r.assign(FORK_NODS+16, 16, 16);
			r.assign(FORK_NODS+17, 16, 16);
			r.assign(FORK_NODS+18, 16, 16);
			r.assign(FORK_NODS+19, 14, 16);
			r.assign(FORK_NODS+20, 16, 16);
			r.assign(FORK_NODS+21, 16, 15);
			r.assign(FORK_NODS+22, 16, 16);
			r.assign(FORK_NODS+23, 16, 14);
			r.assign(FORK_NODS+24, 11, 16);
			r.assign(FORK_NODS+25, 16, 16);
			r.assign(FORK_NODS+26, 16, 16);
			r.assign(FORK_NODS+27, 13, 16);
			r.assign(FORK_NODS+28, 13, 16);
			r.assign(FORK_NODS+29, 14, 16);
			r.assign(FORK_NODS+30, 16, 16);
			r.assign(FORK_NODS+31, 10, 10);
			r.assign(FORK_NODS+32, 16, 16);
			r.assign(FORK_GAUNTLET, 14, 16);
			r.assign(FORK_RADIANT_ANKH, 14, 16);
		}
		{
			for (int i = 0; i < 7; i++) r.assign(FORK_TIME+i, 16, 16);
		}
		{
			for (int i = 0; i < 22; i++) r.assign(FORK_SEASONS+i, 16, 16);
		}
		{
			for (int i = 0; i < 2; i++) r.assign(FORK_WORKSHOP+i, 16, 16);
		}
		{
			for (int i = 0; i < 15; i++) r.assign(FORK_LANTERN+i, 16, 16);
			for (int i = 0; i < 21; i++) r.assign(FORK_DEVOUR+i, 16, 16);
		}
	}
}
