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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.ForkClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ForkAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/** Armor abilities of the Doctor. */
public class DoctorAbilities {

	private static final HeroSubClass SURGEON = HeroSubClass.SURGEON, PLAGUE = HeroSubClass.PLAGUE_DOCTOR;

	/** One precise cut on a neighbour. Surgeon: kills outright if weak enough. Plague Doctor: infects, and it spreads. */
	public static class Operation extends ForkAbility {
		{
			baseChargeUse = 35f;
			iconIndex = 36;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ SURGEON, PLAGUE };
		}

		@Override
		public String targetingPrompt(){
			return Messages.get(this, "prompt");
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			if (target == null) return;
			Char ch = enemyAt(target);
			if (ch == null || !Dungeon.level.adjacent(hero.pos, ch.pos)){
				GLog.w(Messages.get(this, "too_far"));
				return;
			}
			pay(armor, hero);
			int dmg = Math.round(hero.damageRoll() * (2f + 0.2f*hero.pointsInTalent(Talent.OP_PRECISION)));
			if (is(hero, SURGEON) && !ModClasses.big(ch) && ch.HP < ch.HT*0.4f) dmg = ch.HP + ch.shielding();
			else dmg = Math.max(1, dmg - ch.drRoll()/2);
			ch.damage(dmg, hero);
			if (ch.sprite != null) ch.sprite.bloodBurstA(hero.sprite.center(), dmg);
			if (ch.isAlive()){
				if (hero.hasTalent(Talent.OP_CUT)) Buff.affect(ch, Bleeding.class).set(Math.max(2, dmg * 0.15f*hero.pointsInTalent(Talent.OP_CUT)));
			} else {
				refund(hero, 8f*hero.pointsInTalent(Talent.OP_RECOVERY));
			}
			if (is(hero, PLAGUE)){
				for (Char other : enemiesNear(target, 2)) Buff.affect(other, Poison.class).set(6 + hero.lvl/2);
				GameScene.add(Blob.seed(target, 50 + 4*hero.lvl, ToxicGas.class));
				Buff.prolong(hero, BlobImmunity.class, 5f);
			}
			hero.sprite.attack(target);
			Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.OP_PRECISION, Talent.OP_CUT, Talent.OP_RECOVERY, Talent.HEROIC_ENERGY };
		}
	}

	/** A cloud of toxic gas. Surgeon: sleeping gas. Plague Doctor: corrosive gas. */
	public static class PlagueCloud extends ForkAbility {
		{
			baseChargeUse = 35f;
			iconIndex = 37;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ SURGEON, PLAGUE };
		}

		@Override
		public String targetingPrompt(){
			return Messages.get(this, "prompt");
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			if (target == null) return;
			int cell = new Ballistica(hero.pos, target, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET).collisionPos;
			if (Dungeon.level.solid[cell]) return;
			pay(armor, hero);
			int size = 250 + 75*hero.pointsInTalent(Talent.CLOUD_SIZE);
			if (is(hero, SURGEON)){
				GameScene.add(Blob.seed(cell, size/2, ParalyticGas.class));
			} else if (is(hero, PLAGUE)){
				CorrosiveGas gas = Blob.seed(cell, size/2, CorrosiveGas.class);
				gas.setStrength(2 + hero.lvl/4, PlagueCloud.class);
				GameScene.add(gas);
			} else {
				GameScene.add(Blob.seed(cell, size, ToxicGas.class));
			}
			if (hero.hasTalent(Talent.CLOUD_WEAKNESS)){
				for (Char ch : enemiesNear(cell, 3)) Buff.prolong(ch, Weakness.class, 4f*hero.pointsInTalent(Talent.CLOUD_WEAKNESS));
			}
			Buff.prolong(hero, BlobImmunity.class, 8f + 4f*hero.pointsInTalent(Talent.CLOUD_MASK));
			hero.sprite.zap(cell);
			Sample.INSTANCE.play(Assets.Sounds.GAS);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.CLOUD_SIZE, Talent.CLOUD_WEAKNESS, Talent.CLOUD_MASK, Talent.HEROIC_ENERGY };
		}
	}

	/** Heals and cures. Surgeon: what is left over becomes a shield. Plague Doctor: poisoned blood, hits poison for a while. */
	public static class Elixir extends ForkAbility {
		{
			baseChargeUse = 50f;
			iconIndex = 38;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ SURGEON, PLAGUE };
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			pay(armor, hero);
			int heal = Math.round(hero.HT * (0.3f + 0.05f*hero.pointsInTalent(Talent.ELIXIR_DOSE)));
			int extra = heal - (hero.HT - hero.HP);
			PotionOfHealing.cure(hero);
			ModClasses.heal(hero, heal);
			if (is(hero, SURGEON)) ModClasses.shield(hero, Math.max(extra, Math.round(hero.HT * 0.1f)));
			if (is(hero, PLAGUE)) Buff.affect(hero, ForkClasses.VenomResidue.class).set(8);
			if (hero.hasTalent(Talent.ELIXIR_SHARE)){
				float part = 0.1f*hero.pointsInTalent(Talent.ELIXIR_SHARE);
				for (Char ch : ModClasses.alliesNear(hero.pos, 5)) ModClasses.heal(ch, Math.round(ch.HT * part));
			}
			if (hero.hasTalent(Talent.ELIXIR_RUSH)) Buff.prolong(hero, Haste.class, 1f + hero.pointsInTalent(Talent.ELIXIR_RUSH));
			hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 5);
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			hero.spendAndNext(Actor.TICK);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.ELIXIR_DOSE, Talent.ELIXIR_SHARE, Talent.ELIXIR_RUSH, Talent.HEROIC_ENERGY };
		}
	}
}
