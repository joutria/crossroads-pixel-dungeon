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

package com.shatteredpixel.shatteredpixeldungeon.fork.temple;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Maze;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * The temple's chambers. Each is 17x17 with a door in the middle of each side and a prize in the centre.
 * Several layouts come from ARranged Pixel Dungeon; the stone blocks and the chest maze follow
 * Magic Ling Pixel Dungeon's idea with layouts made on the spot, so they are always solvable.
 */
public class Chambers {

	public static final int SIZE = 17;
	private static final int R = SIZE/2;
	static final int YARD = 5; //half the side of the stone blocks' yard

	public enum Kind {
		MAZE, MINES, SENTRIES, SENTRY_MAZE, WARP, PIRANHAS, MIMICS, CONFUSION, STORM, LIBRARY, GNOLLS, BLOCKS, CHESTS
	}

	private final TempleLevel level;
	private final int w, center;

	Chambers( TempleLevel level, int center ){
		this.level = level;
		this.w = level.width();
		this.center = center;
	}

	//different kinds, in random order
	public static ArrayList<Kind> draw( int n ){
		ArrayList<Kind> all = new ArrayList<>(Arrays.asList(Kind.values()));
		Random.shuffle(all);
		while (all.size() > n) all.remove(all.size() - 1);
		return com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.chambers(all);
	}

	private int at( int x, int y ){
		return center + x + y*w;
	}

	private void set( int x, int y, int terrain ){
		level.map[at(x, y)] = terrain;
	}

	private int get( int x, int y ){
		return level.map[at(x, y)];
	}

	//a square ring or a filled square around the centre
	private void ring( int r, int terrain, boolean filled ){
		for (int x = -r; x <= r; x++){
			for (int y = -r; y <= r; y++){
				if (filled || Math.max(Math.abs(x), Math.abs(y)) == r) set(x, y, terrain);
			}
		}
	}

	//the cells right behind the doors and the centre never hold anything nasty
	private static boolean kept( int x, int y ){
		return Math.abs(x) <= 1 && Math.abs(y) <= 1
				|| Math.abs(x) <= 1 && Math.abs(y) >= R - 1 || Math.abs(y) <= 1 && Math.abs(x) >= R - 1;
	}

	private void draw( String[] rows ){
		for (int y = 0; y < SIZE; y++){
			for (int x = 0; x < SIZE; x++){
				set(x - R, y - R, terrain(rows[y].charAt(x)));
			}
		}
	}

	private static int terrain( char c ){
		switch (c){
			case '#': return Terrain.WALL;
			case '+': return Terrain.DOOR;
			case ' ': return Terrain.CHASM;
			case '_': return Terrain.EMPTY_SP;
			case 'P': return Terrain.PEDESTAL;
			case '^': return Terrain.TRAP;
			case 'S': return Terrain.STATUE;
			case 's': return Terrain.STATUE_SP;
			case 'B': return Terrain.BOOKSHELF;
			case 'A': return Terrain.ALCHEMY;
			case 'g': return Terrain.HIGH_GRASS;
			case 'm': return Terrain.EMBERS;
			default:  return Terrain.EMPTY;
		}
	}

	void build( Kind kind ){
		ring(R, Terrain.EMPTY, true);
		boolean prize = true;
		switch (kind){
			case MAZE:        maze(); break;
			case MINES:       mines(); break;
			case SENTRIES:    sentries(); break;
			case SENTRY_MAZE: walls(true); break;
			case WARP:        warp(); break;
			case PIRANHAS:    piranhas(); break;
			case MIMICS:      mimics(); break;
			case CONFUSION:   confusion(); break;
			case STORM:       storm(); break;
			case LIBRARY:     library(); break;
			case GNOLLS:      gnolls(); break;
			case BLOCKS:      blocks(); prize = false; break;
			case CHESTS:      walls(false); break;
		}
		if (kind == Kind.LIBRARY) prize = false;
		if (prize){
			set(0, 0, Terrain.PEDESTAL);
			level.drop(goodPrize(), center);
		}
	}

	//--- prizes ---

	static Item smallPrize(){
		return Generator.randomUsingDefaults(Random.oneOf(Generator.Category.POTION, Generator.Category.SCROLL,
				Generator.Category.STONE, Generator.Category.SEED, Generator.Category.FOOD, Generator.Category.GOLD));
	}

	static Item goodPrize(){
		switch (Random.Int(6)){
			case 0:  return new PotionOfHealing();
			case 1:  return new StoneOfEnchantment();
			case 2:  return new EnergyCrystal().quantity(Random.IntRange(8, 12));
			case 3:  return clean(Generator.randomArmor(Dungeon.depth/5 + 1));
			case 4:  return clean(Generator.randomWeapon(Dungeon.depth/5 + 1));
			default: return Generator.randomUsingDefaults(Random.oneOf(Generator.Category.POTION, Generator.Category.SCROLL));
		}
	}

