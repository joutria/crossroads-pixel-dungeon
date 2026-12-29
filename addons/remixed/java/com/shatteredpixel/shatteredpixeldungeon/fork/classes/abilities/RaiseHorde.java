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

import com.shatteredpixel.shatteredpixeldungeon.fork.classes.BoneMinion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;

/**
 * Necromancer: raises skeletons around him, beyond the grimoire's limit.
 * Lich: spectral legion, one more skeleton, and each one bursts into necrotic energy when destroyed.
 * Bone Lord: bone colossus, a single huge skeleton with three times the health and twice the damage.
 */
public class RaiseHorde extends ForkAbility {

	{
		baseChargeUse = 50f;
		iconIndex = 14;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.LICH, HeroSubClass.BONELORD};
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		ArrayList<Integer> spots = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int cell = hero.pos + n;
			if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) spots.add(cell);
		}
		if (spots.isEmpty()){
			GLog.w(Messages.get(this, "no_space"));
			return;
		}
		pay(armor, hero);

		int count = 2 + hero.pointsInTalent(Talent.GRAVE_CALL)/2;
		int kind = BoneMinion.NORMAL;
		if (is(hero, HeroSubClass.LICH)){
			count++;
			kind = BoneMinion.SPECTRAL;
		} else if (is(hero, HeroSubClass.BONELORD)){
			count = 1;
			kind = BoneMinion.COLOSSUS;
		}
		float hp = 1f + 0.15f*hero.pointsInTalent(Talent.BONE_PLATING);
		if (kind == BoneMinion.COLOSSUS) hp += 0.15f*hero.pointsInTalent(Talent.GRAVE_CALL);
		float dmg = 1f + 0.1f*hero.pointsInTalent(Talent.DEATHLY_VIGOR);

		for (int i = 0; i < count && !spots.isEmpty(); i++){
			int cell = spots.remove(Random.Int(spots.size()));
			BoneMinion minion = new BoneMinion();
			minion.setupAbility(hero, kind, hp, dmg);
			minion.pos = cell;
			GameScene.add(minion);
			ScrollOfTeleportation.appear(minion, cell);
			CellEmitter.get(cell).burst(Speck.factory(Speck.BONE), 6);
		}
		Sample.INSTANCE.play(Assets.Sounds.BONES);
		hero.sprite.operate(hero.pos);
		finish(hero);
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.GRAVE_CALL, Talent.BONE_PLATING, Talent.DEATHLY_VIGOR, Talent.HEROIC_ENERGY};
	}
}
