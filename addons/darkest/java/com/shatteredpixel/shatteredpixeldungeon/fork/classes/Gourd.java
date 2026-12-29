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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Darkest PD's Gourd: the Exile carries strong drink. A sip heals a little and makes him drunk:
 * he hits harder but aims worse. The Drunkard stays drunk longer, aims fine and dodges better.
 */
public class Gourd extends ClassArtifact {

	public static final String AC_DRINK = "DRINK";

	{
		image = ForkItemSprites.FORK_GOURD;
		defaultAction = AC_DRINK;
	}

	@Override
	protected int capFor( int lvl ) {
		int cap = 3 + lvl/4;
		Hero hero = com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
		if (hero != null && hero.subClass == HeroSubClass.DRUNKARD){
			cap += 1 + hero.pointsInTalent(Talent.DRUNK_DEEP_GOURD);
		}
		return cap;
	}

	@Override
	protected float turnsPerCharge( int lvl ) {
		return 80f * (1f - 0.04f*lvl);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) actions.add(AC_DRINK);
		return actions;
	}

	@Override
	public String status() {
		chargeCap = capFor(level()); //the drunkard's talent can raise it at any time
		return super.status();
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_DRINK)){
			chargeCap = capFor(level());
			if (!canUse(hero)) return;

			float healPct = 0.15f + 0.05f*hero.pointsInTalent(Talent.EXILE_HARD_DRINKER) + 0.01f*level();
			int heal = Math.max(1, Math.round(hero.HT * healPct));
			heal = Math.min(heal, hero.HT - hero.HP);
			if (heal > 0){
				hero.HP += heal;
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			}
			float dur = Drunk.DURATION * (hero.subClass == HeroSubClass.DRUNKARD ? 2f : 1f);
			Buff.prolong(hero, Drunk.class, dur);

			spendCharge(1);
			GLog.i( Messages.get(this, "drink") );
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			hero.spendAndNext(1f);
		}
	}

	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle(bundle);
		//the hero may not be loaded yet, so the drunkard's extra sips are checked again later
		charge = Math.min(bundle.getInt("charge"), 10);
	}

	public static class Drunk extends FlavourBuff {

		public static final float DURATION = 15f;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.VERTIGO;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight(1f, 0.6f, 0.1f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}
}