	private static Item clean( Item i ){
		if (i instanceof Weapon && ((Weapon) i).hasCurseEnchant()) ((Weapon) i).enchant(null);
		if (i instanceof Armor && ((Armor) i).hasCurseGlyph()) ((Armor) i).inscribe(null);
		i.cursed = false;
		i.cursedKnown = true;
		return i;
	}

	private void chest( int cell ){
		level.drop(smallPrize(), cell).type = Heap.Type.CHEST;
	}

	private void mob( Mob m, int cell ){
		m.pos = cell;
		level.mobs.add(m);
	}

	//--- the chambers ---

	//rings of walls with one door each
	private void maze(){
		ring(R, Terrain.BOOKSHELF, false);
		ring(R - 1, Terrain.EMPTY_SP, false);
		for (int r = R - 2; r >= 1; r--){
			ring(r, r % 2 == 0 ? Terrain.WALL : Terrain.FURROWED_GRASS, false);
			if (r % 2 == 0){
				int along = Random.IntRange(-(r - 1), r - 1);
				int side = Random.oneOf(-r, r);
				if (Random.Int(2) == 0) set(along, side, Terrain.DOOR);
				else set(side, along, Terrain.DOOR);
			}
		}
		for (int i : new int[]{-1, 0, 1}){
			set(i, -R, Terrain.EMPTY_SP);
			set(i, R, Terrain.EMPTY_SP);
			set(-R, i, Terrain.EMPTY_SP);
			set(R, i, Terrain.EMPTY_SP);
		}
	}

	//hidden explosive traps; the scorched ground has already blown up, and shows a safe way
	private void mines(){
		boolean[][] safe = new boolean[SIZE][SIZE];
		for (int[] d : new int[][]{{0, -R}, {0, R}, {-R, 0}, {R, 0}}){
			int x = d[0], y = d[1];
			while (x != 0 || y != 0){
				safe[x + R][y + R] = true;
				//drift towards the centre, with detours
				if (Random.Int(3) == 0){
					int nx = x, ny = y;
					if (d[0] == 0) nx += Random.oneOf(-1, 1);
					else ny += Random.oneOf(-1, 1);
					if (Math.abs(nx) < R && Math.abs(ny) < R){
						x = nx;
						y = ny;
					}
				} else if (Math.abs(x) > Math.abs(y) || Math.abs(x) == Math.abs(y) && Random.Int(2) == 0) x -= Integer.signum(x);
				else y -= Integer.signum(y);
			}
		}
		for (int x = -R; x <= R; x++){
			for (int y = -R; y <= R; y++){
				if (safe[x + R][y + R]) set(x, y, Terrain.EMBERS);
				else if (kept(x, y)) set(x, y, Terrain.EMPTY_SP);
				else if (Random.Int(3) == 0){
					set(x, y, Terrain.SECRET_TRAP);
					level.setTrap(new ExplosiveTrap().hide(), at(x, y));
				}
			}
		}
	}

	private static final String[] SENTRY_HALL = {
			"####PPP#.#PPP####",
			"####sss#.#sss####",
			"##_____________##",
			"##_____________##",
			"Ps_____________sP",
			"Ps_____sss_____sP",
			"Ps_____________sP",
			"##___s_mmm_s___##",
			"..___s_mPm_s___..",
			"##___s_mmm_s___##",
			"Ps_____________sP",
			"Ps_____sss_____sP",
			"Ps_____________sP",
			"##_____________##",
			"##_____________##",
			"####sss#.#sss####",
			"####PPP#.#PPP####"
	};

	private void sentries(){
		draw(SENTRY_HALL);
		for (int[] s : new int[][]{{-3, -R}, {3, -R}, {-3, R}, {3, R}, {-R, -3}, {-R, 3}, {R, -3}, {R, 3}}){
			mob(new TempleSentry(), at(s[0], s[1]));
		}
	}

