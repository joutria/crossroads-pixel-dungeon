package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RewardParcel;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/**
 * Shared bits of the fork's zones: where the mini boss waits and how its reward is offered.
 */
public class ZoneHelper {

	//a free cell 2-4 tiles from the way out, or next to it
	public static int nearExit( Level level ){
		int exit = level.exit();
		for (int tries = 0; tries < 300; tries++){
			int cell = QuestNPC.freeCell(level, -1, 0);
			if (cell < 0) continue;
			int d = level.distance(cell, exit);
			if (d >= 2 && d <= 4) return cell;
		}
		return QuestNPC.freeNeighbour(level, exit);
	}

	//puts the zone's mini boss by the way out of its second floor, if it is still alive
	public static void placeBoss( Level level, ForkZones.Zone zone, Mob boss ){
		if (Dungeon.depth != zone.entryDepth() + 1 || zone.bossBeaten()) return;
		int cell = nearExit(level);
		if (cell < 0) return;
		boss.pos = cell;
		level.mobs.add(boss);
	}

	//on the mini boss's death: quest done, two relics on the floor, and a pick-one reward
	public static void bossDied( final Mob boss, ForkZones.Zone zone, final ArrayList<Item> rewards ){
		if (com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush.in()) return; //the rush has its own rewards
		zone.beaten();
		Dungeon.level.drop(new Relic().quantity(2), boss.pos).sprite.drop();
		GLog.p(Messages.get(boss, "defeated"));
		final String name = Messages.titleCase(boss.name());
		final String text = Messages.get(boss, "reward");
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				CharSprite icon = boss.sprite();
				RewardParcel.offer(icon, name, text, rewards);
			}
		});
	}

	//fork: keys work on every branch now, so side floors keep SPD's locked rooms with their keys.
	//Only a lock whose key is missing gets opened (iron door / golden chest without enough keys,
	//crystal locks with no crystal key at all). Runs once per floor: on generation, and once on
	//the first load of a floor saved before this check existed (see LOCKS_CHECKED).
	public static final String LOCKS_CHECKED = "fork_locks_checked";

	public static boolean fixLocks( com.shatteredpixel.shatteredpixeldungeon.levels.Level level ){
		int depth = com.shatteredpixel.shatteredpixeldungeon.Dungeon.depth;
		int branch = com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch;
		java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> items = new java.util.ArrayList<>();
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap : level.heaps.valueList()) items.addAll(heap.items);
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : level.mobs){
			if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic
					&& ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic) m).items != null){
				items.addAll(((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic) m).items);
			}
		}
		int iron = 0, golden = 0, crystal = 0;
		for (com.shatteredpixel.shatteredpixeldungeon.items.Item it : items){
			if (!(it instanceof com.shatteredpixel.shatteredpixeldungeon.items.keys.Key)) continue;
			//a key lying on this floor belongs to this floor
			((com.shatteredpixel.shatteredpixeldungeon.items.keys.Key) it).depth = depth;
			((com.shatteredpixel.shatteredpixeldungeon.items.keys.Key) it).branch = branch;
			if (it instanceof com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey) iron += it.quantity();
			if (it instanceof com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey) golden += it.quantity();
			if (it instanceof com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey) crystal += it.quantity();
		}
		//keys the hero already carries for this floor
		iron += com.shatteredpixel.shatteredpixeldungeon.journal.Notes.keyCount(new com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey(depth));
		golden += com.shatteredpixel.shatteredpixeldungeon.journal.Notes.keyCount(new com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey(depth));
		crystal += com.shatteredpixel.shatteredpixeldungeon.journal.Notes.keyCount(new com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey(depth));

		boolean changed = false;
		int lockedDoors = 0;
		for (int i = 0; i < level.length(); i++){
			if (level.map[i] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR) lockedDoors++;
		}
		for (int i = 0; i < level.length(); i++){
			int t = level.map[i];
			if (t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR && lockedDoors > iron){
				level.map[i] = com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR;
				lockedDoors--;
				changed = true;
			} else if (t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CRYSTAL_DOOR && crystal == 0){
				level.map[i] = com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR;
				changed = true;
			}
		}
		if (changed) level.buildFlagMaps();
		int lockedChests = 0;
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap : level.heaps.valueList()){
			if (heap.type == com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.LOCKED_CHEST) lockedChests++;
		}
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap : level.heaps.valueList()){
			if (heap.type == com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.LOCKED_CHEST && lockedChests > golden){
				heap.type = com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.CHEST;
				lockedChests--;
				changed = true;
			} else if (heap.type == com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.CRYSTAL_CHEST && crystal == 0){
				heap.type = com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.CHEST;
				changed = true;
			}
		}
		return changed;
	}
}
