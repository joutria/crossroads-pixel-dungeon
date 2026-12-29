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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.relics;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Pressure;
import com.shatteredpixel.shatteredpixeldungeon.fork.lore.ExpeditionPage;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.DocumentPage;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

/**
 * Ilsa Marn's compass, the one that led the expedition's draughtswoman to the bottom. The Relic trader owned it and
 * sells it once. Carried, its needle points on each new floor to the nearest page lying on it, or else to the nearest
 * hidden door; with the Magical Compass trinket too, the way to the exit is always shown. Its cost is Ilsa's own
 * warning: a finished map is a door. Every floor you explore almost whole while you carry it raises your Pressure,
 * and the Cartographer, Bram Ren's great-granddaughter, won't trade with whoever carries it.
 */
public class IlsaCompass extends Item {

	//relics the trader asks for it
	public static final int PRICE = 3;
	//share of a floor's walkable ground seen or mapped that counts as a finished map
	public static final float FINISHED = 0.95f;
	//Pressure for each finished map
	public static final float PRESSURE = 8f;

	public static final String SOLD = "ilsa_compass";

	{
		image = ForkItemSprites.FORK_COMPASS;
		unique = true;
	}

	private static final ItemSprite.Glowing NEEDLE = new ItemSprite.Glowing(0x88CCFF);

	@Override
	public ItemSprite.Glowing glowing() {
		return NEEDLE;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 0;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (super.doPickUp(hero, pos)){
			check(hero);
			return true;
		}
		return false;
	}

	public static boolean carried( Hero hero ){
		return hero != null && hero.belongings != null && hero.belongings.getItem(IlsaCompass.class) != null;
	}

	//ForkHooks.levelSwitched and on pickup: the needle keeps count of the floors while the compass is carried
	public static void check( Hero hero ){
		if (carried(hero) && hero.buff(Needle.class) == null) Buff.affect(hero, Needle.class);
	}

	//ForkTrinkets.newFloor, the first time on a floor: the needle points to the nearest page on the floor, else to the
	//nearest hidden door, which it shows
	public static void point( Hero hero ){
		if (!carried(hero) || Dungeon.level == null) return;
		Level level = Dungeon.level;
		int page = -1;
		for (Heap heap : level.heaps.valueList()){
			if (heap.type != Heap.Type.HEAP && heap.type != Heap.Type.FOR_SALE) continue;
			boolean hasPage = false;
			for (Item i : heap.items) if (i instanceof DocumentPage || i instanceof ExpeditionPage) hasPage = true;
			if (hasPage && (page < 0 || level.distance(hero.pos, heap.pos) < level.distance(hero.pos, page))) page = heap.pos;
		}
		if (page >= 0 && mapWay(hero, page)){
			GLog.p(Messages.get(IlsaCompass.class, "points_page"));
			return;
		}
		int door = -1;
		for (int i = 0; i < level.length(); i++){
			if (level.map[i] == Terrain.SECRET_DOOR && (door < 0 || level.distance(hero.pos, i) < level.distance(hero.pos, door))) door = i;
		}
		if (door >= 0){
			level.discover(door);
			mapWay(hero, door);
			GLog.p(Messages.get(IlsaCompass.class, "points_door"));
		}
	}

	//maps the cells along the way to a cell, as the Magical Compass does for the exit
	private static boolean mapWay( Hero hero, int to ){
		Level level = Dungeon.level;
		boolean[] walk = BArray.or(level.passable, level.avoid, null);
		for (int i = 0; i < walk.length; i++){
			if (level.map[i] == Terrain.SECRET_DOOR || level.map[i] == Terrain.LOCKED_DOOR) walk[i] = true;
		}
		walk[to] = true;
		PathFinder.Path path = PathFinder.find(hero.pos, to, walk);
		if (path == null) return false;
		for (int cell : path){
			for (int n : PathFinder.NEIGHBOURS9){
				int c = cell + n;
				if (c >= 0 && c < level.length() && level.discoverable[c]) level.mapped[c] = true;
			}
		}
		GameScene.updateFog();
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT, 0.5f);
		return true;
	}

	//share of this floor's walkable ground the hero has seen or has on the map
	public static float explored( Level level ){
		int ground = 0, known = 0;
		for (int i = 0; i < level.length(); i++){
			if (!level.passable[i] || !level.discoverable[i]) continue;
			ground++;
			if (level.visited[i] || level.mapped[i]) known++;
		}
		return ground == 0 ? 0f : known / (float) ground;
	}

	private static String floorKey(){
		return "ilsa_map_" + Dungeon.depth + "_" + Dungeon.branch;
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		int maps = ForkQuests.get("ilsa_maps");
		if (maps > 0) desc += "\n\n" + Messages.get(this, "maps", maps);
		return desc;
	}

	/** Counts the floors finished while the compass is carried. */
	public static class Needle extends Buff {

		{
			revivePersists = true;
		}

		@Override
		public boolean act() {
			Hero hero = target instanceof Hero ? (Hero) target : null;
			if (hero == null || !carried(hero)){
				detach();
				return true;
			}
			if (Dungeon.level != null && ForkQuests.get(floorKey()) == 0 && explored(Dungeon.level) >= FINISHED){
				ForkQuests.set(floorKey(), 1);
				ForkQuests.add("ilsa_maps", 1);
				Pressure p = Pressure.get(hero);
				if (p != null) p.add(PRESSURE);
				GLog.w(Messages.get(IlsaCompass.class, "finished"));
			}
			spend(10f);
			return true;
		}
	}
}
