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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/** What the Devourer's traits and passive talents do in a fight. Called from ModClasses; each does nothing for other heroes. */
public class Traits {

	private static boolean chance( int percent, Hero hero ){
		//a Chimera in a frenzy uses everything it has
		if (hero.subClass == HeroSubClass.CHIMERA && hero.buff(DevourAbilities.Frenzy.class) != null) percent *= 2;
		return percent > 0 && Random.Int(100) < percent;
	}

	private static boolean inWater( Char ch ){
		return Dungeon.level.water[ch.pos] && !ch.flying;
	}

	//ModClasses.attackProc: only blows that landed
	public static int attack( Belly b, Hero hero, Char enemy, int damage ){
		boolean melee = !(hero.belongings.attackingWeapon() instanceof MissileWeapon);
		float multi = 1f;

		//talents and size
		if (enemy.HP < enemy.HT*0.3f) multi += 0.15f*hero.pointsInTalent(Talent.DEV_JAWS);
		if (enemy instanceof Mob && b.learnt(Trait.of((Mob) enemy)) == Trait.MEALS.length) multi += 0.08f*hero.pointsInTalent(Talent.DEV_PREDATOR);
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger != null && hunger.hunger() >= Hunger.HUNGRY) multi += 0.08f*hero.pointsInTalent(Talent.DEV_EMPTY);
		multi += 0.03f*hero.pointsInTalent(Talent.CHIM_BLEND) * b.blends();
		Belly.Bulk bulk = hero.buff(Belly.Bulk.class);
		if (bulk != null) multi += bulk.size()*Belly.Bulk.POWER;
		DevourAbilities.Frenzy frenzy = hero.buff(DevourAbilities.Frenzy.class);
		if (frenzy != null) multi += frenzy.power;

		if (!melee) return Math.round(damage * multi);

