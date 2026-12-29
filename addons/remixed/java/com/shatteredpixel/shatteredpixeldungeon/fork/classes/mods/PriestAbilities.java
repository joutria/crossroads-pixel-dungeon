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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.ForkAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/** Armor abilities of the High Priest. */
public class PriestAbilities {

	static final HeroSubClass EXORCIST = HeroSubClass.EXORCIST, ORACLE = HeroSubClass.ORACLE;

	/** Light in all directions. Exorcist: sets enemies on fire. Oracle: heals the hero and allies for each enemy hit. */
	public static class HolyNova extends ForkAbility {
		{
			baseChargeUse = 35f;
			iconIndex = 39;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ EXORCIST, ORACLE };
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			pay(armor, hero);
			int hits = 0;
			for (Char ch : enemiesNear(hero.pos, 3 + hero.pointsInTalent(Talent.NOVA_RADIUS))){
				float dmg = spellDamage(hero) * (1f + 0.15f*hero.pointsInTalent(Talent.NOVA_LIGHT));
				if (ModClasses.unholy(ch)) dmg *= 1.5f;
				if (ch.sprite != null) ch.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 5);
				ch.damage(Math.round(dmg), hero);
				hits++;
				if (!ch.isAlive()) continue;
				if (hero.hasTalent(Talent.NOVA_BLIND)) Buff.prolong(ch, Blindness.class, 1f + hero.pointsInTalent(Talent.NOVA_BLIND));
				if (is(hero, EXORCIST)) Buff.affect(ch, Burning.class).reignite(ch);
			}
			if (is(hero, ORACLE)){
				float part = 0.05f*Math.min(6, hits + 1);
				ModClasses.heal(hero, Math.round(hero.HT * part));
				for (Char ch : ModClasses.alliesNear(hero.pos, 6)) ModClasses.heal(ch, Math.round(ch.HT * part));
			}
			GameScene.flash(0x60FFFFCC);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			hero.sprite.operate(hero.pos);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.NOVA_RADIUS, Talent.NOVA_LIGHT, Talent.NOVA_BLIND, Talent.HEROIC_ENERGY };
		}
	}

	/** Holy ground around a spot. Exorcist: burns enemies that step on it. Oracle: heals whoever it protects. */
	public static class Sanctuary extends ForkAbility {
		{
			baseChargeUse = 50f;
			iconIndex = 40;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ EXORCIST, ORACLE };
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			pay(armor, hero);
			Buff.detach(hero, Haven.class);
			Buff.affect(hero, Haven.class).set(hero.pos, Dungeon.depth, Dungeon.branch,
					2 + hero.pointsInTalent(Talent.SANCTUARY_SIZE)/2,
					10 + 2*hero.pointsInTalent(Talent.SANCTUARY_TIME),
					0.4f + 0.05f*hero.pointsInTalent(Talent.SANCTUARY_PEACE));
			Sample.INSTANCE.play(Assets.Sounds.READ);
			hero.sprite.operate(hero.pos);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.SANCTUARY_SIZE, Talent.SANCTUARY_TIME, Talent.SANCTUARY_PEACE, Talent.HEROIC_ENERGY };
		}
	}

	/** The holy ground, carried by the hero that made it. */
	public static class Haven extends Buff {
		{ type = buffType.POSITIVE; }

		private int center, depth, branch, radius, left;
		public float guard;

		void set( int center, int depth, int branch, int radius, int turns, float guard ){
			this.center = center;
			this.depth = depth;
			this.branch = branch;
			this.radius = radius;
			this.left = turns;
			this.guard = guard;
			glow();
		}

		public boolean covers( Char ch ){
			return Dungeon.depth == depth && Dungeon.branch == branch && Dungeon.level.distance(center, ch.pos) <= radius;
		}

		@Override
		public boolean act(){
			if (--left <= 0 || Dungeon.depth != depth || Dungeon.branch != branch || !(target instanceof Hero)){
				detach();
				return true;
			}
			Hero hero = (Hero) target;
			if (hero.subClass == EXORCIST){
				for (Char ch : ModClasses.enemiesNear(center, radius)){
					ch.damage(Math.max(1, Random.NormalIntRange(4 + hero.lvl/2, 10 + hero.lvl) / 3), hero);
				}
			} else if (hero.subClass == ORACLE){
				if (covers(hero)) ModClasses.heal(hero, Math.max(1, hero.HT/40));
				for (Char ch : ModClasses.alliesNear(center, radius)) ModClasses.heal(ch, Math.max(1, ch.HT/40));
			}
			glow();
			spend(TICK);
			return true;
		}

		//a few sparks on the edge each turn, never a running emitter
		private void glow(){
			for (int i = 0; i < 4; i++){
				int cell = center + Random.IntRange(-radius, radius) + Dungeon.level.width()*Random.IntRange(-radius, radius);
				if (Dungeon.level.insideMap(cell) && Dungeon.level.heroFOV[cell] && !Dungeon.level.solid[cell]){
					CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 2);
				}
			}
		}

		@Override public int icon(){ return BuffIndicator.ARMOR; }
		@Override public void tintIcon( Image icon ){ icon.hardlight(1f, 1f, 0.5f); }
		@Override public String iconTextDisplay(){ return Integer.toString(left); }
		@Override public String desc(){ return Messages.get(this, "desc", Math.round(guard*100), left); }

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle(b);
			b.put("where", new int[]{ center, depth, branch, radius, left });
			b.put("guard", guard);
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle(b);
			int[] w = b.getIntArray("where");
			center = w[0]; depth = w[1]; branch = w[2]; radius = w[3]; left = w[4];
			guard = b.getFloat("guard");
		}
	}

	/** Lightning from above on one enemy. Exorcist: far worse for undead and demons. Oracle: the damage heals. */
	public static class Verdict extends ForkAbility {
		{
			baseChargeUse = 35f;
			iconIndex = 41;
		}

		@Override
		protected HeroSubClass[] forms(){
			return new HeroSubClass[]{ EXORCIST, ORACLE };
		}

		@Override
		public String targetingPrompt(){
			return Messages.get(this, "prompt");
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			if (target == null) return;
			Char first = enemyAt(target);
			if (first == null || !Dungeon.level.heroFOV[target]){
				GLog.w(Messages.get(this, "no_target"));
				return;
			}
			pay(armor, hero);
			int left = 1 + (hero.pointsInTalent(Talent.VERDICT_CHAIN) + 1)/2;
			float part = 1f;
			for (Char ch : enemiesNear(target, 4)){
				if (left-- <= 0) break;
				boolean unholy = ModClasses.unholy(ch);
				float dmg = 2f * spellDamage(hero) * (1f + 0.15f*hero.pointsInTalent(Talent.VERDICT_POWER)) * part;
				if (is(hero, EXORCIST) && unholy) dmg *= 2f;
				int before = ch.HP;
				if (ch.sprite != null){
					ch.sprite.parent.add(new Beam.SunRay(new PointF(ch.sprite.center().x, ch.sprite.center().y - 60), ch.sprite.center()));
				}
				ch.damage(Math.round(dmg), hero);
				if (is(hero, ORACLE)){
					int heal = Math.round((before - Math.max(0, ch.HP)) * 0.5f);
					ModClasses.heal(hero, Math.min(heal, hero.HT/3));
					for (Char ally : ModClasses.alliesNear(hero.pos, 6)) ModClasses.heal(ally, Math.min(heal, ally.HT/3));
				}
				if (ch.isAlive() && hero.hasTalent(Talent.VERDICT_MARK)) Buff.prolong(ch, Vulnerable.class, 3f*hero.pointsInTalent(Talent.VERDICT_MARK));
				part = 0.5f;
			}
			hero.sprite.zap(target);
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			finish(hero);
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.VERDICT_POWER, Talent.VERDICT_CHAIN, Talent.VERDICT_MARK, Talent.HEROIC_ENERGY };
		}
	}
}
