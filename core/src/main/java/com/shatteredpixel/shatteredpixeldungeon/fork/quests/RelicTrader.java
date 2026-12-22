package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import java.util.ArrayList;

/**
 * The Relic Trader swaps the relics enemies drop for other things: gold, a gem, a choice
 * of a wand or a ring (+1), or an artifact.
 */
public class RelicTrader extends QuestNPC {

	{
		spriteClass = NpcSprites.RelicTrader.class;
	}

	public static final int GEM_COST = 2, GEAR_COST = 4, ARTIFACT_COST = 7;

	public static int goldFor(){
		return 90 + 10 * Dungeon.depth;
	}

	@Override
	protected void talk() {
		if (ForkQuests.get("relic_trader") == 0){
			ForkQuests.set("relic_trader", 1);
			ForkQuests.log("relic_trader", Dungeon.depth);
		}
		final boolean gems = ForkSettings.on(ForkSettings.Feature.GEMS);
		String text = txt("hello") + "\n\n" + txt("relics", Relic.carried(Dungeon.hero));
		int relics = Relic.carried(Dungeon.hero);
		if (gems) onlyIf(relics >= 1, relics >= GEM_COST, relics >= GEAR_COST, relics >= ARTIFACT_COST);
		else onlyIf(relics >= 1, relics >= GEAR_COST, relics >= ARTIFACT_COST);
		ask(text, new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (!gems && index >= 1) index++;
				switch (index){
					case 0: trade(1, new Gold(goldFor())); break;
					case 1: trade(GEM_COST, Gem.randomGem()); break;
					case 2: gear(); break;
					case 3: artifact(); break;
				}
			}
		}, gems ? new String[]{ txt("opt_gold", goldFor()), txt("opt_gem", GEM_COST), txt("opt_gear", GEAR_COST),
				txt("opt_artifact", ARTIFACT_COST), txt("opt_bye") }
				: new String[]{ txt("opt_gold", goldFor()), txt("opt_gear", GEAR_COST),
				txt("opt_artifact", ARTIFACT_COST), txt("opt_bye") });
	}

	private boolean pay( int relics ){
		if (!Relic.spend(Dungeon.hero, relics)){
			say("not_enough", relics);
			return false;
		}
		return true;
	}

	private void trade( int relics, Item item ){
		if (!pay(relics)) return;
		if (item instanceof Gold){
			((Gold) item).doPickUp(Dungeon.hero, Dungeon.hero.pos);
		} else {
			give(item);
		}
	}

	private void gear(){
		if (!pay(GEAR_COST)) return;
		ArrayList<Item> rewards = new ArrayList<>();
		Item w = Generator.random(Generator.Category.WAND);
		w.cursed = false;
		w.upgrade();
		rewards.add(w);
		Item r = Generator.random(Generator.Category.RING);
		r.cursed = false;
		r.upgrade();
		rewards.add(r);
		GameScene.show(new WndChooseReward(sprite(), Messages.titleCase(name()), txt("pick"), rewards,
				new WndChooseReward.Listener() {
					@Override
					public void onChosen( Item item ) {
						WndChooseReward.grant(item);
					}
				}));
	}

	private void artifact(){
		if (Relic.carried(Dungeon.hero) < ARTIFACT_COST){
			say("not_enough", ARTIFACT_COST);
			return;
		}
		Item a = Generator.random(Generator.Category.ARTIFACT);
		if (a == null){
			say("no_artifact");
			return;
		}
		if (!pay(ARTIFACT_COST)) return;
		a.cursed = false;
		give(a);
	}
}
