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

/**
 * Sorceress: stars fall on an area, hurting and dazzling enemies.
 * Astrologer: a constellation, one star on each of the 3 nearest enemies in sight.
 * Witch: acid rain, the area is left wrapped in corrosive gas.
 */
public class Starfall extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 8;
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
		if (!Dungeon.level.heroFOV[target]){
			GLog.w(Messages.get(this, "no_sight"));
			return;
		}
		pay(armor, hero);

		ArrayList<Integer> centers = new ArrayList<>();
		if (is(hero, HeroSubClass.ASTROLOGER)){
			for (Char ch : enemiesNear(hero.pos, 12)){
				if (centers.size() >= 3) break;
				centers.add(ch.pos);
			}
		}
		if (centers.isEmpty()) centers.add(target);

		hero.sprite.zap(target);
		for (int center : centers){
			strike(hero, center);
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		PixelScene.shake(2, 0.4f);
		finish(hero);
	}

	private void strike( Hero hero, int center ){
		boolean witch = is(hero, HeroSubClass.WITCH);
		float dmgMulti = 1f + 0.125f*hero.pointsInTalent(Talent.STAR_SHARDS);
		int blind = 2 + hero.pointsInTalent(Talent.DAZZLING_STARS);
		CellEmitter.center(center).burst(Speck.factory(Speck.STAR), 12);
		for (int n : PathFinder.NEIGHBOURS9){
			int cell = center + n;
			if (cell < 0 || cell >= Dungeon.level.length() || Dungeon.level.solid[cell]) continue;
			CellEmitter.get(cell).burst(SparkParticle.FACTORY, 3);
			if (witch){
				GameScene.add(Blob.seed(cell, 25, CorrosiveGas.class).setStrength(2 + hero.lvl/5));
			}
			Char ch = enemyAt(cell);
			if (ch == null) continue;
			ch.damage(Math.round(spellDamage(hero) * dmgMulti), this);
			if (ch.isAlive()){
				Buff.prolong(ch, Blindness.class, blind);
			} else if (hero.hasTalent(Talent.FALLING_FORTUNE)){
				refund(hero, 4f*hero.pointsInTalent(Talent.FALLING_FORTUNE));
			}
		}
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.STAR_SHARDS, Talent.DAZZLING_STARS, Talent.FALLING_FORTUNE, Talent.HEROIC_ENERGY};
	}
}
