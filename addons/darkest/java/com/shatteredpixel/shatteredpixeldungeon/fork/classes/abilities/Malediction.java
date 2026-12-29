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

import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import java.util.ArrayList;

/**
 * Sorceress: curses one enemy, weakening, slowing and exposing it.
 * Astrologer: sealed fate, when the curse ends the target suffers again half of what it lost.
 * Witch: voodoo doll, if the target dies cursed, the curse jumps to the nearest enemy.
 */
public class Malediction extends ForkAbility {

	{
		baseChargeUse = 25f;
		iconIndex = 9;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.ASTROLOGER, HeroSubClass.WITCH};
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int targetedPos( Char user, int dst ) {
		return dst;
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		if (target == null) return;
		Char ch = enemyAt(target);
		if (ch == null || !Dungeon.level.heroFOV[target]){
			GLog.w(Messages.get(this, "no_target"));
			return;
		}
		pay(armor, hero);
		hero.sprite.zap(target);
		curse(hero, ch);
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
		finish(hero);
	}

	public static void curse( Hero hero, Char ch ){
		float dur = 6f + 2f*hero.pointsInTalent(Talent.LINGERING_HEX);
		Buff.prolong(ch, Weakness.class, dur);
		Buff.prolong(ch, Vulnerable.class, dur);
		Buff.prolong(ch, Slow.class, dur/2f);
		if (hero.hasTalent(Talent.CRIPPLING_HEX)){
			Buff.prolong(ch, Cripple.class, 2f*hero.pointsInTalent(Talent.CRIPPLING_HEX));
		}
		Mark mark = Buff.affect(ch, Mark.class, dur);
		mark.startHP = ch.HP;
		mark.fate = is(hero, HeroSubClass.ASTROLOGER);
		mark.doll = is(hero, HeroSubClass.WITCH);
		if (ch.sprite != null) ch.sprite.emitter().burst(ShadowParticle.CURSE, 10);
	}

	//tracks the curse for the subclass forms and the leech talent
	public static class Mark extends FlavourBuff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		int startHP;
		boolean fate;
		boolean doll;

		@Override
		public int icon() {
			return BuffIndicator.HEX;
		}

		@Override
		public void tintIcon( com.watabou.noosa.Image icon ) {
			icon.hardlight(0.7f, 0.2f, 1f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, 1f - visualcooldown() / 14f);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}

		@Override
		public void detach() {
			if (fate && target.isAlive()){
				int lost = startHP - target.HP;
				if (lost > 1){
					target.damage(lost/2, this);
					if (target.sprite != null) target.sprite.emitter().burst(Speck.factory(Speck.STAR), 10);
				}
			}
			fate = false;
			super.detach();
		}

		//called from ForkClasses.mobDied
		public void onDeath( Hero hero ){
			if (!doll) return;
			doll = false;
			for (Char next : enemiesNear(target.pos, 4)){
				if (next != target && next.buff(Mark.class) == null){
					curse(hero, next);
					if (target.sprite != null && next.sprite != null){
						target.sprite.parent.add(new Beam.LightRay(target.sprite.center(), next.sprite.center()));
					}
					break;
				}
			}
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put("start_hp", startHP);
			bundle.put("fate", fate);
			bundle.put("doll", doll);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			startHP = bundle.getInt("start_hp");
			fate = bundle.getBoolean("fate");
			doll = bundle.getBoolean("doll");
		}
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.LINGERING_HEX, Talent.HEX_LEECH, Talent.CRIPPLING_HEX, Talent.HEROIC_ENERGY};
	}
}
