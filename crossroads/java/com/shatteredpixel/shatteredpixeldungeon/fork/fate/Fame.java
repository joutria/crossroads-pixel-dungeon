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

package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * Fame, as in FATE: bosses, champions, quests and new floors make a name for the hero. Each rank gives a little more
 * health and lower prices, and opens the door to better mercenaries. Ranks need ever more fame and have no cap.
 */
public class Fame {

	private static final String POINTS = "fame", FLOOR = "fame_floor", QUESTS = "fame_spd_quests";

	public static final int BOSS = 10, MINIBOSS = 3, CHAMPION = 2, QUEST = 6, FLOOR_POINTS = 1;

	//ranks with a name of their own; past the last one a number is added
	private static final int NAMED = 8;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.FAME);
	}

	public static int points(){
		return ForkQuests.get(POINTS);
	}

	//fame needed for a rank: 8, 24, 48, 80, 120...
	public static int needed( int rank ){
		return 4 * rank * (rank + 1);
	}

	public static int rank(){
		return on() ? rank(points()) : 0;
	}

	static int rank( int points ){
		int r = 0;
		while (points >= needed(r + 1)) r++;
		return r;
	}

	//how much of the way from this rank to the next is done
	public static float progress(){
		int r = rank();
		return (points() - needed(r)) / (float) (needed(r + 1) - needed(r));
	}

	public static String title( int rank ){
		String s = Messages.get(Fame.class, "rank_" + Math.min(rank, NAMED));
		return rank > NAMED ? s + " +" + (rank - NAMED) : s;
	}

	public static void gain( int amount ){
		if (!on() || amount <= 0 || Dungeon.hero == null) return;
		int before = rank(points());
		ForkQuests.add(POINTS, amount);
		int after = rank(points());
		if (after > before){
			Dungeon.hero.updateHT(true);
			GLog.p(Messages.get(Fame.class, "rank_up", title(after)));
			if (Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null){
				Dungeon.hero.sprite.showStatus(CharSprite.POSITIVE, title(after));
				Sample.INSTANCE.play(Assets.Sounds.BADGE);
			}
		}
	}

	//Hero.updateHT: +2% max health per rank
	public static float healthMulti( Hero hero ){
		return hero != Dungeon.hero ? 1f : 1f + 0.02f * rank();
	}

	//Shopkeeper.sellPrice: 2% off per rank, up to 20%
	public static int price( int price ){
		return Math.max(1, Math.round(price * (1f - discount() / 100f)));
	}

	public static int discount(){
		return Math.min(20, 2 * rank());
	}

	//Mob.die
	public static void mobDied( Mob mob ){
		if (!on() || mob.alignment != Char.Alignment.ENEMY) return;
		if (Char.hasProp(mob, Char.Property.BOSS)) gain(BOSS);
		else if (Char.hasProp(mob, Char.Property.MINIBOSS)) gain(MINIBOSS);
		else if (mob.buff(ChampionEnemy.class) != null) gain(CHAMPION);
	}

	//ForkQuests.finish
	public static void questDone( String key ){
		//oaths are kept and people met in every region: only half as much
		gain(key.startsWith("oath") ? QUEST / 2 : QUEST);
	}

	//ForkHooks.levelSwitched: new floors and SPD's own quests; also gives older saves the fame they already earned
	public static void check( Hero hero ){
		if (!on()) return;
		int deepest = ForkRegions.deepestShown();
		int done = 0;
		for (int score : Statistics.questScores) if (score > 0) done++;

		int points = Math.max(0, done - ForkQuests.get(QUESTS)) * QUEST;
		int seen = ForkQuests.get(FLOOR);
		if (seen == 0 && deepest > 1){
			//a save from before fame existed: the bosses on the way down count too
			points += (deepest - 1) / 5 * BOSS;
		}
		points += Math.max(0, deepest - Math.max(1, seen)) * FLOOR_POINTS;

		ForkQuests.set(QUESTS, Math.max(done, ForkQuests.get(QUESTS)));
		ForkQuests.set(FLOOR, Math.max(deepest, seen));
		gain(points);
	}

	//HeroOverview
	public static String describe(){
		int r = rank();
		return Messages.get(Fame.class, "status", title(r), points(), needed(r + 1))
				+ (r == 0 ? "" : "\n" + Messages.get(Fame.class, "perks", 2 * r, discount()));
	}
}
