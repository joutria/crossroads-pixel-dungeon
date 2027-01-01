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

package com.shatteredpixel.shatteredpixeldungeon.fork.farewell;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Point;

/**
 * The place and the people of each hero's farewell. A map is drawn with one letter per cell:
 * # wall, % decorated wall, . floor, : decorated floor, = boards or carpet, comma for grass, ; tall grass,
 * ~ water, S statue, T statue on boards, B bookshelf, P pedestal, * embers, O dry well, @ where the hero
 * starts, &gt; the way into the dungeon, and 1 to 4 the people, in the order of the list below the map.
 * The way from @ to &gt; must stay clear.
 */
public enum FarewellScene {

	WARRIOR ( HeroClass.WARRIOR, Assets.Environment.TILES_CITY, Assets.Environment.WATER_CITY, '.',
			new String[]{
					"###########",
					"#%##%>%##%#",
					"#S...=...S#",
					"#....=....#",
					"#.S.1=..S.#",
					"#....=....#",
					"#....=2...#",
					"#.S..=..S.#",
					"#P..3@...P#",
					"###########" },
			Guest.human("warrior_veteran", "sprites/warrior.png", 3),
			Guest.human("warrior_widow", "custom/dpd_scroll_seller.png", 0).asks(),
			Guest.child("warrior_squire", "sprites/rogue.png", 2)),

	MAGE ( HeroClass.MAGE, Assets.Environment.TILES_PRISON, Assets.Environment.WATER_PRISON, '=',
			new String[]{
					"###########",
					"#BBB#>#BBB#",
					"#B=======B#",
					"#B=1=====B#",
					"##%B===B%##",
					"#=========#",
					"#B=====2=B#",
					"#P=3=====P#",
					"####=@=####",
					"###########" },
			Guest.human("mage_master", "sprites/mage.png", 6).asks(),
			Guest.child("mage_sister", "custom/dpd_scholar.png", 0),
			Guest.human("mage_jailer", "custom/mods/dpd_guard.png", 0).size(12, 16)),

	ROGUE ( HeroClass.ROGUE, Assets.Environment.TILES_SEWERS, Assets.Environment.WATER_SEWERS, '.',
			new String[]{
					"###########",
					"#%#%#>#%#%#",
					"#B...=...B#",
					"#P..1=..:.#",
					"#.:..=....#",
					"####.=.####",
					"#~~~.=3..P#",
					"#~~2.=...B#",
					"#~~..@..BB#",
					"###########" },
			Guest.human("rogue_collector", "sprites/rogue.png", 6).asks(),
			Guest.child("rogue_kid", "sprites/huntress.png", 2),
			Guest.human("rogue_innkeeper", "sprites/duelist.png", 4)),

	HUNTRESS ( HeroClass.HUNTRESS, Assets.Environment.TILES_SEWERS, Assets.Environment.WATER_SEWERS, ',',
			new String[]{
					"###########",
					"###;,>,;###",
					"##;,,.,,;##",
					"#;,2,.,,,;#",
					"#,,,,.1,,,#",
					"#~~,,.,,,,#",
					"#~~~,.,3,,#",
					"##~,,.,,;##",
					"###,,@,,###",
					"###########" },
			Guest.human("huntress_grandmother", "sprites/huntress.png", 6).asks(),
			Guest.child("huntress_apprentice", "custom/mods/dpd_ranger.png", 1),
			Guest.beast("huntress_hawk", "sprites/spirit_hawk.png", 15, 15, 6, 0, 1, 2, 1)),

	DUELIST ( HeroClass.DUELIST, Assets.Environment.TILES_CITY, "custom/water_region_ice.png", '.',
			new String[]{
					"###########",
					"#%#%#>#%#%#",
					"#,,..=..,,#",
					"#...2=....#",
					"#.........#",
					"#T..~~~..T#",
					"#...~T~.1.#",
					"#.3.~~~...#",
					"#,...@...,#",
					"###########" },
			Guest.human("duelist_baker", "custom/mods/cls_high_priest.png", 1),
			Guest.human("duelist_survivor", "custom/rmx_elf.png", 2).asks(),
			Guest.human("duelist_fencer", "custom/dpd_exile.png", 5)),

