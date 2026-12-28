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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyOrders;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.GearSet;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Factions;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Masteries;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/**
 * An extra tab in the hero window (WndHero): combat numbers, equipment sets, how much the hero resists each element
 * and mental effect, weapon masteries and factions, all worked out from what they wear and their buffs.
 */
public class HeroDetails extends StatList {

	//our own icon, in the sheet kept for forks: SPD has no effect icon for lightning
	private static final int LIGHTNING = BuffIndicator.CUST;

	public void refresh(){
		clearRows();
		Hero hero = Dungeon.hero;
		if (hero != null) build(hero);
		layout();
		toTop();
	}

	private static String t( String key, Object... args ){
		return Messages.get(HeroDetails.class, key, args);
	}

	static IconSource buff( int icon ){
		return () -> new BuffIcon(icon, true);
	}

	static IconSource item( int image ){
		return () -> new ItemSprite(image);
	}

	private Row stat( String key, int icon, String value ){
		return cell(buff(icon), t(key), value, t(key + "_info"));
	}

	private void build( Hero hero ){
		header(t("combat"));
		KindOfWeapon w = hero.belongings.attackingWeapon();
		stat("damage", BuffIndicator.WEAPON, w != null ? w.min() + "-" + w.max() : "1-" + Math.max(hero.STR() - 8, 1));
		Armor a = hero.belongings.armor();
		stat("armor", BuffIndicator.ARMOR, a != null ? a.DRMin() + "-" + a.DRMax() : "0");
		stat("accuracy", BuffIndicator.INVERT_MARK, safe(() -> hero.attackSkill(null)));
		stat("evasion", BuffIndicator.LEVITATION, safe(() -> hero.defenseSkill(null)));
		speed("attack_speed", BuffIndicator.DUEL_DANCE, 1f / Math.max(0.01f, hero.attackDelay()));
		speed("move_speed", BuffIndicator.HASTE, hero.speed());
		stat("stealth", BuffIndicator.INVISIBLE, String.format(java.util.Locale.ENGLISH, "%.1f", hero.stealth()));
		stat("sight", BuffIndicator.FORESIGHT, t("tiles", hero.viewDistance));
		int gear = Gear.armorMax(hero);
		if (gear > 0) stat("gear", BuffIndicator.SEAL_SHIELD, "0-" + gear);
		int allies = AllyOrders.allies().size();
		if (allies > 0) cell(item(ForkItemSprites.FORK_WHISTLE), t("allies"), Integer.toString(allies), t("allies_info"));

		boolean titled = false;
		for (GearSet set : GearSet.values()){
			int n = GearSet.pieces(hero, set);
			if (n < 2) continue;
			if (!titled) header(t("sets"));
			titled = true;
			IconSource icon = item(hero.belongings.helmet() != null ? hero.belongings.helmet().image() : hero.belongings.shield().image());
			line(icon, set.title(), t("pieces", n), set.detail(n)).bar(n / 4f, GREAT);
		}

		header(t("resistances"));
		res(hero, "res_fire", BuffIndicator.FIRE, Burning.class);
		res(hero, "res_cold", BuffIndicator.FROST, Frost.class, Chill.class);
		res(hero, "res_shock", LIGHTNING, Electricity.class);
		res(hero, "res_poison", BuffIndicator.POISON, Poison.class, ToxicGas.class);
		res(hero, "res_acid", BuffIndicator.OOZE, Corrosion.class);
		res(hero, "res_magic", BuffIndicator.WAND, WandOfMagicMissile.class);

		header(t("mental"));
		res(hero, "res_fear", BuffIndicator.TERROR, Terror.class);
		res(hero, "res_charm", BuffIndicator.HEART, Charm.class);
		res(hero, "res_rage", BuffIndicator.AMOK, Amok.class);
		res(hero, "res_dizzy", BuffIndicator.VERTIGO, Vertigo.class);
		res(hero, "res_paralysis", BuffIndicator.PARALYSIS, Paralysis.class);
		res(hero, "res_blind", BuffIndicator.BLINDNESS, Blindness.class);
		res(hero, "res_weak", BuffIndicator.WEAKNESS, Weakness.class);

		if (Masteries.on()){
			header(t("masteries"));
			//the ones you have started with their progress, then the rest in a smaller space
			for (Masteries.Family f : Masteries.Family.values()){
				if (Masteries.count(f) <= 0) continue;
				line(item(icon(f)), Messages.titleCase(Masteries.name(f)), Masteries.progress(f), Masteries.detail(f))
						.bar(Masteries.progressLevel(f), Masteries.rank(f) >= Masteries.MILESTONES.length ? GREAT : 0x66AAFF);
			}
			for (Masteries.Family f : Masteries.Family.values()){
				if (Masteries.count(f) > 0) continue;
				cell(item(icon(f)), Messages.titleCase(Masteries.name(f)), "0/" + Masteries.MILESTONES[0], Masteries.detail(f)).color(DIM);
			}
		}

		if (Factions.on()){
			header(t("factions"));
			for (Factions.Faction f : Factions.Faction.values()){
				int fame = Factions.fame(f);
				int color = fame >= Factions.FRIEND ? GOOD : fame <= -Factions.FRIEND ? BAD : PLAIN;
				//the bar grows from the middle: right if they like you, left if they don't
				line(item(icon(f)), Messages.titleCase(Factions.name(f)), Factions.mood(f), Factions.detail(f))
						.color(color).bar(0.5f, 0.5f + fame / (2f * Factions.LIMIT), fame >= 0 ? GOOD : BAD);
			}
		}
	}

