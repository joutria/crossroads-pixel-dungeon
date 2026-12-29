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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * A skeleton raised by the Necromancer's grimoire. It follows you, fights on its own,
 * loses 1 health every few turns, and can be shattered into bone shards by the Bone Lord.
 */
public class BoneMinion extends DirectableAlly {

	{
		spriteClass = SkeletonSprite.class;
		HP = HT = 10;
		defenseSkill = 5;
		EXP = 0;
		properties.add(Property.UNDEAD);
		properties.add(Property.INORGANIC);
		immunities.add(ToxicGas.class);
		immunities.add(Poison.class);
	}

	private int power = 1;
	private int decay = 0;

	//armor ability variants
	public static final int NORMAL   = 0;
	public static final int SPECTRAL = 1; //lich: bursts into necrotic energy when destroyed
	public static final int COLOSSUS = 2; //bone lord: one huge skeleton
	public static final int ETERNAL  = 3; //bone lord: raised by death touch, never crumbles
	private int kind = NORMAL;
	private float dmgMulti = 1f;

	//used by the necromancer's armor abilities
	public void setupAbility( Hero hero, int kind, float hpMulti, float dmgMulti ){
		setup(hero, 0);
		this.kind = kind;
		this.dmgMulti = dmgMulti;
		if (kind == COLOSSUS){
			HT *= 3;
			this.dmgMulti *= 2f;
		}
		HT = Math.round(HT * hpMulti);
		HP = HT;
	}

	public int kind(){
		return kind;
	}

	@Override
	public com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite sprite() {
		com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite s = super.sprite();
		if (kind == COLOSSUS){
			s.scale.set(1.4f);
		} else if (kind == SPECTRAL){
			s.alpha(0.7f);
			s.tint(0.4f, 1f, 0.6f, 0.4f);
		} else if (kind == ETERNAL){
			s.tint(0.6f, 0.2f, 0.8f, 0.35f);
		}
		return s;
	}

	public void setup( Hero hero, int grimoireLevel ){
		power = hero.lvl + 2*grimoireLevel;
		HT = 8 + 2*hero.lvl + 2*grimoireLevel;
		HT = Math.round(HT * (1f + 0.2f*hero.pointsInTalent(Talent.NECRO_HARDY_MINIONS)));
		HP = HT;
		defenseSkill = 4 + hero.lvl;
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + power;
	}

	@Override
	public int damageRoll() {
		int dmg = Math.round(Random.NormalIntRange(1 + power/4, 4 + power/2) * dmgMulti);
		if (Dungeon.hero != null){
			dmg = Math.round(dmg * (1f + 0.15f*Dungeon.hero.pointsInTalent(Talent.BONELORD_LEGION)));
			dmg = Math.round(dmg * (1f + 0.15f*Dungeon.hero.pointsInTalent(Talent.NECRO_COMMANDER)));
		}
		return dmg;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Hero hero = Dungeon.hero;
		if (hero != null && hero.hasTalent(Talent.BONELORD_CRIPPLING_BONES)
				&& Random.Float() < 0.1f*hero.pointsInTalent(Talent.BONELORD_CRIPPLING_BONES)){
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(enemy,
					com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple.class, 2f);
		}
		return damage;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 2 + power/6);
	}

	@Override
	protected boolean act() {
		if (kind != ETERNAL && ++decay >= (kind == COLOSSUS ? 12 : 6)){
			decay = 0;
			HP--;
			if (HP <= 0){
				die(null);
				return true;
			}
		}
		return super.act();
	}

	@Override
	public void die( Object cause ) {
		Hero hero = Dungeon.hero;
		if (kind == SPECTRAL && Dungeon.level != null){
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(pos + n);
				if (ch != null && ch.alignment == Alignment.ENEMY){
					ch.damage(Random.NormalIntRange(power/3, power/2 + 3), this);
					com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(ch,
							com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness.class, 4f);
				}
			}
			if (sprite != null && sprite.visible) sprite.emitter().burst(
					com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle.UP, 12);
		}
		if (hero != null && hero.hasTalent(Talent.BONELORD_BONE_BURST) && Dungeon.level != null){
			int pts = hero.pointsInTalent(Talent.BONELORD_BONE_BURST);
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(pos + n);
				if (ch != null && ch.alignment == Alignment.ENEMY){
					ch.damage(Random.NormalIntRange(2*pts, 4*pts + power/3), this);
				}
			}
			if (sprite != null && sprite.visible) sprite.emitter().burst(Speck.factory(Speck.BONE), 10);
		}
		if (hero != null && hero.isAlive() && hero.hasTalent(Talent.NECRO_DARK_PACT) && hero.HP < hero.HT){
			int heal = Math.min(3*hero.pointsInTalent(Talent.NECRO_DARK_PACT), hero.HT - hero.HP);
			hero.HP += heal;
			if (hero.sprite != null) hero.sprite.showStatusWithIcon(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.POSITIVE,
					Integer.toString(heal), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
		}
		super.die(cause);
	}

	private static final String POWER = "power";
	private static final String DECAY = "decay";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(POWER, power);
		bundle.put(DECAY, decay);
		bundle.put("kind", kind);
		bundle.put("dmg_multi", dmgMulti);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		power = bundle.getInt(POWER);
		decay = bundle.getInt(DECAY);
		kind = bundle.getInt("kind");
		dmgMulti = bundle.contains("dmg_multi") ? bundle.getFloat("dmg_multi") : 1f;
	}
}
