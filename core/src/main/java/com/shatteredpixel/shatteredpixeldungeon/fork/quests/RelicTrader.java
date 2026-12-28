package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.IlsaCompass;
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
		//he recognises whose one of them was
		if (relics > 0) text += "\n\n" + txt("owner_" + relics % 4);
		//the options shown, in order; Ilsa's compass only until it is sold, once a run
		final ArrayList<String> picks = new ArrayList<>();
		ArrayList<String> labels = new ArrayList<>();
		ArrayList<String> can = new ArrayList<>();
		picks.add("gold");     labels.add(txt("opt_gold", goldFor()));              can.add(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.relics(relics, 1));
		if (gems){
			picks.add("gem");  labels.add(txt("opt_gem", GEM_COST));                can.add(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.relics(relics, GEM_COST));
		}
		picks.add("gear");     labels.add(txt("opt_gear", GEAR_COST));              can.add(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.relics(relics, GEAR_COST));
		picks.add("artifact"); labels.add(txt("opt_artifact", ARTIFACT_COST));      can.add(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.relics(relics, ARTIFACT_COST));
		if (ForkQuests.get(IlsaCompass.SOLD) == 0){
			picks.add("compass"); labels.add(txt("opt_compass", IlsaCompass.PRICE)); can.add(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.relics(relics, IlsaCompass.PRICE));
		}
		labels.add(txt("opt_bye"));
		lockIf(can.toArray(new String[0]));
		ask(text, new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index < 0 || index >= picks.size()) return;
				switch (picks.get(index)){
					case "gold": trade(1, new Gold(goldFor())); break;
					case "gem": trade(GEM_COST, Gem.randomGem()); break;
					case "gear": gear(); break;
					case "artifact": artifact(); break;
					case "compass": compass(); break;
				}
			}
		}, labels.toArray(new String[0]));
	}

	//Ilsa Marn's compass: he owned it, and would rather not say how it came to him
	private void compass(){
		if (ForkQuests.get(IlsaCompass.SOLD) != 0 || !pay(IlsaCompass.PRICE)) return;
		ForkQuests.set(IlsaCompass.SOLD, 1);
		give(new IlsaCompass());
		IlsaCompass.check(Dungeon.hero);
		say("compass_sold");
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
		RewardParcel.offer(this::sprite, Messages.titleCase(name()), txt("pick"), rewards);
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
