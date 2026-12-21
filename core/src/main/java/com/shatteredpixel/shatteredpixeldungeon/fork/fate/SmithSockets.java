package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * The troll blacksmith's socket work, paid with favor like his other services:
 * open one extra socket in a weapon or armor (once per item), or take all gems out
 * of an item without damaging them. Reforging also moves gems; see ForkHooks.reforged.
 */
public class SmithSockets {

	public static final int REMOVE_COST = 250;
	private static final String OPENED_KEY = "smith_sockets_opened";

	public static int openCost(){
		return 500 + 500 * ForkQuests.get(OPENED_KEY);
	}

	private static void done( Window parent ){
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		Item.evoke(Dungeon.hero);
		Item.updateQuickslot();
		if (parent != null) parent.hide();
		if (!Blacksmith.Quest.rewardsAvailable()){
			Notes.remove(Notes.Landmark.TROLL);
		}
	}

	public static WndBag.ItemSelector openSelector( final Window parent ){
		return new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(SmithSockets.class, "open_prompt");
			}

			@Override
			public Class<? extends Bag> preferredBag() {
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return Sockets.canOpenExtra(item);
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null || !Sockets.canOpenExtra(item)) return;
				int cost = openCost();
				if (Blacksmith.Quest.favor < cost) return;
				Blacksmith.Quest.favor -= cost;
				ForkQuests.add(OPENED_KEY, 1);
				Sockets.openExtra(item);
				GLog.p(Messages.get(SmithSockets.class, "opened", item.name(), Sockets.max(item)));
				done(parent);
			}
		};
	}

	public static WndBag.ItemSelector removeSelector( final Window parent ){
		return new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(SmithSockets.class, "remove_prompt");
			}

			@Override
			public Class<? extends Bag> preferredBag() {
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return Sockets.used(item) > 0;
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null || Sockets.used(item) == 0) return;
				if (Blacksmith.Quest.favor < REMOVE_COST) return;
				Blacksmith.Quest.favor -= REMOVE_COST;
				ArrayList<Sockets.Slot> out = Sockets.removeAll(item);
				Sockets.giveBack(out);
				done(parent);
			}
		};
	}
}