	CLERIC ( HeroClass.CLERIC, "custom/mods/tiles_temple.png", "custom/mods/water_temple.png", '=',
			new String[]{
					"###########",
					"#%##T>T##%#",
					"#P=======P#",
					"#=3=======#",
					"#T=======T#",
					"#======1==#",
					"#T=======T#",
					"#==2======#",
					"#P===@===P#",
					"###########" },
			Guest.human("cleric_brother", "sprites/cleric.png", 6),
			Guest.human("cleric_nanny", "sprites/duelist.png", 1).asks(),
			Guest.human("cleric_abbot", "custom/mods/cls_high_priest.png", 6)),

	SORCERESS ( HeroClass.SORCERESS, Assets.Environment.TILES_CAVES, Assets.Environment.WATER_CAVES, '.',
			new String[]{
					"###########",
					"####.>.####",
					"#,;,...,;,#",
					"#,,,3=.,,,#",
					"#....=....#",
					"#.==.=.O..#",
					"#.=1.=2...#",
					"#.==.=..,,#",
					"#,,,.@.,;,#",
					"###########" },
			Guest.human("sorceress_sister", "custom/dpd_sorceress.png", 1),
			Guest.human("sorceress_aunt", "custom/dpd_sorceress.png", 6),
			Guest.human("sorceress_healer", "custom/dpd_potion_seller.png", 0).size(12, 16).asks()),

	EXILE ( HeroClass.EXILE, Assets.Environment.TILES_CAVES, Assets.Environment.WATER_CAVES, '.',
			new String[]{
					"###########",
					"####.>.####",
					"###.....###",
					"##:....4.##",
					"#..1......#",
					"#.........#",
					"#..*....3.#",
					"##.2....:##",
					"###..@..###",
					"###########" },
			Guest.human("exile_elder", "custom/mods/cls_conjurer.png", 2).asks(),
			Guest.beast("exile_rat", "custom/pet_rat.png", 16, 16, 2, 0, 0, 0, 1),
			Guest.beast("exile_snake", "custom/pet_snake.png", 12, 11, 6, 0, 1, 2, 3, 2, 1),
			Guest.beast("exile_bat", "custom/pet_bat.png", 15, 15, 8, 0, 1)),

	NECROMANCER ( HeroClass.NECROMANCER, "custom/tiles_region_necro.png", "custom/water_region_necro.png", '.',
			new String[]{
					"###########",
					"#%##.>.##%#",
					"#.S.....S.#",
					"#......1..#",
					"#.S.....S.#",
					"#,........#",
					"#,S,2...S.#",
					"#,,,..3...#",
					"#.S..@..S.#",
					"###########" },
			Guest.human("necromancer_gravedigger", "custom/rmx_necromancer.png", 2).asks(),
			Guest.beast("necromancer_ghost", "sprites/ghost.png", 14, 15, 5, 0, 1),
			Guest.child("necromancer_daughter", "custom/dpd_sorceress.png", 3)),

	TIME_SHIFTER ( HeroClass.TIME_SHIFTER, Assets.Environment.TILES_CITY, Assets.Environment.WATER_CITY, '.',
			new String[]{
					"###########",
					"#%###>###%#",
					"#S...=...S#",
					"#.1..=....#",
					"#....=....#",
					"#P...=..3P#",
					"#....=....#",
					"#..2.=....#",
					"#P...@...P#",
					"###########" },
			Guest.human("time_shifter_ringer", "sprites/duelist.png", 1),
			Guest.child("time_shifter_niece", "custom/dpd_sorceress.png", 3).asks(),
			Guest.human("time_shifter_brother", "custom/rmx_necromancer.png", 6)),

