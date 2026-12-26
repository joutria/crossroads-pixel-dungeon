/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.RectF;

public class ItemSpriteSheet {

	public static final int SIZE = 16;

	public static final int TX_WIDTH = 256;
	private static final int TX_HEIGHT = 512;

	private static final int WIDTH = TX_WIDTH / SIZE;

	public static TextureFilm film = new TextureFilm( TX_WIDTH, TX_HEIGHT, SIZE, SIZE );

	//Item sprites beyond this threshold will use a separate spritesheet file that Shattered will never touch
	// This makes it easier for games based on shattered to create their own sprites while also merging changes from upstream
	public static int CUSTOM_THRESHOLD = 10_000;
	public static int CUST = CUSTOM_THRESHOLD; //shorthand

	//We assume that the second spritesheet has the same width (16 items), but it can be taller or shorter
	private static final int CUST_TX_HEIGHT = 512; //fork: 256 in SPD
	public static TextureFilm cust_film = new TextureFilm( TX_WIDTH, CUST_TX_HEIGHT, SIZE, SIZE );

	private static int xy(int x, int y){
		x -= 1; y -= 1;
		return x + WIDTH*y;
	}

	private static void assignItemRect( int item, int width, int height ){
		if (item < CUSTOM_THRESHOLD){
			int x = (item % WIDTH) * SIZE;
			int y = (item / WIDTH) * SIZE;
			film.add(item, x, y, x + width, y + height);
		} else {
			item -= CUSTOM_THRESHOLD;
			int x = (item % WIDTH) * SIZE;
			int y = (item / WIDTH) * SIZE;
			cust_film.add(item, x, y, x + width, y + height);
		}
	}

	public static String getTex(int item){
		if (item < CUSTOM_THRESHOLD){
			return Assets.Sprites.ITEMS;
		} else {
			return Assets.Custom.ITEMS_CUSTOM;
		}
	}

	public static TextureFilm getFilm(int item){
		if (item < CUSTOM_THRESHOLD){
			return film;
		} else {
			return cust_film;
		}
	}

	public static RectF getFrame(int item){
		if (item < CUSTOM_THRESHOLD){
			return film.get(item);
		} else {
			return cust_film.get(item-CUSTOM_THRESHOLD);
		}
	}

	private static final int PLACEHOLDERS   =                               xy(1, 1);   //18 slots
	//SOMETHING is the default item sprite at position 0. May show up ingame if there are bugs.
	public static final int SOMETHING       = PLACEHOLDERS+0;
	public static final int WEAPON_HOLDER   = PLACEHOLDERS+1;
	public static final int ARMOR_HOLDER    = PLACEHOLDERS+2;
	public static final int MISSILE_HOLDER  = PLACEHOLDERS+3;
	public static final int WAND_HOLDER     = PLACEHOLDERS+4;
	public static final int RING_HOLDER     = PLACEHOLDERS+5;
	public static final int ARTIFACT_HOLDER = PLACEHOLDERS+6;
	public static final int TRINKET_HOLDER  = PLACEHOLDERS+7;
	public static final int FOOD_HOLDER     = PLACEHOLDERS+8;
	public static final int BOMB_HOLDER     = PLACEHOLDERS+9;
	public static final int POTION_HOLDER   = PLACEHOLDERS+10;
	public static final int SEED_HOLDER     = PLACEHOLDERS+11;
	public static final int SCROLL_HOLDER   = PLACEHOLDERS+12;
	public static final int STONE_HOLDER    = PLACEHOLDERS+13;
	public static final int ELIXIR_HOLDER   = PLACEHOLDERS+14;
	public static final int SPELL_HOLDER    = PLACEHOLDERS+15;
	public static final int MOB_HOLDER      = PLACEHOLDERS+16;
	public static final int DOCUMENT_HOLDER = PLACEHOLDERS+17;
	static{
		assignItemRect(SOMETHING,       8,  13);
		assignItemRect(WEAPON_HOLDER,   14, 14);
		assignItemRect(ARMOR_HOLDER,    14, 12);
		assignItemRect(MISSILE_HOLDER,  15, 15);
		assignItemRect(WAND_HOLDER,     14, 14);
		assignItemRect(RING_HOLDER,     8,  10);
		assignItemRect(ARTIFACT_HOLDER, 15, 15);
		assignItemRect(TRINKET_HOLDER,  16, 11);
		assignItemRect(FOOD_HOLDER,     15, 11);
		assignItemRect(BOMB_HOLDER,     10, 13);
		assignItemRect(POTION_HOLDER,   12, 14);
		assignItemRect(SEED_HOLDER,     10, 10);
		assignItemRect(SCROLL_HOLDER,   15, 14);
		assignItemRect(STONE_HOLDER,    14, 12);
		assignItemRect(ELIXIR_HOLDER,   12, 14);
		assignItemRect(SPELL_HOLDER,    8,  16);
		assignItemRect(MOB_HOLDER,      15, 14);
		assignItemRect(DOCUMENT_HOLDER, 10, 11);
	}

	private static final int UNCOLLECTIBLE  =                               xy(3, 2);   //14 slots
	public static final int GOLD            = UNCOLLECTIBLE+0;
	public static final int ENERGY          = UNCOLLECTIBLE+1;

	public static final int DEWDROP         = UNCOLLECTIBLE+3;
	public static final int PETAL           = UNCOLLECTIBLE+4;
	public static final int SANDBAG         = UNCOLLECTIBLE+5;
	public static final int SPIRIT_ARROW    = UNCOLLECTIBLE+6;
	
	public static final int TENGU_BOMB      = UNCOLLECTIBLE+8;
	public static final int TENGU_SHOCKER   = UNCOLLECTIBLE+9;
	public static final int GEO_BOULDER     = UNCOLLECTIBLE+10;
	static{
		assignItemRect(GOLD,        15, 13);
		assignItemRect(ENERGY,      16, 16);

		assignItemRect(DEWDROP,     10,  9);
		assignItemRect(PETAL,        8,  8);
		assignItemRect(SANDBAG,     10, 10);
		assignItemRect(SPIRIT_ARROW,11, 11);
		
		assignItemRect(TENGU_BOMB,      10, 10);
		assignItemRect(TENGU_SHOCKER,   10, 10);
		assignItemRect(GEO_BOULDER,     16, 15);
	}

	private static final int CONTAINERS     =                               xy(1, 3);   //16 slots
	public static final int BONES           = CONTAINERS+0;
	public static final int REMAINS         = CONTAINERS+1;
	public static final int TOMB            = CONTAINERS+2;
	public static final int GRAVE           = CONTAINERS+3;
	public static final int CHEST           = CONTAINERS+4;
	public static final int LOCKED_CHEST    = CONTAINERS+5;
	public static final int CRYSTAL_CHEST   = CONTAINERS+6;
	public static final int EBONY_CHEST     = CONTAINERS+7;
	static{
		assignItemRect(BONES,           14, 11);
		assignItemRect(REMAINS,         14, 11);
		assignItemRect(TOMB,            14, 15);
		assignItemRect(GRAVE,           14, 15);
		assignItemRect(CHEST,           16, 14);
		assignItemRect(LOCKED_CHEST,    16, 14);
		assignItemRect(CRYSTAL_CHEST,   16, 14);
		assignItemRect(EBONY_CHEST,     16, 14);
	}

	private static final int MISC_CONSUMABLE =                              xy(1, 4);   //32 slots
	public static final int ANKH            = MISC_CONSUMABLE +0;
	public static final int STYLUS          = MISC_CONSUMABLE +1;
	public static final int SEAL            = MISC_CONSUMABLE +2;
	public static final int TORCH           = MISC_CONSUMABLE +3;
	public static final int BEACON          = MISC_CONSUMABLE +4;
	public static final int HONEYPOT        = MISC_CONSUMABLE +5;
	public static final int SHATTPOT        = MISC_CONSUMABLE +6;
	public static final int IRON_KEY        = MISC_CONSUMABLE +7;
	public static final int GOLDEN_KEY      = MISC_CONSUMABLE +8;
	public static final int CRYSTAL_KEY     = MISC_CONSUMABLE +9;
	public static final int WORN_KEY        = MISC_CONSUMABLE +10;
	public static final int MASK            = MISC_CONSUMABLE +11;
	public static final int CROWN           = MISC_CONSUMABLE +12;
	public static final int AMULET          = MISC_CONSUMABLE +13;
	public static final int MASTERY         = MISC_CONSUMABLE +14;
	public static final int KIT             = MISC_CONSUMABLE +15;
	public static final int SEAL_SHARD      = MISC_CONSUMABLE +16;
	public static final int BROKEN_STAFF    = MISC_CONSUMABLE +17;
	public static final int CLOAK_SCRAP     = MISC_CONSUMABLE +18;
	public static final int BOW_FRAGMENT    = MISC_CONSUMABLE +19;
	public static final int BROKEN_HILT     = MISC_CONSUMABLE +20;
	public static final int TORN_PAGE       = MISC_CONSUMABLE +21;
	public static final int TRINKET_CATA    = MISC_CONSUMABLE +22;

