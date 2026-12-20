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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.fork.classes.Gourd;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;

/**
 * Exile: a long swig that heals and hardens the skin.
 * Lancer: firm stance, the next 3 attacks always hit and deal 50% more damage.
 * Drunkard: epic binge, twice the healing, gets drunk and takes half damage for a few turns.
 */
public class LastDrink extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 13;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.LANCER, HeroSubClass.DRUNKARD};
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		pay(armor, hero);

		float pct = 0.25f + 0.05f*hero.pointsInTalent(Talent.DEEP_DRINK);
		if (is(hero, HeroSubClass.DRUNKARD)) pct *= 2f;
		int heal = Math.min(Math.round(hero.HT * pct), hero.HT - hero.HP);
		if (heal > 0){
			hero.HP += heal;
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
		}
		Barkskin.conditionallyAppend(hero, 2 + hero.lvl/3 + 2*hero.pointsInTalent(Talent.IRON_HIDE), 2);

		if (hero.hasTalent(Talent.SECOND_WIND)){
			Buff.prolong(hero, Haste.class, hero.pointsInTalent(Talent.SECOND_WIND));
		}

		if (is(hero, HeroSubClass.LANCER)){
			Buff.affect(hero, FirmStance.class).hits = 3;
		} else if (is(hero, HeroSubClass.DRUNKARD)){
			Buff.prolong(hero, Gourd.Drunk.class, Gourd.Drunk.DURATION);
			Buff.prolong(hero, StoneDrunk.class, 6f);
		}

		hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 5);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
	}

	//lancer form: checked in ForkClasses.accuracyMulti and attackProc
	public static class FirmStance extends Buff {

		{
			type = buffType.POSITIVE;
		}

		public int hits = 3;

		public void use(){
			if (--hits <= 0) detach();
		}

		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon( com.watabou.noosa.Image icon ) {
			icon.hardlight(1f, 0.85f, 0.3f);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(hits);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", hits);
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put("hits", hits);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			hits = bundle.getInt("hits");
		}
	}

	//drunkard form: checked in ForkClasses.incomingDamage
	public static class StoneDrunk extends FlavourBuff {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon( com.watabou.noosa.Image icon ) {
			icon.hardlight(1f, 0.6f, 0.1f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (6f - visualcooldown()) / 6f);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.DEEP_DRINK, Talent.IRON_HIDE, Talent.SECOND_WIND, Talent.HEROIC_ENERGY};
	}
}
