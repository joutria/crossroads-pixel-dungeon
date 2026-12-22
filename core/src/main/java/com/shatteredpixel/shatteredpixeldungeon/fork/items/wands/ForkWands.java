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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.watabou.utils.Random;

import java.util.HashMap;

/**
 * Glue between the restored wands and SPD systems that keep per-wand tables.
 */
public class ForkWands {

	/**
	 * Hook from ElementalBlast's static setup: cone visuals and damage for the restored wands.
	 */
	public static void registerElementalBlast( HashMap<Class<? extends Wand>, Integer> effectTypes,
	                                           HashMap<Class<? extends Wand>, Float> damageFactors ){
		effectTypes.put(WandOfBlink.class,          MagicMissile.PURPLE_CONE);
		effectTypes.put(WandOfFlock.class,          MagicMissile.MAGIC_MISS_CONE);
		effectTypes.put(WandOfTeleportation.class,  MagicMissile.WARD_CONE);
		effectTypes.put(WandOfAvalanche.class,      MagicMissile.EARTH_CONE);

		effectTypes.put(WandOfStars.class, MagicMissile.RAINBOW_CONE);
		effectTypes.put(WandOfConjuration.class, MagicMissile.WARD_CONE);
		effectTypes.put(WandOfReflection.class, MagicMissile.PURPLE_CONE);
		effectTypes.put(WandOfCrystal.class, MagicMissile.MAGIC_MISS_CONE);
		effectTypes.put(WandOfStench.class, MagicMissile.POISON_CONE);

		//from Cursed PD
		effectTypes.put(CursedWands.WandOfAcid.class, MagicMissile.CORROSION_CONE);
		effectTypes.put(CursedWands.WandOfLifeDrain.class, MagicMissile.BLOOD_CONE);
		effectTypes.put(CursedWands.WandOfBonds.class, MagicMissile.BLOOD_CONE);
		effectTypes.put(CursedWands.WandOfVoltage.class, MagicMissile.SPARK_CONE);
		effectTypes.put(CursedWands.WandOfThornvine.class, MagicMissile.FOLIAGE_CONE);
		effectTypes.put(CursedWands.WandOfChaos.class, MagicMissile.RAINBOW_CONE);
		damageFactors.put(CursedWands.WandOfAcid.class, 0.8f);
		damageFactors.put(CursedWands.WandOfLifeDrain.class, 0.8f);
		damageFactors.put(CursedWands.WandOfBonds.class, 0.67f);
		damageFactors.put(CursedWands.WandOfVoltage.class, 1f);
		damageFactors.put(CursedWands.WandOfThornvine.class, 0.5f);
		damageFactors.put(CursedWands.WandOfChaos.class, 1f);

		damageFactors.put(WandOfStars.class, 1f);
		damageFactors.put(WandOfConjuration.class, 0.5f);
		damageFactors.put(WandOfReflection.class, 0.8f);
		damageFactors.put(WandOfCrystal.class, 1f);
		damageFactors.put(WandOfStench.class, 0.5f);
		damageFactors.put(WandOfBlink.class,         0.5f);
		damageFactors.put(WandOfFlock.class,         0f);
		damageFactors.put(WandOfTeleportation.class, 0f);
		damageFactors.put(WandOfAvalanche.class,     0.67f);
	}

	/**
	 * Hook from ElementalBlast: extra effect on each char in the blast, for the restored wands.
	 */
	public static void elementalBlastOnChar( Class<? extends Wand> wandCls, Char ch, float effectMulti ){
		if (ch == null || ch == Dungeon.hero || !ch.isAlive() || ch.alignment == Char.Alignment.ALLY) return;

		if (wandCls == WandOfTeleportation.class){
			WandOfTeleportation.sendAway(ch, Math.round(2*effectMulti));
		} else if (wandCls == WandOfAvalanche.class){
			CellEmitter.get( ch.pos ).start( Speck.factory( Speck.ROCK ), 0.07f, 3 );
			Paralysis.prolong(ch, Paralysis.class, 2f*effectMulti);
		} else if (wandCls == WandOfReflection.class){
			Buff.prolong(ch, Vulnerable.class, 5f*effectMulti);
		} else if (wandCls == WandOfStench.class){
			Buff.prolong(ch, Cripple.class, 5f*effectMulti);
		} else if (wandCls == CursedWands.WandOfAcid.class){
			CursedWands.AcidPool.pour(ch.pos, 1 + Dungeon.scalingDepth()/5);
		} else if (wandCls == CursedWands.WandOfVoltage.class){
			Buff.prolong(ch, CursedWands.Charged.class, CursedWands.Charged.DURATION*effectMulti);
		} else if (wandCls == CursedWands.WandOfThornvine.class){
			Buff.prolong(ch, Cripple.class, 5f*effectMulti);
		} else if (wandCls == WandOfConjuration.class){
			if (Random.Float() < 0.34f*effectMulti) WandOfConjuration.conjure(ch.pos, 2);
		} else if (wandCls == WandOfFlock.class){
			if (Random.Float() < 0.5f*effectMulti){
				WandOfFlock.spawnSheep(ch.pos, 2, 6);
			}
		}
	}
}
