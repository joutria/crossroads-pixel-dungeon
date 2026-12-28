package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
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
		//a relic can also go to her instead of into a blessing: she lays its owner to rest
		final boolean canRest = Relic.carried(Dungeon.hero) >= 1;
		java.util.ArrayList<String> opts = new java.util.ArrayList<>();
		opts.add(txt("opt_bless"));
		opts.add(txt("opt_rest"));
		if (hasQuest) opts.add(questOpt);
		opts.add(txt("opt_bye"));
		lockIf(null, com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.relics(Relic.carried(Dungeon.hero), 1));
		ask(text, new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0){
					GameScene.selectItem(selector);
				} else if (index == 1){
					layToRest();
				} else if (index == 2 && hasQuest){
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
		}, opts.toArray(new String[0]));
	}

	//relics laid to rest this run, and how many of them still raise max health
	public static final String RESTED = "ash_rested";
	public static final int MAX_HEALTH_FROM_REST = 25;

	public static int rested(){
		return ForkQuests.get(RESTED);
	}

	//one relic: its owner is put to rest. Fame, a verse for the Bard, and +1 max health (up to 25 a run)
	public static void restOne( Hero hero ){
		if (!Relic.spend(hero, 1)) return;
		ForkQuests.add(RESTED, 1);
		if (rested() <= MAX_HEALTH_FROM_REST){
			hero.HTBoost++;
			hero.updateHT(true);
		}
		Fame.gain(1);
	}

	private void layToRest(){
		Hero hero = Dungeon.hero;
		if (Relic.carried(hero) < 1){
			GLog.w(Messages.get(SisterAsh.class, "not_enough", 1));
			return;
		}
		restOne(hero);
		if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
		Sample.INSTANCE.play(Assets.Sounds.CHARMS);
		say(rested() > MAX_HEALTH_FROM_REST ? "rested_calm" : "rested_" + (rested() % 3), rested());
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
