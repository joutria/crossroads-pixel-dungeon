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

import com.shatteredpixel.shatteredpixeldungeon.fork.AddonLinks;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShaftParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GlowWorm;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

/**
 * Darkest PD's day and night cycle, driven by the game's own turn counter so it needs no saving.
 * One full day is 1600 turns: 900 of day, 500 of night, 200 of midnight.
 * This buff also sets the hero's sight each turn (night, midnight, lantern) and lets
 * Glow Worms crawl out at night.
 */
public class DayNight extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
		actPriority = HERO_PRIO + 1;
	}

	public enum Phase { DAY, NIGHT, MIDNIGHT }

	public static final int DAY_LENGTH = 1600;
	private static final int NIGHT_START = 900;
	private static final int MIDNIGHT_START = 1400;

	private Phase lastPhase = null;

	public static boolean active(){
		return ForkSettings.on(ForkSettings.Feature.DAY_NIGHT);
	}

	public static Phase phase(){
		//a dead sun: always night
		if (com.shatteredpixel.shatteredpixeldungeon.fork.living.BossLegacy.darkSun()) return Phase.NIGHT;
		int t = time();
		if (t >= MIDNIGHT_START) return Phase.MIDNIGHT;
		if (t >= NIGHT_START) return Phase.NIGHT;
		return Phase.DAY;
	}

	//turns into the day; the Timekeeper's Hourglass can move the sky forward (SHIFT, kept with the run)
	public static final String SHIFT = "daynight_shift";

	private static int time(){
		return (int)((Statistics.duration + ForkQuests.get(SHIFT)) % DAY_LENGTH);
	}

	//------------------------------------------------------------------
	// choosing the hour: the Timekeeper's Hourglass spends all its charge to bring dawn or dusk now

	public static final float HUNGER_COST = 150f;

	public static boolean canTurnSky(){
		return active() && !com.shatteredpixel.shatteredpixeldungeon.fork.living.BossLegacy.darkSun();
	}

	//the hourglass's option: dusk by day, dawn by night
	public static String turnSkyLabel(){
		return Messages.get(DayNight.class, phase() == Phase.DAY ? "turn_dusk" : "turn_dawn");
	}

	public static void turnSky( Hero hero ){
		boolean dawn = phase() != Phase.DAY;
		int add = ((dawn ? 0 : NIGHT_START) - time() + DAY_LENGTH) % DAY_LENGTH;
		ForkQuests.set(SHIFT, (ForkQuests.get(SHIFT) + add) % DAY_LENGTH);
		//time passes for the stomach
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger != null) hunger.affectHunger(-HUNGER_COST);
		if (dawn && Dungeon.level != null){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m.alignment != Char.Alignment.ENEMY) continue;
				//whoever slept through the night wakes with the sun
				if (m.state == m.SLEEPING) m.state = m.WANDERING;
				//and the sudden daylight burns the undead it falls on
				if (Char.hasProp(m, Char.Property.UNDEAD) && !Char.hasProp(m, Char.Property.BOSS)
						&& Dungeon.level.heroFOV[m.pos]){
					m.damage(Math.max(1, m.HT / 6), DayNight.class);
					if (m.sprite != null) m.sprite.emitter().burst(ShaftParticle.FACTORY, 4);
				}
			}
		}
		GameScene.flash(dawn ? 0x80FFEEAA : 0x80222266);
		GLog.w(Messages.get(DayNight.class, dawn ? "turned_dawn" : "turned_dusk"));
		if (Dungeon.level != null){
			hero.viewDistance = heroSight(hero);
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	public static boolean isNight(){
		return active() && phase() != Phase.DAY;
	}

	//how far the hero should see right now
	public static int heroSight( Hero hero ){
		if (com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.in()) return com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.sight(hero); //Lantern Night is dark: you see what your light reaches
		int base = Dungeon.level.viewDistance;
		if (hero.buff(Light.class) != null) base = Math.max(Light.DISTANCE, base);
		int sight = base;
		if (active() && !Dungeon.bossLevel()){
			if (phase() == Phase.NIGHT)    sight = Math.min(sight, Math.max(3, base - 2));
			if (phase() == Phase.MIDNIGHT) sight = Math.min(sight, Math.max(2, base - 4));
		}
		if (AddonLinks.lanternLit(hero)) sight = Math.max(sight, Math.max(base, Light.DISTANCE));
		return com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorWeather.sight(sight);
	}

	@Override
	public boolean act() {
		if (target == Dungeon.hero) com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths.offerOwed();
		if (target == Dungeon.hero) com.shatteredpixel.shatteredpixeldungeon.fork.living.Living.tick((Hero) target);
		Phase p = phase();
		if (active() && lastPhase != null && p != lastPhase && target == Dungeon.hero){
			GLog.i( Messages.get(this, "now_" + p.name().toLowerCase()) );
		}
		lastPhase = p;

		if (target instanceof Hero){
			Hero hero = (Hero) target;
			int sight = heroSight(hero);
			if (sight != hero.viewDistance){
				hero.viewDistance = sight;
				Dungeon.observe();
				GameScene.updateFog();
			}
		}

		if (isNight() && ForkSettings.on(ForkSettings.Feature.DARKEST_MOBS)
				&& Dungeon.level instanceof RegularLevel && Dungeon.branch == 0 && !Dungeon.bossLevel()
				&& Dungeon.depth >= 2 && Random.Int(150) == 0){
			int worms = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof GlowWorm) worms++;
			if (worms < 3) GlowWorm.spawnOutOfSight();
		}

		spend(TICK);
		return true;
	}

	@Override
	public int icon() {
		if (!active()) return BuffIndicator.NONE;
		return phase() == Phase.DAY ? BuffIndicator.NONE : BuffIndicator.SHADOWS;
	}

	@Override
	public void tintIcon( Image icon ) {
		if (phase() == Phase.MIDNIGHT) icon.hardlight(0.3f, 0.3f, 0.8f);
		else icon.hardlight(0.6f, 0.6f, 1f);
	}

	@Override
	public String name() {
		return Messages.get(this, "name_" + phase().name().toLowerCase());
	}

	@Override
	public String desc() {
		if (com.shatteredpixel.shatteredpixeldungeon.fork.living.BossLegacy.darkSun()){
			return com.shatteredpixel.shatteredpixeldungeon.fork.living.BossLegacy.desc(com.shatteredpixel.shatteredpixeldungeon.fork.living.BossLegacy.Change.DEAD_SUN);
		}
		int left = DAY_LENGTH - time();
		return Messages.get(this, "desc_" + phase().name().toLowerCase(), left);
	}
}
