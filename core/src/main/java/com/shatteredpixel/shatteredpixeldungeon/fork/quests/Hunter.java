package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollExileSprite;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/**
 * The Hunter, an exiled gnoll who studies monsters. He shows up once in the sewers and
 * once in each later region with a bounty contract: kill the marked champion on this floor,
 * then come back and pick 1 of 3 rewards. A finished contract also fills in the bestiary.
 */
public class Hunter extends QuestNPC {

	{
		spriteClass = GnollExileSprite.class;
	}

	public int visit = 1;
	private ArrayList<Item> rewards = null;

	private String questKey(){
		return "hunter" + visit;
	}

	@Override
	protected void talk() {
		QuestMark.checkLost(questKey());
		final int q = ForkQuests.get(questKey());
		if (q == 0){
			ask(txt(visit == 1 || ForkQuests.get("hunter_met") == 0 ? "intro" : "hello_" + visit), new OptionHandler() {
				@Override
				public void onPick( int index ) {
					if (index == 0){
						//every other beast hides, and has to be tracked down
						boolean trail = visit % 2 == 0;
						if (trail ? QuestPiece.scatter(questKey(), pos) : QuestMark.markTarget(questKey(), pos, true) != null){
							ForkQuests.set(questKey(), 1);
							ForkQuests.log(questKey(), Dungeon.depth);
							say(trail ? "trail_start" : "contract_start");
						} else {
							say("contract_none");
						}
					}
				}
			}, txt("opt_accept"), txt("opt_bye"));
			ForkQuests.set("hunter_met", 1);
		} else if (q == 1){
			int left = QuestPiece.left(questKey());
			if (left > 0) say("trail_reminder", left);
			else say("contract_reminder");
		} else if (q == 2){
			//the same offer every time you look at it
			if (rewards == null){
				rewards = new ArrayList<>();
				rewards.add(new Relic().quantity(2));
				rewards.add(Generator.random(Generator.Category.POTION));
				rewards.add(Generator.random(Generator.Category.WAND));
			}
			GameScene.show(new WndChooseReward(sprite(), Messages.titleCase(name()), txt("reward_" + visit), rewards,
					new WndChooseReward.Listener() {
						@Override
						public void onChosen( Item item ) {
							ForkQuests.set(questKey(), 3);
							ForkQuests.finish(questKey());
							rewards = null;
							WndChooseReward.grant(item);
							yell(Messages.get(Hunter.class, "farewell"));
							if (visit == 5) StoryScene.COLLAR.play(skipped -> {
								if (skipped) say("done_5");
							});
						}
					}));
		} else {
			say(visit == 5 ? "done_5" : "done");
		}
	}

	private static final String VISIT = "visit";
	private static final String REWARDS = "rewards";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(VISIT, visit);
		if (rewards != null) bundle.put(REWARDS, rewards);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		visit = bundle.getInt(VISIT);
		if (bundle.contains(REWARDS)){
			rewards = new ArrayList<>();
			for (com.watabou.utils.Bundlable b : bundle.getCollection(REWARDS)) rewards.add((Item) b);
		}
	}
}
