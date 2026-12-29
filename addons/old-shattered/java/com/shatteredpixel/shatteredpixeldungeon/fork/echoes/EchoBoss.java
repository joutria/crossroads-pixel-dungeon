package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * Base for the old bosses that live in the Echoes of the past. They are rebuilt from how the
 * bosses fought before SPD v0.8 (around 2020), using today's sprites. Each one drops an
 * echo shard; five shards make the Chronicler's final reward.
 */
public abstract class EchoBoss extends Mob {

	{
		properties.add(Property.BOSS);
		state = HUNTING;
	}

	@Override
	public void notice() {
		super.notice();
		if (ForkQuests.get("echo_seen_" + Dungeon.depth) == 0){
			ForkQuests.set("echo_seen_" + Dungeon.depth, 1);
			yell(Messages.get(this, "notice"));
		}
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		if (com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush.in()) return; //the rush has its own rewards
		ForkQuests.set("echo_" + Dungeon.depth, 2);
		ForkQuests.finish("echo_" + Dungeon.depth);
		Dungeon.level.drop(new EchoShard(), pos).sprite.drop();
		yell(Messages.get(this, "defeated"));
		GLog.p(Messages.get(EchoBoss.class, "shard"));
	}
}
