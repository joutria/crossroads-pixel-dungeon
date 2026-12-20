package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.FishingRod;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * The Tamer (an idea from FATE): gives you a pet rat that fights beside you, a fishing rod
 * and a couple of fish, and sells more fish. Fish change the pet's shape (see Pet).
 */
public class Tamer extends QuestNPC {

	{
		spriteClass = NpcSprites.Tamer.class;
	}

	public static final int RIVER_PRICE = 25;

	public static int rarePrice(){
		return 70 + 5 * Dungeon.depth;
	}

	@Override
	protected void talk() {
		if (ForkQuests.get("tamer") == 0){
			ask(txt("intro"), new OptionHandler() {
				@Override
				public void onPick( int index ) {
					if (index == 0) adopt();
				}
			}, txt("opt_adopt"), txt("opt_later"));
			return;
		}
		ask(txt("hello") + "\n\n" + txt("gold", Dungeon.gold), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) buy(new Fish.River(), RIVER_PRICE);
				else if (index == 1) buy(FishingRod.randomFish(), rarePrice());
			}
		}, txt("opt_river", RIVER_PRICE), txt("opt_rare", rarePrice()), txt("opt_bye"));
	}

	private void adopt(){
		ForkQuests.set("tamer", 1);
		ForkQuests.log("tamer", Dungeon.depth);
		ForkQuests.finish("tamer");
		int cell = freeNeighbour(Dungeon.level, Dungeon.hero.pos);
		if (cell < 0) cell = freeNeighbour(Dungeon.level, pos);
		if (cell >= 0){
			Pet pet = new Pet();
			pet.pos = cell;
			pet.scale();
			pet.HP = pet.HT;
			GameScene.add(pet);
			pet.yell(Messages.get(Pet.class, "squeak"));
		}
		if (ForkSettings.on(ForkSettings.Feature.FISHING)) give(new FishingRod());
		give(new Fish.River().quantity(2));
		say("adopted");
	}

	private void buy( Fish fish, int price ){
		if (Dungeon.gold < price){
			GLog.w(Messages.get(Tamer.class, "no_gold"));
			return;
		}
		Dungeon.gold -= price;
		give(fish);
	}
}
