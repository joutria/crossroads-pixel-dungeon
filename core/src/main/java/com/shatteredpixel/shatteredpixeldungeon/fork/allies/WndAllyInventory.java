package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTabbed;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * Companion tabs in the inventory: after the hero's bag tabs, one tab per ally on this floor
 * (nearest first, at most {@link #MAX_TABS}) showing what it wears and carries. Tap a worn piece
 * to take it back, an empty gear slot to put something on, a carried item to take it back, an
 * empty pack slot to hand it something. Built only when the window opens, nothing runs per frame.
 *
 * Hook: WndBag constructor (tab), only when the bag is opened to browse, not to pick an item.
 */
public class WndAllyInventory extends WndTabbed {

	public static final int MAX_TABS = 3;

	private static final int COLS = 5, SLOT = 28, MARGIN = 1, TITLE = 14, GAP = 4;

	private final Mob ally;

	//allies that get a tab, nearest first
	public static ArrayList<Mob> companions(){
		ArrayList<Mob> list = new ArrayList<>();
		if (!AllyProgress.on() || Dungeon.level == null) return list;
		for (Mob m : AllyOrders.allies()){
			if (list.size() >= MAX_TABS) break;
			list.add(m);
		}
		return list;
	}

	//a tab for the given window that opens this ally's inventory
	public static Tab tab( final WndTabbed wnd, final Mob ally ){
		return wnd.new IconTab(icon(ally)){
			@Override
			protected void onClick() {
				if (selected) return;
				wnd.hide();
				GameScene.show(new WndAllyInventory(ally));
			}
			@Override
			protected String hoverText() {
				return Messages.titleCase(ally.name());
			}
		};
	}

	private static Image icon( Mob ally ){
		Image img = ally.sprite();
		return img;
	}

	private static Image bagIcon( Bag bag ){
		if (bag instanceof VelvetPouch) return Icons.get(Icons.SEED_POUCH);
		if (bag instanceof ScrollHolder) return Icons.get(Icons.SCROLL_HOLDER);
		if (bag instanceof MagicalHolster) return Icons.get(Icons.WAND_HOLSTER);
		if (bag instanceof PotionBandolier) return Icons.get(Icons.POTION_BANDOLIER);
		return Icons.get(Icons.BACKPACK);
	}

	public WndAllyInventory( Mob ally ){
		super();
		this.ally = ally;

		int slot = SLOT;
		int width = slot * COLS + MARGIN * (COLS - 1);
		while (slot >= 26 && width + chrome.marginHor() > PixelScene.uiCamera.width){
			slot--;
			width -= COLS;
		}

		AllyProgress.AllyData d = AllyProgress.data(ally);

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(ally.name()) + " - "
				+ Messages.get(WndAllyInventory.class, "lvl", d.lvl), 8);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(width);
		title.setPos(0, (TITLE - title.height()) / 2f - 1);
		add(title);

		float y = TITLE;

		//gear: collar, barding, charm
		int[] holders = {ItemSpriteSheet.FORK_ALLY_COLLAR, ItemSpriteSheet.FORK_ALLY_BARDING, ItemSpriteSheet.FORK_ALLY_CHARM};
		for (int i = 0; i < 3; i++){
			AllyProgress.AllyGear g = d.slot(i);
			final int index = i;
			InventorySlot s = new InventorySlot(g != null ? g : new WndBag.Placeholder(holders[i])){
				@Override
				protected void onClick() {
					gearClicked(index);
				}
				@Override
				protected boolean onLongClick() {
					if (item() instanceof AllyProgress.AllyGear) Game.scene().addToFront(new WndInfoItem(item()));
					return true;
				}
			};
			s.setRect(i * (slot + MARGIN), y, slot, slot);
			add(s);
		}
		y += slot + GAP;

		//pack
		int size = AllyProgress.packSize(d.lvl);
		RenderedTextBlock packTitle = PixelScene.renderTextBlock(size > 0
				? Messages.get(WndAllyInventory.class, "pack", d.pack.size(), size)
				: Messages.get(AllyProgress.class, "perk_pack_locked", AllyProgress.PACK_LEVEL), 6);
		packTitle.maxWidth(width);
		packTitle.setPos(0, y);
		add(packTitle);
		y = packTitle.bottom() + 2;

		int shown = Math.max(size, d.pack.size());
		for (int i = 0; i < shown; i++){
			final Item it = i < d.pack.size() ? d.pack.get(i) : null;
			final int index = i;
			InventorySlot s = new InventorySlot(it){
				@Override
				protected void onClick() {
					packClicked(index);
				}
				@Override
				protected boolean onLongClick() {
					if (item() != null) Game.scene().addToFront(new WndInfoItem(item()));
					return true;
				}
			};
			s.setRect((i % COLS) * (slot + MARGIN), y + (i / COLS) * (slot + MARGIN), slot, slot);
			add(s);
		}
		if (shown > 0) y += ((shown - 1) / COLS + 1) * (slot + MARGIN) - MARGIN;

		resize(width, (int) Math.ceil(y));

		//tabs: the hero's bags, then the companions
		for (final Bag b : Dungeon.hero.belongings.getBags()){
			if (b == null) continue;
			add(new IconTab(bagIcon(b)){
				@Override
				protected void onClick() {
					hide();
					GameScene.show(new WndBag(b));
				}
				@Override
				protected String hoverText() {
					return Messages.titleCase(b.name());
				}
			});
		}
		for (Mob m : companions()){
			Tab t = add(tab(this, m));
			if (m == ally) select(t);
		}
		layoutTabs();
	}

	private static final int TITLE_COLOR = 0xFFFF44;

	private void refresh(){
		hide();
		if (ally.isAlive()) GameScene.show(new WndAllyInventory(ally));
	}

	private void gearClicked( final int index ){
		if (!ally.isAlive()) return;
		final Hero hero = Dungeon.hero;
		AllyProgress.AllyData d = AllyProgress.data(ally);
		if (d.slot(index) != null){
			AllyProgress.takeOff(hero, ally, index);
			refresh();
			return;
		}
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(AllyProgress.class, "pick_gear");
			}
			@Override
			public boolean itemSelectable( Item item ) {
				return item instanceof AllyProgress.AllyGear && ((AllyProgress.AllyGear) item).slot() == index;
			}
			@Override
			public void onSelect( Item item ) {
				if (item instanceof AllyProgress.AllyGear && ally.isAlive()){
					AllyProgress.equip(hero, ally, (AllyProgress.AllyGear) item);
				}
				if (ally.isAlive()) GameScene.show(new WndAllyInventory(ally));
			}
		});
		hide();
	}

	private void packClicked( int index ){
		if (!ally.isAlive()) return;
		final Hero hero = Dungeon.hero;
		final AllyProgress.AllyData d = AllyProgress.data(ally);
		if (index < d.pack.size()){
			Item it = d.pack.remove(index);
			if (!it.collect()) Dungeon.level.drop(it, hero.pos).sprite.drop();
			refresh();
			return;
		}
		if (d.pack.size() >= AllyProgress.packSize(d.lvl)) return;
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(AllyProgress.class, "pick_carry");
			}
			@Override
			public boolean itemSelectable( Item item ) {
				return !item.isEquipped(hero) && !(item instanceof CommandWhistle) && !(item instanceof Bag);
			}
			@Override
			public void onSelect( Item item ) {
				if (item != null && ally.isAlive() && d.pack.size() < AllyProgress.packSize(d.lvl)){
					d.pack.add(item.detachAll(hero.belongings.backpack));
				}
				if (ally.isAlive()) GameScene.show(new WndAllyInventory(ally));
			}
		});
		hide();
	}

	@Override
	protected int tabHeight() {
		return 20;
	}
}
