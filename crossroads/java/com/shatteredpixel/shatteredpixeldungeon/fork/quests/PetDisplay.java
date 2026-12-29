package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/**
 * One of the Tamer's animals on show in her room. It never moves or fights; talking to it
 * shows the species and its skill, and lets you buy one like it from the Tamer.
 */
public class PetDisplay extends QuestNPC {

	private int species = 0;

	public void setSpecies( int i ){
		species = i;
		spriteClass = Pet.spriteFor(form());
	}

	public Pet.Form form(){
		return Tamer.SPECIES[species];
	}

	@Override
	public String name() {
		return Messages.get(Pet.class, "name_" + form().name().toLowerCase());
	}

	@Override
	public String description() {
		return Messages.get(Pet.class, "desc_" + form().name().toLowerCase()) + "\n\n" + txt("on_show");
	}

	@Override
	protected void talk() {
		final Tamer tamer = tamer();
		if (tamer == null){
			GLog.w(txt("no_tamer"));
			return;
		}
		String text = Messages.get(Pet.class, "desc_" + form().name().toLowerCase()) + "\n\n"
				+ Messages.get(Tamer.class, "skill", Tamer.skillName(form())) + "\n\n"
				+ Messages.get(Tamer.class, "gold", Dungeon.gold);
		lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.first(Tamer.petsFull(), com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(Tamer.petPrice(species))));
		ask(text, new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) tamer.buyPet(species);
			}
		}, txt("opt_buy", Tamer.petPrice(species)), Messages.get(Tamer.class, "opt_later"));
	}

	private static Tamer tamer(){
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof Tamer) return (Tamer) m;
		}
		return null;
	}

	private static final String SPECIES = "species";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(SPECIES, species);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		setSpecies(Math.max(0, Math.min(Tamer.SPECIES.length - 1, bundle.getInt(SPECIES))));
	}
}
