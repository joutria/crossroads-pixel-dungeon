package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.MobTraits;

/**
 * Clever enemies hold back gas, fire, lightning and barrels that would also catch their own side.
 * Beasts and dull enemies still blunder.
 */
public class FriendlyFire {

	//effect: what would hurt them, null if everybody is hurt by it
	public static boolean holdsBack( Mob caster, int cell, int radius, Class<?> effect ){
		if (!ForkSettings.on(ForkSettings.Feature.FRIENDLY_FIRE)) return false;
		if (caster.alignment != Char.Alignment.ENEMY || !MobTraits.adapts(caster)) return false;
		for (Mob m : Dungeon.level.mobs){
			if (m == caster || m.alignment != Char.Alignment.ENEMY || !m.isAlive()) continue;
			if (Dungeon.level.distance(m.pos, cell) > radius) continue;
			if (Char.hasProp(m, Char.Property.OBJECT) || effect != null && m.isImmune(effect)) continue;
			return true;
		}
		return false;
	}
}
