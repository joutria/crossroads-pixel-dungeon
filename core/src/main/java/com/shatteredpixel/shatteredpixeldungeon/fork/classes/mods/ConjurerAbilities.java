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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ForkAbility;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Summon;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonedMinion;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/** Armor abilities of the Conjurer. */
public class ConjurerAbilities {

	private static final HeroSubClass REAVER = HeroSubClass.REAVER, OCCULTIST = HeroSubClass.OCCULTIST;

	/** Skeletons for a while. Reaver: they arrive enraged. Occultist: wraiths, more of them, that burst when they fall. */
	public static class GreatCall extends ForkAbility {
		{
			baseChargeUse = 50f;
			iconIndex = 42;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ REAVER, OCCULTIST };
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			boolean occult = is(hero, OCCULTIST);
			int amount = 2 + hero.pointsInTalent(Talent.CALL_NUMBERS)/2 + (occult ? 2 : 0);
			int come = ModClasses.callAllies(hero, occult ? Summon.WRAITH : Summon.SKELETON, amount,
					20 + 4*hero.pointsInTalent(Talent.CALL_TIME), hero.pointsInTalent(Talent.CALL_POWER));
			if (come == 0){
				GLog.w(Messages.get(this, "no_room"));
				return;
			}
			pay(armor, hero);
			if (is(hero, REAVER)){
				for (Char ch : ModClasses.alliesNear(hero.pos, 8)) Buff.prolong(ch, Adrenaline.class, 10f);
			}
			Sample.INSTANCE.play(Assets.Sounds.MELD);
			hero.sprite.operate(hero.pos);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.CALL_NUMBERS, Talent.CALL_POWER, Talent.CALL_TIME, Talent.HEROIC_ENERGY };
		}
	}

	/** Trades places with an ally. Reaver: strikes everyone around on arrival. Occultist: leaves a curse behind. */
	public static class SoulSwap extends ForkAbility {
		{
			baseChargeUse = 20f;
			iconIndex = 43;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ REAVER, OCCULTIST };
		}

		@Override
		public String targetingPrompt(){
			return Messages.get(this, "prompt");
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			if (target == null) return;
			Char ch = Actor.findChar(target);
			if (ch == null || ch == hero || ch.alignment != Char.Alignment.ALLY || !Dungeon.level.heroFOV[target]
					|| Char.hasProp(ch, Char.Property.IMMOVABLE)
					|| Dungeon.level.distance(hero.pos, target) > 6 + 2*hero.pointsInTalent(Talent.SWAP_REACH)){
				GLog.w(Messages.get(this, "no_target"));
				return;
			}
			if (hero.rooted){
				PixelScene.shake(1, 1f);
				return;
			}
			pay(armor, hero);
			int from = hero.pos, to = ch.pos;
			if (is(hero, OCCULTIST)){
				for (Char foe : enemiesNear(from, 2)){
					ModClasses.curse(foe, 8f);
					ModClasses.curse(foe, 8f);
				}
			}
			hero.pos = to;
			ch.pos = from;
			for (Char c : new Char[]{ hero, ch }){
				if (c.sprite == null) continue;
				c.sprite.interruptMotion();
				c.sprite.place(c.pos);
				CellEmitter.get(c.pos).burst(Speck.factory(Speck.LIGHT), 6);
			}
			Dungeon.level.occupyCell(ch);
			Dungeon.level.occupyCell(hero);
			Dungeon.observe();
			GameScene.updateFog();
			if (is(hero, REAVER)){
				for (Char foe : enemiesNear(hero.pos, 1)) foe.damage(Math.max(1, hero.damageRoll() - foe.drRoll()), hero);
			}
			if (hero.hasTalent(Talent.SWAP_GUARD)){
				float part = 0.04f*hero.pointsInTalent(Talent.SWAP_GUARD);
				ModClasses.shield(hero, Math.round(hero.HT * part));
				ModClasses.shield(ch, Math.round(ch.HT * part));
			}
			if (hero.hasTalent(Talent.SWAP_RUSH)) Buff.prolong(ch, Adrenaline.class, 2f*hero.pointsInTalent(Talent.SWAP_RUSH));
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.SWAP_REACH, Talent.SWAP_GUARD, Talent.SWAP_RUSH, Talent.HEROIC_ENERGY };
		}
	}

	/** Blows up one summon for the health it had. Reaver: heals with it. Occultist: a wraith rises from it. */
	public static class Sacrifice extends ForkAbility {
		{
			baseChargeUse = 25f;
			iconIndex = 44;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ REAVER, OCCULTIST };
		}

		@Override
		public String targetingPrompt(){
			return Messages.get(this, "prompt");
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			if (target == null) return;
			Char ch = Actor.findChar(target);
			if (!(ch instanceof SummonedMinion) || !Dungeon.level.heroFOV[target]){
				GLog.w(Messages.get(this, "no_target"));
				return;
			}
			pay(armor, hero);
			SummonedMinion m = (SummonedMinion) ch;
			int power = Math.round((m.HP + hero.lvl) * (0.8f + 0.15f*hero.pointsInTalent(Talent.SACRIFICE_BLAST)));
			SummonStaff staff = SummonStaff.carried(hero, m.kind());
			m.fade();
			for (Char foe : enemiesNear(target, 1 + (hero.pointsInTalent(Talent.SACRIFICE_RADIUS) + 1)/2)){
				foe.damage(Math.max(1, power - foe.drRoll()), hero);
			}
			if (is(hero, REAVER)) ModClasses.heal(hero, Math.min(power/2, hero.HT/4));
			if (is(hero, OCCULTIST)) SummonedMinion.appear(Summon.WRAITH, hero.lvl/5 + 2, target).guest(20);
			if (staff != null) staff.recharge(0.2f*hero.pointsInTalent(Talent.SACRIFICE_RETURN));
			CellEmitter.get(target).burst(ShadowParticle.UP, 12);
			PixelScene.shake(2, 0.3f);
			hero.sprite.zap(target);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.SACRIFICE_BLAST, Talent.SACRIFICE_RADIUS, Talent.SACRIFICE_RETURN, Talent.HEROIC_ENERGY };
		}
	}
}
