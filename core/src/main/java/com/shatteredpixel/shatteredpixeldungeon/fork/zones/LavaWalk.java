package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllySwap;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.GlyphTerrain;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

import java.util.ArrayDeque;
import java.util.HashSet;

/**
 * Walking on lava for whoever fire can't hurt: the hero's automatic path and the hero's allies cross it.
 * It also evens out the Volcanic Rifts for runs where the Brimstone glyph never turned up: lava pushes
 * items ashore instead of destroying them, and each floor gives an elixir against fire.
 * Hooks: Dungeon.findPassable, Hero.getCloser, Mob.cellIsPathable, Mob.act, Char.interact, Lava.
 */
public class LavaWalk {

	//allies stay off the lava when the hero's protection has fewer turns than this left
	private static final float MARGIN = 10;

	//set while looking for a path for the hero that stays dry
	private static boolean dryOnly = false;

	private static Lava lava(){
		return Dungeon.level == null ? null : (Lava) Dungeon.level.blobs.get(Lava.class);
	}

	public static boolean safe( Char ch ){
		return ch.isImmune(Burning.class) || ch.isImmune(Fire.class);
	}

	//turns until fire can hurt the hero again: 0 if it already can, infinite if nothing is running out
	public static float turnsLeft( Hero hero ){
		if (!safe(hero)) return 0;
		if (hero.glyphLevel(Brimstone.class) >= 0) return Float.POSITIVE_INFINITY;
		float left = 0;
		for (Buff b : hero.buffs()){
			HashSet<Class> immunities = b.immunities();
			if (!immunities.contains(Burning.class) && !immunities.contains(Fire.class)) continue;
			if (b instanceof FireImbue)         left = Math.max(left, ((FireImbue) b).left());
			else if (b instanceof BlobImmunity) left = Math.max(left, b.cooldown());
			else return Float.POSITIVE_INFINITY;
		}
		return left > 0 ? left : Float.POSITIVE_INFINITY;
	}

