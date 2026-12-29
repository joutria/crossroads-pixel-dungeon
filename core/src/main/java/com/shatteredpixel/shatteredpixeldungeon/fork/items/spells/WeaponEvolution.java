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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.spells;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.InventorySpell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** From ARranged Pixel Dungeon: turns a melee weapon into one of the next tier, keeping everything put into it. */
public class WeaponEvolution extends InventorySpell {

	{
		image = ForkItemSprites.FORK_EVOLUTION;
	}

	@Override
	protected boolean usableOnItem( Item item ){
		return canEvolve(item);
	}

	public static boolean canEvolve( Item item ){
		if (!(item instanceof MeleeWeapon) || item instanceof MagesStaff || item instanceof SummonStaff || item instanceof Uniques.Unique) return false;
		int tier = ((MeleeWeapon) item).tier;
		return tier >= 1 && tier < 5 && item.isIdentified();
	}

	public static MeleeWeapon evolve( MeleeWeapon from ){
		Generator.Category next = Generator.wepTiers[from.tier];
		MeleeWeapon to;
		int tries = 0;
		do {
			to = (MeleeWeapon) Generator.randomUsingDefaults(next);
		} while (to instanceof SummonStaff && tries++ < 50);
		to.level(0);
		to.quantity(1);
		int lvl = from.trueLevel();
		if (lvl > 0) to.upgrade(lvl); else to.degrade(-lvl);
		to.enchantment = from.enchantment;
		to.curseInfusionBonus = from.curseInfusionBonus;
		to.masteryPotionBonus = from.masteryPotionBonus;
		to.levelKnown = from.levelKnown;
		to.cursedKnown = from.cursedKnown;
		to.cursed = from.cursed;
		to.augment = from.augment;
		to.enchantHardened = from.enchantHardened;
		ForkHooks.transmuted(from, to);
		return to;
	}

	@Override
	protected void onItemSelected( Item item ){
		MeleeWeapon from = (MeleeWeapon) item, to = evolve(from);
		Hero hero = Dungeon.hero;
		int slot = Dungeon.quickslot.getSlot(item);
		if (item.isEquipped(hero)){
			item.cursed = false; //so that it can be taken off; the new one keeps the curse
			if (hero.belongings.secondWep() == item){
				((EquipableItem) item).doUnequip(hero, false);
				((KindOfWeapon) to).equipSecondary(hero);
			} else {
				((EquipableItem) item).doUnequip(hero, false);
				to.doEquip(hero);
			}
			hero.spend(-hero.cooldown()); //cancel equip/unequip time
		} else {
			item.detach(hero.belongings.backpack);
			if (!to.collect()) Dungeon.level.drop(to, hero.pos);
		}
		if (slot != -1 && to.defaultAction() != null && hero.belongings.contains(to)) Dungeon.quickslot.setSlot(slot, to);
		GLog.p(Messages.get(this, "evolved", from.name(), to.name()));
		Transmuting.show(hero, from, to);
		hero.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
	}

	@Override
	public int value(){
		return 80 * quantity;
	}

	@Override
	public int energyVal(){
		return 10 * quantity;
	}
}
