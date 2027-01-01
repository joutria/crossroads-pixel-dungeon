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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

/** What an enemy leaves for the Devourer. It is eaten where it lies, and rots in a few turns. Those of bosses don't. */
public class Remains extends Item {

	{
		image = ForkItemSprites.FORK_REMAINS_FOOD;
		unique = true;
		bones = false;
	}

	String species = "";
	Trait trait = Trait.RAT;
	BossPower.Boss boss;
	int worth = 1;
	boolean poison;
	private int left = 10;

	Remains of( Mob mob ){
		species = mob.getClass().getName();
		trait = Trait.of(mob);
		boss = BossPower.Boss.of(mob);
		worth = ModClasses.big(mob) ? 2 : 1;
		poison = Belly.bad(mob);
		if (boss != null) image = ForkItemSprites.FORK_REMAINS_BOSS;
		else if (poison) image = ForkItemSprites.FORK_REMAINS_BAD;
		return this;
	}

	Remains lasting( int turns ){
		left = turns;
		return this;
	}

	//Belly.act, once a turn: whether it is gone
	boolean rot(){
		return boss == null && --left <= 0;
	}

	public int left(){
		return left;
	}

	//the name of whoever it was
	String prey(){
		Class<?> c = Reflection.forName(species);
		return c == null ? "?" : Messages.get(c, "name");
	}

	@Override
	public String name(){
		return species.isEmpty() ? super.name() : Messages.get(this, "name_of", prey());
	}

	@Override
	public String desc(){
		if (species.isEmpty()) return super.desc();
		String txt = super.desc();
		if (boss != null) return txt + "\n\n" + Messages.get(this, "boss", boss.title());
		txt += "\n\n" + Messages.get(this, "gives", trait.title());
		if (poison) txt += "\n\n" + Messages.get(this, "bad");
		return txt + "\n\n" + Messages.get(this, "left", left);
	}

	/**
	 * ForkHooks.pickingUp: what the hero takes from the heap. It is a Dewdrop only because those are the ones the hero picks
	 * up without saying "you now have...".
	 */
	public Item bite( Hero hero ){
		return Belly.is(hero) ? new Bite(this) : this;
	}

	static class Bite extends Dewdrop {
		private final Remains food;

		Bite( Remains food ){
			this.food = food;
		}

		@Override
		public boolean doPickUp( Hero hero, int pos ){
			hero.spendAndNext(Belly.of(hero).eat(food, false));
			return true;
		}
	}

	//nobody else has a use for it
	@Override
	public boolean doPickUp( Hero hero, int pos ){
		return false;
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
		bundle.put("species", species);
		bundle.put("trait", trait);
		if (boss != null) bundle.put("boss", boss);
		bundle.put("worth", worth);
		bundle.put("poison", poison);
		bundle.put("left", left);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		species = bundle.getString("species");
		trait = bundle.getEnum("trait", Trait.class);
		if (bundle.contains("boss")) boss = bundle.getEnum("boss", BossPower.Boss.class);
		worth = bundle.getInt("worth");
		poison = bundle.getBoolean("poison");
		left = bundle.getInt("left");
		if (boss != null) image = ForkItemSprites.FORK_REMAINS_BOSS;
		else if (poison) image = ForkItemSprites.FORK_REMAINS_BAD;
	}
}