	static{
		assignItemRect(ANKH,            10, 16);
		assignItemRect(STYLUS,          12, 13);
		
		assignItemRect(SEAL,            13, 13);
		assignItemRect(TORCH,           12, 15);
		assignItemRect(BEACON,          16, 15);
		
		assignItemRect(HONEYPOT,        14, 12);
		assignItemRect(SHATTPOT,        14, 12);
		assignItemRect(IRON_KEY,        8,  14);
		assignItemRect(GOLDEN_KEY,      8,  14);
		assignItemRect(CRYSTAL_KEY,     8,  14);
		assignItemRect(WORN_KEY,        8,  14);
		assignItemRect(MASK,            11,  9);
		assignItemRect(CROWN,           13,  7);
		assignItemRect(AMULET,          16, 16);
		assignItemRect(MASTERY,         13, 16);
		assignItemRect(KIT,             16, 15);

		assignItemRect(SEAL_SHARD,      12, 12);
		assignItemRect(BROKEN_STAFF,    14, 10);
		assignItemRect(CLOAK_SCRAP,      9,  9);
		assignItemRect(BOW_FRAGMENT,    12,  9);
		assignItemRect(BROKEN_HILT,      9,  9);
		assignItemRect(TORN_PAGE,       11, 13);

		assignItemRect(TRINKET_CATA,    12, 11);
	}
	
	private static final int BOMBS          =                               xy(1, 6);   //16 slots
	public static final int BOMB            = BOMBS+0;
	public static final int DBL_BOMB        = BOMBS+1;
	public static final int FIRE_BOMB       = BOMBS+2;
	public static final int FROST_BOMB      = BOMBS+3;
	public static final int REGROWTH_BOMB   = BOMBS+4;
	public static final int SMOKE_BOMB      = BOMBS+5;
	public static final int FLASHBANG       = BOMBS+6;
	public static final int HOLY_BOMB       = BOMBS+7;
	public static final int WOOLY_BOMB      = BOMBS+8;
	public static final int NOISEMAKER      = BOMBS+9;
	public static final int ARCANE_BOMB     = BOMBS+10;
	public static final int SHRAPNEL_BOMB   = BOMBS+11;
	
	static{
		assignItemRect(BOMB,            10, 13);
		assignItemRect(DBL_BOMB,        14, 13);
		assignItemRect(FIRE_BOMB,       13, 12);
		assignItemRect(FROST_BOMB,      13, 12);
		assignItemRect(REGROWTH_BOMB,   13, 12);
		assignItemRect(SMOKE_BOMB,      13, 12);
		assignItemRect(FLASHBANG,       10, 13);
		assignItemRect(HOLY_BOMB,       10, 13);
		assignItemRect(WOOLY_BOMB,      10, 13);
		assignItemRect(NOISEMAKER,      10, 13);
		assignItemRect(ARCANE_BOMB,     10, 13);
		assignItemRect(SHRAPNEL_BOMB,   10, 13);
	}

	private static final int WEP_TIER1      =                               xy(1, 7);   //8 slots
	public static final int WORN_SHORTSWORD = WEP_TIER1+0;
	public static final int CUDGEL          = WEP_TIER1+1;
	public static final int GLOVES          = WEP_TIER1+2;
	public static final int RAPIER          = WEP_TIER1+3;
	public static final int DAGGER          = WEP_TIER1+4;
	public static final int MAGES_STAFF     = WEP_TIER1+5;
	static{
		assignItemRect(WORN_SHORTSWORD, 13, 13);
		assignItemRect(CUDGEL,          15, 15);
		assignItemRect(GLOVES,          12, 16);
		assignItemRect(RAPIER,          13, 14);
		assignItemRect(DAGGER,          12, 13);
		assignItemRect(MAGES_STAFF,     15, 16);
	}

	private static final int WEP_TIER2      =                               xy(9, 7);   //8 slots
	public static final int SHORTSWORD      = WEP_TIER2+0;
	public static final int HAND_AXE        = WEP_TIER2+1;
	public static final int SPEAR           = WEP_TIER2+2;
	public static final int QUARTERSTAFF    = WEP_TIER2+3;
	public static final int DIRK            = WEP_TIER2+4;
	public static final int SICKLE          = WEP_TIER2+5;
	static{
		assignItemRect(SHORTSWORD,      13, 13);
		assignItemRect(HAND_AXE,        12, 14);
		assignItemRect(SPEAR,           16, 16);
		assignItemRect(QUARTERSTAFF,    16, 16);
		assignItemRect(DIRK,            13, 14);
		assignItemRect(SICKLE,          15, 15);
	}

	private static final int WEP_TIER3      =                               xy(1, 8);   //8 slots
	public static final int SWORD           = WEP_TIER3+0;
	public static final int MACE            = WEP_TIER3+1;
	public static final int SCIMITAR        = WEP_TIER3+2;
	public static final int ROUND_SHIELD    = WEP_TIER3+3;
	public static final int SAI             = WEP_TIER3+4;
	public static final int WHIP            = WEP_TIER3+5;
	static{
		assignItemRect(SWORD,           14, 14);
		assignItemRect(MACE,            15, 15);
		assignItemRect(SCIMITAR,        13, 16);
		assignItemRect(ROUND_SHIELD,    16, 16);
		assignItemRect(SAI,             16, 16);
		assignItemRect(WHIP,            14, 14);
	}

	private static final int WEP_TIER4      =                               xy(9, 8);   //8 slots
	public static final int LONGSWORD       = WEP_TIER4+0;
	public static final int BATTLE_AXE      = WEP_TIER4+1;
	public static final int FLAIL           = WEP_TIER4+2;
	public static final int RUNIC_BLADE     = WEP_TIER4+3;
	public static final int ASSASSINS_BLADE = WEP_TIER4+4;
	public static final int CROSSBOW        = WEP_TIER4+5;
	public static final int KATANA          = WEP_TIER4+6;
	static{
		assignItemRect(LONGSWORD,       15, 15);
		assignItemRect(BATTLE_AXE,      16, 16);
		assignItemRect(FLAIL,           14, 14);
		assignItemRect(RUNIC_BLADE,     14, 14);
		assignItemRect(ASSASSINS_BLADE, 14, 15);
		assignItemRect(CROSSBOW,        15, 15);
		assignItemRect(KATANA,          15, 16);
	}

	private static final int WEP_TIER5      =                               xy(1, 9);   //8 slots
	public static final int GREATSWORD      = WEP_TIER5+0;
	public static final int WAR_HAMMER      = WEP_TIER5+1;
	public static final int GLAIVE          = WEP_TIER5+2;
	public static final int GREATAXE        = WEP_TIER5+3;
	public static final int GREATSHIELD     = WEP_TIER5+4;
	public static final int GAUNTLETS       = WEP_TIER5+5;
	public static final int WAR_SCYTHE      = WEP_TIER5+6;
	static{
		assignItemRect(GREATSWORD,  16, 16);
		assignItemRect(WAR_HAMMER,  16, 16);
		assignItemRect(GLAIVE,      16, 16);
		assignItemRect(GREATAXE,    12, 16);
		assignItemRect(GREATSHIELD, 12, 16);
		assignItemRect(GAUNTLETS,   13, 15);
		assignItemRect(WAR_SCYTHE,  14, 15);
	}

	                                                                                    //8 free slots

	private static final int MISSILE_WEP    =                               xy(1, 10);  //16 slots. 3 per tier + bow
	public static final int SPIRIT_BOW      = MISSILE_WEP+0;
	
	public static final int THROWING_SPIKE  = MISSILE_WEP+1;
	public static final int THROWING_KNIFE  = MISSILE_WEP+2;
	public static final int THROWING_STONE  = MISSILE_WEP+3;
	
	public static final int FISHING_SPEAR   = MISSILE_WEP+4;
	public static final int SHURIKEN        = MISSILE_WEP+5;
	public static final int THROWING_CLUB   = MISSILE_WEP+6;
	
	public static final int THROWING_SPEAR  = MISSILE_WEP+7;
	public static final int BOLAS           = MISSILE_WEP+8;
	public static final int KUNAI           = MISSILE_WEP+9;
	
	public static final int JAVELIN         = MISSILE_WEP+10;
	public static final int TOMAHAWK        = MISSILE_WEP+11;
	public static final int BOOMERANG       = MISSILE_WEP+12;
	
	public static final int TRIDENT         = MISSILE_WEP+13;
	public static final int THROWING_HAMMER = MISSILE_WEP+14;
	public static final int FORCE_CUBE      = MISSILE_WEP+15;
	
	static{
		assignItemRect(SPIRIT_BOW,      16, 16);
		
		assignItemRect(THROWING_SPIKE,  11, 10);
		assignItemRect(THROWING_KNIFE,  12, 13);
		assignItemRect(THROWING_STONE,  12, 10);
		
		assignItemRect(FISHING_SPEAR,   11, 11);
		assignItemRect(SHURIKEN,        12, 12);
		assignItemRect(THROWING_CLUB,   12, 12);
		
		assignItemRect(THROWING_SPEAR,  13, 13);
		assignItemRect(BOLAS,           15, 14);
		assignItemRect(KUNAI,           15, 15);
		
		assignItemRect(JAVELIN,         16, 16);
		assignItemRect(TOMAHAWK,        13, 13);
		assignItemRect(BOOMERANG,       14, 14);
		
		assignItemRect(TRIDENT,         16, 16);
		assignItemRect(THROWING_HAMMER, 12, 12);
		assignItemRect(FORCE_CUBE,      11, 12);
	}
	
	public static final int DARTS    =                                      xy(1, 11);  //16 slots
	public static final int DART            = DARTS+0;
	public static final int ROT_DART        = DARTS+1;
	public static final int INCENDIARY_DART = DARTS+2;
	public static final int ADRENALINE_DART = DARTS+3;
	public static final int HEALING_DART    = DARTS+4;
	public static final int CHILLING_DART   = DARTS+5;
	public static final int SHOCKING_DART   = DARTS+6;
	public static final int POISON_DART     = DARTS+7;
	public static final int CLEANSING_DART  = DARTS+8;
	public static final int PARALYTIC_DART  = DARTS+9;
	public static final int HOLY_DART       = DARTS+10;
	public static final int DISPLACING_DART = DARTS+11;
	public static final int BLINDING_DART   = DARTS+12;
	static {
		for (int i = DARTS; i < DARTS+16; i++)
			assignItemRect(i, 15, 15);
	}
	