		if (hero.HP < hero.HT * (b.blends(Trait.Blend.WAR_BLOOD) ? 0.6f : 0.4f)) multi += b.value(Trait.BRUTE) / 100f;
		if (inWater(hero)) multi += b.value(Trait.PIRANHA) / 100f;
		if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) multi += b.value(Trait.SHADE) / 100f;
		if (b.blends(Trait.Blend.VENOM) && enemy.buff(Poison.class) != null) multi += 0.2f;
		if (b.rank(Trait.EYE) > 0 && ++b.blows >= b.value(Trait.EYE)){
			b.blows = 0;
			multi += 0.5f;
			if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.WARNING, Messages.get(Belly.class, "gaze"));
			Sample.INSTANCE.play(Assets.Sounds.RAY);
		}
		damage = Math.round(damage * multi);

		float leech = b.value(Trait.BAT) / 100f;
		if (b.blends(Trait.Blend.THIRSTY_FIRE) && enemy.buff(Burning.class) != null) leech *= 1.75f;
		if (frenzy != null) leech += 0.1f;
		if (leech > 0) ModClasses.heal(hero, Math.round(Math.min(damage, enemy.HP) * leech));

		if (chance(b.value(Trait.GUARD), hero)) Buff.prolong(enemy, Cripple.class, 3f);
		if (chance(b.value(Trait.SPIDER), hero)) Buff.affect(enemy, Poison.class).set(3 + hero.lvl/4);
		if (chance(b.value(Trait.FIRE), hero)) Buff.affect(enemy, Burning.class).reignite(enemy, 4f);
		if (chance(b.value(Trait.FROST), hero)) Buff.prolong(enemy, Chill.class, 4f);
		if (chance(b.value(Trait.WARLOCK), hero)) Buff.prolong(enemy, Weakness.class, 5f);
		if (chance(b.value(Trait.CLAW), hero)) Buff.affect(enemy, Bleeding.class).set(Math.max(2, damage/3f));
		if (chance(b.value(Trait.ROOT), hero)) Buff.prolong(enemy, Roots.class, 2f);
		if (chance(b.value(Trait.THIEF) * (b.blends(Trait.Blend.TREASURE) ? 2 : 1), hero)) steal(hero, enemy);
		if (chance(b.value(Trait.SPARK), hero)){
			shock(hero, enemy);
			if (b.blends(Trait.Blend.LIVE_WATER) && inWater(hero)){
				for (Char ch : ModClasses.enemiesNear(hero.pos, 1)) if (ch != enemy) shock(hero, ch);
			}
		}
		Swallow swallow = Skills.get(hero, Swallow.class);
		if (swallow != null) swallow.afterBlow(hero, enemy);
		return damage;
	}

	private static void shock( Hero hero, Char enemy ){
		if (!enemy.isAlive()) return;
		if (enemy.sprite != null) enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 5);
		enemy.damage(Random.NormalIntRange(2, 4 + hero.lvl/2), new com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity());
	}

	//once from each enemy, gold most times
	private static void steal( Hero hero, Char enemy ){
		if (!(enemy instanceof Mob) || enemy.buff(Robbed.class) != null || !Belly.edible((Mob) enemy)) return;
		Buff.affect(enemy, Robbed.class);
		Item loot = Random.Int(8) == 0 ? Generator.random() : new Gold(Random.IntRange(5 + Dungeon.depth, 10 + 4*Dungeon.depth));
		if (loot == null) return;
		Heap h = Dungeon.level.drop(loot, hero.pos);
		if (h != null && h.sprite != null) h.sprite.drop();
		if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Belly.class, "stolen"));
	}

	public static class Robbed extends Buff {}

	//ModClasses.incomingDamage
	public static int hurt( Belly b, Hero hero, int dmg, Object src ){
		if (src instanceof Hunger) return dmg;
		if (hero.buff(Belly.Adapted.class) != null) dmg = Math.round(dmg * (1f - 0.1f*hero.pointsInTalent(Talent.CHIM_ADAPT)));
		Belly.Bulk bulk = hero.buff(Belly.Bulk.class);
		if (bulk != null) dmg = Math.round(dmg * (1f - 0.005f*bulk.size()*hero.pointsInTalent(Talent.GLUT_BULK)));
		if (src != null && AntiMagic.RESISTS.contains(src.getClass())) dmg = Math.round(dmg * (1f - b.value(Trait.SHAMAN) / 100f));

		if (src instanceof Char && src != hero){
			Char foe = (Char) src;
			if (b.rank(Trait.MONK) > 0 && b.focus <= 0){
				b.focus = b.value(Trait.MONK) / (b.blends(Trait.Blend.FLOW) ? 2 : 1);
				return dodge(hero);
			}
			if (Random.Int(100) < b.value(Trait.WRAITH) * (b.blends(Trait.Blend.PHANTOM) ? 2 : 1)) return dodge(hero);

			dmg = Math.round(dmg * (1f - b.value(Trait.GOLEM) / 100f));
			if (b.blends(Trait.Blend.PERMAFROST) && foe.buff(Chill.class) != null) dmg = Math.round(dmg * 0.8f);
			int shell = b.rank(Trait.CRAB), blocked = 0;
			if (shell > 0){
				blocked = Math.min(dmg, Random.NormalIntRange(0, shell * (1 + hero.lvl/8)));
				dmg -= blocked;
			}
			boolean close = Dungeon.level.adjacent(hero.pos, foe.pos);
			int spikes = Math.round(dmg * b.value(Trait.BONES) / 100f) + (b.blends(Trait.Blend.SPIKED_SHELL) ? blocked : 0);
			if (close && spikes > 0 && foe.isAlive()) foe.damage(spikes, hero);
			if (close && foe.isAlive() && chance(b.value(Trait.SWARM), hero)) Buff.prolong(foe, Blindness.class, 2f);
		}
		if (b.rank(Trait.SLIME) > 0){
			int soft = Math.round(hero.HT * b.value(Trait.SLIME) / 100f);
			if (dmg > soft) dmg = soft + (dmg - soft)/2;
		}
		return dmg;
	}

	private static int dodge( Hero hero ){
		if (hero.sprite != null) hero.sprite.showStatus(CharSprite.NEUTRAL, hero.defenseVerb());
		Sample.INSTANCE.play(Assets.Sounds.MISS);
		return 0;
	}

	public static float evasion( Hero hero ){
		Belly b = hero.buff(Belly.class);
		if (b == null) return 1f;
		float multi = 1f + b.value(Trait.SNAKE) / 100f;
		if (inWater(hero)) multi += b.value(Trait.PIRANHA) / 100f;
		return multi + 0.02f*hero.pointsInTalent(Talent.CHIM_INSTINCT)*b.active().size();
	}

	public static float stealth( Hero hero ){
		Belly b = hero.buff(Belly.class);
		return b == null ? 0 : b.rank(Trait.SHADE);
	}

	//a kill of anybody's, close by
	public static void killed( Belly b, Hero hero, Mob mob ){
		int souls = b.value(Trait.NECRO);
		if (souls > 0 && Dungeon.level.distance(hero.pos, mob.pos) <= 5) ModClasses.shield(hero, souls + hero.lvl/5);
	}
}
