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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.HashSet;

/**
 * Hidden buff that carries the innate traits of the borrowed classes:
 * Sorceress resists poison and caustic gases, the Lich is immune to them,
 * and the Scout gets a running start after moving.
 */
public class ClassTrait extends Buff {

	{
		revivePersists = true;
	}

	private int lastPos = -1;

	private Hero hero(){
		return target instanceof Hero ? (Hero) target : null;
	}

	@Override
	public HashSet<Class> resistances() {
		HashSet<Class> res = super.resistances();
		Hero hero = hero();
		if (hero != null && hero.heroClass == HeroClass.SORCERESS){
			res.add(Poison.class);
			res.add(ToxicGas.class);
			res.add(CorrosiveGas.class);
			res.add(Corrosion.class);
		}
		if (hero != null && hero.heroClass == HeroClass.DOCTOR){
			res.add(ToxicGas.class);
			res.add(CorrosiveGas.class);
			res.add(Corrosion.class);
			res.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas.class);
		}
		return res;
	}

	@Override
	public HashSet<Class> immunities() {
		HashSet<Class> imm = super.immunities();
		Hero hero = hero();
		if (hero != null && hero.subClass == HeroSubClass.LICH){
			imm.add(Poison.class);
			imm.add(ToxicGas.class);
		}
		if (hero != null && hero.subClass == HeroSubClass.PLAGUE_DOCTOR){
			imm.addAll(new com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity().immunities());
		}
		return imm;
	}

	@Override
	public boolean act() {
		Hero hero = hero();
		if (hero != null && hero.subClass == HeroSubClass.SCOUT){
			if (lastPos != -1 && lastPos != hero.pos){
				Buff.prolong(hero, Stride.class, 2f);
			}
			lastPos = hero.pos;
		}
		if (hero != null) ForkClasses.natureTouch(hero);
		spend(TICK);
		return true;
	}

	private static final String LAST_POS = "last_pos";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(LAST_POS, lastPos);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		lastPos = bundle.getInt(LAST_POS);
	}

	//scout: the next bow shot after moving is stronger and more precise
	public static class Stride extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.MOMENTUM;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight(0.4f, 1f, 0.4f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (2f - visualcooldown()) / 2f);
		}
	}
}
