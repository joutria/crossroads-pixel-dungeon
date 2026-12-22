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

package com.shatteredpixel.shatteredpixeldungeon.fork.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * The Champion's regular attacks also strike with her secondary weapon, for half its damage.
 * She turns it on and off from the menu of either weapon.
 */
public class DualStrike {

	public static final String AC_ON = "DUAL_ON";
	public static final String AC_OFF = "DUAL_OFF";

	public static final float POWER = 0.5f;

	//true while the secondary weapon lands its blow
	private static boolean striking = false;

	//the player's choice, saved with the hero. On unless this buff is present
	public static class Disabled extends Buff {
		{
			revivePersists = true;
		}
	}

	//a secondary weapon slower than the primary one keeps its own pace
	public static class Recovering extends FlavourBuff {}

	//two weapons in hand, whether or not the double strike is turned on
	private static boolean available( Hero hero ){
		return ForkSettings.on(ForkSettings.Feature.DUAL_STRIKE)
				&& hero != null && hero.subClass == HeroSubClass.CHAMPION
				&& hero.belongings.weapon() != null && hero.belongings.secondWep() != null;
	}

	public static boolean active( Hero hero ){
		return available(hero) && hero.buff(Disabled.class) == null;
	}

	//Hero.onAttackComplete: after the primary weapon's blow, returns whether this one hit
	public static boolean strike( Hero hero, Char enemy ){
		if (!active(hero) || RingOfForce.fightingUnarmed(hero) || hero.buff(Recovering.class) != null) return false;
		//the first blow may have ended the fight, turned the enemy into an ally or thrown it out of reach
		if (!hero.isAlive() || !enemy.isAlive() || enemy.alignment == Char.Alignment.ALLY) return false;
		KindOfWeapon second = hero.belongings.secondWep();
		if (!second.canReach(hero, enemy.pos) || abilityReady(hero, second)) return false;

		KindOfWeapon before = hero.belongings.abilityWeapon;
		hero.belongings.abilityWeapon = second;
		striking = true;
		try {
			//slightly short, so that a weapon of the same speed is ready for the next attack
			Buff.affect(hero, Recovering.class, Math.max(0, second.delayFactor(hero) - 0.01f));
			return hero.attack(enemy, POWER, 0, 1f);
		} finally {
			striking = false;
			hero.belongings.abilityWeapon = before;
		}
	}

	//these abilities empower the next blow, which is not wasted on one that deals half damage
	private static boolean abilityReady( Hero hero, KindOfWeapon wep ){
		return (wep instanceof Flail && hero.buff(Flail.SpinAbilityTracker.class) != null)
				|| (wep instanceof Crossbow && hero.buff(Crossbow.ChargedShot.class) != null);
	}

	//Hero.damageRoll: one-hit damage bonuses are kept for the primary weapon
	public static boolean striking(){
		return striking;
	}

	//Weapon.Enchantment.genericProcChanceMultiplier: enchantments are halved like the damage
	public static float procMulti( Char attacker ){
		return striking && attacker == Dungeon.hero ? POWER : 1f;
	}

	public static void actions( Hero hero, Item item, ArrayList<String> actions ){
		if (available(hero) && item.isEquipped(hero)) actions.add(active(hero) ? AC_OFF : AC_ON);
	}

	public static void execute( Hero hero, String action ){
		if (action.equals(AC_OFF)){
			Buff.affect(hero, Disabled.class);
			GLog.i(Messages.get(DualStrike.class, "off"));
		} else if (action.equals(AC_ON)){
			Buff.detach(hero, Disabled.class);
			GLog.i(Messages.get(DualStrike.class, "on"));
		}
	}

	public static String info( Item item ){
		Hero hero = Dungeon.hero;
		if (!available(hero) || !item.isEquipped(hero)) return "";
		return "\n\n" + Messages.get(DualStrike.class, !active(hero) ? "info_off"
				: item == hero.belongings.secondWep() ? "info_second" : "info_first");
	}

	//HeroSubClass descriptions
	public static String subclassInfo( HeroSubClass sub ){
		return sub == HeroSubClass.CHAMPION && ForkSettings.on(ForkSettings.Feature.DUAL_STRIKE)
				? Messages.get(DualStrike.class, "subclass") : "";
	}

	//the damage row of the hero's details
	public static String damage( Hero hero ){
		if (!active(hero) || RingOfForce.fightingUnarmed(hero)) return "";
		KindOfWeapon w = hero.belongings.secondWep();
		return " + " + Math.round(w.min() * POWER) + "-" + Math.round(w.max() * POWER);
	}
}
