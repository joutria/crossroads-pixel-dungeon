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

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.BArray;

/**
 * Elf: the forest answers. Vines hold every enemy nearby and tall grass grows around the Elf.
 * Scout: ambush, the Elf vanishes into the grass and moves faster.
 * Shaman: healing grove, the grove heals the Elf and allies and hardens their skin.
 */
public class ForestCall extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 18;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.SCOUT, HeroSubClass.SHAMAN};
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		pay(armor, hero);
		int radius = 2 + hero.pointsInTalent(Talent.VINE_REACH)/2;
		float rootTime = 3f + hero.pointsInTalent(Talent.LASTING_ROOTS);
		int thorns = hero.pointsInTalent(Talent.THORNY_VINES);

		PathFinder.buildDistanceMap(hero.pos, BArray.not(Dungeon.level.solid, null), radius);
		for (int cell = 0; cell < PathFinder.distance.length; cell++){
			if (PathFinder.distance[cell] == Integer.MAX_VALUE) continue;
			int t = Dungeon.level.map[cell];
			if ((t == Terrain.EMPTY || t == Terrain.GRASS || t == Terrain.EMBERS || t == Terrain.EMPTY_DECO)
					&& (Actor.findChar(cell) == null || cell == hero.pos)){
				Dungeon.level.set(cell, Terrain.HIGH_GRASS);
				GameScene.updateMap(cell);
			}
			CellEmitter.get(cell).burst(LeafParticle.LEVEL_SPECIFIC, 3);
			Char ch = Actor.findChar(cell);
			if (isEnemy(ch) && !ch.flying){
				Buff.prolong(ch, Roots.class, rootTime);
				if (thorns > 0) ch.damage(Random.NormalIntRange(2*thorns, 5*thorns), this);
			} else if (ch != null && ch != hero && ch.alignment == Char.Alignment.ALLY
					&& is(hero, HeroSubClass.SHAMAN)){
				Buff.affect(ch, Healing.class).setHeal(Math.round(ch.HT*0.3f), 0.25f, 0);
			}
		}

		if (is(hero, HeroSubClass.SCOUT)){
			Buff.affect(hero, Invisibility.class, 5f);
			Buff.prolong(hero, Haste.class, 3f);
		} else if (is(hero, HeroSubClass.SHAMAN)){
			Buff.affect(hero, Healing.class).setHeal(Math.round(hero.HT*0.3f), 0.25f, 0);
			Barkskin.conditionallyAppend(hero, 2 + hero.lvl/3, 3);
		}

		Sample.INSTANCE.play(Assets.Sounds.PLANT);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.VINE_REACH, Talent.THORNY_VINES, Talent.LASTING_ROOTS, Talent.HEROIC_ENERGY};
	}
}
