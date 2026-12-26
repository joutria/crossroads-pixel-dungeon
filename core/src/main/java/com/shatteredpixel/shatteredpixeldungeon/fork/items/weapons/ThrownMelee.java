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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Leap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;

/**
 * Melee weapons can be thrown for real damage (idea from Renewed Pixel Dungeon).
 * A thrown weapon attacks like the weapon itself, with its enchantment, but weaker, and lands on the floor.
 */
public class ThrownMelee {

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.THROWN_MELEE);
	}

	//light weapons and polearms fly well, heavy ones don't
	public static float factor( MeleeWeapon wep ){
		if (wep instanceof com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.Tomahawk) return 1f;
		if (wep.RCH > 1)    return 0.9f;
		if (wep.tier <= 2)  return 0.8f;
		if (wep.DLY > 1f)   return 0.5f;
		return 0.65f;
	}

	/** Hook from MeleeWeapon.onThrow: true if the weapon struck someone (it still has to land). */
	public static void strike( MeleeWeapon wep, Hero hero, int cell ){
		if (!on() || hero == null || wep instanceof MagesStaff) return;
		Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == hero || enemy.alignment == Char.Alignment.ALLY
				|| (enemy instanceof NPC && enemy.alignment != Char.Alignment.ENEMY)) return;
		//same path as the Duelist's weapon abilities: the hero attacks with this weapon just once
		KindOfWeapon before = hero.belongings.abilityWeapon;
		hero.belongings.abilityWeapon = wep;
		float acc = wep.STRReq() > hero.STR() ? 0.8f : 1f;
		if (hero.attack(enemy, factor(wep), 0, acc)){
			Sample.INSTANCE.play(Assets.Sounds.HIT);
		}
		hero.belongings.abilityWeapon = before;
		Invisibility.dispel();
	}

	/** One line for the weapon's description. */
	public static String info( Item item ){
		if (!on() || !(item instanceof MeleeWeapon) || item instanceof MagesStaff) return "";
		if (Leap.works(Dungeon.hero, item)) return ""; //it doesn't stay on the floor, and tells it itself
		MeleeWeapon w = (MeleeWeapon) item;
		return "\n\n" + Messages.get(ThrownMelee.class, "info", damage(w, false), damage(w, true));
	}

	//the least or the most that it deals, as far as the player knows
	public static int damage( MeleeWeapon w, boolean most ){
		int lvl = w.levelKnown ? w.buffedLvl() : 0;
		return Math.round(w.augment.damageFactor(most ? w.max(lvl) : w.min(lvl)) * factor(w));
	}
}
