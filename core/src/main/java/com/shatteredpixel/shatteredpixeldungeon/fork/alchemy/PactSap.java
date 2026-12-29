package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import java.util.ArrayList;

/** What is left of a melted summoning staff. Raises another staff up to +3, the way arcane resin does with wands. */
public class PactSap extends Item {

	public static final String AC_APPLY = "APPLY";

	{
		image = ForkItemSprites.FORK_PACT_SAP;
		stackable = true;
		defaultAction = AC_APPLY;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_APPLY);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_APPLY)) GameScene.selectItem(selector);
	}

	public static int cost( SummonStaff staff ){
		return staff.level() + staff.sapLevels() + 1;
	}

	public boolean apply( Hero hero, SummonStaff staff ){
		if (staff.level() + staff.sapLevels() >= SummonStaff.MAX_SAP){
			GLog.w(Messages.get(this, "level_too_high"));
			return false;
		}
		int cost = cost(staff);
		if (quantity() < cost){
			GLog.w(Messages.get(this, "not_enough", cost));
			return false;
		}
		if (cost == quantity()) detachAll(hero.belongings.backpack);
		else quantity(quantity() - cost);
		staff.addSap();
		updateQuickslot();
		hero.sprite.operate(hero.pos);
		hero.sprite.emitter().start(Speck.factory(Speck.UP), 0.2f, 3);
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		hero.spendAndNext(Actor.TICK);
		GLog.p(Messages.get(this, "applied"));
		return true;
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector(){
		@Override
		public String textPrompt(){
			return Messages.get(PactSap.class, "prompt");
		}

		@Override
		public boolean itemSelectable( Item item ){
			return item instanceof SummonStaff && item.isIdentified();
		}

		@Override
		public void onSelect( Item item ){
			if (item instanceof SummonStaff) apply(Dungeon.hero, (SummonStaff) item);
		}
	};

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return 30 * quantity;
	}
}
