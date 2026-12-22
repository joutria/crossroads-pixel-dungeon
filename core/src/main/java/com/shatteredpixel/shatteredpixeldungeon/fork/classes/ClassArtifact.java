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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * Shared base for the starting artifacts of the borrowed classes (flask, gourd, grimoire).
 * Like the Cleric's Holy Tome: charges over time while equipped, levels up from use, never random loot.
 */
public abstract class ClassArtifact extends Artifact {

	{
		levelCap = 10;
		unique = true;
		bones = false;
	}

	public ClassArtifact(){
		super();
		chargeCap = capFor(0);
		charge = chargeCap;
	}

	//how many charges the item holds at a level
	protected abstract int capFor( int lvl );

	//turns for one charge at a level, before ring of energy and talents
	protected abstract float turnsPerCharge( int lvl );

	//uses needed to reach the next level
	protected int usesToLevel(){
		return 2 + level()/2;
	}

	public int expNeeded(){
		return usesToLevel();
	}

	protected float rechargeBonus( Hero hero ){
		return 1f;
	}

	@Override
	public Item level( int value ) {
		super.level(value);
		chargeCap = capFor(value);
		charge = Math.min(charge, chargeCap);
		return this;
	}

	@Override
	public Item upgrade() {
		super.upgrade();
		chargeCap = capFor(level());
		return this;
	}

	protected boolean canUse( Hero hero ){
		if (!isEquipped(hero)){
			GLog.i( Messages.get(Artifact.class, "need_to_equip") );
			return false;
		}
		if (cursed){
			GLog.i( Messages.get(ClassArtifact.class, "cursed") );
			return false;
		}
		if (hero.buff(MagicImmune.class) != null) return false;
		if (charge <= 0){
			GLog.i( Messages.get(ClassArtifact.class, "no_charge") );
			return false;
		}
		return true;
	}

	public void spendCharge( int amount ){
		charge = Math.max(0, charge - amount);
		exp += amount;
		if (exp >= usesToLevel() && level() < levelCap){
			exp -= usesToLevel();
			upgrade();
			GLog.p( Messages.get(ClassArtifact.class, "levelup", name()) );
		}
		updateQuickslot();
	}

	public void directCharge( float amount ){
		if (charge >= chargeCap) return;
		partialCharge += amount;
		while (partialCharge >= 1f && charge < chargeCap){
			charge++;
			partialCharge--;
		}
		if (charge >= chargeCap) partialCharge = 0;
		updateQuickslot();
	}

	@Override
	public void charge( Hero target, float amount ) {
		if (cursed || target.buff(MagicImmune.class) != null) return;
		directCharge( amount / Math.max(1f, turnsPerCharge(level()) / 10f) );
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (isEquipped(com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero) && !cursed){
			desc += "\n\n" + Messages.get(ClassArtifact.class, "charges", charge, chargeCap);
		}
		return desc;
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Recharge();
	}

	public class Recharge extends ArtifactBuff {
		@Override
		public boolean act() {
			if (charge < chargeCap && !cursed && target.buff(MagicImmune.class) == null && Regeneration.regenOn()){
				float gain = 1f / turnsPerCharge(level());
				gain *= rechargeSpeedMultiplier(target);
				if (target instanceof Hero) gain *= rechargeBonus((Hero) target);
				partialCharge += gain;
				while (partialCharge >= 1f){
					charge++;
					partialCharge--;
					if (charge >= chargeCap){
						charge = chargeCap;
						partialCharge = 0;
					}
				}
				updateQuickslot();
			} else if (charge >= chargeCap) {
				partialCharge = 0;
			}
			spend( TICK );
			return true;
		}
	}
}
