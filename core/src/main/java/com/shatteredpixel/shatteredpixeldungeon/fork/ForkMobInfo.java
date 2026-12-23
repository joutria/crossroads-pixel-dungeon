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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.MobTraits;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ElementWeakness;

/**
 * Collects the fork's extra lines for an enemy's description.
 */
public class ForkMobInfo {

	public static String notes( Mob mob ){
		StringBuilder sb = new StringBuilder();
		if (ForkSettings.on(ForkSettings.Feature.HAZARD_AI) || ForkSettings.on(ForkSettings.Feature.SMART_FLEEING)) {
			append(sb, MobTraits.descriptionNote(mob));
		}
		for (String note : ElementWeakness.notes(mob)){
			append(sb, note);
		}
		append(sb, com.shatteredpixel.shatteredpixeldungeon.fork.living.LootBearer.note(mob));
		float over = com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkOverlevel.mult(mob);
		float region = com.shatteredpixel.shatteredpixeldungeon.fork.regions.RegionStrength.mult(mob);
		if (region > 1f && region >= over){
			append(sb, Messages.get(com.shatteredpixel.shatteredpixeldungeon.fork.regions.RegionStrength.class,
					"note", Math.round((region - 1f) * 100)));
		} else if (over > 1f){
			append(sb, Messages.get(com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkOverlevel.class,
					"note", Math.round((over - 1f) * 100)));
		}
		float abyss = com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss.mult(mob);
		if (abyss > 1f){
			append(sb, Messages.get(com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss.class,
					"note", Math.round((abyss - 1f) * 100)));
		}
		return sb.toString();
	}

	private static void append( StringBuilder sb, String line ){
		if (line != null && !line.isEmpty()){
			sb.append("\n\n").append(line);
		}
	}
}
