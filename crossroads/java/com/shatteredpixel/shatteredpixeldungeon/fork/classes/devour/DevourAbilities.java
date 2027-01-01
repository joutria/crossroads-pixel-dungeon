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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ForkAbility;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class DevourAbilities {

	private static final HeroSubClass CHIMERA = HeroSubClass.CHIMERA, GLUTTON = HeroSubClass.GLUTTON;

	private static abstract class DevourAbility extends ForkAbility {

		//each point takes 10% off the cost for a few turns after a meal
		protected abstract Talent cheaper();

		@Override
		public float chargeUse( Hero hero ){
			float cost = super.chargeUse(hero);
			Belly b = hero.hasTalent(cheaper()) ? Belly.of(hero) : null;
			return b != null && b.justAte() ? cost * (1f - 0.1f*hero.pointsInTalent(cheaper())) : cost;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ CHIMERA, GLUTTON };
		}
	}

	/** Blows are stronger and heal, and whoever dies close by is eaten at once. Chimera: traits work twice as often. Glutton: grows. */
	public static class FeedingFrenzy extends DevourAbility {
		{
			baseChargeUse = 40f;
			iconIndex = 55;
		}

		@Override
		protected Talent cheaper(){
			return Talent.FRENZY_CHEAP;
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			pay(armor, hero);
			//one more because using it takes a turn
			Buff.prolong(hero, Frenzy.class, 7f + hero.pointsInTalent(Talent.FRENZY_LONG));
			hero.buff(Frenzy.class).power = 0.2f + 0.05f*hero.pointsInTalent(Talent.FRENZY_STRONG);
			if (is(hero, GLUTTON)) Buff.affect(hero, Belly.Bulk.class).grow(3);
			CellEmitter.center(hero.pos).start(Speck.factory(Speck.SCREAM), 0.3f, 3);
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE, 1f, 0.7f);
			hero.sprite.operate(hero.pos);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.FRENZY_LONG, Talent.FRENZY_STRONG, Talent.FRENZY_CHEAP, Talent.HEROIC_ENERGY };
		}
	}

	/** Stomach acid on everyone around the aimed cell. Chimera: with what its traits carry. Glutton: with all its bulk. */
	public static class Spew extends DevourAbility {
		{
			baseChargeUse = 30f;
			iconIndex = 56;
		}

		@Override
		protected Talent cheaper(){
			return Talent.SPEW_CHEAP;
		}

		@Override
		public String targetingPrompt(){
			return Messages.get(this, "prompt");
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			if (target == null) return;
			Ballistica line = new Ballistica(hero.pos, target, Ballistica.PROJECTILE);
			int cell = line.dist > 5 ? line.path.get(5) : line.collisionPos;
			ArrayList<Char> foes = enemiesNear(cell, 1 + (hero.pointsInTalent(Talent.SPEW_WIDE) + 1)/2);
			if (foes.isEmpty()){
				GLog.w(Messages.get(this, "no_target"));
				return;
			}
			pay(armor, hero);
			float power = 1f + 0.15f*hero.pointsInTalent(Talent.SPEW_STRONG);
			if (is(hero, GLUTTON) && hero.buff(Belly.Bulk.class) != null) power += 0.12f*hero.buff(Belly.Bulk.class).empty();
			Belly b = is(hero, CHIMERA) ? Belly.of(hero) : null;
			for (Char ch : foes){
				CellEmitter.get(ch.pos).burst(Speck.factory(Speck.STEAM), 6);
				Buff.affect(ch, Ooze.class).set(8f + 2f*hero.pointsInTalent(Talent.SPEW_WIDE));
				if (b != null){
					if (b.rank(Trait.FIRE) > 0) Buff.affect(ch, Burning.class).reignite(ch);
					if (b.rank(Trait.FROST) > 0) Buff.prolong(ch, Chill.class, 5f);
					if (b.rank(Trait.SPIDER) > 0) Buff.affect(ch, Poison.class).extend(4 + hero.lvl/4);
				}
				ch.damage(Math.round(spellDamage(hero) * power), this);
			}
			Sample.INSTANCE.play(Assets.Sounds.GAS, 1f, 0.7f);
			hero.sprite.zap(cell);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.SPEW_WIDE, Talent.SPEW_STRONG, Talent.SPEW_CHEAP, Talent.HEROIC_ENERGY };
		}
	}

	/** Pulls an enemy to the hero's side. Chimera: easier to hurt. Glutton: swallowed there and then if it is weak enough. */
	public static class LongTongue extends DevourAbility {
		{
			baseChargeUse = 25f;
			iconIndex = 57;
		}

		@Override
		protected Talent cheaper(){
			return Talent.TONGUE_CHEAP;
		}

		@Override
		public String targetingPrompt(){
			return Messages.get(this, "prompt");
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			if (target == null) return;
			Char foe = enemyAt(target);
			if (foe == null || !Dungeon.level.heroFOV[target]
					|| Dungeon.level.distance(hero.pos, target) > 5 + hero.pointsInTalent(Talent.TONGUE_FAR)){
				GLog.w(Messages.get(this, "no_target"));
				return;
			}
			Ballistica line = new Ballistica(hero.pos, target, Ballistica.PROJECTILE);
			int to = line.path.size() > 1 ? line.path.get(1) : target;
			int at = target; //both are Integers, and != would compare the objects
			boolean near = Dungeon.level.adjacent(hero.pos, target);
			if (line.collisionPos != at || Char.hasProp(foe, Char.Property.IMMOVABLE)
					|| !near && (Dungeon.level.solid[to] || Dungeon.level.pit[to] || Char.hasProp(foe, Char.Property.LARGE) && !Dungeon.level.openSpace[to])){
				GLog.w(Messages.get(this, "cant_pull"));
				return;
			}
			pay(armor, hero);
			if (!near){
				int from = foe.pos;
				foe.pos = to;
				Actor.add(new Pushing(foe, from, to));
				Dungeon.level.occupyCell(foe);
				Dungeon.observe();
			}
			if (foe.isAlive()) foe.damage(Math.max(1, spellDamage(hero)/2), hero);
			if (foe.isAlive()){
				Buff.prolong(foe, Cripple.class, 2f + 2f*hero.pointsInTalent(Talent.TONGUE_STICKY));
				if (is(hero, CHIMERA)) Buff.prolong(foe, Vulnerable.class, 5f);
				if (is(hero, GLUTTON) && Swallow.fits(hero, foe)) Belly.of(hero).swallow((Mob) foe);
			}
			Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.5f);
			hero.sprite.zap(target);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.TONGUE_FAR, Talent.TONGUE_STICKY, Talent.TONGUE_CHEAP, Talent.HEROIC_ENERGY };
		}
	}

	//what it does is in Traits.attack and Belly.mobDied
	public static class Frenzy extends FlavourBuff {

		float power = 0.2f;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.FURY;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(1f, 0.2f, 0.3f);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("power", power);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			power = bundle.getFloat("power");
		}
	}
}
