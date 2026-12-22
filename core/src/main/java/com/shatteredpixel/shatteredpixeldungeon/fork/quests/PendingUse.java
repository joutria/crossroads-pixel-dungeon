package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/**
 * Some scrolls and potions leave the backpack before you choose what to use them on. If the game closes, or the
 * screen is remade, with that choice still open, they come back instead of being lost.
 * The choice is over when the hero spends time, whether they used the item or gave it up.
 */
public class PendingUse {

	private static final String NODE = "fork_pending_use", CAST = "fork_pending_cast";

	private static Item held = null;
	//a scroll cast by an unstable spell or the spellbook was never in the backpack: it is read again
	private static boolean cast = false;

	//right after the item leaves the backpack
	public static void hold( Item item ){
		held = item;
		cast = item instanceof Scroll && ((Scroll) item).isAnonymouse();
	}

	public static void used(){
		held = null;
	}

	//no window is asking about it any more
	public static void giveBack(){
		Item item = held;
		held = null;
		if (item == null || Dungeon.hero == null) return;
		if (cast){
			Buff.affect(Dungeon.hero, UnstableSpellbook.ExploitHandler.class).scroll = (Scroll) item;
			return;
		}
		//the hero just made room for it. Loading a game, there is no floor yet to drop it on
		if (!item.collect(Dungeon.hero.belongings.backpack)) Dungeon.hero.belongings.backpack.items.add(item);
		GLog.i(Messages.get(PendingUse.class, "back", item.name()));
	}

	//giving up a scroll that was cast
	public static String warning(){
		return Messages.get(PendingUse.class, "warning");
	}

	public static void store( Bundle bundle ){
		if (held == null) return;
		bundle.put(NODE, held);
		bundle.put(CAST, cast);
	}

	public static void restore( Bundle bundle ){
		held = bundle != null && bundle.contains(NODE) ? (Item) bundle.get(NODE) : null;
		cast = held instanceof Scroll && bundle.getBoolean(CAST);
	}
}
