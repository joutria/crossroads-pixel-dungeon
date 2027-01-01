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
package com.shatteredpixel.shatteredpixeldungeon.fork.lantern;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * Lin's paper lantern. On Lantern Night every floor is dark: you see 2 cells, 4 while the lantern burns.
 * It burns oil, one a turn while lit (less in the Rabbit's year and with the "slow wick" blessing).
 */
public class PaperLantern extends Item {

	public static final String AC_LIGHT = "LIGHT", AC_SNUFF = "SNUFF";
	public static final float MAX = 400, START = 300;

	{
		image = ForkItemSprites.LANTERN_PAPER;
		unique = true;
		bones = false;
		defaultAction = AC_LIGHT;
	}

	public boolean lit = true;
	public float oil = START;

	//the hero's, if they carry one
	public static PaperLantern of( Hero hero ){
		return hero == null ? null : hero.belongings.getItem(PaperLantern.class);
	}

	public static boolean burning( Hero hero ){
		PaperLantern l = of(hero);
		return l != null && l.lit && l.oil > 0;
	}

	//oil burnt each turn
	public static float rate( Hero hero ){
		float r = LanternNight.isYear(Animal.RABBIT) ? 0.5f : 1f;
		for (int i = Blessings.count(hero, Blessings.Kind.SLOW_WICK); i > 0; i--) r *= 0.75f;
		return r;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(lit ? AC_SNUFF : AC_LIGHT);
		return actions;
	}

	@Override
	public String defaultAction(){
		return lit ? AC_SNUFF : AC_LIGHT;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (action.equals(AC_LIGHT)) return Messages.get(this, "ac_light");
		if (action.equals(AC_SNUFF)) return Messages.get(this, "ac_snuff");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_LIGHT)){
			if (oil <= 0){
				GLog.w(Messages.get(this, "empty"));
				return;
			}
			set(hero, true);
		} else if (action.equals(AC_SNUFF)){
			set(hero, false);
		}
	}

	void set( Hero hero, boolean on ){
		lit = on;
		Sample.INSTANCE.play(Assets.Sounds.BURNING, on ? 0.6f : 0.3f);
		GLog.i(Messages.get(this, on ? "lit" : "snuffed"));
		Buff.affect(hero, Flame.class);
		refresh(hero);
		hero.spendAndNext(0.5f);
		updateQuickslot();
	}

	static void refresh( Hero hero ){
		if (!LanternNight.in() || Dungeon.level == null) return;
		int sight = LanternNight.sight(hero);
		if (sight != hero.viewDistance){
			hero.viewDistance = sight;
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	public void refill( float amount ){
		oil = Math.min(MAX, oil + amount);
		updateQuickslot();
	}

	@Override
	public String status(){
		return Math.round(100 * oil / MAX) + "%";
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return lit && oil > 0 ? new ItemSprite.Glowing(0xFF6040, 1f) : null;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc") + "\n\n" + Messages.get(this, lit && oil > 0 ? "desc_lit" : "desc_unlit", Math.round(oil));
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("lit", lit);
		bundle.put("oil", oil);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		lit = bundle.getBoolean("lit");
		oil = bundle.getFloat("oil");
	}

	/** Burns the lantern's oil, and keeps the hero's sight right as lights come and go. */
	public static class Flame extends Buff {

		{
			revivePersists = true;
		}

		@Override
		public boolean act(){
			if (!LanternNight.in() || !(target instanceof Hero)){
				detach();
				return true;
			}
			Hero hero = (Hero) target;
			PaperLantern l = of(hero);
			if (l != null && l.lit && l.oil > 0){
				l.oil = Math.max(0, l.oil - rate(hero));
				if (l.oil <= 0){
					l.lit = false;
					GLog.w(Messages.get(PaperLantern.class, "out"));
				} else if (l.oil < 50 && l.oil + rate(hero) >= 50){
					GLog.w(Messages.get(PaperLantern.class, "low"));
				}
				updateQuickslot();
			}
			refresh(hero);
			spend(TICK);
			return true;
		}
	}
}
