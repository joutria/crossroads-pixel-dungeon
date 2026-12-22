package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WndChooseReward;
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
		zone.beaten();
		Dungeon.level.drop(new Relic().quantity(2), boss.pos).sprite.drop();
		GLog.p(Messages.get(boss, "defeated"));
		final String name = Messages.titleCase(boss.name());
		final String text = Messages.get(boss, "reward");
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				CharSprite icon = boss.sprite();
				GameScene.show(new WndChooseReward(icon, name, text, rewards, new WndChooseReward.Listener() {
					@Override
					public void onChosen( Item item ) {
						WndChooseReward.grant(item);
					}
				}));
			}
		});
	}

	//keys only work on the main path (Hero.actUnlock refuses them on any other branch), so floors
	//off it get no keys, plain chests, and open doors where SPD's rooms would put locked ones
	public static boolean removeKeys( com.shatteredpixel.shatteredpixeldungeon.levels.Level level ){
		boolean changed = false;
		for (int i = 0; i < level.length(); i++){
			int t = level.map[i];
			if (t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR
					|| t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CRYSTAL_DOOR){
				level.map[i] = com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR;
				changed = true;
			}
		}
		if (changed) level.buildFlagMaps();
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap : level.heaps.valueList()){
			if (heap.type == com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.LOCKED_CHEST
					|| heap.type == com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.CRYSTAL_CHEST){
				heap.type = com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.CHEST;
				changed = true;
			}
			for (com.shatteredpixel.shatteredpixeldungeon.items.Item item : heap.items.toArray(new com.shatteredpixel.shatteredpixeldungeon.items.Item[0])){
				if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.keys.Key){ heap.items.remove(item); changed = true; }
			}
			if (heap.items.isEmpty()) level.heaps.remove(heap.pos);
		}
		return changed;
	}
}
