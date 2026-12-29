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

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyOrders;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.Captive;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

/**
 * A status line at the top of a creature's description: what it is doing right now
 * (asleep, wandering, hunting you, aiming, charging a beam, recharging, fleeing...).
 * Hook: Mob.info.
 */
public class MobStatus {

	public static String line( Mob m ){
		try {
			String s = status(m);
			return s == null ? "" : "_" + Messages.get(MobStatus.class, "label") + ":_ " + s + "\n\n";
		} catch (Exception e){
			return "";
		}
	}

	private static String t( String key, Object... args ){
		return Messages.get(MobStatus.class, key, args);
	}

	private static String status( Mob m ){
		if (m.buff(Captive.Shackles.class) != null) return t("captive");

		//conditions that override whatever it planned
		if (m.buff(Frost.class) != null) return t("frozen");
		if (m.buff(Paralysis.class) != null || m.paralysed > 0) return t("paralysed");
		if (m.buff(MagicalSleep.class) != null) return t("magic_sleep");
		if (m.buff(Amok.class) != null) return t("amok");
		if (m.buff(Charm.class) != null && m.alignment == Char.Alignment.ENEMY) return t("charmed");
		if (m.buff(Terror.class) != null || m.buff(Dread.class) != null) return t("terrified");

		if (m.alignment == Char.Alignment.ALLY){
			String s = t("ally", AllyOrders.orderName(m), AllyOrders.stanceName(AllyOrders.stanceOf(m)));
			return s + extras(m);
		}
		if (m instanceof NPC && m.alignment == Char.Alignment.NEUTRAL) return null; //shopkeepers and quest givers

		String special = special(m);
		if (special != null) return special + extras(m);

		if (m.state == m.SLEEPING) return t("sleeping");
		if (m.state == m.WANDERING) return t("wandering");
		if (m.state == m.INVESTIGATING) return t("investigating");
		if (m.state == m.PASSIVE) return t("passive");
		if (m.state == m.FLEEING) return t("fleeing");
		if (m.state == m.HUNTING){
			Char e = m.forkEnemy();
			String suffix = e == Dungeon.hero ? "_you" : "";
			String who = e == null ? t("someone") : e.name();
			if (e != null && Dungeon.level.adjacent(m.pos, e.pos)) return t("attacking" + suffix, who) + extras(m);
			if (e != null && m.canAttackFrom(e)) return t("aiming" + suffix, who) + extras(m);
			return t("hunting" + suffix, who) + extras(m);
		}
		return null;
	}

	//things a few creatures prepare, wait on or carry
	private static String special( Mob m ){
		if (m instanceof Necromancer && ((Necromancer) m).summoning) return t("summoning");
		if (m instanceof Thief && ((Thief) m).item != null && m.state == m.FLEEING) return t("thief_fleeing", ((Thief) m).item.name());
		if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye && ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye) m).beamCharged){
			return t("charging_beam");
		}
		return null;
	}

	//cooldowns we can read from the creature's saved data
	private static String extras( Mob m ){
		StringBuilder s = new StringBuilder();
		if (m.buff(Roots.class) != null || m.rooted) s.append(" ").append(t("rooted"));
		if (m.buff(Blindness.class) != null) s.append(" ").append(t("blind"));
		if (m.buff(Vertigo.class) != null) s.append(" ").append(t("dizzy"));
		Bundle b = new Bundle();
		m.storeInBundle(b);
		cooldown(s, b, "beamCooldown", "cd_beam");
		cooldown(s, b, "web_cooldown", "cd_web");
		cooldown(s, b, "vent_cooldown", "cd_vent");
		cooldown(s, b, "blink_cd", "cd_blink");
		cooldown(s, b, "self_cooldown", "cd_teleport");
		if (b.contains("teleporting") && b.getBoolean("teleporting")) s.append(" ").append(t("teleporting"));
		return s.toString();
	}

	private static void cooldown( StringBuilder s, Bundle b, String key, String msg ){
		if (b.contains(key)){
			int cd = b.getInt(key);
			if (cd > 0) s.append(" ").append(t(msg, cd));
		}
	}
}
