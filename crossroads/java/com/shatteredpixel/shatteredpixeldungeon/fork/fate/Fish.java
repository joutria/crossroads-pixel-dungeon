package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * Fish, caught with the fishing rod or bought from the Tamer (ideas from FATE). You can eat
 * one raw, but they are best fed to your pet: a river fish heals it, the others change its
 * shape for a while, and a golden fish makes its current shape stay for good.
 */
public abstract class Fish extends Food {

	public static final String AC_FEED = "FEED";

	{
		energy = Hunger.HUNGRY / 3f;
		stackable = true;
		defaultAction = AC_FEED;
	}

	//the shape this fish gives the pet, or null
	protected abstract Pet.Form form();

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (Pet.find() != null) actions.add(0, AC_FEED);
		return actions;
	}

	@Override
	public String defaultAction() {
		return Pet.find() != null ? AC_FEED : AC_EAT;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals(AC_FEED)){
			ArrayList<Pet> pets = pets();
			if (pets.isEmpty()){
				GLog.w(Messages.get(Fish.class, "no_pet"));
			} else if (pets.size() == 1){
				giveTo(hero, pets.get(0));
			} else {
				//more than one pet: you pick who gets it
				final Hero h = hero;
				GameScene.selectCell(new CellSelector.Listener() {
					@Override
					public void onSelect( Integer cell ) {
						if (cell == null) return;
						Char ch = Actor.findChar(cell);
						if (ch instanceof Pet && ch.isAlive()){
							if (h.belongings.backpack.contains(Fish.this)) giveTo(h, (Pet) ch);
						} else {
							GLog.w(Messages.get(Fish.class, "not_a_pet"));
						}
					}
					@Override
					public String prompt() {
						return Messages.get(Fish.class, "which_pet");
					}
				});
			}
			return;
		}
		super.execute(hero, action);
	}

	//pets on this floor
	private static ArrayList<Pet> pets(){
		ArrayList<Pet> list = new ArrayList<>();
		if (Dungeon.level == null) return list;
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof Pet && m.isAlive()) list.add((Pet) m);
		}
		return list;
	}

	private void giveTo( Hero hero, Pet pet ){
		detach(hero.belongings.backpack);
		hero.sprite.operate(pet.pos);
		hero.spend(1f);
		hero.busy();
		feed(pet);
		updateQuickslot();
	}

	protected void feed( Pet pet ){
		pet.HP = Math.min(pet.HT, pet.HP + pet.HT / 2);
		if (pet.sprite != null) pet.sprite.emitter().burst(Speck.factory(Speck.HEALING), 3);
		Pet.Form f = form();
		if (f != null && ForkSettings.on(ForkSettings.Feature.PET_FISH)){
			pet.setForm(f, Pet.TRANSFORM_TIME);
			GLog.p(Messages.get(Fish.class, "transformed", pet.name()));
		} else {
			GLog.i(Messages.get(Fish.class, "fed"));
		}
	}

	@Override
	public int value() {
		return 15 * quantity;
	}

	public static class River extends Fish {
		{ image = ForkItemSprites.FORK_FISH_RIVER; }
		@Override protected Pet.Form form() { return null; }
	}

	public static class Armored extends Fish {
		{ image = ForkItemSprites.FORK_FISH_ARMORED; }
		@Override protected Pet.Form form() { return Pet.Form.CRAB; }
	}

	public static class Night extends Fish {
		{ image = ForkItemSprites.FORK_FISH_NIGHT; }
		@Override protected Pet.Form form() { return Pet.Form.BAT; }
	}

	public static class Lava extends Fish {
		{ image = ForkItemSprites.FORK_FISH_LAVA; }
		@Override protected Pet.Form form() { return Pet.Form.SALAMANDER; }
	}

	public static class Cave extends Fish {
		{ image = ForkItemSprites.FORK_FISH_CAVE; }
		@Override protected Pet.Form form() { return Pet.Form.SPIDER; }
	}

	//keeps the pet's current shape for good
	public static class Golden extends Fish {
		{ image = ForkItemSprites.FORK_FISH_GOLDEN; }
		@Override protected Pet.Form form() { return null; }

		@Override
		protected void feed( Pet pet ){
			pet.HP = pet.HT;
			if (ForkSettings.on(ForkSettings.Feature.PET_FISH) && pet.form() != Pet.Form.RAT){
				pet.setForm(pet.form(), -1);
				GLog.p(Messages.get(Fish.class, "golden", pet.name()));
			} else {
				GLog.i(Messages.get(Fish.class, "golden_rat"));
			}
		}

		@Override
		public int value() {
			return 100 * quantity;
		}
	}
}
