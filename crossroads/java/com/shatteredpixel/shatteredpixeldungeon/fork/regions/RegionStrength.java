package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.watabou.utils.Bundle;

/**
 * The five extra regions give the hero a full set of upgrades, strength and experience each, but their
 * enemies (and those of every SPD region after them) are made for SPD's depth, so from floor 11 on the hero
 * was twice as strong as planned. This makes common enemies stronger by region, in health, damage, accuracy,
 * evasion and armour. The numbers come from measuring what a fight costs: see docs/fork/BALANCE.md.
 * Hooked into AscensionChallenge.statModifier through ForkOverlevel.
 */
public class RegionStrength {

	//one per region of five floors, as shown on screen: 1-5, 6-10, 11-15...
	private static final float[] BY_REGION = { 1f, 1f, 1.7f, 1.35f, 1.5f, 1.35f, 1.45f, 1.5f, 1.45f, 1.25f };

	//the same for bosses, which get their own numbers: a boss fight is long, so it needs less to weigh more
	private static final float[] BOSS_BY_REGION = { 1f, 1f, 1.35f, 1.25f, 1.3f, 1.4f, 1.4f, 1.3f, 1.5f, 1.1f };

	private static final String SCALED = "fork_region_strength";
	private static final String BOSS_SCALED = "fork_boss_strength"; //bosses came later than the rest

	public static float mult( Char ch ){
		if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY || Dungeon.hero == null) return 1f;
		if (!ForkSettings.on(ForkSettings.Feature.REGION_STRENGTH) || !ForkRegions.on()) return 1f;
		boolean boss = Char.hasProp(ch, Char.Property.BOSS);
		if (!boss && Char.hasProp(ch, Char.Property.MINIBOSS)) return 1f;
		//the boss rush, the workshop and the way back up have numbers of their own
		if (Dungeon.branch == Rush.BRANCH || Dungeon.branch == com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop.BRANCH || Dungeon.branch == com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.BRANCH || Dungeon.hero.buff(AscensionChallenge.class) != null) return 1f;
		int region = (ForkRegions.displayDepth() - 1) / 5;
		region = Math.max(0, Math.min(BY_REGION.length - 1, region));
		if (boss) return BOSS_BY_REGION[region];
		float mult = BY_REGION[region];
		//the new regions' mid-tier enemies are already well above the rest: half the bonus
		Region here = ForkRegions.current();
		if (here != null) for (Class<? extends Mob> mid : here.mids) if (mid.isInstance(ch)) return 1f + (mult - 1f) / 2f;
		return mult;
	}

	//Mob.storeInBundle and restoreFromBundle: health is only raised when an enemy first appears, so those
	//already waiting on saved floors get theirs the first time they are loaded
	public static void store( Bundle bundle ){
		bundle.put(SCALED, true);
		bundle.put(BOSS_SCALED, true);
	}

	public static void restore( Mob mob, Bundle bundle ){
		if (bundle.contains(Char.hasProp(mob, Char.Property.BOSS) ? BOSS_SCALED : SCALED)) return;
		float mult = mult(mob);
		if (mult == 1f || mob.HT <= 0) return;
		float share = mob.HP / (float)mob.HT;
		mob.HT = Math.round(mob.HT * mult);
		if (mob.HP > 0) mob.HP = Math.max(1, Math.round(mob.HT * share));
	}
}
