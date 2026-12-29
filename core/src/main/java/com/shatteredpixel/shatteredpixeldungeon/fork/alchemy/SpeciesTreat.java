package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/** Three fish of the same rare kind, pressed together: the pet that eats it keeps that fish's shape for good. */
public class SpeciesTreat extends Fish {

	private Pet.Form shape = Pet.Form.CRAB;

	{
		image = ForkItemSprites.FORK_TREAT_CRAB;
		defaultAction = AC_FEED;
	}

	public static SpeciesTreat of( Pet.Form form ){
		SpeciesTreat t = new SpeciesTreat();
		t.shape(form);
		return t;
	}

	private void shape( Pet.Form form ){
		shape = form;
		switch (form){
			case BAT:        image = ForkItemSprites.FORK_TREAT_BAT; break;
			case SALAMANDER: image = ForkItemSprites.FORK_TREAT_SALAMANDER; break;
			case SPIDER:     image = ForkItemSprites.FORK_TREAT_SPIDER; break;
			default:         image = ForkItemSprites.FORK_TREAT_CRAB;
		}
	}

	//the rare fish whose shape is kept
	public static Pet.Form shapeOf( Item fish ){
		if (fish instanceof Fish.Armored) return Pet.Form.CRAB;
		if (fish instanceof Fish.Night)   return Pet.Form.BAT;
		if (fish instanceof Fish.Lava)    return Pet.Form.SALAMANDER;
		if (fish instanceof Fish.Cave)    return Pet.Form.SPIDER;
		return null;
	}

	@Override
	public Pet.Form form(){
		return shape;
	}

	//too precious to eat by mistake
	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_EAT);
		return actions;
	}

	@Override
	public String defaultAction(){
		return AC_FEED;
	}

	@Override
	protected void feed( Pet pet ){
		pet.HP = pet.HT;
		if (ForkSettings.on(ForkSettings.Feature.PET_FISH)){
			pet.setForm(shape, -1);
			pet.HP = pet.HT;
			GLog.p(Messages.get(this, "kept", pet.name()));
		} else {
			GLog.i(Messages.get(Fish.class, "fed"));
		}
	}

	@Override
	public boolean isSimilar( Item item ){
		return super.isSimilar(item) && ((SpeciesTreat) item).shape == shape;
	}

	@Override
	public String name(){
		return Messages.get(this, "name_" + shape.name().toLowerCase(java.util.Locale.ENGLISH));
	}

	@Override
	public int value(){
		return 60 * quantity;
	}

	private static final String SHAPE = "shape";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(SHAPE, shape);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		if (bundle.contains(SHAPE)) shape(bundle.getEnum(SHAPE, Pet.Form.class));
	}
}