	private static final int ARMOR          =                               xy(1, 12);  //16 slots
	public static final int ARMOR_CLOTH     = ARMOR+0;
	public static final int ARMOR_LEATHER   = ARMOR+1;
	public static final int ARMOR_MAIL      = ARMOR+2;
	public static final int ARMOR_SCALE     = ARMOR+3;
	public static final int ARMOR_PLATE     = ARMOR+4;
	public static final int ARMOR_WARRIOR   = ARMOR+5;
	public static final int ARMOR_MAGE      = ARMOR+6;
	public static final int ARMOR_ROGUE     = ARMOR+7;
	public static final int ARMOR_HUNTRESS  = ARMOR+8;
	public static final int ARMOR_DUELIST   = ARMOR+9;
	public static final int ARMOR_CLERIC    = ARMOR+10;
	static{
		assignItemRect(ARMOR_CLOTH,     15, 12);
		assignItemRect(ARMOR_LEATHER,   14, 13);
		assignItemRect(ARMOR_MAIL,      14, 12);
		assignItemRect(ARMOR_SCALE,     14, 11);
		assignItemRect(ARMOR_PLATE,     12, 12);
		assignItemRect(ARMOR_WARRIOR,   12, 12);
		assignItemRect(ARMOR_MAGE,      15, 15);
		assignItemRect(ARMOR_ROGUE,     14, 12);
		assignItemRect(ARMOR_HUNTRESS,  13, 15);
		assignItemRect(ARMOR_DUELIST,   12, 13);
		assignItemRect(ARMOR_CLERIC,    13, 14);
	}

	                                                                                    //16 free slots

	private static final int WANDS              =                           xy(1, 14);  //16 slots
	public static final int WAND_MAGIC_MISSILE  = WANDS+0;
	public static final int WAND_FIREBOLT       = WANDS+1;
	public static final int WAND_FROST          = WANDS+2;
	public static final int WAND_LIGHTNING      = WANDS+3;
	public static final int WAND_DISINTEGRATION = WANDS+4;
	public static final int WAND_PRISMATIC_LIGHT= WANDS+5;
	public static final int WAND_CORROSION      = WANDS+6;
	public static final int WAND_LIVING_EARTH   = WANDS+7;
	public static final int WAND_BLAST_WAVE     = WANDS+8;
	public static final int WAND_CORRUPTION     = WANDS+9;
	public static final int WAND_WARDING        = WANDS+10;
	public static final int WAND_REGROWTH       = WANDS+11;
	public static final int WAND_TRANSFUSION    = WANDS+12;
	static {
		for (int i = WANDS; i < WANDS+16; i++)
			assignItemRect(i, 14, 14);
	}

	private static final int RINGS          =                               xy(1, 15);  //16 slots
	public static final int RING_GARNET     = RINGS+0;
	public static final int RING_RUBY       = RINGS+1;
	public static final int RING_TOPAZ      = RINGS+2;
	public static final int RING_EMERALD    = RINGS+3;
	public static final int RING_ONYX       = RINGS+4;
	public static final int RING_OPAL       = RINGS+5;
	public static final int RING_TOURMALINE = RINGS+6;
	public static final int RING_SAPPHIRE   = RINGS+7;
	public static final int RING_AMETHYST   = RINGS+8;
	public static final int RING_QUARTZ     = RINGS+9;
	public static final int RING_AGATE      = RINGS+10;
	public static final int RING_DIAMOND    = RINGS+11;
	static {
		for (int i = RINGS; i < RINGS+16; i++)
			assignItemRect(i, 8, 10);
	}

	private static final int ARTIFACTS          =                            xy(1, 16);  //32 slots
	public static final int ARTIFACT_CLOAK      = ARTIFACTS+0;
	public static final int ARTIFACT_ARMBAND    = ARTIFACTS+1;
	public static final int ARTIFACT_CAPE       = ARTIFACTS+2;
	public static final int ARTIFACT_TALISMAN   = ARTIFACTS+3;
	public static final int ARTIFACT_HOURGLASS  = ARTIFACTS+4;
	public static final int ARTIFACT_TOOLKIT    = ARTIFACTS+5;
	public static final int ARTIFACT_SPELLBOOK  = ARTIFACTS+6;
	public static final int ARTIFACT_BEACON     = ARTIFACTS+7;
	public static final int ARTIFACT_CHAINS     = ARTIFACTS+8;
	public static final int ARTIFACT_HORN1      = ARTIFACTS+9;
	public static final int ARTIFACT_HORN2      = ARTIFACTS+10;
	public static final int ARTIFACT_HORN3      = ARTIFACTS+11;
	public static final int ARTIFACT_HORN4      = ARTIFACTS+12;
	public static final int ARTIFACT_CHALICE1   = ARTIFACTS+13;
	public static final int ARTIFACT_CHALICE2   = ARTIFACTS+14;
	public static final int ARTIFACT_CHALICE3   = ARTIFACTS+15;
	public static final int ARTIFACT_SANDALS    = ARTIFACTS+16;
	public static final int ARTIFACT_SHOES      = ARTIFACTS+17;
	public static final int ARTIFACT_BOOTS      = ARTIFACTS+18;
	public static final int ARTIFACT_GREAVES    = ARTIFACTS+19;
	public static final int ARTIFACT_ROSE1      = ARTIFACTS+20;
	public static final int ARTIFACT_ROSE2      = ARTIFACTS+21;
	public static final int ARTIFACT_ROSE3      = ARTIFACTS+22;
	public static final int ARTIFACT_TOME       = ARTIFACTS+23;
	public static final int ARTIFACT_KEY        = ARTIFACTS+24;
	static{
		assignItemRect(ARTIFACT_CLOAK,      9,  15);
		assignItemRect(ARTIFACT_ARMBAND,    16, 13);
		assignItemRect(ARTIFACT_CAPE,       16, 14);
		assignItemRect(ARTIFACT_TALISMAN,   15, 13);
		assignItemRect(ARTIFACT_HOURGLASS,  13, 16);
		assignItemRect(ARTIFACT_TOOLKIT,    15, 13);
		assignItemRect(ARTIFACT_SPELLBOOK,  13, 16);
		assignItemRect(ARTIFACT_BEACON,     16, 16);
		assignItemRect(ARTIFACT_CHAINS,     16, 16);
		assignItemRect(ARTIFACT_HORN1,      15, 15);
		assignItemRect(ARTIFACT_HORN2,      15, 15);
		assignItemRect(ARTIFACT_HORN3,      15, 15);
		assignItemRect(ARTIFACT_HORN4,      15, 15);
		assignItemRect(ARTIFACT_CHALICE1,   12, 15);
		assignItemRect(ARTIFACT_CHALICE2,   12, 15);
		assignItemRect(ARTIFACT_CHALICE3,   12, 15);
		assignItemRect(ARTIFACT_SANDALS,    16, 6 );
		assignItemRect(ARTIFACT_SHOES,      16, 6 );
		assignItemRect(ARTIFACT_BOOTS,      16, 9 );
		assignItemRect(ARTIFACT_GREAVES,    16, 14);
		assignItemRect(ARTIFACT_ROSE1,      14, 14);
		assignItemRect(ARTIFACT_ROSE2,      14, 14);
		assignItemRect(ARTIFACT_ROSE3,      14, 14);
		assignItemRect(ARTIFACT_TOME,       14, 16);
		assignItemRect(ARTIFACT_KEY,        8,  16);
	}

	private static final int TRINKETS        =                               xy(1, 18);  //32 slots
	public static final int RAT_SKULL       = TRINKETS+0;
	public static final int PARCHMENT_SCRAP = TRINKETS+1;
	public static final int PETRIFIED_SEED  = TRINKETS+2;
	public static final int EXOTIC_CRYSTALS = TRINKETS+3;
	public static final int MOSSY_CLUMP     = TRINKETS+4;
	public static final int SUNDIAL         = TRINKETS+5;
	public static final int CLOVER          = TRINKETS+6;
	public static final int TRAP_MECHANISM  = TRINKETS+7;
	public static final int MIMIC_TOOTH     = TRINKETS+8;
	public static final int WONDROUS_RESIN  = TRINKETS+9;
	public static final int EYE_OF_NEWT     = TRINKETS+10;
	public static final int SALT_CUBE       = TRINKETS+11;
	public static final int BLOOD_VIAL      = TRINKETS+12;
	public static final int OBLIVION_SHARD  = TRINKETS+13;
	public static final int CHAOTIC_CENSER  = TRINKETS+14;
	public static final int FERRET_TUFT     = TRINKETS+15;
	public static final int SPYGLASS        = TRINKETS+16;
	static{
		assignItemRect(RAT_SKULL,       16, 11);
		assignItemRect(PARCHMENT_SCRAP, 10, 14);
		assignItemRect(PETRIFIED_SEED,   9,  9);
		assignItemRect(EXOTIC_CRYSTALS, 15, 13);
		assignItemRect(MOSSY_CLUMP,     12, 11);
		assignItemRect(SUNDIAL,         16, 12);
		assignItemRect(CLOVER,          11, 15);
		assignItemRect(TRAP_MECHANISM,  13, 15);
		assignItemRect(MIMIC_TOOTH,     8,  15);
		assignItemRect(WONDROUS_RESIN,  12, 11);
		assignItemRect(EYE_OF_NEWT,     12, 12);
		assignItemRect(SALT_CUBE,       12, 13);
		assignItemRect(BLOOD_VIAL,      6,  15);
		assignItemRect(OBLIVION_SHARD,  7,  14);
		assignItemRect(CHAOTIC_CENSER,  13, 15);
		assignItemRect(FERRET_TUFT,     16, 15);
		assignItemRect(SPYGLASS,        15, 15);
	}

