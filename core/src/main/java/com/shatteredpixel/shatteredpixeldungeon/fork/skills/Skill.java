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

package com.shatteredpixel.shatteredpixeldungeon.fork.skills;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * Something the hero knows how to do, not something they carry: a shout, a set of signals.
 * It lives in the Skills buff, never in the backpack, so it takes no slot and can't be dropped,
 * thrown, sold or lost. It is still an Item so that a quickslot can hold it.
 * Anything that tries to put one in a bag (picking it up, a reward, an old save) teaches it instead.
 */
public abstract class Skill extends Item {

	public static final String AC_USE  = "USE";
	public static final String AC_SLOT = "SLOT";

	//turns until it can be used again
	protected int rest = 0;

	{
		unique = true;
		bones = false;
		defaultAction = AC_USE;
	}

	protected abstract void use( Hero hero );

	//turns of rest after each use; 0 for none
	public int restAfterUse(){
		return 0;
	}

	public int rest(){
		return rest;
	}

	//call from use() once it has really happened
	protected void rested(){
		rest = restAfterUse();
		updateQuickslot();
	}

	//Skills.act, once a turn
	void tick(){
		if (rest <= 0) return;
		if (--rest == 0) updateQuickslot();
		else if (rest % 5 == 0) updateQuickslot();
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		//no drop, no throw: it isn't a thing
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_USE);
		actions.add(AC_SLOT);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		if (action.equals(AC_SLOT)){
			chooseSlot();
			return;
		}
		if (!action.equals(AC_USE)) return;
		GameScene.cancel();
		curUser = hero;
		curItem = this;
		if (rest > 0) GLog.w(Messages.get(Skill.class, "resting", rest));
		else use(hero);
	}

	private void chooseSlot(){
		int n = Math.max(1, Math.min(QuickSlotButton.lastVisible, com.shatteredpixel.shatteredpixeldungeon.QuickSlot.SIZE));
		String[] slots = new String[n];
		for (int i = 0; i < n; i++) slots[i] = Messages.get(Skill.class, "slot", i + 1);
		GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(name()), Messages.get(Skill.class, "slot_ask"), slots){
			@Override
			protected void onSelect( int index ){
				QuickSlotButton.set(index, Skill.this);
			}
		});
	}

	//into a bag, or into the backpack of a save made before it was an ability: the hero learns it instead
	@Override
	public boolean collect( Bag container ){
		Hero hero = container != null && container.owner instanceof Hero ? (Hero) container.owner : null;
		if (hero == null) return false;
		Skills.learn(hero, this);
		return true;
	}

	@Override
	public String info(){
		return super.info() + "\n\n" + Messages.get(Skill.class, "known");
	}

	@Override
	public String status(){
		return rest > 0 ? Integer.toString(rest) : null;
	}

	@Override
	public boolean keptThroughLostInventory(){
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
		return 0;
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("rest", rest);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		rest = bundle.getInt("rest");
	}
}
