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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;

/**
 * The price of the big backpack: 40 slots, of which the first 25 are free. Past those, each full tier of five slots
 * makes the hero hungrier, easier to hit and in the end slower. Only slots of the main backpack count: worn items and
 * whatever is inside other bags weigh nothing.
 *
 * The numbers are always worked out from the backpack itself; the buff only shows them and warns when they change.
 */
public class Burden extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	public static final int EXTRA_SLOTS = 20; //on top of the 20 of Bag.capacity
	public static final int FREE = 25;
	public static final int TIER_SIZE = 5;
	public static final int TIERS = 3;

	//by tier, 0 is unburdened
	private static final float[] EVASION = {1f, 0.90f, 0.80f, 0.65f};
	private static final float[] HUNGER  = {1f, 1.15f, 1.30f, 1.50f};
	private static final float[] SPEED   = {1f, 1f,    0.90f, 0.75f};
	private static final int[]   COLORS  = {0x66BB66, 0xFFD040, 0xFF8822, 0xEE3322};

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.BIG_BACKPACK);
	}

	//slots of the main backpack in use. The champion's second weapon takes one
	public static int slots( Hero hero ){
		Belongings b = hero.belongings;
		int n = b.secondWep != null ? 1 : 0;
		for (int i = 0; i < b.backpack.items.size(); i++){
			Item item = b.backpack.items.get(i);
			if (!(item instanceof Bag)) n++;
		}
		return n;
	}

	private static int tierOf( int slots ){
		if (slots <= FREE) return 0;
		return Math.min(TIERS, (slots - FREE + TIER_SIZE - 1) / TIER_SIZE);
	}

	public static int tier( Hero hero ){
		if (!on() || hero.belongings.lostInventory()) return 0;
		return tierOf(slots(hero));
	}

	//tier that the backpack slot in this position brings, 0 for the free ones
	public static int slotTier( int index ){
		return on() ? tierOf(index + 1) : 0;
	}

	public static int color( int tier ){
		return COLORS[tier];
	}

	//Hero.defenseSkill
	public static float evasionMulti( Hero hero ){
		return EVASION[tier(hero)];
	}

	//Hero.speed
	public static float speedMulti( Hero hero ){
		return SPEED[tier(hero)];
	}

	//Hunger.act: how much faster hunger comes
	public static float hungerMulti( Hero hero ){
		return HUNGER[tier(hero)];
	}

	private static int percent( float multi ){
		return Math.round(Math.abs(multi - 1f) * 100);
	}

	public static String tierName( int tier ){
		return Messages.get(Burden.class, "tier" + tier);
	}

	//what a tier does, in one line
	private static String effects( int tier ){
		if (tier == 0) return Messages.get(Burden.class, "no_effects");
		String s = Messages.get(Burden.class, "effects", percent(EVASION[tier]), percent(HUNGER[tier]));
		if (SPEED[tier] < 1f) s += Messages.get(Burden.class, "effects_speed", percent(SPEED[tier]));
		return s;
	}

	//the whole explanation: where you are and what each tier does
	public static String describe( Hero hero ){
		int tier = tier(hero);
		StringBuilder s = new StringBuilder(Messages.get(Burden.class, "now", slots(hero), tierName(tier), effects(tier)));
		s.append("\n");
		for (int t = 0; t <= TIERS; t++){
			int from = t == 0 ? 0 : FREE + (t - 1) * TIER_SIZE + 1;
			int to = FREE + t * TIER_SIZE;
			s.append("\n").append(Messages.get(Burden.class, "row", from, to, effects(t)));
		}
		return s.append("\n\n").append(Messages.get(Burden.class, "hint")).toString();
	}

	private int shown = 0;

	@Override
	public boolean act() {
		if (target instanceof Hero){
			int tier = tier((Hero) target);
			if (tier != shown){
				if (tier > shown)   GLog.w(Messages.get(this, "heavier", tierName(tier), effects(tier)));
				else if (tier == 0) GLog.i(Messages.get(this, "lighter"));
				shown = tier;
				BuffIndicator.refreshHero();
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public int icon() {
		return target instanceof Hero && tier((Hero) target) > 0 ? BuffIndicator.CUST + 1 : BuffIndicator.NONE;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight(color(target instanceof Hero ? tier((Hero) target) : 0));
	}

	@Override
	public String name() {
		return Messages.titleCase(tierName(target instanceof Hero ? tier((Hero) target) : 0));
	}

	@Override
	public String desc() {
		return target instanceof Hero ? describe((Hero) target) : "";
	}
}