	private static final int SCROLLS        =                               xy(1, 20);  //16 slots
	public static final int SCROLL_KAUNAN   = SCROLLS+0;
	public static final int SCROLL_SOWILO   = SCROLLS+1;
	public static final int SCROLL_LAGUZ    = SCROLLS+2;
	public static final int SCROLL_YNGVI    = SCROLLS+3;
	public static final int SCROLL_GYFU     = SCROLLS+4;
	public static final int SCROLL_RAIDO    = SCROLLS+5;
	public static final int SCROLL_ISAZ     = SCROLLS+6;
	public static final int SCROLL_MANNAZ   = SCROLLS+7;
	public static final int SCROLL_NAUDIZ   = SCROLLS+8;
	public static final int SCROLL_BERKANAN = SCROLLS+9;
	public static final int SCROLL_ODAL     = SCROLLS+10;
	public static final int SCROLL_TIWAZ    = SCROLLS+11;

	public static final int ARCANE_RESIN    = SCROLLS+13;
	static {
		for (int i = SCROLLS; i < SCROLLS+16; i++)
			assignItemRect(i, 15, 14);
		assignItemRect(ARCANE_RESIN   , 12, 11);
	}
	
	private static final int EXOTIC_SCROLLS =                               xy(1, 21);  //16 slots
	public static final int EXOTIC_KAUNAN   = EXOTIC_SCROLLS+0;
	public static final int EXOTIC_SOWILO   = EXOTIC_SCROLLS+1;
	public static final int EXOTIC_LAGUZ    = EXOTIC_SCROLLS+2;
	public static final int EXOTIC_YNGVI    = EXOTIC_SCROLLS+3;
	public static final int EXOTIC_GYFU     = EXOTIC_SCROLLS+4;
	public static final int EXOTIC_RAIDO    = EXOTIC_SCROLLS+5;
	public static final int EXOTIC_ISAZ     = EXOTIC_SCROLLS+6;
	public static final int EXOTIC_MANNAZ   = EXOTIC_SCROLLS+7;
	public static final int EXOTIC_NAUDIZ   = EXOTIC_SCROLLS+8;
	public static final int EXOTIC_BERKANAN = EXOTIC_SCROLLS+9;
	public static final int EXOTIC_ODAL     = EXOTIC_SCROLLS+10;
	public static final int EXOTIC_TIWAZ    = EXOTIC_SCROLLS+11;
	static {
		for (int i = EXOTIC_SCROLLS; i < EXOTIC_SCROLLS+16; i++)
			assignItemRect(i, 15, 14);
	}
	
	private static final int STONES             =                           xy(1, 22);  //16 slots
	public static final int STONE_AGGRESSION    = STONES+0;
	public static final int STONE_AUGMENTATION  = STONES+1;
	public static final int STONE_FEAR          = STONES+2;
	public static final int STONE_BLAST         = STONES+3;
	public static final int STONE_BLINK         = STONES+4;
	public static final int STONE_CLAIRVOYANCE  = STONES+5;
	public static final int STONE_SLEEP         = STONES+6;
	public static final int STONE_DETECT        = STONES+7;
	public static final int STONE_ENCHANT       = STONES+8;
	public static final int STONE_FLOCK         = STONES+9;
	public static final int STONE_INTUITION     = STONES+10;
	public static final int STONE_SHOCK         = STONES+11;
	static {
		for (int i = STONES; i < STONES+16; i++)
			assignItemRect(i, 14, 12);
	}

	private static final int POTIONS        =                               xy(1, 23);  //16 slots
	public static final int POTION_CRIMSON  = POTIONS+0;
	public static final int POTION_AMBER    = POTIONS+1;
	public static final int POTION_GOLDEN   = POTIONS+2;
	public static final int POTION_JADE     = POTIONS+3;
	public static final int POTION_TURQUOISE= POTIONS+4;
	public static final int POTION_AZURE    = POTIONS+5;
	public static final int POTION_INDIGO   = POTIONS+6;
	public static final int POTION_MAGENTA  = POTIONS+7;
	public static final int POTION_BISTRE   = POTIONS+8;
	public static final int POTION_CHARCOAL = POTIONS+9;
	public static final int POTION_SILVER   = POTIONS+10;
	public static final int POTION_IVORY    = POTIONS+11;

	public static final int LIQUID_METAL    = POTIONS+13;
	static {
		for (int i = POTIONS; i < POTIONS+16; i++)
			assignItemRect(i, 12, 14);
		assignItemRect(LIQUID_METAL,    8, 15);
	}
	
	private static final int EXOTIC_POTIONS =                               xy(1, 24);  //16 slots
	public static final int EXOTIC_CRIMSON  = EXOTIC_POTIONS+0;
	public static final int EXOTIC_AMBER    = EXOTIC_POTIONS+1;
	public static final int EXOTIC_GOLDEN   = EXOTIC_POTIONS+2;
	public static final int EXOTIC_JADE     = EXOTIC_POTIONS+3;
	public static final int EXOTIC_TURQUOISE= EXOTIC_POTIONS+4;
	public static final int EXOTIC_AZURE    = EXOTIC_POTIONS+5;
	public static final int EXOTIC_INDIGO   = EXOTIC_POTIONS+6;
	public static final int EXOTIC_MAGENTA  = EXOTIC_POTIONS+7;
	public static final int EXOTIC_BISTRE   = EXOTIC_POTIONS+8;
	public static final int EXOTIC_CHARCOAL = EXOTIC_POTIONS+9;
	public static final int EXOTIC_SILVER   = EXOTIC_POTIONS+10;
	public static final int EXOTIC_IVORY    = EXOTIC_POTIONS+11;
	static {
		for (int i = EXOTIC_POTIONS; i < EXOTIC_POTIONS+16; i++)
			assignItemRect(i, 12, 13);
	}

	private static final int SEEDS              =                           xy(1, 25);  //16 slots
	public static final int SEED_ROTBERRY       = SEEDS+0;
	public static final int SEED_FIREBLOOM      = SEEDS+1;
	public static final int SEED_SWIFTTHISTLE   = SEEDS+2;
	public static final int SEED_SUNGRASS       = SEEDS+3;
	public static final int SEED_ICECAP         = SEEDS+4;
	public static final int SEED_STORMVINE      = SEEDS+5;
	public static final int SEED_SORROWMOSS     = SEEDS+6;
	public static final int SEED_MAGEROYAL = SEEDS+7;
	public static final int SEED_EARTHROOT      = SEEDS+8;
	public static final int SEED_STARFLOWER     = SEEDS+9;
	public static final int SEED_FADELEAF       = SEEDS+10;
	public static final int SEED_BLINDWEED      = SEEDS+11;
	static{
		for (int i = SEEDS; i < SEEDS+16; i++)
			assignItemRect(i, 10, 10);
	}
	
	private static final int BREWS          =                               xy(1, 26);  //8 slots
	public static final int BREW_INFERNAL   = BREWS+0;
	public static final int BREW_BLIZZARD   = BREWS+1;
	public static final int BREW_SHOCKING   = BREWS+2;
	public static final int BREW_CAUSTIC    = BREWS+3;
	public static final int BREW_AQUA       = BREWS+4;
	public static final int BREW_UNSTABLE   = BREWS+5;
	
	private static final int ELIXIRS        =                               xy(9, 26);  //8 slots
	public static final int ELIXIR_HONEY    = ELIXIRS+0;
	public static final int ELIXIR_AQUA     = ELIXIRS+1;
	public static final int ELIXIR_MIGHT    = ELIXIRS+2;
	public static final int ELIXIR_DRAGON   = ELIXIRS+3;
	public static final int ELIXIR_TOXIC    = ELIXIRS+4;
	public static final int ELIXIR_ICY      = ELIXIRS+5;
	public static final int ELIXIR_ARCANE   = ELIXIRS+6;
	public static final int ELIXIR_FEATHER  = ELIXIRS+7;
	static{
		for (int i = BREWS; i < BREWS+16; i++)
			assignItemRect(i, 12, 14);

		assignItemRect(BREW_INFERNAL,   11, 13);
		assignItemRect(BREW_BLIZZARD,   11, 13);
		assignItemRect(BREW_UNSTABLE,   11, 13);
		assignItemRect(BREW_AQUA,        9, 11);
	}
	
	private static final int SPELLS         =                               xy(1, 27);  //16 slots
	public static final int WILD_ENERGY     = SPELLS+0;
	public static final int PHASE_SHIFT     = SPELLS+1;
	public static final int TELE_GRAB       = SPELLS+2;
	public static final int UNSTABLE_SPELL  = SPELLS+3;
	public static final int CURSE_INFUSE    = SPELLS+4;
	public static final int MAGIC_INFUSE    = SPELLS+5;
	public static final int ALCHEMIZE       = SPELLS+6;
	public static final int RECYCLE         = SPELLS+7;
	public static final int RECLAIM_TRAP    = SPELLS+8;
	public static final int RETURN_BEACON   = SPELLS+9;
	public static final int SUMMON_ELE      = SPELLS+10;
	public static final int SUMMON_ELE_FIRE = SPELLS+11;
	public static final int SUMMON_ELE_FROST= SPELLS+12;
	public static final int SUMMON_ELE_SHOCK= SPELLS+13;
	public static final int SUMMON_ELE_CHAOS= SPELLS+14;