	private static int icon( Masteries.Family f ){
		switch (f){
			case SWORDS:    return ItemSpriteSheet.SWORD;
			case DAGGERS:   return ItemSpriteSheet.DAGGER;
			case AXES:      return ItemSpriteSheet.HAND_AXE;
			case MACES:     return ItemSpriteSheet.MACE;
			case POLEARMS:  return ItemSpriteSheet.SPEAR;
			case FISTS:     return ItemSpriteSheet.GLOVES;
			case SHIELDS:   return ItemSpriteSheet.ROUND_SHIELD;
			case WHIPS:     return ItemSpriteSheet.WHIP;
			default:        return ItemSpriteSheet.CROSSBOW;
		}
	}

	private static int icon( Factions.Faction f ){
		switch (f){
			case GNOLLS:    return ForkItemSprites.FORK_TOMAHAWK;
			case DWARVES:   return ItemSpriteSheet.CROWN;
			default:        return ItemSpriteSheet.BONES;
		}
	}

	private void speed( String key, int icon, float multi ){
		int pct = Math.round(multi * 100);
		stat(key, icon, pct + "%").color(pct > 100 ? GOOD : pct < 100 ? BAD : PLAIN);
	}

	private interface IntSource { int get(); }

	private static String safe( IntSource src ){
		try {
			return Integer.toString(src.get());
		} catch (Exception e){
			return "?";
		}
	}

	private void res( Hero hero, String key, int icon, Class<?>... effects ){
		float worst = 0f;
		boolean immune = true;
		for (Class<?> c : effects){
			if (!hero.isImmune(c)) immune = false;
			worst = Math.max(worst, hero.resist(c));
		}
		int cut = Math.round((1f - worst) * 100);
		String value;
		int color;
		if (immune)         { value = t("immune");       color = GREAT; }
		else if (cut == 0)  { value = t("normal");       color = PLAIN; }
		else if (cut > 0)   { value = t("resist", cut);  color = GOOD; }
		else                { value = t("weak", -cut);   color = BAD; }
		cell(buff(icon), t(key), value, t(key + "_info") + "\n\n" + t("res_note")).color(color);
	}
}
