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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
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
import java.util.Locale;

/**
 * Something the hero knows how to do, not something they carry: a shout, a set of signals.
 * It lives in the Skills buff, never in the backpack, so it takes no slot and can't be dropped,
 * thrown, sold or lost. It is still an Item so that a quickslot can hold it.
 * Anything that tries to put one in a bag (picking it up, a reward, an old save) teaches it instead.
 *
 * What may become one: something permanent the hero only finds once, that is not worn, never runs out and is not
 * needed by another item. There are three kinds, and WndSkills shows each in its own way:
 * ACTIVE is used and then rests, TOGGLE stays on until it is turned off, PASSIVE always works and has no buttons.
 */
public abstract class Skill extends Item {

	public static final String AC_USE  = "USE";
	public static final String AC_SLOT = "SLOT";

	public enum Kind { ACTIVE, TOGGLE, PASSIVE }

	//turns until it can be used again
	protected int rest = 0;
	//where it was last used, for those that work once on each floor
	private int floor = 0;

	{
		unique = true;
		bones = false;
		defaultAction = AC_USE;
	}

	//what its button does. Never called for a passive one
	protected abstract void use( Hero hero );

	public Kind kind(){
		return Kind.ACTIVE;
	}

	//only for TOGGLE
	public boolean isOn(){
		return false;
	}

	//whether its button would do something now, for the menus. Pressing it anyway explains why not
	public boolean ready(){
		return rest() <= 0;
	}

	//one short line for the menu: how it is doing. A passive one says there what it gives
	public String state(){
		if (rest() > 0) return Messages.get(Skill.class, "state_rest", rest());
		if (kind() == Kind.TOGGLE) return Messages.get(Skill.class, isOn() ? "state_on" : "state_off");
		return Messages.get(Skill.class, ready() ? "state_ready" : "state_not_ready");
	}

	//whether it is the same ability, which is only learnt once
	protected boolean same( Skill other ){
		return getClass() == other.getClass();
	}

	//whether it goes to a free quickslot when it is learnt; the player can always put it in one
	protected boolean wantsSlot(){
		return true;
	}

	//the hero already knows one like this: whatever the other had that this one lacks
	protected void absorb( Skill other ){}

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

	private static int here(){
		return Dungeon.branch * 1000 + Dungeon.depth;
	}

	protected boolean usedHere(){
		return floor == here();
	}

	protected void useHere(){
		floor = here();
		updateQuickslot();
	}

	//Skills.act, once a turn
	protected void tick( Hero hero ){
		if (rest <= 0) return;
		if (--rest == 0) updateQuickslot();
		else if (rest % 5 == 0) updateQuickslot();
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		//no drop, no throw: it isn't a thing
		ArrayList<String> actions = new ArrayList<>();
		if (kind() == Kind.PASSIVE) return actions;
		actions.add(AC_USE);
		actions.add(AC_SLOT);
		return actions;
	}

	@Override
	public String defaultAction(){
		return kind() == Kind.PASSIVE ? null : super.defaultAction();
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (action.equals(AC_USE) && kind() == Kind.TOGGLE) return Messages.get(Skill.class, isOn() ? "ac_off" : "ac_on");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		if (action.equals(AC_SLOT)){
			chooseSlot();
			return;
		}
		if (!action.equals(AC_USE) || kind() == Kind.PASSIVE) return;
		GameScene.cancel();
		curUser = hero;
		curItem = this;
		if (rest() > 0 && kind() == Kind.ACTIVE) GLog.w(Messages.get(Skill.class, "resting", rest()));
		else use(hero);
	}

	void chooseSlot(){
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
		//in a pouch of an old save, which has no owner yet: Bag keeps it and Skills.adopt takes it out
		if (hero == null) return false;
		Skills.learn(hero, this);
		return true;
	}

	@Override
	public String info(){
		return super.info() + "\n\n" + Messages.get(Skill.class, "known_" + kind().name().toLowerCase(Locale.ENGLISH));
	}

	@Override
	public String status(){
		return rest() > 0 ? Integer.toString(rest()) : null;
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
		bundle.put("used_floor", floor);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		rest = bundle.getInt("rest");
		floor = bundle.getInt("used_floor");
	}
}
