package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RewardParcel;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * A shard of an echo, dropped by each old boss. With all five, the shards call the
 * Chronicler's reward: pick 1 of 3 unique items.
 */
public class EchoShard extends Item {

	public static final String AC_CALL = "CALL";
	public static final int NEEDED = 5;

	{
		image = ForkItemSprites.FORK_ECHO_SHARD;
		stackable = true;
		unique = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (quantity() >= NEEDED && !ForkQuests.finished("chronicler")) actions.add(AC_CALL);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_CALL)) offerFinalReward(this);
	}

	public static void offerFinalReward( final EchoShard shards ){
		ArrayList<Item> rewards = new ArrayList<>();
		Item artifact = Generator.random(Generator.Category.ARTIFACT);
		if (artifact == null) artifact = Generator.random(Generator.Category.RING);
		artifact.cursed = false;
		rewards.add(artifact);
		MeleeWeapon w = Generator.randomWeapon(4);
		w.cursed = false;
		w.enchant();
		w.upgrade(3);
		rewards.add(w);
		Armor a = Generator.randomArmor(4);
		a.cursed = false;
		a.inscribe();
		a.upgrade(3);
		rewards.add(a);
		//the shards are spent now; the parcel keeps the same three options until one is picked
		shards.detachAll(Dungeon.hero.belongings.backpack);
		ForkQuests.set("chronicler", 3);
		ForkQuests.finish("chronicler");
		GLog.p(Messages.get(Chronicler.class, "complete"));
		RewardParcel.offer(NpcSprites.Chronicler::new,
				Messages.titleCase(Messages.get(Chronicler.class, "name")),
				Messages.get(Chronicler.class, "final_reward"), rewards);
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", NEEDED);
	}
}