	static{
		assignItemRect(WILD_ENERGY,     6, 15);
		assignItemRect(PHASE_SHIFT,     12, 10);
		assignItemRect(TELE_GRAB,       10, 10);
		assignItemRect(UNSTABLE_SPELL,  12, 13);

		assignItemRect(CURSE_INFUSE,    10, 16);
		assignItemRect(MAGIC_INFUSE,    10, 14);
		assignItemRect(ALCHEMIZE,       12, 12);
		assignItemRect(RECYCLE,         12, 13);

		assignItemRect(RECLAIM_TRAP,    14, 11);
		assignItemRect(RETURN_BEACON,    8, 16);
		assignItemRect(SUMMON_ELE,       8, 16);
		assignItemRect(SUMMON_ELE_FIRE,  8, 16);
		assignItemRect(SUMMON_ELE_FROST, 8, 16);
		assignItemRect(SUMMON_ELE_SHOCK, 8, 16);
		assignItemRect(SUMMON_ELE_CHAOS, 8, 16);
	}
	
	private static final int FOOD       =                                   xy(1, 28);  //16 slots
	public static final int MEAT            = FOOD+0;
	public static final int STEAK           = FOOD+1;
	public static final int STEWED          = FOOD+2;
	public static final int OVERPRICED      = FOOD+3;
	public static final int CARPACCIO       = FOOD+4;
	public static final int RATION          = FOOD+5;
	public static final int PASTY           = FOOD+6;
	public static final int MEAT_PIE        = FOOD+7;
	public static final int BLANDFRUIT      = FOOD+8;
	public static final int BLAND_CHUNKS    = FOOD+9;
	public static final int BERRY           = FOOD+10;
	public static final int PHANTOM_MEAT    = FOOD+11;
	public static final int SUPPLY_RATION   = FOOD+12;
	static{
		assignItemRect(MEAT,            15, 11);
		assignItemRect(STEAK,           15, 11);
		assignItemRect(STEWED,          15, 11);
		assignItemRect(OVERPRICED,      14, 11);
		assignItemRect(CARPACCIO,       15, 11);
		assignItemRect(RATION,          16, 12);
		assignItemRect(PASTY,           16, 11);
		assignItemRect(MEAT_PIE,        16, 12);
		assignItemRect(BLANDFRUIT,      9,  12);
		assignItemRect(BLAND_CHUNKS,    14,  6);
		assignItemRect(BERRY,           9,  11);
		assignItemRect(PHANTOM_MEAT,    15, 11);
		assignItemRect(SUPPLY_RATION,   16, 12);
	}

	private static final int HOLIDAY_FOOD   =                               xy(1, 29);  //16 slots
	public static final int STEAMED_FISH    = HOLIDAY_FOOD+0;
	public static final int FISH_LEFTOVER   = HOLIDAY_FOOD+1;
	public static final int CHOC_AMULET     = HOLIDAY_FOOD+2;
	public static final int EASTER_EGG      = HOLIDAY_FOOD+3;
	public static final int RAINBOW_POTION  = HOLIDAY_FOOD+4;
	public static final int SHATTERED_CAKE  = HOLIDAY_FOOD+5;
	public static final int PUMPKIN_PIE     = HOLIDAY_FOOD+6;
	public static final int VANILLA_CAKE    = HOLIDAY_FOOD+7;
	public static final int CANDY_CANE      = HOLIDAY_FOOD+8;
	public static final int SPARKLING_POTION= HOLIDAY_FOOD+9;
	static{
		assignItemRect(STEAMED_FISH,    16, 12);
		assignItemRect(FISH_LEFTOVER,   16, 12);
		assignItemRect(CHOC_AMULET,     16, 16);
		assignItemRect(EASTER_EGG,      12, 14);
		assignItemRect(RAINBOW_POTION,  12, 14);
		assignItemRect(SHATTERED_CAKE,  14, 13);
		assignItemRect(PUMPKIN_PIE,     16, 12);
		assignItemRect(VANILLA_CAKE,    14, 13);
		assignItemRect(CANDY_CANE,      13, 16);
		assignItemRect(SPARKLING_POTION, 7, 16);
	}

	private static final int QUEST  =                                       xy(1, 30);  //16 slots
	public static final int DUST    = QUEST+1;
	public static final int CANDLE  = QUEST+2;
	public static final int EMBER   = QUEST+3;
	public static final int PICKAXE = QUEST+4;
	public static final int ORE     = QUEST+5;
	public static final int TOKEN   = QUEST+6;
	public static final int BLOB    = QUEST+7;
	public static final int SHARD   = QUEST+8;
	public static final int ESCAPE  = QUEST+9;
	public static final int STATUE  = QUEST+10;
	static{
		assignItemRect(DUST,    12, 11);
		assignItemRect(CANDLE,  12, 12);
		assignItemRect(EMBER,   12, 11);
		assignItemRect(PICKAXE, 14, 14);
		assignItemRect(ORE,     15, 15);
		assignItemRect(TOKEN,   12, 12);
		assignItemRect(BLOB,    10,  9);
		assignItemRect(SHARD,    8, 10);
		assignItemRect(ESCAPE,   8, 16);
		assignItemRect(STATUE,  10, 16);
	}

	private static final int BAGS       =                                   xy(1, 31);  //16 slots
	public static final int WATERSKIN   = BAGS+0;
	public static final int BACKPACK    = BAGS+1;
	public static final int POUCH       = BAGS+2;
	public static final int HOLDER      = BAGS+3;
	public static final int BANDOLIER   = BAGS+4;
	public static final int HOLSTER     = BAGS+5;
	public static final int VIAL        = BAGS+6;
	static{
		assignItemRect(WATERSKIN,   16, 14);
		assignItemRect(BACKPACK,    16, 16);
		assignItemRect(POUCH,       14, 15);
		assignItemRect(HOLDER,      16, 16);
		assignItemRect(BANDOLIER,   15, 16);
		assignItemRect(HOLSTER,     15, 16);
		assignItemRect(VIAL,        12, 12);
	}

	private static final int DOCUMENTS  =                                   xy(1, 32);  //16 slots
	public static final int GUIDE_PAGE  = DOCUMENTS+0;
	public static final int ALCH_PAGE   = DOCUMENTS+1;
	public static final int SEWER_PAGE  = DOCUMENTS+2;
	public static final int PRISON_PAGE = DOCUMENTS+3;
	public static final int CAVES_PAGE  = DOCUMENTS+4;
	public static final int CITY_PAGE   = DOCUMENTS+5;
	public static final int HALLS_PAGE  = DOCUMENTS+6;
	static{
		assignItemRect(GUIDE_PAGE,  10, 11);
		assignItemRect(ALCH_PAGE,   10, 11);
		assignItemRect(SEWER_PAGE,  10, 11);
		assignItemRect(PRISON_PAGE, 10, 11);
		assignItemRect(CAVES_PAGE,  10, 11);
		assignItemRect(CITY_PAGE,   10, 11);
		assignItemRect(HALLS_PAGE,  10, 11);
	}

	/***********************
	 * Developers can place new item sprites here, using CUSTOM_THRESHOLD as a new start value
	 *
	 * for example:
	 * public static final int NEW_ITEM = CUSTOM_THRESHOLD;
	 * static {
	 *     assignItemRect(NEW_ITEM,  10, 10);
	 * }
	 ***********************/

	//fork: restored wands, row 1 of custom/items_custom.png
	private static final int FORK_WANDS         = CUSTOM_THRESHOLD;
	public static final int WAND_BLINK          = FORK_WANDS+0;
	public static final int WAND_FLOCK          = FORK_WANDS+1;
	public static final int WAND_TELEPORTATION  = FORK_WANDS+2;
	public static final int WAND_AVALANCHE      = FORK_WANDS+3;
	static {
		for (int i = FORK_WANDS; i < FORK_WANDS+4; i++)
			assignItemRect(i, 14, 14);
	}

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
	static {
		for (int i = FORK_DARKEST; i < FORK_DARKEST+16; i++)
			assignItemRect(i, 16, 16);
	}

