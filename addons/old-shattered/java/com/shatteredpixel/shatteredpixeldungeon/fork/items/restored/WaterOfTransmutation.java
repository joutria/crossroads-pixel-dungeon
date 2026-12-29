/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork.items.restored;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

/**
 * The Well of Transmutation from SPD before v0.7.0: throw an item in and it comes back
 * changed into another item of the same kind. Stepping on it opens the backpack to choose the item.
 * Small items come back better, never worse: a gem gains a grade and up to three potions or scrolls
 * of a stack become exotic. Those already at their best become another kind of the same rank.
 */
public class WaterOfTransmutation extends WellWater {

	//how many potions or scrolls of a stack the well takes at once
	public static final int STACK = 3;

	//the scroll's rules, but Enchantment and Mastery stay out: they are worth an upgrade scroll or a
	//strength potion, and another exotic one would be a loss
	public static boolean canChange( Item item ){
		return !(item instanceof ScrollOfEnchantment) && !(item instanceof PotionOfMastery)
				&& ScrollOfTransmutation.canChange(item);
	}

	//how many of the stack go into the well together
	private static int taken( Item item ){
		if (item instanceof MissileWeapon && !(item instanceof TippedDart)) return item.quantity();
		if (item instanceof Potion || item instanceof Scroll) return Math.min(STACK, item.quantity());
		return 1;
	}

	//what the well gives back, or null if it refuses the item. WellWater then takes one of the old
	//stack away, so the rest of what changed is taken here
	public static Item give( Item item ){
		if (!canChange(item)) return null;
		Item result = change(item);
		int taken = taken(item);
		if (result != null && result != item && taken > 1) {
			if (!(item instanceof MissileWeapon)) result.quantity(taken);
			item.quantity(item.quantity() - taken + 1);
		}
		return result;
	}

	private static Item change( Item item ){
		if (item instanceof Gem && ((Gem) item).grade < Gem.MAX_GRADE) {
			return Gem.make(((Gem) item).kind(), ((Gem) item).grade + 1);
		} else if (item instanceof ExoticPotion || item instanceof ExoticScroll) {
			return otherExotic(item);
		} else {
			return ScrollOfTransmutation.changeItem(item);
		}
	}

	//as common as their regular versions are, so never Enchantment or Mastery
	private static Item otherExotic( Item item ){
		boolean potion = item instanceof ExoticPotion;
		Class<?> exotic;
		do {
			//with Exotic Crystals it can be an exotic one already
			exotic = Generator.randomUsingDefaults(potion ? Generator.Category.POTION : Generator.Category.SCROLL).getClass();
			if (potion && ExoticPotion.regToExo.containsKey(exotic))  exotic = ExoticPotion.regToExo.get(exotic);
			if (!potion && ExoticScroll.regToExo.containsKey(exotic)) exotic = ExoticScroll.regToExo.get(exotic);
		} while (exotic == item.getClass()
				|| exotic == ScrollOfEnchantment.class || exotic == PotionOfMastery.class);
		return (Item) Reflection.newInstance(exotic);
	}

	@Override
	protected boolean affectHero( Hero hero ) {
		if (hero.isAlive() && Dungeon.level.heaps.get(hero.pos) == null) {
			hero.interrupt();
			ShatteredPixelDungeon.runOnRenderThread(() -> GameScene.selectItem(new Chooser()));
		}
		return false;
	}

	private static class Chooser extends WndBag.ItemSelector {
		@Override
		public String textPrompt() {
			return Messages.get(WaterOfTransmutation.class, "prompt");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return !item.isEquipped(Dungeon.hero) && canChange(item);
		}

		@Override
		public void onSelect( Item item ) {
			Hero hero = Dungeon.hero;
			if (item == null || Dungeon.level.map[hero.pos] != Terrain.WELL) return;
			int taken = taken(item);
			Item given = taken == 1 ? item.detach(hero.belongings.backpack)
					: taken >= item.quantity() ? item.detachAll(hero.belongings.backpack) : item.split(taken);
			if (given == null) return;
			Item.updateQuickslot();
			Dungeon.level.drop(given, hero.pos);
			Heap heap = Dungeon.level.heaps.get(hero.pos);
			if (heap != null && heap.peek().doPickUp(hero)) heap.pickUp();
			else hero.spendAndNext(1f);
		}
	}

	@Override
	protected Item affectItem( Item item, int pos ) {
		Item result = give(item);
		if (result == null) {
			GLog.w(Messages.get(this, "refused", item.name()));
			return null;
		}
		if (result.isIdentified()) {
			Catalog.setSeen(result.getClass());
			Statistics.itemTypesDiscovered.add(result.getClass());
		}
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		CellEmitter.get(pos).start(Speck.factory(Speck.CHANGE), 0.2f, 10);
		GLog.p(Messages.get(this, "procced", result.title()));
		return result;
	}

	@Override
	public Notes.Landmark landmark() {
		return Notes.Landmark.WELL_OF_TRANSMUTATION;
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		emitter.start(Speck.factory(Speck.CHANGE), 0.2f, 0);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
