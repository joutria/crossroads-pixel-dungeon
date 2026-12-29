package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * The region's shopkeeper, tied up and guarded (see ShopRescue). Talk to them once no
 * enemy is close and they run back to their shop, which opens with lower prices.
 */
public class CapturedShopkeeper extends QuestNPC {

	{
		spriteClass = ShopkeeperSprite.class;
	}

	public int region;
	public int shopPos = -1;
	private final ArrayList<Integer> stashCells = new ArrayList<>();
	private final ArrayList<Item> stashItems = new ArrayList<>();
	private boolean called = false;

	void stash( int cell, Item item ){
		stashCells.add(cell);
		stashItems.add(item);
	}

	//puts the stock back in the shop, for sale
	void restock( Level level ){
		for (int i = 0; i < stashItems.size(); i++){
			level.drop(stashItems.get(i), stashCells.get(i)).type = Heap.Type.FOR_SALE;
		}
		stashItems.clear();
		stashCells.clear();
	}

	@Override
	protected boolean act() {
		if (!called && Dungeon.level.heroFOV[pos]){
			called = true;
			yell(txt("help"));
		}
		return super.act();
	}

	@Override
	protected void talk() {
		if (!ShopRescue.freeOfEnemies(pos, 4)){
			say("guarded");
			return;
		}
		Region r = Region.of(region);
		if (r != null) ShopRescue.markRescued(r);

		destroy();

		Shopkeeper keeper = new Shopkeeper();
		int cell = shopPos;
		if (cell < 0 || Actor.findChar(cell) != null) cell = freeNeighbour(Dungeon.level, shopPos);
		if (cell >= 0){
			keeper.pos = cell;
			GameScene.add(keeper);
		}
		for (int i = 0; i < stashItems.size(); i++){
			Heap h = Dungeon.level.drop(stashItems.get(i), stashCells.get(i));
			h.type = Heap.Type.FOR_SALE;
			if (h.sprite != null) h.sprite.view(h);
		}
		stashItems.clear();
		stashCells.clear();
		//the shop is open again before any of the show
		if (sprite != null) sprite.killAndErase();
		CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);
		GLog.p(txt("freed"));
		say("thanks");
	}

	private static final String REGION = "region", SHOP = "shop_pos", CELLS = "stash_cells",
			ITEMS = "stash_items", CALLED = "called";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(REGION, region);
		bundle.put(SHOP, shopPos);
		int[] cells = new int[stashCells.size()];
		for (int i = 0; i < cells.length; i++) cells[i] = stashCells.get(i);
		bundle.put(CELLS, cells);
		bundle.put(ITEMS, stashItems);
		bundle.put(CALLED, called);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		region = bundle.getInt(REGION);
		shopPos = bundle.getInt(SHOP);
		stashCells.clear();
		stashItems.clear();
		int[] cells = bundle.getIntArray(CELLS);
		java.util.Collection<com.watabou.utils.Bundlable> items = bundle.getCollection(ITEMS);
		int i = 0;
		for (com.watabou.utils.Bundlable b : items){
			if (cells != null && i < cells.length){
				stashCells.add(cells[i]);
				stashItems.add((Item) b);
			}
			i++;
		}
		called = bundle.getBoolean(CALLED);
	}
}