	//fork: restored consumables and relics, row 3 of custom/items_custom.png
	private static final int FORK_MISC            = CUSTOM_THRESHOLD+32;
	public static final int FORK_POTION_MIGHT       = FORK_MISC+0;
	public static final int FORK_SCROLL_INFUSION    = FORK_MISC+1;
	public static final int FORK_RELIC              = FORK_MISC+2;
	public static final int FORK_BLESSING_OIL       = FORK_MISC+3;
	public static final int FORK_ECHO_SHARD         = FORK_MISC+4;
	static {
		for (int i = FORK_MISC; i < FORK_MISC+16; i++)
			assignItemRect(i, 16, 16);
	}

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
	static {
		for (int i = FORK_FATE; i < FORK_FATE+16; i++)
			assignItemRect(i, 16, 16);
	}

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
	static {
		assignItemRect(FORK_UNIQUE_RAT_FANG, 12, 13);
		assignItemRect(FORK_UNIQUE_WINTER_SPEAR, 16, 16);
		assignItemRect(FORK_UNIQUE_DAWN_BLADE, 14, 14);
		assignItemRect(FORK_UNIQUE_BONEBREAKER, 15, 15);
		assignItemRect(FORK_UNIQUE_WHISPER, 14, 15);
		assignItemRect(FORK_UNIQUE_REAPER, 14, 15);
		assignItemRect(FORK_UNIQUE_KINGS_HAMMER, 16, 16);
		assignItemRect(FORK_UNIQUE_YOGS_EDGE, 16, 16);
		assignItemRect(FORK_UNIQUE_THIEF_CLOAK, 14, 13);
		assignItemRect(FORK_UNIQUE_THORN_MAIL, 14, 12);
		assignItemRect(FORK_UNIQUE_DRAGON_SCALES, 14, 11);
		assignItemRect(FORK_UNIQUE_DWARVEN_WALL, 12, 12);
	}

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
	static {
		assignItemRect(FORK_SORCERESS_STAFF, 15, 16);
		assignItemRect(FORK_SALT, 13, 7);
		assignItemRect(FORK_FLASK, 9, 16);
		assignItemRect(FORK_ARMOR_SORCERESS, 14, 14);
		assignItemRect(FORK_SHORT_SPEAR, 14, 14);
		assignItemRect(FORK_FLY_CUTTER, 11, 16);
		assignItemRect(FORK_GOURD, 15, 15);
		assignItemRect(FORK_ARMOR_EXILE, 15, 15);
		assignItemRect(FORK_ELVEN_BOW, 15, 15);
		assignItemRect(FORK_ELVEN_DAGGER, 13, 13);
		assignItemRect(FORK_ARMOR_ELF, 12, 15);
		assignItemRect(FORK_GRIMOIRE, 13, 16);
		assignItemRect(FORK_ARMOR_NECROMANCER, 12, 13);
		assignItemRect(FORK_REMAINS_FLASK, 9, 16);
		assignItemRect(FORK_REMAINS_GOURD, 15, 15);
		assignItemRect(FORK_REMAINS_PAGE, 11, 13);
		assignItemRect(FORK_REMAINS_BOW, 12, 9);
	}

	//fork: the command whistle for allies, row 6 col 1 of custom/items_custom.png
	public static final int FORK_WHISTLE          = FORK_CLASSES+17;
	public static final int FORK_ALLY_COLLAR      = FORK_CLASSES+18;
	public static final int FORK_ALLY_BARDING     = FORK_CLASSES+19;
	public static final int FORK_ALLY_CHARM       = FORK_CLASSES+20;
	static {
		assignItemRect(FORK_WHISTLE, 16, 16);
		assignItemRect(FORK_ALLY_COLLAR, 12, 12);
		assignItemRect(FORK_ALLY_BARDING, 14, 11);
		assignItemRect(FORK_ALLY_CHARM, 9, 13);
	}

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
	static {
		assignItemRect(FORK_FALX, 10, 14);
		assignItemRect(FORK_CUTLASS, 14, 16);
		assignItemRect(FORK_BRANDISTOCK, 15, 14);
		assignItemRect(FORK_BRANDISTOCK_RETRACTED, 15, 14);
		assignItemRect(FORK_SPIKED_KNUCKLES, 15, 11);
		assignItemRect(FORK_DWARVEN_AXE, 15, 15);
		assignItemRect(FORK_CLUB, 14, 14);
		assignItemRect(FORK_GUANDAO, 16, 16);
		assignItemRect(FORK_WAND_STARS, 14, 14);
		assignItemRect(FORK_WAND_CONJURATION, 14, 14);
		assignItemRect(FORK_WAND_REFLECTION, 14, 14);
		assignItemRect(FORK_WAND_CRYSTAL, 14, 14);
		assignItemRect(FORK_WAND_STENCH, 14, 14);
		assignItemRect(FORK_BOMB_WEB, 14, 15);
		assignItemRect(FORK_BOMB_SHOCK, 9, 15);
		assignItemRect(FORK_BOMB_DIZZY, 11, 15);
		assignItemRect(FORK_BOMB_DEMOLITION, 9, 15);
		//helmets, shields and their empty slots; the chaos shield has five sizes
		assignItemRect(FORK_HELM_GUARD, 10, 13);
		assignItemRect(FORK_HELM_HORNED, 14, 13);
		assignItemRect(FORK_HELM_COIF, 13, 14);
		assignItemRect(FORK_HELM_HOOD, 14, 14);
		assignItemRect(FORK_HELM_SAGE, 14, 12);
		assignItemRect(FORK_HELM_HEADDRESS, 10, 13);
		assignItemRect(FORK_HELM_CIRCLET, 12, 6);
		assignItemRect(FORK_HELM_CROWN, 11, 10);
		assignItemRect(FORK_HELMET_HOLDER, 10, 12);
		assignItemRect(FORK_SHIELD_HOLDER, 10, 12);
		assignItemRect(FORK_SHIELD_BUCKLER, 10, 12);
		assignItemRect(FORK_SHIELD_BRACED, 12, 14);
		assignItemRect(FORK_SHIELD_ROYAL, 14, 14);
		assignItemRect(FORK_SHIELD_RUNE, 13, 13);
		assignItemRect(FORK_SHIELD_CHAOS, 9, 9);
		assignItemRect(FORK_SHIELD_CHAOS+1, 9, 11);
		assignItemRect(FORK_SHIELD_CHAOS+2, 11, 12);
		assignItemRect(FORK_SHIELD_CHAOS+3, 11, 12);
		assignItemRect(FORK_SHIELD_CHAOS+4, 13, 14);
		assignItemRect(FORK_STAFF_CRAB, 14, 14);
		assignItemRect(FORK_STAFF_RAT, 16, 16);
		assignItemRect(FORK_STAFF_SLIME, 14, 14);
		assignItemRect(FORK_STAFF_SHEEP, 16, 16);
		assignItemRect(FORK_STAFF_SKELETON, 15, 15);
		assignItemRect(FORK_STAFF_GNOLL, 16, 16);
		assignItemRect(FORK_STAFF_CHICKEN, 16, 16);
		assignItemRect(FORK_STAFF_SENTRY, 14, 14);
		assignItemRect(FORK_STAFF_WIZARD, 16, 16);
		assignItemRect(FORK_STAFF_ROSE, 14, 14);
		assignItemRect(FORK_STAFF_ROBOT, 16, 16);
		assignItemRect(FORK_STAFF_FROST, 15, 15);
		assignItemRect(FORK_STAFF_GOO, 16, 16);
		assignItemRect(FORK_STAFF_IMP, 16, 16);
		assignItemRect(FORK_STAFF_STORM, 15, 15);
		assignItemRect(FORK_TOMAHAWK, 12, 11);
		assignItemRect(FORK_WAR_HORN, 16, 16);
		assignItemRect(FORK_ARMOR_GNOLL, 12, 11);
		assignItemRect(FORK_REMAINS_HORN, 13, 13);
		assignItemRect(FORK_BONE_SAW, 13, 12);
		assignItemRect(FORK_DOCTOR_KIT, 16, 15);
		assignItemRect(FORK_ARMOR_DOCTOR, 12, 15);
		assignItemRect(FORK_REMAINS_VIAL, 12, 12);
		assignItemRect(FORK_PILGRIM_STAFF, 16, 16);
		assignItemRect(FORK_RELIQUARY, 13, 14);
		assignItemRect(FORK_ARMOR_HIGH_PRIEST, 15, 13);
		assignItemRect(FORK_REMAINS_RELIC, 12, 12);
		assignItemRect(FORK_CONJURER_BOOK, 13, 16);
		assignItemRect(FORK_ARMOR_CONJURER, 13, 15);
		assignItemRect(FORK_REMAINS_BOOK, 13, 16);
		assignItemRect(FORK_ROYAL_CROWN, 16, 13);
		assignItemRect(FORK_ARMOR_RAT_KING, 12, 6);
	}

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
	static {
		assignItemRect(FORK_BUCKLER, 16, 16);
		assignItemRect(FORK_KITE_SHIELD, 16, 16);
		assignItemRect(FORK_STILETTO, 13, 14);
		assignItemRect(FORK_RITUAL_DAGGER, 14, 15);
		assignItemRect(FORK_BEARDED_AXE, 16, 16);
		assignItemRect(FORK_PIKE, 16, 16);
		assignItemRect(FORK_HALBERD, 16, 16);
		assignItemRect(FORK_CLAWS, 16, 16);
		assignItemRect(FORK_CHAIN, 14, 14);
		assignItemRect(FORK_BARBED_WHIP, 14, 14);
		assignItemRect(FORK_HAND_CROSSBOW, 15, 15);
		assignItemRect(FORK_ARBALEST, 15, 15);
	}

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
	static {
		assignItemRect(FORK_ALCHEMY+0, 13, 7);
		assignItemRect(FORK_ALCHEMY+1, 16, 11);
		assignItemRect(FORK_ALCHEMY+2, 9, 11);
		assignItemRect(FORK_ALCHEMY+3, 16, 12);
		assignItemRect(FORK_ALCHEMY+4, 16, 12);
		assignItemRect(FORK_ALCHEMY+5, 16, 12);
		assignItemRect(FORK_ALCHEMY+6, 16, 12);
		assignItemRect(FORK_ALCHEMY+7, 15, 11);
		assignItemRect(FORK_ALCHEMY+8, 12, 14);
		assignItemRect(FORK_ALCHEMY+9, 12, 14);
		assignItemRect(FORK_ALCHEMY+10, 16, 13);
		assignItemRect(FORK_ALCHEMY+11, 12, 11);
		assignItemRect(FORK_ALCHEMY+12, 8, 15);
		assignItemRect(FORK_ALCHEMY+13, 8, 15);
		assignItemRect(FORK_ALCHEMY+14, 8, 15);
		assignItemRect(FORK_ALCHEMY+15, 8, 15);
		assignItemRect(FORK_ALCHEMY+16, 8, 15);
		assignItemRect(FORK_ALCHEMY+17, 7, 16);
		assignItemRect(FORK_ALCHEMY+18, 12, 14);
		assignItemRect(FORK_ALCHEMY+19, 12, 14);
		assignItemRect(FORK_ALCHEMY+20, 12, 14);
	}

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
	static {
		assignItemRect(FORK_MORE_MODS+0, 12, 16);
		assignItemRect(FORK_MORE_MODS+1, 12, 16);
		assignItemRect(FORK_MORE_MODS+2, 12, 16);
		assignItemRect(FORK_MORE_MODS+3, 12, 16);
		assignItemRect(FORK_MORE_MODS+4, 12, 16);
		assignItemRect(FORK_MORE_MODS+5, 12, 16);
		assignItemRect(FORK_MORE_MODS+6, 12, 16);
		assignItemRect(FORK_MORE_MODS+7, 12, 16);
		assignItemRect(FORK_MORE_MODS+8, 12, 16);
		assignItemRect(FORK_MORE_MODS+9, 12, 16);
		assignItemRect(FORK_MORE_MODS+10, 12, 16);
		assignItemRect(FORK_MORE_MODS+11, 12, 16);
		assignItemRect(FORK_MORE_MODS+12, 12, 16);
		assignItemRect(FORK_MORE_MODS+13, 15, 16);
		assignItemRect(FORK_MORE_MODS+14, 8, 16);
		assignItemRect(FORK_MORE_MODS+15, 11, 11);
		assignItemRect(FORK_MORE_MODS+16, 10, 15);
		assignItemRect(FORK_MORE_MODS+17, 16, 11);
		assignItemRect(FORK_MORE_MODS+18, 12, 14);
		assignItemRect(FORK_MORE_MODS+19, 14, 14);
		assignItemRect(FORK_MORE_MODS+20, 8, 14);
		assignItemRect(FORK_MORE_MODS+21, 11, 9);
		assignItemRect(FORK_MORE_MODS+22, 14, 15);
		assignItemRect(FORK_MORE_MODS+23, 14, 11);
		assignItemRect(FORK_MORE_MODS+24, 14, 14);
		assignItemRect(FORK_MORE_MODS+25, 14, 14);
		assignItemRect(FORK_MORE_MODS+26, 12, 12);
		assignItemRect(FORK_MORE_MODS+27, 14, 9);
		assignItemRect(FORK_MORE_MODS+28, 12, 12);
		assignItemRect(FORK_MORE_MODS+29, 9, 13);
		assignItemRect(FORK_MORE_MODS+30, 12, 14);
		assignItemRect(FORK_MORE_MODS+31, 16, 16);
		assignItemRect(FORK_MORE_MODS+32, 12, 14);
		assignItemRect(FORK_MORE_MODS+33, 14, 16);
		assignItemRect(FORK_MORE_MODS+34, 14, 14);
		assignItemRect(FORK_MORE_MODS+35, 16, 16);
		assignItemRect(FORK_MORE_MODS+36, 16, 16);
		assignItemRect(FORK_MORE_MODS+37, 12, 16);
		assignItemRect(FORK_MORE_MODS+38, 14, 16);
		assignItemRect(FORK_MORE_MODS+39, 15, 16);
		assignItemRect(FORK_MORE_MODS+40, 14, 14);
		assignItemRect(FORK_MORE_MODS+41, 14, 14);
		assignItemRect(FORK_MORE_MODS+42, 16, 16);
		assignItemRect(FORK_MORE_MODS+43, 14, 14);
		assignItemRect(FORK_MORE_MODS+44, 14, 14);
		assignItemRect(FORK_MORE_MODS+45, 16, 16);
		assignItemRect(FORK_MORE_MODS+46, 12, 15);
		assignItemRect(FORK_MORE_MODS+47, 16, 14);
		assignItemRect(FORK_MORE_MODS+48, 13, 16);
		assignItemRect(FORK_MORE_MODS+49, 13, 15);
		assignItemRect(FORK_MORE_MODS+50, 13, 15);
		assignItemRect(FORK_MORE_MODS+51, 13, 15);
		assignItemRect(FORK_MORE_MODS+52, 13, 15);
		assignItemRect(FORK_MORE_MODS+53, 13, 15);
		assignItemRect(FORK_MORE_MODS+54, 15, 16);
		assignItemRect(FORK_MORE_MODS+55, 13, 16);
		assignItemRect(FORK_MORE_MODS+56, 16, 15);
		assignItemRect(FORK_MORE_MODS+57, 16, 16);
		assignItemRect(FORK_MORE_MODS+58, 14, 14);
	}