	DEVOURER ( HeroClass.DEVOURER, Assets.Environment.TILES_CAVES, Assets.Environment.WATER_CAVES, '.',
			new String[]{
					"###########",
					"####.>.####",
					"##.......##",
					"#.==...==.#",
					"#.=1...==.#",
					"#....*....#",
					"#.......3.#",
					"#.2.......#",
					"##...@...##",
					"###########" },
			Guest.human("devourer_grandmother", "sprites/huntress.png", 2),
			Guest.child("devourer_sister", "custom/dpd_sorceress.png", 1).asks(),
			Guest.human("devourer_hunter", "custom/dpd_exile.png", 2)),

	ELF ( HeroClass.ELF, Assets.Environment.TILES_SEWERS, Assets.Environment.WATER_SEWERS, ',',
			new String[]{
					"###########",
					"##,;,>,;,##",
					"#,==,.,1=,#",
					"#,==,.,==,#",
					"#,,,,.,,,,#",
					"#,==,.,,;,#",
					"#,=2,.,~~,#",
					"#,,,,.3~~~#",
					"##;,,@,~~##",
					"###########" },
			Guest.human("elf_chief", "custom/rmx_elf.png", 6),
			Guest.human("elf_weaver", "sprites/huntress.png", 4),
			Guest.child("elf_child", "sprites/cleric.png", 1).asks()),

	GNOLL ( HeroClass.GNOLL, Assets.Environment.TILES_CAVES, Assets.Environment.WATER_CAVES, '.',
			new String[]{
					"###########",
					"###%.>.%###",
					"#.==...==.#",
					"#.==...==.#",
					"#.....1...#",
					"#..*....*.#",
					"#.==...==.#",
					"#.==2..==.#",
					"#....@....#",
					"###########" },
			Guest.human("gnoll_granny", "sprites/shaman.png", 0),
			Guest.child("gnoll_pup", "sprites/gnoll.png", 0).asks()),

	DOCTOR ( HeroClass.DOCTOR, Assets.Environment.TILES_PRISON, Assets.Environment.WATER_PRISON, '=',
			new String[]{
					"###########",
					"#B#B#>#B#B#",
					"#==.....==#",
					"#.........#",
					"#==.....2=#",
					"#.........#",
					"#==...1.==#",
					"#..3......#",
					"#P...@...P#",
					"###########" },
			Guest.human("doctor_nurse", "sprites/cleric.png", 1).asks(),
			Guest.human("doctor_patient", "custom/fork_patient.png", 0).size(12, 16),
			Guest.child("doctor_recovered", "custom/mods/cls_doctor.png", 2)),

	HIGH_PRIEST ( HeroClass.HIGH_PRIEST, "custom/mods/tiles_temple.png", "custom/mods/water_temple.png", '.',
			new String[]{
					"###########",
					"#T%#=>=#%T#",
					"#P..===..P#",
					"#....=.1..#",
					"#.===.===.#",
					"#.........#",
					"#.==2.===.#",
					"#......3..#",
					"#T...@...T#",
					"###########" },
			Guest.human("high_priest_bellringer", "custom/mods/cls_high_priest.png", 2),
			Guest.human("high_priest_mother", "sprites/duelist.png", 5).asks(),
			Guest.human("high_priest_acolyte", "custom/dpd_scholar.png", 0)),

	CONJURER ( HeroClass.CONJURER, Assets.Environment.TILES_CITY, Assets.Environment.WATER_CITY, '.',
			new String[]{
					"###########",
					"#%###>###%#",
					"#,,..=..,,#",
					"#....=.3..#",
					"#.P..=....#",
					"#..2.=....#",
					"#.P..=..,,#",
					"#,...=.1,,#",
					"#,,..@..,,#",
					"###########" },
			Guest.beast("conjurer_chicken", "custom/mods/sum_chicken.png", 15, 15, 2, 0, 1),
			Guest.beast("conjurer_wraith", "custom/mods/sum_rose_wraith.png", 14, 15, 5, 0, 1),
			Guest.beast("conjurer_wizard", "custom/mods/sum_wizard.png", 12, 15, 2, 0, 0, 0, 1)),

