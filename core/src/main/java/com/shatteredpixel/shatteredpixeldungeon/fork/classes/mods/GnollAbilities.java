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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ForkAbility;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Summon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** Armor abilities of the Gnoll. Each has a plain form and one for each subclass. */
public class GnollAbilities {

	private static final HeroSubClass GUARD = HeroSubClass.GUARDIAN, WITCH = HeroSubClass.WITCHDOCTOR;

	/** Calls hunters. Guardian: fewer that throw themselves in the way. Witch Doctor: sorcerers instead. */
	public static class PackHowl extends ForkAbility {
		{
			baseChargeUse = 50f;
			iconIndex = 33;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ GUARD, WITCH };
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			Summon kind = is(hero, GUARD) ? Summon.CRAB : is(hero, WITCH) ? Summon.WIZARD : Summon.GNOLL;
			int amount = 2 + hero.pointsInTalent(Talent.HOWL_NUMBERS)/2;
			int come = ModClasses.callAllies(hero, kind, amount, 20 + 4*hero.pointsInTalent(Talent.HOWL_LASTING),
					hero.pointsInTalent(Talent.HOWL_FANGS));
			if (come == 0){
				GLog.w(Messages.get(this, "no_room"));
				return;
			}
			pay(armor, hero);
			if (is(hero, GUARD)) ModClasses.shield(hero, Math.round(hero.HT * 0.2f));
			if (hero.sprite != null){
				hero.sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
				hero.sprite.operate(hero.pos);
			}
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.HOWL_NUMBERS, Talent.HOWL_FANGS, Talent.HOWL_LASTING, Talent.HEROIC_ENERGY };
		}
	}

	/** Hits everyone around. Guardian: drags them close first. Witch Doctor: curses and poisons them. */
	public static class AxeStorm extends ForkAbility {
		{
			baseChargeUse = 35f;
			iconIndex = 34;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ GUARD, WITCH };
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			pay(armor, hero);
			int reach = 2 + (hero.pointsInTalent(Talent.STORM_REACH) + 1)/2 + (is(hero, GUARD) ? 1 : 0);
			float multi = 1f + 0.15f*hero.pointsInTalent(Talent.STORM_EDGE);
			int hits = 0;
			for (Char ch : enemiesNear(hero.pos, reach)){
				if (is(hero, GUARD)) pull(hero, ch);
				ch.damage(Math.max(1, Math.round(hero.damageRoll() * multi) - ch.drRoll()), hero);
				if (ch.sprite != null) ch.sprite.bloodBurstA(hero.sprite.center(), 5);
				hits++;
				if (is(hero, WITCH) && ch.isAlive()){
					ModClasses.curse(ch, 6f);
					Buff.affect(ch, Poison.class).set(4 + hero.lvl/3);
				}
			}
			if (hero.hasTalent(Talent.STORM_BLOOD)){
				ModClasses.heal(hero, Math.round(hero.HT * Math.min(0.3f, 0.02f*hits*hero.pointsInTalent(Talent.STORM_BLOOD))));
			}
			hero.sprite.attack(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			finish(hero);
		}

		private static void pull( Hero hero, Char ch ){
			if (Char.hasProp(ch, Char.Property.IMMOVABLE) || Dungeon.level.adjacent(hero.pos, ch.pos)) return;
			Ballistica path = new Ballistica(hero.pos, ch.pos, Ballistica.PROJECTILE);
			if (path.collisionPos != ch.pos) return;
			int to = path.path.get(1);
			if (Actor.findChar(to) != null || !Dungeon.level.passable[to]
					|| Char.hasProp(ch, Char.Property.LARGE) && !Dungeon.level.openSpace[to]) return;
			int from = ch.pos;
			Actor.add(new Pushing(ch, from, to));
			ch.pos = to;
			Dungeon.level.occupyCell(ch);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.STORM_REACH, Talent.STORM_EDGE, Talent.STORM_BLOOD, Talent.HEROIC_ENERGY };
		}
	}

	/** Pays with blood for strength. Guardian: pays nothing and gets a shield. Witch Doctor: the enemies pay. */
	public static class BloodRite extends ForkAbility {
		{
			baseChargeUse = 35f;
			iconIndex = 35;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ GUARD, WITCH };
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			pay(armor, hero);
			int blood = Math.round(hero.HT * 0.15f);
			if (is(hero, GUARD)){
				ModClasses.shield(hero, 2*blood);
			} else if (is(hero, WITCH)){
				for (Char ch : enemiesNear(hero.pos, 5)){
					ch.damage(spellDamage(hero), hero);
					ModClasses.heal(hero, Math.max(1, blood/4));
				}
			} else {
				hero.HP = Math.max(1, hero.HP - blood);
			}
			float turns = 10f + 2f*hero.pointsInTalent(Talent.RITE_LASTING);
			Buff.prolong(hero, Rite.class, turns).set(0.25f + 0.05f*hero.pointsInTalent(Talent.RITE_POWER),
					0.1f + 0.05f*hero.pointsInTalent(Talent.RITE_THIRST));
			if (hero.sprite != null){
				hero.sprite.emitter().burst(BloodParticle.BURST, 10);
				hero.sprite.operate(hero.pos);
			}
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.RITE_POWER, Talent.RITE_THIRST, Talent.RITE_LASTING, Talent.HEROIC_ENERGY };
		}
	}

	public static class Rite extends FlavourBuff {
		{ type = buffType.POSITIVE; }

		public float power, thirst;

		public void set( float power, float thirst ){
			this.power = power;
			this.thirst = thirst;
		}

		@Override public int icon(){ return BuffIndicator.RAGE; }
		@Override public float iconFadePercent(){ return Math.max(0, (18f - visualcooldown()) / 18f); }
		@Override public String desc(){ return Messages.get(this, "desc", Math.round(power*100), Math.round(thirst*100), dispTurns()); }

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("power", power);
			bundle.put("thirst", thirst);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			power = bundle.getFloat("power");
			thirst = bundle.getFloat("thirst");
		}
	}
}
