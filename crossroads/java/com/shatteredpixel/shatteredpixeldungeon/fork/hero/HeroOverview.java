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
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;

/**
 * The first tab of the hero window (WndHero), under the hero's name: health, experience, food, pressure and fame as
 * bars, then strength and the numbers of the run.
 */
public class HeroOverview extends StatList {

	private static String t( String key, Object... args ){
		return Messages.get(HeroOverview.class, key, args);
	}

	public void refresh(){
		clearRows();
		Hero hero = Dungeon.hero;
		if (hero != null) build(hero);
		layout();
		toTop();
	}

	private void build( Hero hero ){
		int shield = hero.shielding();
		cell(HeroDetails.buff(BuffIndicator.HEALING), t("health"), hero.HP + (shield > 0 ? "+" + shield : "") + "/" + hero.HT, t("health_info"))
				.bar((hero.HP + shield) / (float) Math.max(hero.HP + shield, hero.HT), hero.HP * 4 < hero.HT ? 0xDD3322 : 0x33BB33);
		cell(HeroDetails.buff(BuffIndicator.UPGRADE), t("exp"), hero.exp + "/" + hero.maxExp(), t("exp_info"))
				.bar(hero.exp / (float) hero.maxExp(), 0xEEDD33);

		Hunger h = hero.buff(Hunger.class);
		if (h != null){
			boolean hungry = h.hunger() >= Hunger.HUNGRY;
			float full = Math.max(0, 1f - h.hunger() / Hunger.STARVING);
			cell(HeroDetails.buff(h.isStarving() ? BuffIndicator.STARVATION : hungry ? BuffIndicator.HUNGER : BuffIndicator.WELL_FED),
					t(h.isStarving() ? "starving" : hungry ? "hungry" : "fed"), Math.round(full * 100) + "%", t("food_info"))
					.bar(full, hungry ? 0xEE8822 : 0xCC9955);
		}
		final Pressure p = Pressure.get(hero);
		if (p != null && Pressure.active()){
			cell(() -> new BuffIcon(p, true), t("pressure"), Math.round(p.value()) + "%", p.desc())
					.bar(p.value() / 100f, p.nervous() ? 0xFF8822 : 0xAA77FF);
		}

		if (Burden.on()){
			int slots = Burden.slots(hero), tier = Burden.tier(hero), max = Burden.FREE + Burden.TIERS * Burden.TIER_SIZE;
			cell(HeroDetails.item(ItemSpriteSheet.BACKPACK), t("load"), slots + "/" + max, Burden.describe(hero))
					.bar(slots / (float) max, Burden.color(tier));
		}

		int bonus = hero.STR() - hero.STR;
		cell(() -> new TalentIcon(Talent.STRONGMAN), t("str"), hero.STR + (bonus > 0 ? " + " + bonus : bonus < 0 ? " - " + -bonus : ""), t("str_info"));
		if (Fame.on()){
			cell(HeroDetails.item(ItemSpriteSheet.CROWN), t("fame"), Fame.title(Fame.rank()), Fame.describe() + "\n\n" + t("fame_info"))
					.bar(Fame.progress(), GREAT);
		}
		cell(() -> Icons.get(Icons.GOLD), t("gold"), Integer.toString(Statistics.goldCollected), t("gold_info", Dungeon.gold));
		cell(() -> Icons.get(Icons.STAIRS), t("depth"), Integer.toString(ForkRegions.deepestShown()), t("depth_info"));

		String name, seed;
		if (Dungeon.daily){
			name = t(Dungeon.dailyReplay ? "replay_for" : "daily_for");
			seed = Dungeon.customSeedText;
		} else if (!Dungeon.customSeedText.isEmpty()){
			name = t("custom_seed");
			seed = Dungeon.customSeedText;
		} else {
			name = t("dungeon_seed");
			seed = DungeonSeed.convertToCode(Dungeon.seed);
		}
		line(() -> Icons.get(Icons.SEED), name, seed, t("seed_info"));
	}
}
