package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** The dev menu's buttons for the living dungeon: makes each thing happen on this floor. */
public enum DevLiving {

	HERD, NEST, RAID, RIVAL, TWINS, BEARER, LEGACY, FORGE;

	public void run(){
		Level level = Dungeon.level;
		ArrayList<Mob> before = new ArrayList<>(level.mobs);
		boolean done = true;
		switch (this){
			case HERD:   done = FloorEvents.placeHerd(level); break;
			case NEST:   done = FloorEvents.placeNest(level); break;
			case RAID:
				Shopkeeper keeper = FloorEvents.shopkeeper(level);
				done = keeper != null && FloorEvents.startRaid(keeper);
				before.addAll(level.mobs); //already on the scene
				break;
			case RIVAL:
				Rival rival = new Rival();
				rival.setup();
				done = near(rival);
				break;
			case TWINS:  done = near(new TwinAltar()); break;
			case FORGE:  done = near(new TrinketForge()); break;
			case BEARER:
				ArrayList<Mob> hands = new ArrayList<>();
				for (Mob m : level.mobs) if (LootBearer.canBear(m)) hands.add(m);
				done = !hands.isEmpty();
				if (done) LootBearer.give(Random.element(hands), Generator.randomWeapon());
				break;
			case LEGACY: BossLegacy.offerNow(); break;
		}
		//what was made as if the floor were new still has to join the scene
		for (Mob m : level.mobs.toArray(new Mob[0])){
			if (before.contains(m)) continue;
			level.mobs.remove(m);
			GameScene.add(m);
		}
		if (!done) GLog.w(Messages.get(DevLiving.class, "cant"));
	}

	private static boolean near( Mob m ){
		int cell = QuestNPC.freeNeighbour(Dungeon.level, Dungeon.hero.pos);
		if (cell < 0) return false;
		m.pos = cell;
		Dungeon.level.mobs.add(m);
		return true;
	}
}
