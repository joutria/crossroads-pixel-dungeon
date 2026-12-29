package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;

/**
 * With no level cap, the hero can far outgrow the enemies of a floor. Enemies you no longer
 * get experience from (hero level past their maxLvl) grow tougher: +5% health, damage,
 * accuracy, evasion and armour for every level past theirs after the first two, up to +60%.
 * It does not add to the region's own strength (RegionStrength): the larger of the two counts.
 * Hooked into AscensionChallenge.statModifier, which SPD applies to all of those stats.
 */
public class ForkOverlevel {

	public static final float PER_LEVEL = 0.05f;
	public static final float MAX_BONUS = 0.6f;
	private static final int GRACE = 2;

	//what AscensionChallenge.statModifier uses
	public static float withRegion( Char ch ){
		return Math.max(mult(ch), RegionStrength.mult(ch));
	}

	public static float mult( Char ch ){
		if (!(ch instanceof Mob) || Dungeon.hero == null) return 1f;
		if (!ForkSettings.on(ForkSettings.Feature.OVERLEVEL_MOBS)) return 1f;
		Mob m = (Mob) ch;
		if (m.alignment != Char.Alignment.ENEMY
				|| Char.hasProp(m, Char.Property.BOSS) || Char.hasProp(m, Char.Property.MINIBOSS)) return 1f;
		int over = Dungeon.hero.lvl - m.maxLvl - GRACE;
		if (over <= 0) return 1f;
		return 1f + Math.min(MAX_BONUS, PER_LEVEL * over);
	}
}
