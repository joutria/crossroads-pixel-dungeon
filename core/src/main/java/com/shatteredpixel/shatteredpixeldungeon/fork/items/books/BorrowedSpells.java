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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.books;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * A book of borrowed spells: the Unstable Spellbook, which can't keep its own pages, steals the fork's spellbooks.
 * Each kind of spellbook fed to it is used up and adds its spell to what the spellbook can roll when read: 10% per
 * book fed, up to 50%, instead of a scroll. A stolen spell is cast for free, but the mind rests half as long again
 * as after reading a spellbook (the "Tired mind").
 */
public class BorrowedSpells {

	public static final String AC_FEED = "FEED_UNSTABLE";
	public static final float CHANCE_PER_BOOK = 0.1f, MAX_CHANCE = 0.5f;
	public static final float REST = SpellBook.COOLDOWN * 1.5f;

	//the spells each unstable spellbook has stolen, kept per item and saved with it through ForkHooks
	private static final WeakHashMap<Item, ArrayList<Class<?>>> STOLEN = new WeakHashMap<>();
	private static final String KEY = "fork_stolen_spells";

	public static ArrayList<Class<?>> stolen( Item book ){
		ArrayList<Class<?>> s = STOLEN.get(book);
		return s == null ? new ArrayList<>() : s;
	}

	public static float chance( Item book ){
		return Math.min(MAX_CHANCE, CHANCE_PER_BOOK * stolen(book).size());
	}

	//the worn, uncursed unstable spellbook, or null
	public static UnstableSpellbook spellbook( Hero hero ){
		for (Item i : new Item[]{ hero.belongings.artifact(), hero.belongings.misc() }){
			if (i instanceof UnstableSpellbook && !i.cursed) return (UnstableSpellbook) i;
		}
		return null;
	}

	//SpellBook.actions: a book can be fed to a worn unstable spellbook that hasn't stolen its kind yet
	public static boolean canFeed( Hero hero, SpellBook book ){
		UnstableSpellbook s = spellbook(hero);
		return s != null && !stolen(s).contains(book.getClass());
	}

	public static boolean feed( Hero hero, SpellBook book ){
		UnstableSpellbook s = spellbook(hero);
		if (s == null || stolen(s).contains(book.getClass())) return false;
		ArrayList<Class<?>> spells = STOLEN.get(s);
		if (spells == null) STOLEN.put(s, spells = new ArrayList<>());
		spells.add(book.getClass());
		book.detach(hero.belongings.backpack);
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).read();
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		GLog.p(Messages.get(BorrowedSpells.class, "fed", book.name(), Math.round(chance(s) * 100)));
		hero.spendAndNext(Actor.TICK);
		Item.updateQuickslot();
		return true;
	}

	//UnstableSpellbook.doReadEffect, after its charge is spent: sometimes it casts a stolen spell instead of a scroll.
	//True if it did
	public static boolean castStolen( UnstableSpellbook s, Hero hero ){
		ArrayList<Class<?>> spells = stolen(s);
		if (spells.isEmpty() || Random.Float() >= chance(s)) return false;
		SpellBook spell = (SpellBook) Reflection.newInstance(Random.element(spells));
		if (spell == null) return false;
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).read();
		Sample.INSTANCE.play(Assets.Sounds.READ);
		GLog.i(Messages.get(BorrowedSpells.class, "cast", spell.name()));
		spell.read(hero);
		Buff.prolong(hero, SpellBook.Rest.class, REST);
		hero.spendAndNext(Actor.TICK);
		return true;
	}

	//the line at the end of the unstable spellbook's description
	public static String desc( Item s ){
		ArrayList<Class<?>> spells = stolen(s);
		if (spells.isEmpty()) return "\n\n" + Messages.get(BorrowedSpells.class, "desc_none");
		StringBuilder names = new StringBuilder();
		for (Class<?> c : spells){
			if (names.length() > 0) names.append(", ");
			names.append(Messages.get(c, "name"));
		}
		return "\n\n" + Messages.get(BorrowedSpells.class, "desc_stolen", names.toString(), Math.round(chance(s) * 100));
	}

	public static void store( Item item, Bundle bundle ){
		ArrayList<Class<?>> s = STOLEN.get(item);
		if (s != null && !s.isEmpty()) bundle.put(KEY, s.toArray(new Class[0]));
	}

	public static void restore( Item item, Bundle bundle ){
		if (!bundle.contains(KEY)) return;
		ArrayList<Class<?>> s = new ArrayList<>();
		for (Class<?> c : bundle.getClassArray(KEY)){
			if (c != null && SpellBook.class.isAssignableFrom(c) && !s.contains(c)) s.add(c);
		}
		if (!s.isEmpty()) STOLEN.put(item, s);
	}
}
