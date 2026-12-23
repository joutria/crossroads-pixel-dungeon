package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A hurt adventurer who wants out of the caves or the city. Escort them to the stairs
 * down: they walk slowly and fight back weakly. If they make it, pick 1 of 3 items from
 * their pack; if they die, their pack stays behind with better loot and one cursed item.
 */
public class LostAdventurer extends DirectableAlly {

	{
		spriteClass = NpcSprites.Adventurer.class;
		alignment = Alignment.NEUTRAL;
		state = PASSIVE;
		HP = HT = 30;
		defenseSkill = 6;
	}

	public boolean escorting = false;
	private boolean rewarded = false;
	private boolean paying = false; //not saved: the reward is on its way

	@Override
	public float speed() {
		return escorting ? 0.75f : 1f;
	}

	@Override
	protected boolean act() {
		if (!escorting){
			spend(TICK);
			return true;
		}
		//an older save could have closed the reward window: they still owe you
		if (rewarded && !paying && !ForkQuests.finished("adventurer")) rewarded = false;
		if (!rewarded && Dungeon.level.exit() >= 0 && Dungeon.level.distance(pos, Dungeon.level.exit()) <= 1){
			rewarded = true;
			paying = true;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					reward();
				}
			});
			spend(TICK);
			return true;
		}
		return super.act();
	}

	@Override
	public int attackSkill( Char target ) {
		return 8 + Dungeon.scalingDepth()/2;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(1, 3 + Dungeon.scalingDepth()/3);
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return super.interact(c);
		if (escorting) return super.interact(c);
		sprite.turnTo(pos, c.pos);
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()),
						Messages.get(LostAdventurer.class, "plea"),
						Messages.get(LostAdventurer.class, "opt_escort"),
						Messages.get(LostAdventurer.class, "opt_leave")){
					@Override
					protected void onSelect( int index ) {
						if (index == 0){
							escorting = true;
							alignment = Alignment.ALLY;
							state = WANDERING;
							followHero();
							ForkQuests.log("adventurer", Dungeon.depth);
							ForkQuests.set("adventurer", 1);
							yell(Messages.get(LostAdventurer.class, "lets_go"));
						}
					}
				});
			}
		});
		return true;
	}

	private void reward(){
		ArrayList<Item> rewards = new ArrayList<>();
		rewards.add(Generator.random(Generator.Category.RING));
		rewards.add(Generator.random(Generator.Category.WAND));
		rewards.add(Generator.random(Generator.Category.POTION));
		for (Item i : rewards) if (i != null) i.cursed = false;
		ForkQuests.set("adventurer", 3);
		ForkQuests.finish("adventurer");
		RewardParcel.offer(sprite(), Messages.titleCase(name()), Messages.get(LostAdventurer.class, "thanks"), rewards);
		yell(Messages.get(LostAdventurer.class, "farewell"));
		//over the reward's window, which waits behind it and is already in the pack
		StoryScene.ADVENTURER.play(skipped -> {});
		destroy();
		sprite.die();
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		if (escorting && !rewarded){
			//the pack stays behind: better loot, one item cursed
			Item a = Generator.random(Generator.Category.WEAPON);
			Item b = Generator.random(Generator.Category.ARMOR);
			Item c = Generator.random(Generator.Category.RING);
			Item cursedOne = Random.element(new Item[]{a, b, c});
			cursedOne.cursed = true;
			if (cursedOne instanceof Weapon) ((Weapon) cursedOne).enchant(Weapon.Enchantment.randomCurse());
			if (cursedOne instanceof Armor) ((Armor) cursedOne).inscribe(Armor.Glyph.randomCurse());
			for (Item i : new Item[]{a, b, c}){
				if (i != cursedOne && i.isUpgradable()) i.upgrade();
				Dungeon.level.drop(i, pos).type = Heap.Type.REMAINS;
			}
			ForkQuests.set("adventurer", 4);
			ForkQuests.finish("adventurer");
			GLog.n(Messages.get(LostAdventurer.class, "died"));
		}
	}

	private static final String ESCORTING = "escorting";
	private static final String REWARDED = "rewarded";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ESCORTING, escorting);
		bundle.put(REWARDED, rewarded);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		escorting = bundle.getBoolean(ESCORTING);
		rewarded = bundle.getBoolean(REWARDED);
		if (escorting) alignment = Alignment.ALLY;
		else { alignment = Alignment.NEUTRAL; state = PASSIVE; }
	}
}
