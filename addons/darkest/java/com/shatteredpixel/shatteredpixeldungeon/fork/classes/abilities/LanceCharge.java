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

import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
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

import com.watabou.utils.BArray;
import com.watabou.utils.Callback;

/**
 * Exile: charges in a straight line, going through enemies and hitting all of them.
 * Lancer: impale, more damage and every enemy hit is pinned in place.
 * Drunkard: staggering charge, enemies hit are left dizzy and lash out at anyone near them.
 */
public class LanceCharge extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 11;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.LANCER, HeroSubClass.DRUNKARD};
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	private int range( Hero hero ){
		return 4 + hero.pointsInTalent(Talent.LONG_CHARGE);
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		if (target == null || target == hero.pos) return;
		if (hero.rooted){
			PixelScene.shake(1, 1f);
			return;
		}

		Ballistica path = new Ballistica(hero.pos, target, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
		int last = Math.min(path.dist, range(hero));
		int destIdx = -1;
		for (int i = last; i >= 1; i--){
			int cell = path.path.get(i);
			if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null){
				destIdx = i;
				break;
			}
		}
		if (destIdx < 0){
			GLog.w(Messages.get(this, "blocked"));
			return;
		}

		//everyone passed through, plus whoever blocks the end of the charge
		final ArrayList<Char> hit = new ArrayList<>();
		for (int i = 1; i <= Math.min(last, destIdx + 1); i++){
			if (i == destIdx) continue;
			Char ch = enemyAt(path.path.get(i));
			if (ch != null) hit.add(ch);
		}
		final int dest = path.path.get(destIdx);

		pay(armor, hero);
		ForkFx.dustTrail(path.path.subList(0, destIdx + 1));
		hero.busy();
		hero.sprite.jump(hero.pos, dest, 0.6f, 0.15f, new Callback() {
			@Override
			public void call() {
				hero.move(dest);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();

				float multi = 1f + 0.15f*hero.pointsInTalent(Talent.BRUTAL_CHARGE);
				if (is(hero, HeroSubClass.LANCER)) multi *= 1.5f;
				for (Char ch : hit){
					if (!ch.isAlive()) continue;
					int dmg = Math.max(1, Math.round(hero.damageRoll() * multi) - ch.drRoll());
					ch.damage(dmg, hero);
					if (ch.sprite != null) ch.sprite.bloodBurstA(hero.sprite.center(), dmg);
					if (!ch.isAlive()) continue;
					if (hero.hasTalent(Talent.TRAMPLING_CHARGE)){
						Buff.prolong(ch, Cripple.class, 2f*hero.pointsInTalent(Talent.TRAMPLING_CHARGE));
					}
					if (is(hero, HeroSubClass.LANCER)){
						Buff.prolong(ch, Roots.class, 3f);
					} else if (is(hero, HeroSubClass.DRUNKARD)){
						Buff.prolong(ch, Vertigo.class, 4f);
						if (!Char.hasProp(ch, Char.Property.BOSS)) Buff.prolong(ch, Amok.class, 3f);
					}
				}
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				PixelScene.shake(2, 0.3f);
				finish(hero);
			}
		});
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.LONG_CHARGE, Talent.BRUTAL_CHARGE, Talent.TRAMPLING_CHARGE, Talent.HEROIC_ENERGY};
	}
}
