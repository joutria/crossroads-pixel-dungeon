package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Once per run, in one of the new regions, the shopkeeper has been carried off by the
 * region's creatures. The shop on the region's first floor stands empty, and the shopkeeper
 * is held somewhere on that floor, guarded. Free them and the shop opens, cheaper for you.
 */
public class ShopRescue {

	private static final String KEY = "region_rescue";

	public static void newRun(){
		ForkQuests.set(KEY, Random.IntRange(1, ForkRegions.REGIONS));
	}

	private static String doneKey( Region r ){
		return "region_rescued_" + r.id;
	}

	public static boolean rescued( Region r ){
		return ForkQuests.get(doneKey(r)) > 0;
	}

	public static void markRescued( Region r ){
		ForkQuests.set(doneKey(r), 1);
	}

	//shop prices on a floor where you freed the shopkeeper
	public static int price( int price ){
		Region r = ForkRegions.current();
		if (r != null && rescued(r)) return Math.max(1, price * 4 / 5);
		if (com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorEvents.shopSaved()) return Math.max(1, price * 4 / 5);
		return price;
	}

	//while the floor is made: takes the shopkeeper and the stock away, and hides the captive
	public static void setup( Level level, Region r ){
		if (ForkQuests.get(KEY) != r.index) return;

		Shopkeeper keeper = null;
		for (Mob m : level.mobs){
			if (m instanceof Shopkeeper) keeper = (Shopkeeper) m;
		}
		if (keeper == null) return;

		CapturedShopkeeper captive = new CapturedShopkeeper();
		captive.region = r.index;
		captive.shopPos = keeper.pos;
		level.mobs.remove(keeper);

		for (Heap h : level.heaps.valueList().toArray(new Heap[0])){
			if (h.type != Heap.Type.FOR_SALE) continue;
			for (Item i : h.items) captive.stash(h.pos, i);
			level.heaps.remove(h.pos);
		}

		//as far from the stairs and the shop as we can find
		int cell = -1;
		for (int dist = 20; dist >= 4 && cell < 0; dist -= 4){
			for (int tries = 0; tries < 30; tries++){
				int c = QuestNPC.freeCell(level, level.entrance(), dist);
				if (c >= 0 && level.distance(c, captive.shopPos) >= dist / 2
						&& com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement.good(level, c)){
					cell = c;
					break;
				}
			}
		}
		if (cell < 0) cell = QuestNPC.freeCell(level, level.entrance(), 2);
		if (cell < 0){
			//nowhere to hide them: give the shop back as it was
			level.mobs.add(keeper);
			captive.restock(level);
			return;
		}
		captive.pos = cell;
		level.mobs.add(captive);

		//the jailers: one of the region's mid-tier enemies and two of its common ones
		ArrayList<Class<? extends Mob>> guards = new ArrayList<>();
		if (r.mids.length > 0) guards.add(Random.element(r.mids));
		for (int n = 0; n < 2; n++) guards.add(r.spawns[0].cls);
		for (Class<? extends Mob> g : guards){
			int c = QuestNPC.freeNeighbour(level, cell);
			if (c < 0) break;
			Mob m = Reflection.newInstance(g);
			m.pos = c;
			m.state = m.WANDERING;
			level.mobs.add(m);
		}
	}


	static boolean freeOfEnemies( int cell, int range ){
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY
					&& m.isAlive() && Dungeon.level.distance(cell, m.pos) <= range){
				return false;
			}
		}
		return true;
	}
}
