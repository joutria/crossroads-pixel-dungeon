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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The abilities the hero has learnt this run. Its icon sits with the other buffs; tapping it opens WndSkills
 * (ForkUi.buffWindow). It lasts the whole run, through death and resurrection, and is saved with the hero.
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
		boolean loading = Belongings.bundleRestoring;
		Skills s = Buff.affect(hero, Skills.class);
		Skill same = null;
		for (Skill k : s.known) if (k.getClass() == skill.getClass()) same = k;
		if (same != null){
			if (same != skill && Dungeon.quickslot.contains(skill)){
				Dungeon.quickslot.setSlot(Dungeon.quickslot.getSlot(skill), same);
			}
			return;
		}
		s.known.add(skill);
		if (loading) return;
		if (!Dungeon.quickslot.contains(skill)){
			for (int i = 0; i < QuickSlotButton.lastVisible; i++){
				if (Dungeon.quickslot.getItem(i) == null){
					Dungeon.quickslot.setSlot(i, skill);
					break;
				}
			}
		}
		Item.updateQuickslot();
		GLog.p(Messages.get(Skills.class, "learned", Messages.titleCase(skill.name())));
	}

	@Override
	public boolean act(){
		for (Skill k : known) k.tick();
		spend(TICK);
		return true;
	}

	@Override
	public int icon(){
		return BuffIndicator.MANY_POWER;
	}

	@Override
	public void tintIcon( Image icon ){
		icon.hardlight(0xFFDD55);
	}

	@Override
	public String desc(){
		StringBuilder list = new StringBuilder();
		for (Skill k : known){
			list.append("\n_").append(Messages.titleCase(k.name())).append("_");
			if (k.rest() > 0) list.append(": ").append(Messages.get(Skills.class, "resting", k.rest()));
		}
		return Messages.get(this, "desc", list.toString());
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
