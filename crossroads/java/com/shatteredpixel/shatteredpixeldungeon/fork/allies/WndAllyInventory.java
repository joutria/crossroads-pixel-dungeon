package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Burden;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bags.TokenPouch;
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
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTabbed;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Double inventory: what an ally wears and carries, and your own bag next to it (below in portrait, to the right in
 * landscape). Tapping an item passes it to the other side and the window stays, so moving several takes one tap each;
 * holding it shows what it is. The rules of what can move are in AllyProgress (canGive, give, takeBack, takeOff).
 *
 * Opened from the companion tabs of the inventory (hook in the WndBag constructor: one tab per ally on this floor,
 * nearest first, at most {@link #MAX_TABS}) and from the ally's orders. Built when it opens, nothing runs per frame.
 */
public class WndAllyInventory extends WndTabbed {

	public static final int MAX_TABS = 3;

	private static final int MARGIN = 1, TITLE = 14, GAP = 4, HEADER = 17, NOTE = 16;
	private static final int BIG = 28, SMALL = 15, MIN_COLS = 5, MAX_COLS = 8, SIDE_COLS = 3;

	private final Mob ally;
	private final Bag bag;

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
		return wnd.new IconTab(ally.sprite()){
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

	private static Image bagIcon( Bag bag ){
		if (bag instanceof TokenPouch) return TokenPouch.icon();
		if (bag instanceof VelvetPouch) return Icons.get(Icons.SEED_POUCH);
		if (bag instanceof ScrollHolder) return Icons.get(Icons.SCROLL_HOLDER);
		if (bag instanceof MagicalHolster) return Icons.get(Icons.WAND_HOLSTER);
		if (bag instanceof PotionBandolier) return Icons.get(Icons.POTION_BANDOLIER);
		return Icons.get(Icons.BACKPACK);
	}

	public WndAllyInventory( Mob ally ){
		this(ally, Dungeon.hero.belongings.backpack);
	}

	public WndAllyInventory( Mob ally, Bag bag ){
		super();
		this.ally = ally;
		this.bag = bag;

		final AllyProgress.AllyData d = AllyProgress.data(ally);
		int carries = AllyProgress.packSize(d.lvl);
		int packSlots = Math.max(carries, d.pack.size());

		ArrayList<Bag> bags = new ArrayList<>();
		for (Bag b : Dungeon.hero.belongings.getBags()) if (b != null) bags.add(b);
		ArrayList<Item> mine = new ArrayList<>();
		for (Item it : bag.items) if (!(it instanceof Bag)) mine.add(it);
		int bagSlots = slots(bag);
		//room for the biggest bag, so the window keeps its size when you look at another
		int roomFor = bagSlots;
		for (Bag b : bags) roomFor = Math.max(roomFor, slots(b));

		//the biggest slots that let both sides fit on the screen
		boolean side = PixelScene.landscape();
		float maxWidth = PixelScene.uiCamera.width - chrome.marginHor();
		float maxHeight = PixelScene.uiCamera.height - chrome.marginVer() - tabHeight();
		int slot = BIG, cols = MIN_COLS;
		search:
		for (; slot > SMALL; slot--){
			for (cols = MIN_COLS; cols <= MAX_COLS && width(side, slot, cols) <= maxWidth; cols++){
				if (height(side, slot, cols, packSlots, roomFor) <= maxHeight) break search;
			}
			cols = Math.max(MIN_COLS, cols - 1);
		}
		int step = slot + MARGIN;
		int width = width(side, slot, cols);
		int allyWidth = side ? row(slot, SIDE_COLS) : width;

		//---- the ally ----
		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(ally.name()) + " - "
				+ Messages.get(WndAllyInventory.class, "lvl", d.lvl), side ? 7 : 8);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(allyWidth);
		title.setPos(0, (TITLE - title.height()) / 2f - 1);
		add(title);

		int[] holders = {ForkItemSprites.FORK_ALLY_COLLAR, ForkItemSprites.FORK_ALLY_BARDING, ForkItemSprites.FORK_ALLY_CHARM};
		for (int i = 0; i < 3; i++){
			final AllyProgress.AllyGear g = d.slot(i);
			final int index = i;
			slot(g != null ? g : new WndBag.Placeholder(holders[i]), g != null, null, i * step, TITLE, slot,
					() -> AllyProgress.takeOff(Dungeon.hero, ally, index), g);
		}

		RenderedTextBlock note = PixelScene.renderTextBlock(carries > 0
				? Messages.get(WndAllyInventory.class, "pack", d.pack.size(), carries)
				: Messages.get(WndAllyInventory.class, "pack_locked", AllyProgress.PACK_LEVEL), 6);
		float y = TITLE + slot + GAP;
		if (side){
			note.maxWidth(allyWidth);
			note.setPos(0, y - 2);
			y += NOTE;
		} else {
			note.maxWidth(width - 3 * step - 2);
			note.setPos(3 * step + 2, TITLE + (slot - note.height()) / 2f);
		}
		PixelScene.align(note);
		add(note);

		int packCols = side ? SIDE_COLS : cols;
		for (int i = 0; i < packSlots; i++){
			final Item it = i < d.pack.size() ? d.pack.get(i) : null;
			slot(it, it != null, null, (i % packCols) * step, y + (i / packCols) * step, slot,
					() -> AllyProgress.takeBack(Dungeon.hero, ally, it), it);
		}

		//---- your bag ----
		float left = side ? allyWidth + 2 * GAP : 0;
		float top = side ? 0 : y + rows(packSlots, packCols) * step + GAP;

		ColorBlock line = new ColorBlock(1, 1, 0xFF222222);
		if (side){
			line.size(1, height(true, slot, cols, packSlots, roomFor));
			line.x = allyWidth + GAP;
		} else {
			line.size(width, 1);
			line.y = top - GAP / 2f - 1;
		}
		add(line);

		RenderedTextBlock yours = PixelScene.renderTextBlock(Messages.get(WndAllyInventory.class, "yours"), 8);
		yours.hardlight(TITLE_COLOR);
		yours.setPos(left, top + (HEADER - yours.height()) / 2f - 1);
		PixelScene.align(yours);
		add(yours);

		if (bags.size() > 1){
			//with many bags on a narrow screen the buttons shrink, so that they don't cover the title
			int btnWidth = (int) Math.max(10, Math.min(16, (width - left - yours.width() - 2) / bags.size()));
			float x = width - bags.size() * btnWidth;
			for (final Bag b : bags){
				IconButton btn = new IconButton(bagIcon(b)){
					@Override
					protected void onClick() {
						if (b != WndAllyInventory.this.bag) reopen(b);
					}
					@Override
					protected String hoverText() {
						return Messages.titleCase(b.name());
					}
				};
				btn.setRect(x, top, btnWidth, 16);
				add(btn);
				if (b != bag) btn.icon().alpha(0.4f);
				x += btnWidth;
			}
		}

		for (int i = 0; i < bagSlots; i++){
			final Item it = i < mine.size() ? mine.get(i) : null;
			slot(it, AllyProgress.canGive(Dungeon.hero, ally, it), AllyProgress.whyNotGive(Dungeon.hero, ally, it), left + (i % cols) * step, top + HEADER + (i / cols) * step, slot,
					() -> AllyProgress.give(Dungeon.hero, ally, it), it)
					.burden(bag == Dungeon.hero.belongings.backpack ? Burden.slotTier(i + (Dungeon.hero.belongings.secondWep != null ? 1 : 0)) : 0);
		}

		resize(width, height(side, slot, cols, packSlots, roomFor));

		//tabs: the hero's bags, then the companions
		for (final Bag b : bags){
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
		ArrayList<Mob> companions = companions();
		//opened from the orders of an ally that is too far to have a tab: it takes the last one
		if (!companions.contains(ally)){
			if (companions.size() >= MAX_TABS) companions.remove(companions.size() - 1);
			companions.add(ally);
		}
		for (Mob m : companions){
			Tab t = add(tab(this, m));
			if (m == ally) select(t);
		}
		layoutTabs();
	}

	//spaces for items in a bag: the bags inside it take one each, and have their own button here
	private static int slots( Bag bag ){
		int inside = 0;
		for (Item it : bag.items) if (it instanceof Bag) inside++;
		return Math.max(bag.capacity(), bag.items.size()) - inside;
	}

	private static int rows( int slots, int cols ){
		return (slots + cols - 1) / cols;
	}

	private static int row( int slot, int cols ){
		return cols * (slot + MARGIN) - MARGIN;
	}

	private static int width( boolean side, int slot, int cols ){
		return side ? row(slot, SIDE_COLS) + 2 * GAP + row(slot, cols) : row(slot, cols);
	}

	private static int height( boolean side, int slot, int cols, int pack, int bag ){
		int step = slot + MARGIN;
		int gear = TITLE + slot + GAP;
		int yours = HEADER + rows(bag, cols) * step - MARGIN;
		return side ? Math.max(gear + NOTE + rows(pack, SIDE_COLS) * step, yours)
				: gear + rows(pack, cols) * step + GAP + yours;
	}

	private interface Move { boolean run(); }

	//a slot that passes its item to the other side; info is what a long press explains, if anything
	//an empty place has nothing to say; an item that can't be given says why when tapped
	private InventorySlot slot( Item shown, boolean active, String why, float x, float y, int size, final Move move, final Item info ){
		InventorySlot s = new InventorySlot(shown){
			@Override
			protected void onClick() {
				if (!ally.isAlive() || !move.run()) return;
				Sample.INSTANCE.play(Assets.Sounds.ITEM);
				reopen(bag);
			}
			@Override
			protected boolean onLongClick() {
				if (info == null) return false;
				Game.scene().addToFront(new WndInfoItem(info));
				return true;
			}
		};
		s.setRect(x, y, size, size);
		if (!active && (shown == null || why == null)) s.enable(false); //not a lock: an empty place
		else if (!active) Locks.set(s, false, why);
		add(s);
		return s;
	}

	private void reopen( Bag shown ){
		hide();
		GameScene.show(new WndAllyInventory(ally, shown));
	}

	@Override
	protected int tabHeight() {
		return 20;
	}
}