	//winding corridors: with sentries in the dead ends, or with chests, half of which bite
	private void walls( boolean sentries ){
		boolean[][] m = new boolean[SIZE][SIZE];
		for (int i = 0; i < SIZE; i++) m[i][0] = m[0][i] = m[i][SIZE - 1] = m[SIZE - 1][i] = Maze.FILLED;
		m[R][0] = m[R][SIZE - 1] = m[0][R] = m[SIZE - 1][R] = Maze.EMPTY;
		m = Maze.generate(m);
		for (int x = R - 1; x <= R + 1; x++) for (int y = R - 1; y <= R + 1; y++) m[x][y] = Maze.EMPTY;
		for (int[] d : new int[][]{{R, 1}, {R, SIZE - 2}, {1, R}, {SIZE - 2, R}}) m[d[0]][d[1]] = Maze.EMPTY;
		ArrayList<Integer> ends = new ArrayList<>();
		for (int x = 0; x < SIZE; x++){
			for (int y = 0; y < SIZE; y++){
				set(x - R, y - R, m[x][y] ? Terrain.WALL : sentries ? Terrain.EMPTY_SP : Terrain.EMPTY);
				if (m[x][y] || kept(x - R, y - R) || x == 0 || y == 0 || x == SIZE - 1 || y == SIZE - 1) continue;
				int closed = 0;
				for (int[] n : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (m[x + n[0]][y + n[1]]) closed++;
				if (closed == 3) ends.add(at(x - R, y - R));
			}
		}
		Random.shuffle(ends);
		for (int i = 0; i < ends.size() && i < 8; i++){
			int cell = ends.get(i);
			if (sentries && i < 4){
				level.map[cell] = Terrain.PEDESTAL;
				mob(new TempleSentry(), cell);
			} else if (sentries && i < 6 || !sentries && i % 2 == 0){
				chest(cell);
			} else if (!sentries){
				level.mobs.add(Mimic.spawnAt(cell, false));
			}
		}
	}

	private static final String[] WARP = {
			"SsSSPSSs_SSSSSSSS",
			"S^^^^^^^PS^^s^^^s",
			"S^^^SSSS_S^^^P^^S",
			"S^P^^^S_SS^^^^^^S",
			"Ss^^SPSs^S^^S^S^P",
			"S^^^^^^^^S^^P^S^S",
			"S^^^^^^^^S^^SSS^S",
			"SSSSSSSS_S^^s_S^S",
			"_P_S^^^_P_^^^S_P_",
			"s^S_s^^S_SSSSSSSS",
			"S^SSS^^S^^^^^^^^S",
			"S^S^P^^S^^^^^^^^S",
			"P^S^S^^S^sSPS^^sS",
			"S^^^^^^SS_S^^^P^S",
			"S^^P^^^S_SSSS^^^S",
			"s^^^s^^SP^^^^^^^S",
			"SSSSSSSS_sSSPSSsS"
	};

	//gaps that only a warp stone gets you across; the stones lie around
	private void warp(){
		draw(WARP);
		for (int x = -R; x <= R; x++){
			for (int y = -R; y <= R; y++){
				if (get(x, y) == Terrain.TRAP) level.setTrap(new FlashingTrap().reveal(), at(x, y));
			}
		}
		for (int[] o : new int[][]{{-3, -4}, {-6, -5}, {-4, -8}, {4, -3}, {5, -6}, {8, -4}, {3, 4}, {6, 5}, {4, 8},
				{-4, 3}, {-5, 6}, {-8, 4}, {0, -7}, {7, 0}, {0, 7}, {-7, 0}}){
			level.drop(new StoneOfBlink(), at(o[0], o[1]));
		}
	}

	//a dry cross over a pool; the chests stand on islands in the water
	private void piranhas(){
		ring(R - 1, Terrain.EMPTY_SP, true);
		ring(R - 2, Terrain.WATER, true);
		for (int i = -R; i <= R; i++){
			set(i, 0, Terrain.EMPTY_SP);
			set(0, i, Terrain.EMPTY_SP);
		}
		for (int x : new int[]{-3, 3}){
			for (int y : new int[]{-3, 3}){
				set(x, y, Terrain.EMPTY_SP);
				chest(at(x, y));
				mob(Piranha.random(), at(x + Integer.signum(x), y));
			}
		}
	}

	private void mimics(){
		ring(R, Terrain.FURROWED_GRASS, true);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int x = -R + 1; x < R; x += 2) for (int y = -R + 1; y < R; y += 2) if (!kept(x, y)) cells.add(at(x, y));
		Random.shuffle(cells);
		for (int i = 0; i < 12; i++){
			if (i % 3 == 0) chest(cells.get(i));
			else level.mobs.add(Mimic.spawnAt(cells.get(i), false));
		}
	}

	private static final String[] CONFUSION = {
			".......S.S.......",
			".......#.#.......",
			".................",
			".................",
			".................",
			".................",
			".......SSS.......",
			"S#....S___S....#S",
			".........P.......",
			"S#....S___S....#S",
			".......SSS.......",
			".................",
			".................",
			".................",
			".................",
			".......#.#.......",
			".......S.S......."
	};