	RAT_KING ( HeroClass.RAT_KING, Assets.Environment.TILES_SEWERS, Assets.Environment.WATER_SEWERS, '.',
			new String[]{
					"###########",
					"#%#%#>#%#%#",
					"#~~..=..~~#",
					"#~.1.=...~#",
					"#~...=.2.~#",
					"#~~..=..~~#",
					"#~..3=...~#",
					"#~...=...~#",
					"#P..T@T..P#",
					"###########" },
			Guest.beast("rat_king_guard", "sprites/rat.png", 16, 15, 2, 0, 0, 0, 1),
			Guest.beast("rat_king_chamberlain", "custom/pet_rat.png", 16, 16, 2, 0, 0, 0, 1).asks(),
			Guest.beast("rat_king_mouse", "sprites/rat.png", 16, 15, 2, 0, 0, 0, 1).scale(0.75f));

	public final HeroClass cls;
	final String tiles, water;
	private final char under; //what the people stand on
	private final String[] map;
	final Guest.Look[] guests;

	FarewellScene( HeroClass cls, String tiles, String water, char under, String[] map, Guest.Look... guests ){
		this.cls = cls;
		this.tiles = tiles;
		this.water = water;
		this.under = under;
		this.map = map;
		this.guests = guests;
	}

	//null for a hero without one, like one that a new version of SPD brings
	public static FarewellScene of( HeroClass cls ){
		for (FarewellScene s : values()) if (s.cls == cls) return s;
		return null;
	}

	/** The place as terrain, row by row, for the story's scenes; there the way into the dungeon is closed. */
	public int[][] scenery(){
		int[][] rows = new int[height()][width()];
		for (int i = 0; i < width()*height(); i++) rows[i / width()][i % width()] = terrain(at(i) == '>' ? i - 1 : i);
		return rows;
	}

	public String tiles(){
		return tiles;
	}

	public String water(){
		return water;
	}

	public int guests(){
		return guests.length;
	}

	//the end of the guest's texts, like warrior_widow
	public String guest( int i ){
		return guests[i].id;
	}

	public CharSprite guestSprite( int i ){
		return new Guest.Sprite(guests[i]);
	}

	public String guestName( int i ){
		return Messages.get(Guest.class, guests[i].id + "_name");
	}

	//where the hero starts, or a guest if i isn't negative: column and row
	public Point spot( int i ){
		int cell = find(i < 0 ? '@' : (char) ('1' + i));
		return new Point(cell % width(), cell / width());
	}

	int width(){
		return map[0].length();
	}

	int height(){
		return map.length;
	}

	private char at( int cell ){
		return map[cell / width()].charAt(cell % width());
	}

	int find( char c ){
		for (int i = 0; i < width()*height(); i++) if (at(i) == c) return i;
		return -1;
	}

	int terrain( int cell ){
		char c = at(cell);
		if (Character.isDigit(c)) c = under;
		switch (c){
			case '%': return Terrain.WALL_DECO;
			case '.': case '@': return Terrain.EMPTY;
			case ':': return Terrain.EMPTY_DECO;
			case '=': return Terrain.EMPTY_SP;
			case ',': return Terrain.GRASS;
			case ';': return Terrain.HIGH_GRASS;
			case '~': return Terrain.WATER;
			case 'S': return Terrain.STATUE;
			case 'T': return Terrain.STATUE_SP;
			case 'B': return Terrain.BOOKSHELF;
			case 'P': return Terrain.PEDESTAL;
			case '*': return Terrain.EMBERS;
			case 'O': return Terrain.EMPTY_WELL;
			case '>': return Terrain.EXIT;
			case '#': default: return Terrain.WALL;
		}
	}
}
