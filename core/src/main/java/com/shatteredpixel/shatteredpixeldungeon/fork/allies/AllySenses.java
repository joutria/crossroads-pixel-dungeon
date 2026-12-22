package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

/**
 * Bonds with seasoned allies:
 * - from ally level {@link #VISION_LEVEL} you always see where your allies are and what's right
 *   around them, like mind vision locked on them (hooks in Level.updateFieldOfView and Dungeon.observe);
 * - at the top ally level, allies told to roam pick up the loot they find that you haven't seen
 *   yet and bring it back to you (AllyData.act, and the roam targets in AllyOrders).
 * Nothing new is saved except what the ally is carrying back (AllyData.loot), so saved games
 * pick this up at once.
 */
public class AllySenses {

	public static final int VISION_LEVEL = 3;
	public static final int LOOT_RANGE = 8;

	private static int lvl( Mob m ){
		AllyProgress.AllyData d = m.buff(AllyProgress.AllyData.class);
		return d == null ? 0 : d.lvl;
	}

	public static boolean linked( Mob m ){
		return AllyProgress.on() && m.alignment == Char.Alignment.ALLY && m.isAlive() && lvl(m) >= VISION_LEVEL;
	}

	// ---- vision ----

	//Level.updateFieldOfView for the hero: allies you're bonded with show up wherever they are
	public static void mindVision( Level level, boolean[] heroMindFov ){
		if (!AllyProgress.on()) return;
		for (Mob m : level.mobs){
			if (!linked(m)) continue;
			for (int i : PathFinder.NEIGHBOURS9){
				int c = m.pos + i;
				if (c >= 0 && c < heroMindFov.length) heroMindFov[c] = true;
			}
		}
	}

	//Dungeon.observe: the fog around them clears too
	public static void observe( Level level ){
		if (!AllyProgress.on()) return;
		for (Mob m : level.mobs){
			if (!linked(m)) continue;
			for (int i : PathFinder.NEIGHBOURS9){
				int c = m.pos + i;
				if (c >= 0 && c < level.length() && level.heroFOV[c]) level.visited[c] = true;
			}
			GameScene.updateFog(m.pos, 2);
		}
	}

	// ---- loot ----

	private static boolean fetches( Mob m ){
		return AllyProgress.on() && m.alignment == Char.Alignment.ALLY && lvl(m) >= AllyProgress.MAX_LEVEL
				&& AllyOrders.orderOf(m) == AllyOrders.Order.ROAM && m.buff(AllyOrders.OrderBuff.class) != null;
	}

	private static boolean takeable( Heap h ){
		if (h == null || h.type != Heap.Type.HEAP || h.seen || h.isEmpty()) return false;
		for (Item it : h.items){
			if (it instanceof Key || it instanceof Dewdrop || it instanceof Amulet) return false;
		}
		return true;
	}

	//roaming at the top level: where to go next (-1 = roam as usual)
	public static int target( Mob m ){
		if (!fetches(m)) return -1;
		AllyProgress.AllyData d = AllyProgress.data(m);
		//carrying something and nothing else in sight: back to you
		int best = -1, bestDist = Integer.MAX_VALUE;
		if (d.loot.size() < 6){
			for (Heap h : Dungeon.level.heaps.valueList()){
				if (!takeable(h)) continue;
				int dist = Dungeon.level.distance(m.pos, h.pos);
				boolean sees = m.fieldOfView != null && h.pos < m.fieldOfView.length && m.fieldOfView[h.pos];
				if (dist <= LOOT_RANGE && sees && dist < bestDist){
					best = h.pos;
					bestDist = dist;
				}
			}
		}
		if (best != -1) return best;
		if (!d.loot.isEmpty()) return Dungeon.hero.pos;
		return -1;
	}

	//AllyData.act: pick up what it stands on, hand over what it carries once next to you
	public static void act( Mob m, AllyProgress.AllyData d ){
		if (Dungeon.level == null || Dungeon.hero == null) return;

		if (fetches(m)){
			Heap h = Dungeon.level.heaps.get(m.pos);
			if (takeable(h) && d.loot.size() < 6){
				while (!h.isEmpty()) d.loot.add(h.pickUp());
				if (m.sprite != null && m.sprite.visible) m.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(AllySenses.class, "found"));
			}
		}

		if (!d.loot.isEmpty() && Dungeon.level.adjacent(m.pos, Dungeon.hero.pos)){
			StringBuilder names = new StringBuilder();
			for (Item it : d.loot){
				if (names.length() > 0) names.append(", ");
				names.append(it.quantity() > 1 ? it.quantity() + " " + it.name() : it.name());
				give(it);
			}
			d.loot.clear();
			GLog.p(Messages.get(AllySenses.class, "brought", m.name(), names.toString()));
		}
	}

	private static void give( Item it ){
		if (it instanceof Gold){
			Dungeon.gold += it.quantity();
			Statistics.goldCollected += it.quantity();
		} else if (it instanceof EnergyCrystal){
			Dungeon.energy += it.quantity();
		} else if (!it.collect()){
			Heap h = Dungeon.level.drop(it, Dungeon.hero.pos);
			if (h.sprite != null) h.sprite.drop();
		}
	}
}
