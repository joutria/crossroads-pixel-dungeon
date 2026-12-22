package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;

/**
 * The troll blacksmith's socket work, paid with favor like his other services:
 * open one extra socket in a weapon or armor (once per item), or take all gems out
 * of an item without damaging them. Reforging also moves gems; see ForkHooks.reforged.
 */
public class SmithSockets {

	public static final int REMOVE_COST = 250;
	private static final String OPENED_KEY = "smith_sockets_opened";

	public static int openCost(){
		return 500 + 500 * ForkQuests.get(OPENED_KEY);
	}

	private static void done( Window parent ){
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		Item.evoke(Dungeon.hero);
		Item.updateQuickslot();
		if (parent != null) parent.hide();
		if (!Blacksmith.Quest.rewardsAvailable()){
			Notes.remove(Notes.Landmark.TROLL);
		}
	}

	public static WndBag.ItemSelector openSelector( final Window parent ){
		return new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(SmithSockets.class, "open_prompt");
			}

			@Override
			public Class<? extends Bag> preferredBag() {
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return Sockets.canOpenExtra(item);
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null || !Sockets.canOpenExtra(item)) return;
				int cost = openCost();
				if (Blacksmith.Quest.favor < cost) return;
				Blacksmith.Quest.favor -= cost;
				ForkQuests.add(OPENED_KEY, 1);
				Sockets.openExtra(item);
				GLog.p(Messages.get(SmithSockets.class, "opened", item.name(), Sockets.max(item)));
				done(parent);
			}
		};
	}

	public static WndBag.ItemSelector removeSelector( final Window parent ){
		return new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(SmithSockets.class, "remove_prompt");
			}

			@Override
			public Class<? extends Bag> preferredBag() {
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return Sockets.used(item) > 0;
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null || Sockets.used(item) == 0) return;
				if (Blacksmith.Quest.favor < REMOVE_COST) return;
				Blacksmith.Quest.favor -= REMOVE_COST;
				ArrayList<Sockets.Slot> out = Sockets.removeAll(item);
				Sockets.giveBack(out);
				done(parent);
			}
		};
	}

	//------- moving an enchantment or glyph from one piece to another -------

	public static final int TRANSFER_COST = 750;

	static boolean hasMagic( Item item ){
		return (item instanceof Weapon && ((Weapon) item).hasGoodEnchant())
				|| (item instanceof Armor && ((Armor) item).hasGoodGlyph());
	}

	static boolean sameKind( Item a, Item b ){
		return (a instanceof Weapon && b instanceof Weapon) || (a instanceof Armor && b instanceof Armor);
	}

	public static WndBag.ItemSelector transferSelector( final Window parent ){
		return new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(SmithSockets.class, "transfer_from");
			}

			@Override
			public Class<? extends Bag> preferredBag() {
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return hasMagic(item) && !item.cursed;
			}

			@Override
			public void onSelect( final Item from ) {
				if (from == null || !hasMagic(from)) return;
				GameScene.selectItem(targetSelector(parent, from));
			}
		};
	}

	private static WndBag.ItemSelector targetSelector( final Window smithWindow, final Item from ){
		return new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(SmithSockets.class, "transfer_to", Sockets.enchantName(from));
			}

			@Override
			public Class<? extends Bag> preferredBag() {
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return item != from && sameKind(from, item) && !(item.cursed && item.cursedKnown);
			}

			@Override
			public void onSelect( final Item to ) {
				if (to == null || to == from || !sameKind(from, to)) return;
				String old = Sockets.enchantName(to);
				String msg = Messages.get(SmithSockets.class, "transfer_confirm",
						Sockets.enchantName(from), from.name(), to.name())
						+ (old != null ? "\n\n" + Messages.get(SmithSockets.class, "transfer_replaces", old) : "");
				GameScene.show(new WndOptions(Messages.titleCase(Messages.get(SmithSockets.class, "transfer_title")), msg,
						Messages.get(SmithSockets.class, "transfer_yes", TRANSFER_COST), Messages.get(Gem.class, "opt_cancel")){
					@Override
					protected void onSelect( int index ) {
						if (index != 0 || Blacksmith.Quest.favor < TRANSFER_COST) return;
						Blacksmith.Quest.favor -= TRANSFER_COST;
						String name = Sockets.enchantName(from);
						transfer(from, to);
						GLog.p(Messages.get(SmithSockets.class, "transferred", name, to.name()));
						done(smithWindow);
					}
				});
			}
		};
	}

	//the magic and its hardening move; the old piece is left plain
	public static void transfer( Item from, Item to ){
		if (from instanceof Weapon && to instanceof Weapon){
			Weapon f = (Weapon) from, t = (Weapon) to;
			t.enchant(f.enchantment);
			t.enchantHardened = f.enchantHardened;
			f.enchant(null);
			f.enchantHardened = false;
		} else if (from instanceof Armor && to instanceof Armor){
			Armor f = (Armor) from, t = (Armor) to;
			t.inscribe(f.glyph);
			t.glyphHardened = f.glyphHardened;
			f.inscribe(null);
			f.glyphHardened = false;
		}
	}
}
