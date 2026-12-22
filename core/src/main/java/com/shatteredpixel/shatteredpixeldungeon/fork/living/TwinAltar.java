package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

/**
 * The twin altars: once per run they swap the upgrades of two items of the same kind, so a better
 * weapon found late is not wasted. Nothing is created or lost.
 */
public class TwinAltar extends QuestNPC {

	{
		spriteClass = Sprite.class;
	}

	@Override
	public boolean isObject(){
		return true;
	}

	//items that can trade places: both weapons, both armor, both rings or both wands
	static int kind( Item i ){
		if (i == null || !i.isUpgradable() || !i.isIdentified() || i.cursed) return 0;
		if (i instanceof MeleeWeapon) return i instanceof MagesStaff ? 0 : 1;
		if (i instanceof Armor) return 2;
		if (i instanceof Ring) return 3;
		if (i instanceof Wand) return 4;
		return 0;
	}

	@Override
	protected void talk() {
		if (ForkQuests.get("twins") >= 2){
			say("done");
			return;
		}
		ForkQuests.set("twins", 1);
		ForkQuests.log("twins", Dungeon.depth);
		ask(txt("intro"), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) pick(null);
			}
		}, txt("opt_swap"), txt("opt_leave"));
	}

	private void pick( final Item first ){
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return txt(first == null ? "pick_first" : "pick_second");
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return item != first && kind(item) > 0 && (first == null || kind(item) == kind(first));
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null) return;
				if (first == null) pick(item);
				else confirm(first, item);
			}
		});
	}

	private void confirm( final Item a, final Item b ){
		GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()),
				txt("confirm", a.name(), a.trueLevel(), b.trueLevel(), b.name(), b.trueLevel(), a.trueLevel()),
				txt("opt_yes"), txt("opt_leave")){
			@Override
			protected void onSelect( int index ) {
				if (index != 0 || ForkQuests.get("twins") >= 2) return;
				swap(a, b);
				ForkQuests.set("twins", 2);
				ForkQuests.finish("twins");
				Dungeon.hero.sprite.emitter().start(Speck.factory(Speck.UP), 0.2f, 3);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				GLog.p(TwinAltar.this.txt("swapped", a.title(), b.title()));
			}
		});
	}

	public static void swap( Item a, Item b ){
		int la = a.trueLevel(), lb = b.trueLevel();
		setLevel(a, lb);
		setLevel(b, la);
		Dungeon.hero.updateHT(false);
		Item.updateQuickslot();
	}

	private static void setLevel( Item i, int level ){
		i.level(level);
		if (i instanceof Wand) ((Wand) i).updateLevel();
	}

	//DPD's angel statue, in a cold light
	public static class Sprite extends NpcSprites.Altar {
		public Sprite(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(0.4f, 0.8f, 1f, 0.45f); }
	}
}