	//only the hero and their side: enemies keep to the shore as before
	private static boolean walks( Char ch ){
		if (ch instanceof Hero) return !dryOnly && safe(ch);
		if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ALLY || !GlyphTerrain.on() || !safe(ch)) return false;
		return Dungeon.hero == null || !safe(Dungeon.hero) || turnsLeft(Dungeon.hero) > MARGIN;
	}

	private static boolean fits( Char ch, int cell ){
		return !Dungeon.level.solid[cell] && (!Char.hasProp(ch, Char.Property.LARGE) || Dungeon.level.openSpace[cell]);
	}

	//true if this cell is lava that ch can walk on unharmed
	public static boolean open( Char ch, int cell ){
		return ForkBlobs.at(lava(), cell) > 0 && fits(ch, cell) && walks(ch);
	}

	//Dungeon.findPassable: adds the lava to the cells ch may cross
	public static void modifyPassable( Char ch, boolean[] passable ){
		Lava lava = lava();
		if (!ForkBlobs.live(lava) || !walks(ch)) return;
		Level level = Dungeon.level;
		for (int cell = 0; cell < passable.length; cell++){
			if (lava.cur[cell] <= 0 || passable[cell] || !fits(ch, cell)) continue;
			//the hero's path never gives away what they haven't seen
			passable[cell] = !(ch instanceof Hero) || level.visited[cell] || level.mapped[cell];
		}
	}

	//Hero.getCloser: the usual path, but not across more lava than a potion's time allows
	public static PathFinder.Path heroPath( Hero hero, int target, boolean[] passable, boolean[] fov ){
		PathFinder.Path path = AllySwap.heroPath(hero, target, passable, fov);
		Lava lava = lava();
		//already on lava, any way out is good
		if (path == null || !ForkBlobs.live(lava) || ForkBlobs.at(lava, hero.pos) > 0) return path;
		int steps = 0, onLava = 0;
		for (int cell : path){
			steps++;
			if (lava.cur[cell] > 0) onLava = steps;
		}
		//one more turn on the last lava cell, for the step out of it
		if (onLava == 0 || hero.flying || (onLava + 1) / hero.speed() < turnsLeft(hero)) return path;
		dryOnly = true;
		try {
			return AllySwap.heroPath(hero, target, passable, fov);
		} finally {
			dryOnly = false;
		}
	}

	//Mob.act: an ally that lava hurts, or is about to, heads for the closest shore. -1 if it needn't or can't
	public static int escapeStep( Mob mob ){
		Lava lava = lava();
		if (ForkBlobs.at(lava, mob.pos) <= 0 || mob.alignment != Char.Alignment.ALLY || !GlyphTerrain.on()) return -1;
		if (mob.flying || mob.rooted || mob.paralysed > 0 || Char.hasProp(mob, Char.Property.IMMOVABLE) || walks(mob)) return -1;
		Level level = Dungeon.level;
		boolean[] way = new boolean[level.length()];
		for (int cell = 0; cell < way.length; cell++){
			way[cell] = (level.passable[cell] || lava.cur[cell] > 0) && fits(mob, cell) && Actor.findChar(cell) == null;
		}
		PathFinder.buildDistanceMap(mob.pos, way);
		int best = -1;
		for (int cell = 0; cell < way.length; cell++){
			if (!way[cell] || lava.cur[cell] > 0 || PathFinder.distance[cell] == Integer.MAX_VALUE) continue;
			if (best == -1 || PathFinder.distance[cell] < PathFinder.distance[best]) best = cell;
		}
		return best == -1 ? -1 : PathFinder.getStep(mob.pos, best, way);
	}

	//has the Brimstone glyph turned up in this run?
	public static boolean brimstoneFound(){
		if (Statistics.itemTypesDiscovered.contains(Brimstone.class)) return true;
		for (Item i : Dungeon.hero.belongings){
			if (i instanceof Armor && ((Armor) i).glyph instanceof Brimstone) return true;
		}
		return false;
	}

	//Lava.evolve: moves what fell in to the closest dry cell without items. False if there is none
	public static boolean washAshore( Heap heap, Lava lava ){
		Level level = Dungeon.level;
		int from = heap.pos;
		boolean[] seen = new boolean[level.length()];
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		seen[from] = true;
		queue.add(from);
		while (!queue.isEmpty()){
			int cell = queue.poll();
			boolean dry = lava.cur[cell] <= 0;
			if (dry && level.passable[cell] && !level.avoid[cell] && !level.pit[cell] && level.heaps.get(cell) == null
					&& level.traps.get(cell) == null && level.plants.get(cell) == null && level.getTransition(cell) == null){
				level.heaps.remove(from);
				heap.pos = cell;
				level.heaps.put(cell, heap);
				heap.seen |= level.heroFOV[cell];
				if (heap.sprite != null) heap.sprite.drop(from);
				if (level.heroFOV[from] || level.heroFOV[cell]) GLog.i(Messages.get(LavaWalk.class, "ashore"));
				return true;
			}
			for (int n : PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (!level.insideMap(c) || seen[c] || level.solid[c]) continue;
				seen[c] = true;
				queue.add(c);
			}
		}
		return false;
	}

	//Placement.onSwitch: one elixir per floor of the Rifts, also on floors saved before this existed
	public static void onSwitch( Level level ){
		if (!(level instanceof VolcanicLevel)) return;
		String key = "lava_elixir_" + Dungeon.depth;
		if (ForkQuests.get(key) != 0 || brimstoneFound() || turnsLeft(Dungeon.hero) == Float.POSITIVE_INFINITY) return;
		ForkQuests.set(key, 1);
		Heap heap = level.drop(new ElixirOfDragonsBlood(), Placement.inFrontOfHero(level));
		if (heap.sprite != null) heap.sprite.drop();
		GLog.p(Messages.get(LavaWalk.class, "elixir"));
	}
}