	//fork: the token pouch and its icon for tabs, at the end of custom/items_custom.png
	public static final int FORK_TOKEN_POUCH      = CUSTOM_THRESHOLD+254;
	public static final int FORK_TOKEN_ICON       = CUSTOM_THRESHOLD+255;
	static {
		assignItemRect(FORK_TOKEN_POUCH, 14, 15);
		assignItemRect(FORK_TOKEN_ICON, 10, 10);
	}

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
	static {
		assignItemRect(FORK_NODS+0, 14, 14);
		assignItemRect(FORK_NODS+1, 16, 15);
		assignItemRect(FORK_NODS+2, 9, 16);
		assignItemRect(FORK_NODS+3, 14, 13);
		assignItemRect(FORK_NODS+4, 16, 16);
		assignItemRect(FORK_NODS+5, 16, 16);
		assignItemRect(FORK_NODS+6, 14, 14);
		assignItemRect(FORK_NODS+7, 12, 16);
		assignItemRect(FORK_NODS+8, 16, 11);
		assignItemRect(FORK_NODS+9, 15, 12);
		assignItemRect(FORK_NODS+10, 16, 16);
		assignItemRect(FORK_NODS+11, 16, 14);
		assignItemRect(FORK_NODS+12, 12, 16);
		assignItemRect(FORK_NODS+13, 12, 16);
		assignItemRect(FORK_NODS+14, 16, 16);
		assignItemRect(FORK_NODS+15, 16, 15);
		assignItemRect(FORK_NODS+16, 16, 16);
		assignItemRect(FORK_NODS+17, 16, 16);
		assignItemRect(FORK_NODS+18, 16, 16);
		assignItemRect(FORK_NODS+19, 14, 16);
		assignItemRect(FORK_NODS+20, 16, 16);
		assignItemRect(FORK_NODS+21, 16, 15);
		assignItemRect(FORK_NODS+22, 16, 16);
		assignItemRect(FORK_NODS+23, 16, 14);
		assignItemRect(FORK_NODS+24, 11, 16);
		assignItemRect(FORK_NODS+25, 16, 16);
		assignItemRect(FORK_NODS+26, 16, 16);
		assignItemRect(FORK_NODS+27, 13, 16);
		assignItemRect(FORK_NODS+28, 13, 16);
		assignItemRect(FORK_NODS+29, 14, 16);
		assignItemRect(FORK_NODS+30, 16, 16);
		assignItemRect(FORK_NODS+31, 10, 10);
		assignItemRect(FORK_NODS+32, 16, 16);
		assignItemRect(FORK_GAUNTLET, 14, 16);
		assignItemRect(FORK_RADIANT_ANKH, 14, 16);
	}

	//fork: time shifter. The slots before these are free for the updates made at the same time
	public static final int FORK_TIME = CUSTOM_THRESHOLD+400;
	public static final int FORK_MINUTE_HAND        = FORK_TIME;
	public static final int FORK_SLOW               = FORK_TIME+1;
	public static final int FORK_REWIND             = FORK_TIME+2;
	public static final int FORK_SAND               = FORK_TIME+3;
	public static final int FORK_ARMOR_TIME_SHIFTER = FORK_TIME+4;
	public static final int FORK_REMAINS_WATCH      = FORK_TIME+5;
	public static final int FORK_MINUTE_HAND_TOCK   = FORK_TIME+6;
	static {
		for (int i = 0; i < 7; i++) assignItemRect(FORK_TIME+i, 16, 16);
	}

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
	static {
		for (int i = 0; i < 22; i++) assignItemRect(FORK_SEASONS+i, 16, 16);
	}
	//Santa's workshop: the arrows of the elf look, and its bell
	private static final int FORK_WORKSHOP = CUSTOM_THRESHOLD+438;
	public static final int WORKSHOP_CANE       = FORK_WORKSHOP+0;
	public static final int WORKSHOP_BELL       = FORK_WORKSHOP+1;
	static {
		for (int i = 0; i < 2; i++) assignItemRect(FORK_WORKSHOP+i, 16, 16);
	}

	//for smaller 8x8 icons that often accompany an item sprite
	public static class Icons {

		private static final int WIDTH = 16;
		public static final int SIZE = 8;

		public static TextureFilm film = new TextureFilm( Assets.Sprites.ITEM_ICONS, SIZE, SIZE );
		//just like with items we assume the custom texture is the same width
		public static TextureFilm custFilm = new TextureFilm( Assets.Sprites.ITEM_ICONS, SIZE, SIZE );

		private static int xy(int x, int y){
			x -= 1; y -= 1;
			return x + WIDTH*y;
		}

		private static void assignIconRect( int item, int width, int height ){
			if (item < CUSTOM_THRESHOLD){
				int x = (item % WIDTH) * SIZE;
				int y = (item / WIDTH) * SIZE;
				film.add(item, x, y, x + width, y + height);
			} else {
				item -= CUSTOM_THRESHOLD;
				int x = (item % WIDTH) * SIZE;
				int y = (item / WIDTH) * SIZE;
				custFilm.add(item, x, y, x + width, y + height);
			}
		}

