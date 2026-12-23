package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.utils.Bundle;

/**
 * Sister Ash keeps a small shrine once per region between floors 6 and 19.
 * She blesses a weapon or armor for relics (1, 2, then 3), up to 3 times per item.
 * Her quest: kill the champion that defiled her shrine; the reward is a free blessing.
 */
public class SisterAsh extends QuestNPC {

	{
		spriteClass = NpcSprites.Ash.class;
	}

	//which visit this is (1-3), so each shrine has its own quest
	public int visit = 1;

	private String questKey(){
		return "ash" + visit;
	}

	@Override
	protected void talk() {
		QuestMark.checkLost(questKey());
		final int q = ForkQuests.get(questKey());
		if (q == 2){
			ForkQuests.set(questKey(), 3);
			ForkQuests.finish(questKey());
			ForkQuests.ashFreeBlessings++;
			if (visit == 3){
				//who skips the scene gets its outcome in one window
				StoryScene.ALDO.play(skipped -> {
					if (skipped) say("quest_done_3");
					else GLog.p(txt("free", ForkQuests.ashFreeBlessings));
				});
				return;
			}
			say("quest_done_" + visit);
			return;
		}
		String text = txt(ForkQuests.get("ash_met") == 0 ? "intro" : "hello_" + visit)
				+ "\n\n" + txt("price", Relic.carried(Dungeon.hero))
				+ (ForkQuests.ashFreeBlessings > 0 ? "\n" + txt("free", ForkQuests.ashFreeBlessings) : "");
		ForkQuests.set("ash_met", 1);
		String questOpt = q == 0 ? txt("opt_quest") : (q == 1 ? txt("opt_quest_active") : null);
		final boolean hasQuest = questOpt != null;
		String[] options = hasQuest
				? new String[]{ txt("opt_bless"), questOpt, txt("opt_bye") }
				: new String[]{ txt("opt_bless"), txt("opt_bye") };
		ask(text, new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0){
					GameScene.selectItem(selector);
				} else if (index == 1 && hasQuest){
					if (q == 0){
						//the second shrine is defended from everyone who comes to it
						if (visit == 2 ? QuestMark.markGroup(questKey(), pos, 3)
								: QuestMark.markTarget(questKey(), pos, true) != null){
							ForkQuests.set(questKey(), 1);
							ForkQuests.log(questKey(), Dungeon.depth);
							say("quest_start_" + visit);
						} else {
							say("quest_none");
						}
					} else {
						say(ForkQuests.get(questKey() + "_group") > 0 ? "group_reminder" : "quest_reminder");
					}
				}
			}
		}, options);
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(SisterAsh.class, "prompt");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return (item instanceof Weapon || item instanceof Armor) && item.isUpgradable()
					&& Relic.blessings(item) < Relic.MAX_BLESSINGS;
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null) return;
			Hero hero = Dungeon.hero;
			if (ForkQuests.ashFreeBlessings > 0){
				ForkQuests.ashFreeBlessings--;
			} else {
				int cost = Relic.cost(item);
				if (!Relic.spend(hero, cost)){
					GLog.w(Messages.get(SisterAsh.class, "not_enough", cost));
					return;
				}
			}
			Relic.bless(item);
			yell(Messages.get(SisterAsh.class, "blessed"));
		}
	};

	private static final String VISIT = "visit";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(VISIT, visit);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		visit = bundle.getInt(VISIT);
	}
}
