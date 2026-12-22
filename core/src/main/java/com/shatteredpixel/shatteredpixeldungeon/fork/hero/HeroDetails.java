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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyOrders;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.watabou.noosa.ui.Component;

/**
 * An extra tab in the hero window (WndHero): combat numbers, hunger, and how much the hero
 * resists each element and mental effect, all worked out from what they wear and their buffs.
 */
public class HeroDetails extends Component {

	private ScrollPane pane;
	private Component content;
	private RenderedTextBlock text;

	@Override
	protected void createChildren() {
		content = new Component();
		text = PixelScene.renderTextBlock(6);
		content.add(text);
		pane = new ScrollPane(content);
		add(pane);
	}

	public void refresh(){
		text.text(build(Dungeon.hero));
	}

	@Override
	protected void layout() {
		refresh();
		text.maxWidth((int) width);
		text.setPos(0, 0);
		content.setSize(width, text.height() + 2);
		pane.setRect(x, y, width, height);
		pane.scrollTo(0, 0);
	}

	private static String t( String key, Object... args ){
		return Messages.get(HeroDetails.class, key, args);
	}

	private static String line( String label, String value ){
		return "_" + label + ":_ " + value + "\n";
	}

	public static String build( Hero hero ){
		if (hero == null) return "";
		StringBuilder s = new StringBuilder();

		if (com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame.on()) s.append(com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame.describe()).append("\n\n");
		s.append(t("combat")).append("\n");
		KindOfWeapon w = hero.belongings.attackingWeapon();
		if (w != null) s.append(line(t("damage"), w.min() + "-" + w.max()));
		else s.append(line(t("damage"), "1-" + Math.max(hero.STR() - 8, 1)));
		s.append(line(t("accuracy"), safe(() -> hero.attackSkill(null))));
		s.append(line(t("evasion"), safe(() -> hero.defenseSkill(null))));
		Armor a = hero.belongings.armor();
		s.append(line(t("armor"), a != null ? a.DRMin() + "-" + a.DRMax() : "0"));
		int gear = com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear.armorMax(hero);
		if (gear > 0) s.append(line(t("gear"), "0-" + gear));
		s.append(line(t("attack_speed"), pct(1f / Math.max(0.01f, hero.attackDelay()))));
		s.append(line(t("move_speed"), pct(hero.speed())));
		s.append(line(t("stealth"), String.format(java.util.Locale.ENGLISH, "%.1f", hero.stealth())));
		s.append(line(t("sight"), Integer.toString(hero.viewDistance)));

		Hunger h = hero.buff(Hunger.class);
		if (h != null){
			int full = Math.max(0, Math.round(100f * (1f - h.hunger() / Hunger.STARVING)));
			String state = h.isStarving() ? t("starving") : (h.hunger() >= Hunger.HUNGRY ? t("hungry") : t("fed"));
			s.append(line(t("hunger"), state + " (" + full + "%)"));
		}
		Pressure p = Pressure.get(hero);
		if (p != null && Pressure.active()) s.append(line(t("pressure"), Math.round(p.value()) + "%"));
		int allies = AllyOrders.allies().size();
		if (allies > 0) s.append(line(t("allies"), Integer.toString(allies)));

		String sets = com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.GearSet.active(hero);
		if (!sets.isEmpty()) s.append("\n").append(t("sets")).append("\n").append(sets);
		if (com.shatteredpixel.shatteredpixeldungeon.fork.living.Masteries.on()) s.append("\n").append(t("masteries")).append("\n").append(com.shatteredpixel.shatteredpixeldungeon.fork.living.Masteries.summary());
		if (com.shatteredpixel.shatteredpixeldungeon.fork.living.Factions.on()) s.append("\n").append(t("factions")).append("\n").append(com.shatteredpixel.shatteredpixeldungeon.fork.living.Factions.summary());

		s.append("\n").append(t("resistances")).append("\n");
		s.append(line(t("res_fire"), res(hero, Burning.class)));
		s.append(line(t("res_cold"), res(hero, Frost.class, Chill.class)));
		s.append(line(t("res_shock"), res(hero, Electricity.class)));
		s.append(line(t("res_poison"), res(hero, Poison.class, ToxicGas.class)));
		s.append(line(t("res_acid"), res(hero, Corrosion.class)));
		s.append(line(t("res_magic"), res(hero, WandOfMagicMissile.class)));
		s.append("\n").append(t("mental")).append("\n");
		s.append(line(t("res_fear"), res(hero, Terror.class)));
		s.append(line(t("res_charm"), res(hero, Charm.class)));
		s.append(line(t("res_rage"), res(hero, Amok.class)));
		s.append(line(t("res_dizzy"), res(hero, Vertigo.class)));
		s.append(line(t("res_paralysis"), res(hero, Paralysis.class)));
		s.append(line(t("res_blind"), res(hero, Blindness.class)));
		s.append(line(t("res_weak"), res(hero, Weakness.class)));
		s.append("\n").append(t("res_note"));
		return s.toString();
	}

	private interface IntSource { int get(); }

	private static String safe( IntSource src ){
		try {
			return Integer.toString(src.get());
		} catch (Exception e){
			return "?";
		}
	}

	private static String pct( float multi ){
		return Math.round(multi * 100) + "%";
	}

	private static String res( Hero hero, Class<?>... effects ){
		float worst = 0f;
		boolean immune = true;
		for (Class<?> c : effects){
			if (!hero.isImmune(c)) immune = false;
			float r = hero.resist(c);
			worst = Math.max(worst, r);
		}
		if (immune) return t("immune");
		int cut = Math.round((1f - worst) * 100);
		if (cut == 0) return t("normal");
		return cut > 0 ? t("resist", cut) : t("weak", -cut);
	}
}
