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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ForkAbility;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class TimeAbilities {

	private static final HeroSubClass TIMEBINDER = HeroSubClass.TIMEBINDER, SWIFTHAND = HeroSubClass.SWIFTHAND;

	private static abstract class TimeAbility extends ForkAbility {

		//each point takes 10% off the cost for a few turns after a weapon crumbles
		protected abstract Talent cheaper();

		@Override
		public float chargeUse( Hero hero ){
			float cost = super.chargeUse(hero);
			Hours h = hero.hasTalent(cheaper()) ? Hours.of(hero) : null;
			return h != null && h.justCrumbled() ? cost * (1f - 0.1f*hero.pointsInTalent(cheaper())) : cost;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ TIMEBINDER, SWIFTHAND };
		}
	}

	/** Enemies nearby stop. Timebinder: blows don't wake them. Swifthand: the hero strikes twice as fast meanwhile. */
	public static class StoppedHour extends TimeAbility {
		{
			baseChargeUse = 40f;
			iconIndex = 49;
		}

		@Override
		protected Talent cheaper(){
			return Talent.HOUR_CHEAP;
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			ArrayList<Char> foes = enemiesNear(hero.pos, 4 + hero.pointsInTalent(Talent.HOUR_WIDE));
			if (foes.isEmpty()){
				GLog.w(Messages.get(this, "no_target"));
				return;
			}
			pay(armor, hero);
			//one more because using it takes a turn
			float turns = 4f + 0.5f*hero.pointsInTalent(Talent.HOUR_LONG);
			for (Char ch : foes){
				Hours.Stopped.stop(ch, ModClasses.big(ch) ? 1f + (turns - 1f)/2f : turns, !is(hero, TIMEBINDER));
				CellEmitter.center(ch.pos).burst(Speck.factory(Speck.LIGHT), 4);
			}
			if (is(hero, SWIFTHAND)) Buff.prolong(hero, Haste.class, turns);
			GameScene.flash(0x40AACCFF);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT, 1f, 0.5f);
			hero.sprite.operate(hero.pos);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.HOUR_WIDE, Talent.HOUR_LONG, Talent.HOUR_CHEAP, Talent.HEROIC_ENERGY };
		}
	}

	/** An earlier self repeats every blow. Timebinder: it slows. Swifthand: two of them, for less time. */
	public static class Echo extends TimeAbility {
		{
			baseChargeUse = 35f;
			iconIndex = 50;
		}

		@Override
		protected Talent cheaper(){
			return Talent.ECHO_CHEAP;
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			pay(armor, hero);
			Echoes e = Buff.affect(hero, Echoes.class);
			e.slows = is(hero, TIMEBINDER);
			e.many = is(hero, SWIFTHAND) ? 2 : 1;
			e.each = 0.5f + 0.05f*hero.pointsInTalent(Talent.ECHO_STRONG);
			Buff.prolong(hero, Echoes.class, (is(hero, SWIFTHAND) ? 3f : 5f) + hero.pointsInTalent(Talent.ECHO_LONG) + 1f);
			CellEmitter.get(hero.pos).burst(Speck.factory(Speck.LIGHT), 10);
			Sample.INSTANCE.play(Assets.Sounds.MELD, 1f, 1.2f);
			hero.sprite.operate(hero.pos);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.ECHO_STRONG, Talent.ECHO_LONG, Talent.ECHO_CHEAP, Talent.HEROIC_ENERGY };
		}
	}

	/**
	 * An enemy ages all at once: weaker and easier to hurt. Timebinder: those around it age too.
	 * Swifthand: up to 3 spare weapons fly at it and crumble for all their sand.
	 */
	public static class ThousandYears extends TimeAbility {
		{
			baseChargeUse = 30f;
			iconIndex = 51;
		}

		@Override
		protected Talent cheaper(){
			return Talent.YEARS_CHEAP;
		}

		@Override
		public String targetingPrompt(){
			return Messages.get(this, "prompt");
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			if (target == null) return;
			Char foe = enemyAt(target);
			if (foe == null || !Dungeon.level.heroFOV[target]){
				GLog.w(Messages.get(this, "no_target"));
				return;
			}
			pay(armor, hero);
			ArrayList<Char> foes = is(hero, TIMEBINDER) ? enemiesNear(target, 1) : new ArrayList<Char>();
			if (!foes.contains(foe)) foes.add(foe);
			for (Char ch : foes) age(hero, ch);

			if (is(hero, SWIFTHAND)){
				for (MeleeWeapon wep : spares(hero)){
					if (foe.isAlive()){
						if (hero.sprite.parent != null){
							((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class)).reset(hero.sprite, foe.sprite, wep, null);
						}
						foe.damage(Math.max(1, Math.round(wep.damageRoll(hero) * Decay.POWER) - foe.drRoll()), hero);
					}
					Decay.crumble(hero, wep, true);
				}
			}
			Sample.INSTANCE.play(Assets.Sounds.DEGRADE, 1f, 0.6f);
			hero.sprite.zap(target);
			finish(hero);
		}

		private void age( Hero hero, Char ch ){
			float turns = 8f + 2f*hero.pointsInTalent(Talent.YEARS_LONG);
			Buff.prolong(ch, Weakness.class, turns);
			Buff.prolong(ch, Vulnerable.class, turns);
			CellEmitter.center(ch.pos).burst(Speck.factory(Speck.DUST), 6);
			if (hero.hasTalent(Talent.YEARS_DEEP)) ch.damage(spellDamage(hero)*hero.pointsInTalent(Talent.YEARS_DEEP)/3, hero);
		}

		//the least valuable first, never one with upgrades or one the player hasn't identified
		private static ArrayList<MeleeWeapon> spares( Hero hero ){
			ArrayList<MeleeWeapon> list = new ArrayList<>();
			for (MeleeWeapon w : hero.belongings.getAllItems(MeleeWeapon.class)){
				if (!w.isEquipped(hero) && Decay.wears(w) && w.levelKnown && w.trueLevel() <= 0) list.add(w);
			}
			list.sort((a, b) -> a.tier - b.tier);
			while (list.size() > 3) list.remove(list.size() - 1);
			return list;
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.YEARS_DEEP, Talent.YEARS_LONG, Talent.YEARS_CHEAP, Talent.HEROIC_ENERGY };
		}
	}

	/** Swifthand, during Stopped Hour: blows take half the time (Hours.blowTime). */
	public static class Haste extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(1f, 0.4f, 0.8f);
		}
	}

	/** Earlier selves that repeat the hero's blows. Their part is added to the blow itself, so it meets armor once. */
	public static class Echoes extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		private boolean slows;
		private int many = 1;
		private float each = 0.5f;

		float power(){
			return 1f + many*each;
		}

		void strike( Char enemy ){
			CellEmitter.center(enemy.pos).burst(Speck.factory(Speck.LIGHT), 2*many);
			if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, many > 1 ? "strikes" : "strike"));
			if (slows) Hours.slow(enemy, 2f);
		}

		@Override
		public int icon(){
			return BuffIndicator.PREPARATION;
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", Math.round(many*each*100), dispTurns());
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("slows", slows);
			bundle.put("many", many);
			bundle.put("each", each);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			slows = bundle.getBoolean("slows");
			many = bundle.getInt("many");
			each = bundle.getFloat("each");
		}
	}
}