		public static String getTex(int item){
			if (item < CUSTOM_THRESHOLD){
				return Assets.Sprites.ITEM_ICONS;
			} else {
				return Assets.Custom.ITEM_ICONS_CUSTOM;
			}
		}

		public static RectF getFrame(int item){
			if (item < CUSTOM_THRESHOLD){
				return film.get(item);
			} else {
				return custFilm.get(item-CUSTOM_THRESHOLD);
			}
		}

		private static final int RINGS          =                            xy(1, 1);  //16 slots
		public static final int RING_ACCURACY   = RINGS+0;
		public static final int RING_ARCANA     = RINGS+1;
		public static final int RING_ELEMENTS   = RINGS+2;
		public static final int RING_ENERGY     = RINGS+3;
		public static final int RING_EVASION    = RINGS+4;
		public static final int RING_FORCE      = RINGS+5;
		public static final int RING_FUROR      = RINGS+6;
		public static final int RING_HASTE      = RINGS+7;
		public static final int RING_MIGHT      = RINGS+8;
		public static final int RING_SHARPSHOOT = RINGS+9;
		public static final int RING_TENACITY   = RINGS+10;
		public static final int RING_WEALTH     = RINGS+11;
		static {
			assignIconRect( RING_ACCURACY,      7, 7 );
			assignIconRect( RING_ARCANA,        7, 7 );
			assignIconRect( RING_ELEMENTS,      7, 7 );
			assignIconRect( RING_ENERGY,        7, 5 );
			assignIconRect( RING_EVASION,       7, 7 );
			assignIconRect( RING_FORCE,         5, 6 );
			assignIconRect( RING_FUROR,         7, 6 );
			assignIconRect( RING_HASTE,         6, 6 );
			assignIconRect( RING_MIGHT,         7, 7 );
			assignIconRect( RING_SHARPSHOOT,    7, 7 );
			assignIconRect( RING_TENACITY,      6, 6 );
			assignIconRect( RING_WEALTH,        7, 6 );
		}

		                                                                                //16 free slots

		private static final int SCROLLS        =                            xy(1, 3);  //16 slots
		public static final int SCROLL_UPGRADE  = SCROLLS+0;
		public static final int SCROLL_IDENTIFY = SCROLLS+1;
		public static final int SCROLL_REMCURSE = SCROLLS+2;
		public static final int SCROLL_MIRRORIMG= SCROLLS+3;
		public static final int SCROLL_RECHARGE = SCROLLS+4;
		public static final int SCROLL_TELEPORT = SCROLLS+5;
		public static final int SCROLL_LULLABY  = SCROLLS+6;
		public static final int SCROLL_MAGICMAP = SCROLLS+7;
		public static final int SCROLL_RAGE     = SCROLLS+8;
		public static final int SCROLL_RETRIB   = SCROLLS+9;
		public static final int SCROLL_TERROR   = SCROLLS+10;
		public static final int SCROLL_TRANSMUTE= SCROLLS+11;
		static {
			assignIconRect( SCROLL_UPGRADE,     7, 7 );
			assignIconRect( SCROLL_IDENTIFY,    4, 7 );
			assignIconRect( SCROLL_REMCURSE,    7, 7 );
			assignIconRect( SCROLL_MIRRORIMG,   7, 5 );
			assignIconRect( SCROLL_RECHARGE,    7, 5 );
			assignIconRect( SCROLL_TELEPORT,    7, 7 );
			assignIconRect( SCROLL_LULLABY,     7, 6 );
			assignIconRect( SCROLL_MAGICMAP,    7, 7 );
			assignIconRect( SCROLL_RAGE,        6, 6 );
			assignIconRect( SCROLL_RETRIB,      5, 6 );
			assignIconRect( SCROLL_TERROR,      5, 7 );
			assignIconRect( SCROLL_TRANSMUTE,   7, 7 );
		}

		private static final int EXOTIC_SCROLLS =                            xy(1, 4);  //16 slots
		public static final int SCROLL_ENCHANT  = EXOTIC_SCROLLS+0;
		public static final int SCROLL_DIVINATE = EXOTIC_SCROLLS+1;
		public static final int SCROLL_ANTIMAGIC= EXOTIC_SCROLLS+2;
		public static final int SCROLL_PRISIMG  = EXOTIC_SCROLLS+3;
		public static final int SCROLL_MYSTENRG = EXOTIC_SCROLLS+4;
		public static final int SCROLL_PASSAGE  = EXOTIC_SCROLLS+5;
		public static final int SCROLL_SIREN    = EXOTIC_SCROLLS+6;
		public static final int SCROLL_FORESIGHT= EXOTIC_SCROLLS+7;
		public static final int SCROLL_CHALLENGE= EXOTIC_SCROLLS+8;
		public static final int SCROLL_PSIBLAST = EXOTIC_SCROLLS+9;
		public static final int SCROLL_DREAD    = EXOTIC_SCROLLS+10;
		public static final int SCROLL_METAMORPH= EXOTIC_SCROLLS+11;
		static {
			assignIconRect( SCROLL_ENCHANT,     7, 7 );
			assignIconRect( SCROLL_DIVINATE,    7, 6 );
			assignIconRect( SCROLL_ANTIMAGIC,   7, 7 );
			assignIconRect( SCROLL_PRISIMG,     5, 7 );
			assignIconRect( SCROLL_MYSTENRG,    7, 5 );
			assignIconRect( SCROLL_PASSAGE,     5, 7 );
			assignIconRect( SCROLL_SIREN,       7, 6 );
			assignIconRect( SCROLL_FORESIGHT,   7, 5 );
			assignIconRect( SCROLL_CHALLENGE,   7, 7 );
			assignIconRect( SCROLL_PSIBLAST,    5, 6 );
			assignIconRect( SCROLL_DREAD,       5, 7 );
			assignIconRect( SCROLL_METAMORPH,   7, 7 );
		}

		                                                                                //16 free slots

		private static final int POTIONS        =                            xy(1, 6);  //16 slots
		public static final int POTION_STRENGTH = POTIONS+0;
		public static final int POTION_HEALING  = POTIONS+1;
		public static final int POTION_MINDVIS  = POTIONS+2;
		public static final int POTION_FROST    = POTIONS+3;
		public static final int POTION_LIQFLAME = POTIONS+4;
		public static final int POTION_TOXICGAS = POTIONS+5;
		public static final int POTION_HASTE    = POTIONS+6;
		public static final int POTION_INVIS    = POTIONS+7;
		public static final int POTION_LEVITATE = POTIONS+8;
		public static final int POTION_PARAGAS  = POTIONS+9;
		public static final int POTION_PURITY   = POTIONS+10;
		public static final int POTION_EXP      = POTIONS+11;
		static {
			assignIconRect( POTION_STRENGTH,    7, 7 );
			assignIconRect( POTION_HEALING,     6, 7 );
			assignIconRect( POTION_MINDVIS,     7, 5 );
			assignIconRect( POTION_FROST,       7, 7 );
			assignIconRect( POTION_LIQFLAME,    5, 7 );
			assignIconRect( POTION_TOXICGAS,    7, 7 );
			assignIconRect( POTION_HASTE,       6, 6 );
			assignIconRect( POTION_INVIS,       5, 7 );
			assignIconRect( POTION_LEVITATE,    6, 7 );
			assignIconRect( POTION_PARAGAS,     7, 7 );
			assignIconRect( POTION_PURITY,      5, 7 );
			assignIconRect( POTION_EXP,         7, 7 );
		}

		private static final int EXOTIC_POTIONS =                            xy(1, 7);  //16 slots
		public static final int POTION_MASTERY  = EXOTIC_POTIONS+0;
		public static final int POTION_SHIELDING= EXOTIC_POTIONS+1;
		public static final int POTION_MAGISIGHT= EXOTIC_POTIONS+2;
		public static final int POTION_SNAPFREEZ= EXOTIC_POTIONS+3;
		public static final int POTION_DRGBREATH= EXOTIC_POTIONS+4;
		public static final int POTION_CORROGAS = EXOTIC_POTIONS+5;
		public static final int POTION_STAMINA  = EXOTIC_POTIONS+6;
		public static final int POTION_SHROUDFOG= EXOTIC_POTIONS+7;
		public static final int POTION_STRMCLOUD= EXOTIC_POTIONS+8;
		public static final int POTION_EARTHARMR= EXOTIC_POTIONS+9;
		public static final int POTION_CLEANSE  = EXOTIC_POTIONS+10;
		public static final int POTION_DIVINE   = EXOTIC_POTIONS+11;
		static {
			assignIconRect( POTION_MASTERY,     7, 7 );
			assignIconRect( POTION_SHIELDING,   6, 6 );
			assignIconRect( POTION_MAGISIGHT,   7, 5 );
			assignIconRect( POTION_SNAPFREEZ,   7, 7 );
			assignIconRect( POTION_DRGBREATH,   7, 7 );
			assignIconRect( POTION_CORROGAS,    7, 7 );
			assignIconRect( POTION_STAMINA,     6, 6 );
			assignIconRect( POTION_SHROUDFOG,   7, 7 );
			assignIconRect( POTION_STRMCLOUD,   7, 7 );
			assignIconRect( POTION_EARTHARMR,   6, 6 );
			assignIconRect( POTION_CLEANSE,     7, 7 );
			assignIconRect( POTION_DIVINE,      7, 7 );
		}

		                                                                                //16 free slots

		/***********************
		 * Just as with Item sprites, new icons can be added here using CUSTOM_THRESHOLD as a new start value
		 ***********************/



	}

}
