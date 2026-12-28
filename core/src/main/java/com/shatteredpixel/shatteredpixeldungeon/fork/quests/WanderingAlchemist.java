package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.PotionOfMight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.ScrollOfMagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * The wandering alchemist sells the fork's restored consumables (Potion of Might,
 * Scroll of Magical Infusion) for gold, without touching SPD's item pools.
 * Her quest: bring 3 relics, then pick 1 of 3 brews.
 */
public class WanderingAlchemist extends QuestNPC {

	{
		spriteClass = NpcSprites.Alchemist.class;
	}

	public static final int RELICS_WANTED = 3;

	public static int mightPrice(){
		return 600 + 25*Dungeon.depth;
	}

	public static int infusionPrice(){
		return 350 + 15*Dungeon.depth;
	}

	@Override
	protected void talk() {
		final int q = ForkQuests.get("alchemist");
		if (q == 0){
			ForkQuests.set("alchemist", 1);
			ForkQuests.log("alchemist", Dungeon.depth);
		}
		String text = txt(q == 0 ? "intro" : "hello", RELICS_WANTED) + "\n\n" + txt("gold", Dungeon.gold);
		final boolean canTrade = q < 3;
		String[] options = canTrade
				? new String[]{ txt("opt_might", mightPrice()), txt("opt_infusion", infusionPrice()),
						txt("opt_relics", Relic.carried(Dungeon.hero), RELICS_WANTED), txt("opt_bye") }
				: new String[]{ txt("opt_might", mightPrice()), txt("opt_infusion", infusionPrice()), txt("opt_bye") };
		if (canTrade) lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(mightPrice()), com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(infusionPrice()), com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.relics(Relic.carried(Dungeon.hero), RELICS_WANTED));
		else lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(mightPrice()), com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(infusionPrice()));
		ask(text, new OptionHandler() {
			@Override
			public void onPick( int index ) {
				Hero hero = Dungeon.hero;
				if (index == 0) buy(new PotionOfMight(), mightPrice());
				else if (index == 1) buy(new ScrollOfMagicalInfusion(), infusionPrice());
				else if (index == 2 && canTrade){
					if (!Relic.spend(hero, RELICS_WANTED)){
						say("not_enough_relics", RELICS_WANTED);
						return;
					}
					ArrayList<Item> rewards = new ArrayList<>();
					rewards.add(new PotionOfMight());
					rewards.add(new ScrollOfMagicalInfusion());
					rewards.add(Generator.random(Generator.Category.POTION).quantity(2));
					ForkQuests.set("alchemist", 3);
					ForkQuests.finish("alchemist");
					RewardParcel.offer(() -> sprite(), Messages.titleCase(name()), txt("reward"), rewards);
				}
			}
		}, options);
	}

	private void buy( Item item, int price ){
		if (Dungeon.gold < price){
			GLog.w(Messages.get(WanderingAlchemist.class, "no_gold"));
			return;
		}
		Dungeon.gold -= price;
		give(item);
	}
}
