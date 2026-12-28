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
		lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(RIVER_PRICE), com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(rarePrice()));
		ask(txt("hello") + "\n\n" + txt("gold", Dungeon.gold), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) buy(new Fish.River(), RIVER_PRICE);
				else if (index == 1) buy(FishingRod.randomFish(), rarePrice());
				else if (index == 2) petShop();
			}
		}, txt("opt_river", RIVER_PRICE), txt("opt_rare", rarePrice()), txt("opt_pets"), txt("opt_bye"));
	}

	//the pet shop: one more companion, each species with its own traits and skill
	public static final Pet.Form[] SPECIES = { Pet.Form.CRAB, Pet.Form.BAT, Pet.Form.SNAKE, Pet.Form.SPIDER, Pet.Form.SALAMANDER };
	private static final int[] SPECIES_PRICE = { 100, 120, 120, 130, 150 };

	public static int petPrice( int i ){
		return SPECIES_PRICE[i] + 5 * Dungeon.depth;
	}

	private void petShop(){
		String[] opts = new String[SPECIES.length + 1];
		for (int i = 0; i < SPECIES.length; i++){
			opts[i] = Messages.get(Tamer.class, "pet_" + SPECIES[i].name().toLowerCase(), petPrice(i));
		}
		opts[SPECIES.length] = txt("opt_bye");
		GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(sprite(),
				Messages.titleCase(name()), txt("shop_intro") + "\n\n" + txt("gold", Dungeon.gold), opts){
			@Override
			protected boolean enabled( int index ) {
				return index >= SPECIES.length || (Dungeon.gold >= petPrice(index) && Pet.count() < 2);
			}
			@Override
			protected String lockedReason( int index ) {
				return com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.first(petsFull(), com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(petPrice(index)));
			}
			@Override
			protected boolean hasInfo( int index ) {
				return index < SPECIES.length;
			}
			@Override
			protected void onInfo( int index ) {
				Pet.Form f = SPECIES[index];
				GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
						Messages.titleCase(Messages.get(Pet.class, "name_" + f.name().toLowerCase())),
						Messages.get(Pet.class, "desc_" + f.name().toLowerCase()) + "\n\n"
								+ Messages.get(Tamer.class, "skill", skillName(f))));
			}
			@Override
			protected void onSelect( int index ) {
				if (index >= SPECIES.length) return;
				buyPet(index);
			}
		});
	}

	static String skillName( Pet.Form f ){
		java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllySkills.Skill> s =
				com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllySkills.skillsOf(Pet.ofSpecies(f));
		return s.get(0).title() + ": " + s.get(0).desc();
	}

	//why one more companion can't be had, or null
	public static String petsFull(){
		return Pet.count() >= 2 ? Messages.get(Tamer.class, "too_many_pets") : null;
	}

	public void buyPet( int i ){
		if (Pet.count() >= 2){
			GLog.w(Messages.get(Tamer.class, "too_many_pets"));
			return;
		}
		int price = petPrice(i);
		if (Dungeon.gold < price){
			GLog.w(Messages.get(Tamer.class, "no_gold"));
			return;
		}
		int cell = freeNeighbour(Dungeon.level, Dungeon.hero.pos);
		if (cell < 0) cell = freeNeighbour(Dungeon.level, pos);
		if (cell < 0){
			GLog.w(Messages.get(Tamer.class, "no_room"));
			return;
		}
		Dungeon.gold -= price;
		Pet pet = Pet.ofSpecies(SPECIES[i]);
		pet.pos = cell;
		GameScene.add(pet);
		say("bought_pet", pet.name());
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
