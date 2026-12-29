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
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;

/**
 * The troll blacksmith's socket work, paid with favor like his other services:
 * open one extra socket in a weapon or armor (once per item), or take all gems out
 * of an item without damaging them. Reforging also moves gems; see ForkHooks.reforged.
 * He also takes gems out intact for gold, priced by grade (EXTRACT_GOLD), whenever you
 * talk to him: before, during and after his quest, with or without favor (Jose, Dec 2026).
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

	//------- taking gems out intact for gold, at any time -------

	//rough, polished, flawless (Jose: 100, 200 and 400 gold)
	private static final int[] EXTRACT_GOLD = {100, 200, 400};

	public static int extractCost( int grade ){
		return EXTRACT_GOLD[Math.max(1, Math.min(Gem.MAX_GRADE, grade)) - 1];
	}

	//all gems of the item
	public static int extractCost( Item item ){
		int sum = 0;
		for (Sockets.Slot s : Sockets.gems(item)) sum += extractCost(s.grade);
		return sum;
	}

	//index of a gem, or -1 for all of them
	public static int extractCost( Item item, int index ){
		if (index < 0) return extractCost(item);
		java.util.List<Sockets.Slot> gems = Sockets.gems(item);
		return index < gems.size() ? extractCost(gems.get(index).grade) : 0;
	}

	public static boolean hasGemsToExtract( Hero hero ){
		if (!Gem.on() || hero == null) return false;
		for (Item i : hero.belongings){
			if (Sockets.used(i) > 0) return true;
		}
		return false;
	}

	/**
	 * Takes one gem (index) or all of them (-1) out of the item, intact, and charges the gold.
	 * Nothing happens if the gold is not enough. Returns the gold paid (0 if nothing was done).
	 */
	public static int extract( Item item, int index ){
		if (item == null || Sockets.used(item) == 0) return 0;
		if (index >= Sockets.used(item)) return 0;
		int cost = extractCost(item, index);
		if (Dungeon.gold < cost) return 0;
		ArrayList<Sockets.Slot> out = new ArrayList<>();
		if (index < 0){
			out.addAll(Sockets.removeAll(item));
		} else {
			Sockets.Slot s = Sockets.remove(item, index);
			if (s != null) out.add(s);
		}
		if (out.isEmpty()) return 0;
		Dungeon.gold -= cost;
		Sockets.giveBack(out);
		return cost;
	}

	public static WndBag.ItemSelector extractSelector( final Window parent ){
		return new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(SmithSockets.class, "extract_prompt");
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
			public void onSelect( final Item item ) {
				if (item == null || Sockets.used(item) == 0) return;
				GameScene.show(extractWindow(parent, item));
			}
		};
	}

	//one line per gem with its price, one more for all of them when there are several
	static WndOptions extractWindow( final Window smithWindow, final Item item ){
		final java.util.List<Sockets.Slot> gems = new ArrayList<>(Sockets.gems(item));
		final boolean all = gems.size() > 1;
		ArrayList<String> options = new ArrayList<>();
		for (Sockets.Slot s : gems){
			options.add(Messages.get(SmithSockets.class, "extract_one", s.name(), extractCost(s.grade)));
		}
		if (all) options.add(Messages.get(SmithSockets.class, "extract_all", extractCost(item)));
		options.add(Messages.get(Gem.class, "opt_cancel"));
		final int cancel = options.size() - 1;
		return new WndOptions(Messages.titleCase(item.name()),
				Messages.get(SmithSockets.class, "extract_msg", Dungeon.gold),
				options.toArray(new String[0])){
			@Override
			protected boolean enabled( int index ){
				if (index >= cancel) return true;
				return Dungeon.gold >= extractCost(item, all && index == gems.size() ? -1 : index);
			}

			@Override
			protected String lockedReason( int index ){
				return com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(extractCost(item, all && index == gems.size() ? -1 : index));
			}

			@Override
			protected void onSelect( int index ) {
				if (index >= cancel) return;
				int which = all && index == gems.size() ? -1 : index;
				int cost = extractCost(item, which);
				if (Dungeon.gold < cost){
					GLog.w(Messages.get(SmithSockets.class, "extract_poor", cost));
					return;
				}
				int paid = extract(item, which);
				if (paid > 0){
					GLog.p(Messages.get(SmithSockets.class, "extracted", paid));
					//no favor is spent, so the troll's mark in the journal stays as it is
					Sample.INSTANCE.play(Assets.Sounds.GOLD);
					Item.evoke(Dungeon.hero);
					Item.updateQuickslot();
					if (smithWindow != null) smithWindow.hide();
				}
			}
		};
	}

	/**
	 * Talking to the troll while his quest is under way or after his favor ran out: if the hero has socketed gems,
	 * what he says comes with a button for the gold service. Returns false when there is nothing to offer.
	 */
	public static boolean talk( final Mob smith, final String text ){
		if (!hasGemsToExtract(Dungeon.hero)) return false;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(Messages.titleCase(smith.name()),
						text + "\n\n" + Messages.get(SmithSockets.class, "talk_gems"),
						Messages.get(SmithSockets.class, "extract_button"),
						Messages.get(SmithSockets.class, "talk_leave")){
					@Override
					protected void onSelect( int index ) {
						if (index == 0) GameScene.selectItem(extractSelector(null));
					}
				});
			}
		});
		return true;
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
