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
		int dmg = Random.NormalIntRange(1 + power/4, 4 + power/2);
		if (Dungeon.hero != null){
			dmg = Math.round(dmg * (1f + 0.15f*Dungeon.hero.pointsInTalent(Talent.BONELORD_LEGION)));
		}
		return dmg;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 2 + power/6);
	}

	@Override
	protected boolean act() {
		if (++decay >= 6){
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
		super.die(cause);
	}

	private static final String POWER = "power";
	private static final String DECAY = "decay";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(POWER, power);
		bundle.put(DECAY, decay);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		power = bundle.getInt(POWER);
		decay = bundle.getInt(DECAY);
	}
}
