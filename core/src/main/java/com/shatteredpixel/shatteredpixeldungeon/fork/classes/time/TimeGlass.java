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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.time;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * The Timekeeper's Hourglass in the hands of a clockmaker. The sand of his weapons is the same sand it runs on:
 * it refills it and can stand in for the bags the shops sell. While he has time frozen he can keep striking, which
 * ends it for anyone else: every blow with the Minute Hand is a tock and uses up one more charge.
 * If he never finds one, he can build it.
 */
public class TimeGlass {

	public static final int REFILL = 2, BAG = 12, BUILD = 40; //sand
	private static final int MAX_LEVEL = 5; //its levelCap

	static TimekeepersHourglass carried( Hero hero ){
		return hero.belongings.getItem(TimekeepersHourglass.class);
	}

	static boolean frozen( Char ch ){
		return ch != null && ch.buff(TimekeepersHourglass.timeFreeze.class) != null;
	}

	//one more charge for each blow, on top of the time it takes
	static void struck( Hero hero ){
		TimekeepersHourglass.timeFreeze freeze = hero.buff(TimekeepersHourglass.timeFreeze.class);
		if (freeze != null) freeze.processTime(2f);
	}

	static boolean full( TimekeepersHourglass glass ){
		return glass.isFullyCharged();
	}

	static void refill( Hero hero ){
		TimekeepersHourglass glass = carried(hero);
		if (glass == null || glass.cursed || full(glass) || !Hours.of(hero).spendSand(REFILL)) return;
		glass.charge(hero, 4); //a quarter of a charge each
		Sample.INSTANCE.play(Assets.Sounds.DEWDROP);
	}

	static boolean canGrow( TimekeepersHourglass glass ){
		return !glass.cursed && glass.level() < MAX_LEVEL;
	}

	static void grow( Hero hero ){
		TimekeepersHourglass glass = carried(hero);
		if (glass == null || !canGrow(glass) || !Hours.of(hero).spendSand(BAG)) return;
		glass.upgrade();
		Sample.INSTANCE.play(Assets.Sounds.DEWDROP);
		GLog.p(Messages.get(TimeGlass.class, "grown"));
	}

	//there is only one in each dungeon: not if it has already turned up somewhere
	static boolean canBuild( Hero hero ){
		if (carried(hero) != null) return false;
		Generator.Category artifacts = Generator.Category.ARTIFACT;
		for (int i = 0; i < artifacts.classes.length; i++){
			if (artifacts.classes[i] == TimekeepersHourglass.class) return artifacts.probs[i] > 0;
		}
		return false;
	}

	static void build( Hero hero ){
		if (!canBuild(hero) || !Hours.of(hero).spendSand(BUILD)) return;
		Generator.removeArtifact(TimekeepersHourglass.class);
		TimekeepersHourglass glass = new TimekeepersHourglass();
		glass.identify();
		if (!glass.collect()) Dungeon.level.drop(glass, hero.pos).sprite.drop();
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		GLog.p(Messages.get(TimeGlass.class, "built"));
	}
}
