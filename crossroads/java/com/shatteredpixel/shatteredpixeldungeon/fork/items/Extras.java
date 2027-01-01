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

package com.shatteredpixel.shatteredpixeldungeon.fork.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkFloor;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.CupOfSuffering;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.GarbOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed.TomeOfGreed;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.CursedWands;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.Books;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.SpellBook;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.ForkTrinkets;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Seasons;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.Temple;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Where the things from ARranged, Cursed and Magic Ling meet the game: loot on the floors, the shops' shelf,
 * and the hooks they share. Keeps ForkHooks to one line for each moment.
 */
public class Extras {

	//ForkFloor.decorate, any new floor with rooms
	public static void place( Level level ){
		Nods.place(level);
		if (SpellBook.on() && (Dungeon.depth == 4 && Dungeon.branch == 0 || Random.Float() < 0.12f)) ForkFloor.dropSomewhere(level, Books.random());
		if (VineRope.on() && Random.Float() < 0.2f) ForkFloor.dropSomewhere(level, new VineRope().random());
		if (DragonPendant.on() && Dungeon.depth >= 5 && Random.Float() < DragonPendant.chance()){
			DragonPendant p = DragonPendant.unfound();
			if (p != null) ForkFloor.dropSomewhere(level, p);
		}
		Seasons.place(level);
	}

	//ShopRoom.generateItems: a book or some rope, one at a time so that shops don't outgrow their room
	public static void stock( ArrayList<Item> items ){
		if (SpellBook.on() && Random.Int(2) == 0) items.add(Books.random());
		else if (VineRope.on()) items.add(new VineRope().random());
		Nods.stock(items);
	}

	//ForkHooks.levelSwitched: also when a saved game is loaded
	public static void levelSwitched( Hero hero ){
		if (hero.buff(Ticker.class) == null) Buff.affect(hero, Ticker.class);
		Temple.levelSwitched(hero);
		Nods.levelSwitched(hero);
	}

	//ForkHooks.floorEntered: the first visit to a floor
	public static void floorEntered(){
		if (Dungeon.hero != null) ForkTrinkets.newFloor(Dungeon.hero);
		Temple.announce();
		Rush.floorEntered();
		com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop.floorEntered();
		com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.floorEntered();
		Nods.floorEntered();
		Seasons.floorEntered();
	}

	//Mob.die
	public static void mobDied( Mob mob, Object cause ){
		if (mob.alignment == Char.Alignment.ENEMY && cause != Chasm.class && Dungeon.level != null){
			ForkTrinkets.mobDied(mob);
			Rush.mobDied(mob);
			Nods.mobDied(mob, cause);
			Seasons.mobDied(mob);
			TomeOfGreed.Price.pay(mob);
			//a tough enemy may have been guarding a dragon's pendant
			if (DragonPendant.on() && (Char.hasProp(mob, Char.Property.BOSS) || Char.hasProp(mob, Char.Property.MINIBOSS)) && Random.Int(8) == 0){
				DragonPendant p = DragonPendant.unfound();
				if (p != null) Dungeon.level.drop(p, mob.pos).sprite.drop();
			}
		}
	}

	//Hero.attackProc
	public static int attackProc( Hero hero, Char enemy, int damage ){
		Books.ThunderImbue.proc(hero, enemy);
		damage = ForkTrinkets.attackProc(hero, enemy, damage);
		damage = Nods.attackProc(hero, enemy, damage);
		Seasons.heroAttacked(hero, enemy);
		CupOfSuffering.wounded(hero, enemy, damage);
		return damage;
	}

	//Hero.damage, before it is applied
	public static int incomingDamage( Hero hero, int dmg, Object src ){
		dmg = CursedWands.Bond.share(hero, ForkTrinkets.incomingDamage(hero, dmg, src), src);
		dmg = Nods.incomingDamage(hero, dmg, src);
		GarbOfRetribution.hurt(hero, dmg, src);
		return dmg;
	}

	//an artifact the hero is wearing, uncursed, or null
	public static <T extends Artifact> T worn( Hero hero, Class<T> cls ){
		if (hero.buff(MagicImmune.class) != null) return null;
		for (Item i : new Item[]{ hero.belongings.artifact(), hero.belongings.misc() }){
			if (i != null && i.getClass() == cls && !i.cursed) return cls.cast(i);
		}
		return null;
	}

	/** Once a turn for the hero: cheap checks only. */
	public static class Ticker extends Buff {
		private int turns = 0;

		{ revivePersists = true; }

		@Override
		public boolean act(){
			if (target instanceof Hero && target.isAlive()){
				Hero hero = (Hero) target;
				ForkTrinkets.turn(hero);
				Nods.turn(hero);
				if (++turns >= 10){
					DragonPendant.pass(hero, turns);
					turns = 0;
				}
			}
			spend(TICK);
			return true;
		}
	}
}