	//vents that never stop, between frost traps
	private void confusion(){
		draw(CONFUSION);
		set(1, 0, Terrain.EMPTY_SP);
		for (int[] c : new int[][]{{-2, 0}, {2, 0}, {0, -2}, {0, 2}}) set(c[0], c[1], Terrain.EMPTY_SP);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int x = -R + 2; x < R - 1; x++){
			for (int y = -R + 2; y < R - 1; y++){
				if (Math.abs(x) <= 3 && Math.abs(y) <= 3 || x == 0 || y == 0) continue;
				cells.add(at(x, y));
			}
		}
		Random.shuffle(cells);
		for (int i = 0; i < 40; i++){
			int c = cells.get(i);
			if (i < 14){
				level.map[c] = Terrain.TRAP;
				level.setTrap(new ChillingTrap().reveal(), c);
			} else {
				level.map[c] = Terrain.INACTIVE_TRAP;
				level.setTrap(new Vent().reveal(), c);
				Blob.seed(c, 20, Gas.class, level);
			}
		}
	}

	//a flooded chamber: every few turns lightning runs through the water, so go from stone to stone
	private void storm(){
		ring(R, Terrain.WATER, true);
		ring(R - 1, Terrain.BOOKSHELF, false);
		ring(R - 4, Terrain.BOOKSHELF, false);
		for (int i = -R; i <= R; i++){
			set(i, 0, Terrain.WATER);
			set(0, i, Terrain.WATER);
		}
		for (int s : new int[]{-1, 1}){
			for (int i : new int[]{R, 5, 2}){
				set(s*i, 0, Terrain.EMPTY_SP);
				set(0, s*i, Terrain.EMPTY_SP);
			}
			for (int t : new int[]{-1, 1}){
				set(s*6, t*6, Terrain.EMPTY_SP);
				chest(at(s*6, t*6));
				set(s*3, t*3, Terrain.EMPTY_SP);
			}
		}
		set(0, 0, Terrain.PEDESTAL);
		for (int i = 1; i <= R; i++) if (get(i, 0) == Terrain.WATER) Blob.seed(at(i, 0), 1, Storm.class, level);
		for (int i = 1; i <= R; i++) if (get(-i, 0) == Terrain.WATER) Blob.seed(at(-i, 0), 1, Storm.class, level);
	}

	private static final String[] LIBRARY = {
			"_________________",
			"_BBBBBBB_BBBBBBB_",
			"_________________",
			"_BBBBBBB_BBBBBBB_",
			"__________P___P__",
			"_BBBBBBB__P_A_P__",
			"__________P___P__",
			"_________________",
			"_________________",
			"__________s_s_s__",
			"_________________",
			"_BBBBBBB_BBBBBBB_",
			"_________________",
			"_BBBBBBB_BBBBBBB_",
			"_________________",
			"_BBBBBBB_BBBBBBB_",
			"_________________"
	};

	//a quiet corner to brew something
	private void library(){
		draw(LIBRARY);
		for (int y = -4; y <= -2; y++){
			level.drop(y == -2 ? Generator.randomUsingDefaults(Generator.Category.FOOD)
					: new EnergyCrystal().quantity(Random.IntRange(6, 10)), at(2, y));
			level.drop(Generator.randomUsingDefaults(y == -4 ? Generator.Category.SCROLL : Generator.Category.POTION), at(6, y));
		}
	}

	private static final String[] GNOLLS = {
			"_____#_+_+_______",
			"_   _#_#_#      _",
			"_ P _# #s#P P P _",
			"_   _#B#_#      _",
			"_ P _#_+_+_______",
			"_   _###+########",
			"_ P _#BBgBB#_B __",
			"+###+#BgggB#+###+",
			"__s__+ggPgg+__s__",
			"+###+#BgggB#+###+",
			"__ B_#BBgBB#_ P _",
			"########+###_   _",
			"_______+_+_#_ P _",
			"_      #_#B#_   _",
			"_ P P P#s# #_ P _",
			"_      #_#_#_   _",
			"_______+_+_#_____"
	};

	private void gnolls(){
		draw(GNOLLS);
		int[][] posts = {{-6, -2}, {-6, -6}, {2, -6}, {6, -6}, {6, 2}, {6, 6}, {-2, 6}, {-6, 6}};
		for (int[] p : posts){
			if (get(p[0], p[1]) != Terrain.PEDESTAL) continue;
			TempleGnoll g = new TempleGnoll();
			mob(g, at(p[0], p[1]));
		}
	}

	//push every stone block onto a plate. Made by pulling them off the plates, so it can always be done
	private void blocks(){
		ring(YARD, Terrain.EMPTY_SP, true);
		for (int x : new int[]{-3, 3}) for (int y : new int[]{-3, 3}) set(x, y, Terrain.STATUE_SP);
		int n = 2*YARD + 1, count = 4;
		int[] plates = new int[count], blocks = new int[count];
		for (int tries = 0; tries < 200; tries++){
			ArrayList<Integer> free = new ArrayList<>();
			for (int x = -YARD + 1; x < YARD; x++){
				for (int y = -YARD + 1; y < YARD; y++){
					if ((x != 0 || y != 0) && get(x, y) == Terrain.EMPTY_SP) free.add(at(x, y));
				}
			}
			Random.shuffle(free);
			for (int i = 0; i < count; i++) plates[i] = blocks[i] = free.get(i);
			int who = at(-R, 0);
			for (int step = 0; step < 60; step++){
				boolean[] reach = reach(who, blocks);
				int b = Random.Int(count);
				int dir = Random.oneOf(1, -1, w, -w);
				int next = blocks[b] + dir, after = next + dir;
				if (!inYard(next, YARD) || !reach[next] || !open(after, blocks)) continue;
				blocks[b] = next;
				who = after;
			}
			boolean good = true;
			for (int b : blocks) for (int p : plates) if (b == p) good = false;
			for (int b : blocks) if (b == center) good = false;
			if (good) break;
		}
		for (int i = 0; i < count; i++){
			level.map[plates[i]] = Terrain.INACTIVE_TRAP;
			level.setTrap(new Plate().reveal(), plates[i]);
			StoneBlock s = new StoneBlock();
			s.home = blocks[i];
			mob(s, blocks[i]);
		}
		level.setBlocks(center, plates);
	}

	private boolean inYard( int cell, int r ){
		return Math.abs(cell % w - center % w) <= r && Math.abs(cell / w - center / w) <= r;
	}

	private boolean open( int cell, int[] blocks ){
		if (!inYard(cell, R) || level.map[cell] == Terrain.STATUE_SP) return false;
		for (int b : blocks) if (b == cell) return false;
		return true;
	}

	//the cells somebody can walk to around the blocks (four directions are enough here)
	private boolean[] reach( int from, int[] blocks ){
		boolean[] seen = new boolean[level.length()];
		java.util.ArrayDeque<Integer> todo = new java.util.ArrayDeque<>();
		todo.add(from);
		seen[from] = true;
		while (!todo.isEmpty()){
			int c = todo.poll();
			for (int d : new int[]{1, -1, w, -w}){
				if (!seen[c + d] && open(c + d, blocks)){
					seen[c + d] = true;
					todo.add(c + d);
				}
			}
		}
		return seen;
	}

	//--- what the chambers are made of ---

	/** Decoration only: where the gas comes from. */
	public static class Vent extends Trap {
		{
			color = BLACK;
			shape = GRILL;
			canBeHidden = false;
			active = false;
		}

		@Override
		public void activate(){}
	}

	/** Where a stone block has to go. */
	public static class Plate extends Trap {
		{
			color = YELLOW;
			shape = LARGE_DOT;
			canBeHidden = false;
			active = false;
		}

		@Override
		public void activate(){}
	}

	/** Keeps itself alive on its cells and does something with them. */
	private static abstract class Source extends Blob {
		protected int turn = 0;

		@Override
		protected void evolve(){
			turn++;
			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					int cell = i + j*Dungeon.level.width();
					off[cell] = cur[cell];
					volume += off[cell];
					if (cur[cell] > 0) pour(cell);
				}
			}
		}

		protected abstract void pour( int cell );

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("turn", turn);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			turn = bundle.getInt("turn");
		}
	}

	public static class Gas extends Source {
		@Override
		protected void pour( int cell ){
			if (Blob.volumeAt(cell, ConfusionGas.class) < 40) GameScene.add(Blob.seed(cell, 8, ConfusionGas.class));
		}
	}

	public static class Storm extends Source {
		static final int EVERY = 9;

		@Override
		protected void pour( int cell ){
			int phase = turn % EVERY;
			if (phase >= EVERY - 2 && Dungeon.level.heroFOV[cell]) CellEmitter.center(cell).burst(SparkParticle.FACTORY, 4);
			if (phase == EVERY - 2 && Dungeon.level.heroFOV[cell]) Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.5f);
			//it runs through all the water it touches
			if (phase == 0 && Dungeon.level.water[cell]) GameScene.add(Blob.seed(cell, 2, Electricity.class));
		}

		@Override
		public String tileDesc(){
			return Messages.get(this, "desc");
		}
	}
}
