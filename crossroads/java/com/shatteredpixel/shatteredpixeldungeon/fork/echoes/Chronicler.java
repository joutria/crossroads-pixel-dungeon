package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkWorld;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;

/**
 * The Chronicler waits on an early prison floor. Accept his quest and portals to the
 * Echoes of the past open: one per region, each a single arena with that region's boss
 * as it fought before SPD v0.8. Bring back all five echo shards for a unique reward.
 */
public class Chronicler extends QuestNPC {

	{
		spriteClass = NpcSprites.Chronicler.class;
	}

	@Override
	protected void talk() {
		int q = ForkQuests.get("chronicler");
		if (q == 0){
			ask(txt("intro"), new OptionHandler() {
				@Override
				public void onPick( int index ) {
					if (index == 0){
						ForkQuests.set("chronicler", 1);
						ForkQuests.log("chronicler", Dungeon.depth);
						//the sewers and prison echoes open right here; later regions get theirs as you go
						ForkWorld.openEchoPortal(Dungeon.level, freeNeighbour(Dungeon.level, pos), 5, true);
						ForkWorld.openEchoPortal(Dungeon.level, freeNeighbour(Dungeon.level, pos), 10, true);
						//met late: the regions already reached won't get a new floor for theirs
						for (int boss = 15; boss <= ForkWorld.bossOf(Dungeon.depth); boss += 5){
							ForkWorld.openEchoPortal(Dungeon.level, freeNeighbour(Dungeon.level, pos), boss, true);
						}
						say("accepted");
					}
				}
			}, txt("opt_accept"), txt("opt_decline"));
		} else if (q == 1){
			EchoShard shards = Dungeon.hero.belongings.getItem(EchoShard.class);
			int have = shards == null ? 0 : shards.quantity();
			if (have >= EchoShard.NEEDED){
				EchoShard.offerFinalReward(shards);
			} else {
				say("progress", have, EchoShard.NEEDED);
			}
		} else {
			say("done");
		}
	}
}
