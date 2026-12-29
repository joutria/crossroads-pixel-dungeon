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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/**
 * A mild version of Darkest PD's pressure (stress) meter, from 0 to 100.
 * Surprise hits, heavy hits, starving, darkness and low health raise it;
 * kills, eating, resting and light lower it. At 70+ the hero is Nervous (a little less
 * accurate and evasive); at 100 it deals 1 damage every few turns. Nothing worse.
 */
public class Pressure extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	public static final float NERVOUS = 70f;
	public static final float BREAKING = 100f;

	private float value = 0;
	private int breakTick = 0;

	public float value(){
		return value;
	}

	public static Pressure get( Char ch ){
		return ch.buff(Pressure.class);
	}

	public static boolean active(){
		return ForkSettings.on(ForkSettings.Feature.PRESSURE);
	}

	public void add( float amount ){
		if (!active()) return;
		if (amount > 0 && target.buff(com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.ForkFoods.Calm.class) != null) return;
		boolean wasNervous = value >= NERVOUS;
		value = Math.max(0, Math.min(BREAKING, value + amount));
		if (!wasNervous && value >= NERVOUS && target == Dungeon.hero){
			GLog.w( Messages.get(this, "nervous") );
		}
	}

	public void set( float amount ){
		value = Math.max(0, Math.min(BREAKING, amount));
	}

	public boolean nervous(){
		return active() && value >= NERVOUS;
	}

	//accuracy and evasion multiplier
	public float combatMulti(){
		return nervous() ? 0.9f : 1f;
	}

	@Override
	public boolean act() {
		if (!active()){
			spend(TICK);
			return true;
		}
		Hero hero = target instanceof Hero ? (Hero) target : null;
		float delta = 0;

		Hunger hunger = target.buff(Hunger.class);
		if (hunger != null && hunger.isStarving()) delta += 0.10f;

		if (target.HP < target.HT/4) delta += 0.05f;

		if (DayNight.active() && target.buff(Light.class) == null && !AddonLinks.lanternLit(target)){
			if (DayNight.phase() == DayNight.Phase.NIGHT)    delta += 0.015f;
			if (DayNight.phase() == DayNight.Phase.MIDNIGHT) delta += 0.03f;
		}

		if (hero != null && hero.resting) delta -= 0.15f;
		if (target.buff(Light.class) != null || AddonLinks.lanternLit(target)) delta -= 0.02f;
		//calm slowly comes back when nothing is happening
		delta -= 0.01f;

		add(delta);

		if (value >= BREAKING){
			breakTick++;
			if (breakTick >= 5){
				breakTick = 0;
				target.damage(1, this);
				if (!target.isAlive() && target == Dungeon.hero){
					Dungeon.fail(this);
					GLog.n( Messages.get(this, "ondeath") );
				}
			}
		}

		spend(TICK);
		return true;
	}

	@Override
	public int icon() {
		return active() ? BuffIndicator.TERROR : BuffIndicator.NONE;
	}

	//BuffIndicator: the icon is only needed if there's no room for the meter, and not while calm
	public static boolean hiddenInBuffBar( Buff buff ){
		return buff instanceof Pressure && (PressureBar.shown() || ((Pressure) buff).value < 20);
	}

	@Override
	public void tintIcon( Image icon ) {
		if (value >= BREAKING)      icon.hardlight(1f, 0.1f, 0.1f);
		else if (value >= NERVOUS)  icon.hardlight(1f, 0.5f, 0.1f);
		else                        icon.hardlight(0.7f, 0.5f, 1f);
	}

	@Override
	public float iconFadePercent() {
		return 1f - value/BREAKING;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(Math.round(value));
	}

	@Override
	public String name() {
		return Messages.get(this, nervous() ? "name_nervous" : "name");
	}

	@Override
	public String desc() {
		String d = Messages.get(this, "desc", (int)value);
		if (value >= BREAKING) d += "\n\n" + Messages.get(this, "desc_breaking");
		else if (nervous())    d += "\n\n" + Messages.get(this, "desc_nervous");
		return d;
	}

	private static final String VALUE = "value";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(VALUE, value);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		value = bundle.getFloat(VALUE);
	}
}
