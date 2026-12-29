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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.relics;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * The prisoner's broken shackle, left behind when he is freed. He was chained for stealing a loaf of bread. Forged
 * into the ethereal chains, it lets them pull a friend or a captive to you for free, and tears the webs and roots that
 * hold them. But the shackle remembers being a prison: the chains no longer drag you anywhere, so you trade the
 * chains' reach for rescue.
 */
public class BrokenShackle extends Item {

	public static final String AC_FORGE = "FORGE";

	{
		image = ForkItemSprites.FORK_CHAIN;
		unique = true;
		defaultAction = AC_FORGE;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_FORGE);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (action.equals(AC_FORGE)) return Messages.get(this, "ac_forge");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_FORGE)) forge(hero);
	}

	//the chains the hero carries that don't hold a shackle yet
	private static EtherealChains chainsOf( Hero hero ){
		for (Item i : hero.belongings){
			if (i instanceof EtherealChains && !shackled(i)) return (EtherealChains) i;
		}
		return null;
	}

	public boolean forge( Hero hero ){
		EtherealChains chains = chainsOf(hero);
		if (chains == null){
			GLog.w(Messages.get(this, "no_chains"));
			return false;
		}
		detach(hero.belongings.backpack);
		SHACKLED.put(chains, true);
		if (hero.sprite != null) hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.CHAINS);
		GLog.p(Messages.get(this, "forged"));
		hero.spendAndNext(1f);
		Item.updateQuickslot();
		return true;
	}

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
		return 5;
	}

	//------------------------------------------------------------------
	// the chains with the shackle forged in. Kept per item and saved with it through ForkHooks

	private static final WeakHashMap<Item, Boolean> SHACKLED = new WeakHashMap<>();
	private static final String KEY = "fork_shackled";

	public static boolean shackled( Item chains ){
		return SHACKLED.containsKey(chains);
	}

	public static void store( Item item, Bundle bundle ){
		if (shackled(item)) bundle.put(KEY, true);
	}

	public static void restore( Item item, Bundle bundle ){
		if (bundle.contains(KEY) && bundle.getBoolean(KEY)) SHACKLED.put(item, true);
	}

	private static boolean rescued( Char ch ){
		return ch != null && ch.alignment != Char.Alignment.ENEMY;
	}

	//EtherealChains, before pulling the hero to a place: true if the chains won't
	public static boolean holdsHeroBack( Item chains ){
		if (!shackled(chains)) return false;
		GLog.w(Messages.get(BrokenShackle.class, "no_drag"));
		return true;
	}

	//EtherealChains, the charge a pull costs: a friend or a captive is pulled for free
	public static int pullCost( Item chains, Char pulled, int cost ){
		return shackled(chains) && rescued(pulled) ? 0 : cost;
	}

	//EtherealChains, before pulling a creature: a friend or a captive is torn free of roots and webs
	public static void rescue( Item chains, Char pulled ){
		if (!shackled(chains) || !rescued(pulled) || Dungeon.level == null) return;
		Roots roots = pulled.buff(Roots.class);
		if (roots != null) roots.detach();
		Blob web = Dungeon.level.blobs.get(Web.class);
		if (web != null && web.cur != null && web.cur[pulled.pos] > 0) web.clear(pulled.pos);
	}

	//the line at the end of the chains' description
	public static String chainsDesc( Item chains ){
		return shackled(chains) ? "\n\n" + Messages.get(BrokenShackle.class, "chains_desc") : "";
	}
}
