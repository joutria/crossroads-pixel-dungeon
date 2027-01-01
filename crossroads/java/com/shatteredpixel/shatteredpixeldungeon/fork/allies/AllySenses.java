package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Remains;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/**
 * Bonds with seasoned allies:
 * - from ally level {@link #VISION_LEVEL} you always see where your allies are and what's right
 *   around them, like mind vision locked on them (hooks in Level.updateFieldOfView and Dungeon.observe);
 * - at the top ally level, allies told to roam pick up the loot they find and bring it back to you
 *   (AllyData.act, and the roam targets in AllyOrders), except what you left behind yourself.
 *   Whether you have seen it can't matter: the bond shows you everything the ally gets close to.
 * Saved: what the ally is carrying back (AllyData.loot) and the heaps you left (Heap.forkLeft).
 */
public class AllySenses {

	public static final int VISION_LEVEL = 3;
	public static final int LOOT_RANGE = 8;
	private static final int MAX_LOOT = 6;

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

	public static boolean takeable( Heap h ){
		if (h == null || h.type != Heap.Type.HEAP || h.forkLeft || h.hidden || h.isEmpty()) return false;
		if (Dungeon.level instanceof TempleLevel) return false; //its prizes are for whoever solves the puzzles
		for (Item it : h.items) if (!fetchable(it)) return false;
		return true;
	}

	//plain loot only: anything that does something of its own when picked up is for the hero
	private static boolean fetchable( Item it ){
		if (it instanceof Key || it instanceof Dewdrop || it instanceof Amulet || it instanceof Remains) return false;
		if (it.getClass().getName().contains(".items.quest.")) return false;
		if (it instanceof Bomb && ((Bomb) it).fuse != null) return false;
		if (it instanceof MissileWeapon && !MissileWeapon.UpgradedSetTracker.pickupValid(Dungeon.hero, (MissileWeapon) it)) return false;
		try {
			Class<?> c = it.getClass().getMethod("doPickUp", Hero.class, int.class).getDeclaringClass();
			return c == Item.class || c == EquipableItem.class || c == MissileWeapon.class || c == Bomb.class
					|| c == Gold.class || c == EnergyCrystal.class || c == TrinketCatalyst.class;
		} catch (NoSuchMethodException e){
			return false;
		}
	}

	//the hero dropped it, or stood on it and let it be
	public static void left( int cell ){
		Heap h = Dungeon.level == null ? null : Dungeon.level.heaps.get(cell);
		if (h != null) h.forkLeft = true;
	}

	//roaming at the top level: where to go next (-1 = roam as usual)
	public static int target( Mob m ){
		if (!fetches(m)) return -1;
		AllyProgress.AllyData d = AllyProgress.data(m);
		int best = -1;
		if (d.loot.size() < MAX_LOOT && m.fieldOfView != null && m.fieldOfView.length == Dungeon.level.length()){
			ArrayList<Heap> found = new ArrayList<>();
			for (Heap h : Dungeon.level.heaps.valueList()){
				//what it sees around it, and what you've already seen anywhere on the floor
				boolean near = m.fieldOfView[h.pos] && Dungeon.level.distance(m.pos, h.pos) <= LOOT_RANGE;
				if (h.pos != m.pos && h.pos != Dungeon.hero.pos && (near || h.seen) && takeable(h)) found.add(h);
			}
			if (!found.isEmpty()){
				//only what it can walk to, or it would get stuck staring across a chasm
				PathFinder.buildDistanceMap(m.pos,
						Dungeon.findPassable(m, Dungeon.level.passable, m.fieldOfView, true));
				int bestDist = Integer.MAX_VALUE;
				for (Heap h : found){
					if (PathFinder.distance[h.pos] < bestDist){
						best = h.pos;
						bestDist = PathFinder.distance[h.pos];
					}
				}
			}
		}
		if (best != -1) return best;
		//carrying something and nothing else to fetch: back to you
		if (!d.loot.isEmpty()) return Dungeon.hero.pos;
		return -1;
	}

	//AllyData.act: pick up what it stands on, hand over what it carries once next to you
	public static void act( Mob m, AllyProgress.AllyData d ){
		if (Dungeon.level == null || Dungeon.hero == null) return;

		if (fetches(m)){
			left(Dungeon.hero.pos);
			Heap h = Dungeon.level.heaps.get(m.pos);
			if (m.pos != Dungeon.hero.pos && d.loot.size() < MAX_LOOT && takeable(h)){
				while (!h.isEmpty()) d.loot.add(h.pickUp());
				if (m.sprite != null && m.sprite.visible) m.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(AllySenses.class, "found"));
			}
		}

		//2 cells: that's where an ally told to follow stops
		if (!d.loot.isEmpty() && Dungeon.hero.isAlive() && Dungeon.level.distance(m.pos, Dungeon.hero.pos) <= 2){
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
			Item.updateQuickslot();
		} else {
			if (it instanceof MissileWeapon){
				((MissileWeapon) it).extraThrownLeft = false;
				MissileWeapon.UpgradedSetTracker.filterEnchantOnPickup(Dungeon.hero, (MissileWeapon) it);
			}
			if (!it.collect()) atYourFeet(it);
		}
	}

	// ---- nothing is lost with an ally ----

	//whatever an ally was carrying ends up by the hero, wherever the ally was (or where it stood, if the hero is dead)
	public static void handBack( Mob m, ArrayList<Item> items ){
		if (items.isEmpty() || Dungeon.level == null) return;
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()){
			for (Item it : items) sprite(Dungeon.level.drop(it, m.pos));
			return;
		}
		StringBuilder names = new StringBuilder();
		for (Item it : items){
			if (names.length() > 0) names.append(", ");
			names.append(it.quantity() > 1 ? it.quantity() + " " + it.name() : it.name());
			atYourFeet(it);
		}
		GLog.w(Messages.get(AllySenses.class, "handed_back", m.name(), names.toString()));
	}

	private static void atYourFeet( Item it ){
		//the hero's own cell, unless it's over a pit or something is for sale there
		int cell = Dungeon.hero.pos;
		if (!good(cell)){
			for (int n : PathFinder.NEIGHBOURS8){
				if (good(cell + n)){
					cell += n;
					break;
				}
			}
		}
		sprite(Dungeon.level.drop(it, cell));
		left(cell);
	}

	private static boolean good( int cell ){
		if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell] || Dungeon.level.pit[cell]) return false;
		Heap h = Dungeon.level.heaps.get(cell);
		return h == null || h.type == Heap.Type.HEAP;
	}

	private static void sprite( Heap h ){
		if (h != null && h.sprite != null) h.sprite.drop();
	}
}
