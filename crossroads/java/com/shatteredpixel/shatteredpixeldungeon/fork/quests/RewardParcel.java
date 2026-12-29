package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.TurnQueue;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A "pick one" reward that has been earned but not chosen yet. It goes into the pack before the
 * window opens, so closing the window (or the game) never loses the reward or changes the options.
 */
public class RewardParcel extends Item {

	public static final String AC_OPEN = "OPEN";

	private final ArrayList<Item> options = new ArrayList<>();
	private String title = "";
	private String text = "";

	{
		image = ItemSpriteSheet.CHEST;
		unique = true;
		defaultAction = AC_OPEN;
	}

	//hands the reward over at once and opens the window to pick from it. Call it where the reward is earned, never
	//from runOnRenderThread: by the time that runs the other turns go on, and an ally handing over what it found
	//would be changing the pack at the same moment. Only the window (and its icon) waits for the render thread.
	public static RewardParcel offer( Supplier<? extends Image> icon, String title, String text, List<Item> rewards ){
		RewardParcel p = leave(title, text, rewards);
		Game.runOnRenderThread(() -> p.show(icon.get()));
		return p;
	}

	//hands the parcel over without opening it
	public static RewardParcel leave( String title, String text, List<Item> rewards ){
		RewardParcel p = new RewardParcel();
		p.title = title;
		p.text = text;
		for (Item i : rewards) if (i != null) p.options.add(i);
		TurnQueue.run(() -> {
			if (p.options.isEmpty() || p.collect(Dungeon.hero.belongings.backpack)) return;
			Heap h = Dungeon.level.drop(p, Dungeon.hero.pos);
			if (h.sprite != null) h.sprite.drop();
		});
		return p;
	}

	public List<Item> options(){
		return options;
	}

	private void show( Image icon ){
		GameScene.show(new WndChooseReward(icon, title, text, options, new WndChooseReward.Listener() {
			@Override
			public void onChosen( Item item ) {
				choose(item);
			}
		}){
			@Override
			public void onBackPressed() {
				super.onBackPressed();
				GLog.i(Messages.get(RewardParcel.class, "kept"));
			}
		});
	}

	//takes one of the options and uses the parcel up
	public void choose( Item item ){
		if (!options.contains(item)) return;
		options.clear();
		if (Dungeon.hero.belongings.contains(this)){
			detachAll(Dungeon.hero.belongings.backpack);
		} else {
			for (Heap h : Dungeon.level.heaps.valueList()){
				if (h.items.contains(this)){
					h.remove(this);
					break;
				}
			}
		}
		updateQuickslot();
		WndChooseReward.grant(item);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_OPEN);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_OPEN)) show(new ItemSprite(image));
	}

	@Override
	public String desc() {
		StringBuilder s = new StringBuilder(Messages.get(this, "desc", title));
		for (Item i : options) s.append("\n- ").append(Messages.capitalize(i.name()));
		return s.toString();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private static final String OPTIONS = "options", TITLE = "title", TEXT = "text";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(OPTIONS, options);
		bundle.put(TITLE, title);
		bundle.put(TEXT, text);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		options.clear();
		for (Bundlable b : bundle.getCollection(OPTIONS)) options.add((Item) b);
		title = bundle.getString(TITLE);
		text = bundle.getString(TEXT);
	}
}
