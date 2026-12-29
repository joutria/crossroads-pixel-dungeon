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

import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The abilities the hero has learnt this run. They have their own button on the edge of the screen (SkillsIndicator),
 * which opens WndSkills, so this buff shows no icon. It lasts the whole run, through death and resurrection, and is saved with the hero.
 * Abilities are per run: like any other knowledge they are not heirlooms and don't go to the next hero.
 */
public class Skills extends Buff {

	private final ArrayList<Skill> known = new ArrayList<>();

	{
		type = buffType.NEUTRAL;
		announced = false;
		revivePersists = true;
	}

	public List<Skill> known(){
		return Collections.unmodifiableList(known);
	}

	public static List<Skill> of( Char ch ){
		Skills s = ch == null ? null : ch.buff(Skills.class);
		return s == null ? Collections.<Skill>emptyList() : s.known();
	}

	public static <T extends Skill> T get( Char ch, Class<T> cls ){
		for (Skill s : of(ch)) if (cls.isInstance(s)) return cls.cast(s);
		return null;
	}

	//Belongings.contains: what the hero knows counts as theirs, so quickslots and the item windows work with it
	public static boolean knows( Char ch, Item item ){
		return item instanceof Skill && of(ch).contains(item);
	}

	/** Teaches it, once. While a save loads (an old one, with it in the backpack) it is only moved, quietly. */
	public static void learn( Hero hero, Skill skill ){
		teach(hero, skill, Belongings.bundleRestoring);
	}

	private static void teach( Hero hero, Skill skill, boolean loading ){
		Skills s = Buff.affect(hero, Skills.class);
		Skill same = null;
		for (Skill k : s.known) if (k.same(skill)) same = k;
		if (same != null){
			if (same == skill) return;
			same.absorb(skill);
			if (Dungeon.quickslot.contains(skill)){
				Dungeon.quickslot.setSlot(Dungeon.quickslot.getSlot(skill), same);
			}
			return;
		}
		s.known.add(skill);
		if (loading) return;
		boolean slotted = toFreeSlot(skill);
		ForkFx.learnt(hero.sprite);
		GLog.p(Messages.get(Skills.class, skill.kind() == Skill.Kind.PASSIVE ? "learned_passive" : "learned", Messages.titleCase(skill.name())));
		//with every quickslot taken it gets no button, and is easy to miss
		if (!slotted && skill.kind() != Skill.Kind.PASSIVE && skill.wantsSlot()) GLog.i(Messages.get(Skills.class, "no_slot"));
	}

	//the first empty quickslot, for what has a button. Whether it has one now
	public static boolean toFreeSlot( Skill skill ){
		boolean slotted = Dungeon.quickslot.contains(skill);
		if (skill.kind() != Skill.Kind.PASSIVE && skill.wantsSlot() && !slotted){
			for (int i = 0; i < QuickSlotButton.lastVisible; i++){
				if (Dungeon.quickslot.getItem(i) == null){
					Dungeon.quickslot.setSlot(i, skill);
					slotted = true;
					break;
				}
			}
		}
		Item.updateQuickslot();
		return slotted;
	}

	public static void forget( Hero hero, Class<? extends Skill> cls ){
		Skills s = hero.buff(Skills.class);
		Skill skill = get(hero, cls);
		if (skill == null) return;
		s.known.remove(skill);
		Dungeon.quickslot.clearItem(skill);
		Item.updateQuickslot();
	}

	//ForkHooks.heroLoaded: abilities that were items inside another bag of an old save, such as the token pouch
	public static void adopt( Hero hero ){
		for (Bag bag : hero.belongings.getBags()){
			for (Item i : bag.items.toArray(new Item[0])){
				if (!(i instanceof Skill)) continue;
				bag.items.remove(i);
				teach(hero, (Skill) i, true);
			}
		}
		//one that has no button any more would be a dead quickslot
		for (Skill k : of(hero)){
			if (k.kind() == Skill.Kind.PASSIVE) Dungeon.quickslot.clearItem(k);
		}
	}

	@Override
	public boolean act(){
		if (target instanceof Hero && target.isAlive()){
			for (Skill k : known.toArray(new Skill[0])) k.tick((Hero) target);
		}
		spend(TICK);
		return true;
	}

	private static final String KNOWN = "known", SLOTS = "slots";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(KNOWN, known);
		int[] slots = new int[known.size()];
		for (int i = 0; i < slots.length; i++) slots[i] = Dungeon.quickslot.getSlot(known.get(i));
		bundle.put(SLOTS, slots);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		known.clear();
		for (Bundlable b : bundle.getCollection(KNOWN)){
			if (b instanceof Skill) known.add((Skill) b);
		}
		//Dungeon.loadGame empties the quickslots before the hero comes back, so these go straight in
		if (bundle.contains(SLOTS)){
			int[] slots = bundle.getIntArray(SLOTS);
			for (int i = 0; i < slots.length && i < known.size(); i++){
				if (slots[i] >= 0) Dungeon.quickslot.setSlot(slots[i], known.get(i));
			}
		}
	}
}
