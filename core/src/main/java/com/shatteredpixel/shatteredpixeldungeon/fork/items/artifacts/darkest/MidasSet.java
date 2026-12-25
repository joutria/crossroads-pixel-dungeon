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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.MidasShield;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * The gilded wish: the Hand of Midas, the Shield of Midas, the Gold-Plated Statue and the Cracked Coin are one
 * merchant's wish, split in four. Carrying two or more links them: the Hand's gold goes into the Statue, the Coin
 * and the Statue spend the Statue's own gold first, the Shield's gold grows with the Statue, and with all four every
 * kill leaves gold. The wish is granted literally, as the Amulet grants them: while they are linked, food picked up
 * from the floor turns to gold in your hand.
 */
public class MidasSet {

	public static final int ALL = 4;

	private static final Class<?>[] PIECES = { HandOfMidas.class, MidasShield.class, GoldPlatedStatue.class, CrackedCoin.class };

	//pieces of the set the hero carries, worn or in the backpack; a cursed piece is not part of it
	public static int pieces( Hero hero ){
		if (hero == null || hero.belongings == null) return 0;
		int n = 0;
		for (Class<?> c : PIECES){
			for (Item i : hero.belongings){
				if (i.getClass() == c && !i.cursed){
					n++;
					break;
				}
			}
		}
		return n;
	}

	public static boolean linked( Hero hero ){
		return pieces(hero) >= 2;
	}

	//the statue of a linked set, or null
	public static GoldPlatedStatue statue( Hero hero ){
		return linked(hero) ? carriedStatue(hero) : null;
	}

	//any uncursed statue the hero carries: the gold it already holds stays spendable after the set comes apart
	private static GoldPlatedStatue carriedStatue( Hero hero ){
		if (hero == null || hero.belongings == null) return null;
		for (Item i : hero.belongings){
			if (i instanceof GoldPlatedStatue && !i.cursed) return (GoldPlatedStatue) i;
		}
		return null;
	}

	private static boolean carries( Hero hero, Class<?> cls ){
		for (Item i : hero.belongings){
			if (i.getClass() == cls && !i.cursed) return true;
		}
		return false;
	}

	//gold the hero can spend through the Coin or the Statue: the statue's own and the purse
	public static int wealth( Hero hero ){
		GoldPlatedStatue s = carriedStatue(hero);
		return Dungeon.gold + (s == null ? 0 : s.hoard);
	}

	//takes gold from the statue first, then from the purse; false (and nothing taken) if there is not enough
	public static boolean pay( Hero hero, int cost ){
		if (wealth(hero) < cost) return false;
		GoldPlatedStatue s = carriedStatue(hero);
		int fromStatue = s == null ? 0 : Math.min(s.hoard, cost);
		if (s != null) s.hoard -= fromStatue;
		Dungeon.gold -= cost - fromStatue;
		Item.updateQuickslot();
		return true;
	}

	//HandOfMidas: the gold it makes goes into the statue while the statue can still use it
	public static void handGold( Hero hero, int gold ){
		GoldPlatedStatue s = statue(hero);
		if (s != null && (s.level() < s.levelCap() || carries(hero, CrackedCoin.class))){
			s.hoard += gold;
			GLog.p(Messages.get(MidasSet.class, "into_statue", gold, s.hoard));
		} else {
			Dungeon.gold += gold;
		}
	}

	//MidasShield.killed: its gold grows with the statue, 10% more for each level of the statue
	public static float shieldMulti( Hero hero ){
		GoldPlatedStatue s = statue(hero);
		return s == null ? 1f : 1f + 0.1f * s.level();
	}

	//Mob.die: with all four pieces, every enemy that dies leaves a little gold
	public static void mobDied( Mob mob ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || Dungeon.level == null || mob.alignment != Char.Alignment.ENEMY
				|| mob.EXP <= 0 || pieces(hero) < ALL) return;
		int depth = Dungeon.scalingDepth();
		Heap heap = Dungeon.level.drop(new Gold(Random.IntRange(1 + depth / 3, 3 + depth / 2)), mob.pos);
		if (heap.sprite != null) heap.sprite.drop();
	}

	//Hero.actPickUp, before picking up: food taken from the floor turns to gold while the set is linked.
	//Returns the item that is picked up instead (it is already on top of the heap)
	public static Item pickingUp( Hero hero, Heap heap, Item item ){
		if (!(item instanceof Food) || heap == null || heap.type != Heap.Type.HEAP || heap.items.peek() != item
				|| !linked(hero)) return item;
		Gold gold = foodToGold(item);
		heap.items.set(0, gold);
		if (heap.sprite != null) heap.sprite.view(heap);
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		GLog.w(Messages.get(MidasSet.class, "food_to_gold", item.name()));
		return gold;
	}

	//what a piece of food is worth once it is gold: what a shop would pay, at least 5 a piece
	public static Gold foodToGold( Item food ){
		return new Gold(Math.max(5 * food.quantity(), food.value()));
	}

	//the line at the end of each piece's description
	public static String desc(){
		Hero hero = Dungeon.hero;
		int n = pieces(hero);
		if (n < 2) return Messages.get(MidasSet.class, "desc_alone", n);
		return Messages.get(MidasSet.class, n >= ALL ? "desc_all" : "desc_linked", n, ALL);
	}
}
