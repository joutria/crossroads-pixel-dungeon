package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * The Gambler (off by default): bets gold on a dice roll (double or nothing, the house wins
 * a little more often) or sells a mystery bag with a random unknown item in it.
 */
public class Gambler extends QuestNPC {

	{
		spriteClass = NpcSprites.Gambler.class;
	}

	public static final float WIN_CHANCE = 0.45f;

	public static int bet(){
		return 40 + 10 * Dungeon.depth;
	}

	public static int bagPrice(){
		return 120 + 20 * Dungeon.depth;
	}

	@Override
	protected void talk() {
		if (ForkQuests.get("gambler") == 0){
			ForkQuests.set("gambler", 1);
			ForkQuests.log("gambler", Dungeon.depth);
		}
		lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(bet()), com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(bagPrice()));
		ask(txt("hello") + "\n\n" + txt("gold", Dungeon.gold), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) dice();
				else if (index == 1) bag();
			}
		}, txt("opt_dice", bet()), txt("opt_bag", bagPrice()), txt("opt_bye"));
	}

	private void dice(){
		int bet = bet();
		if (Dungeon.gold < bet){
			GLog.w(Messages.get(Gambler.class, "no_gold"));
			return;
		}
		Sample.INSTANCE.play(Assets.Sounds.DESCEND);
		if (Random.Float() < WIN_CHANCE){
			Dungeon.gold += bet;
			Sample.INSTANCE.play(Assets.Sounds.GOLD);
			say("win", bet * 2);
		} else {
			Dungeon.gold -= bet;
			say("lose", bet);
		}
	}

	private void bag(){
		int price = bagPrice();
		if (Dungeon.gold < price){
			GLog.w(Messages.get(Gambler.class, "no_gold"));
			return;
		}
		Dungeon.gold -= price;
		Item item = Generator.random();
		say("bag", item.name());
		give(item);
	}
}
