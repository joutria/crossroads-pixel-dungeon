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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Both Eyes of the Elder merged together. Each use picks one effect at random:
 * a death ray, the weakening gaze, a crippling stare, or (rarely) instant death for a non-boss.
 */
public class EyesOfElder extends DarkestArtifact {

	{
		image = ForkItemSprites.DARKEST_EYES_ELDER;
		levelCap = 10;
		chargeCap = 4;
		charge = chargeCap;
		unique = true;
	}

	@Override
	protected float turnsPerCharge() {
		return 50f;
	}

	@Override
	protected boolean targeted() {
		return true;
	}

	public int deathChance(){
		return 4 + level()/2;
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		if (cell == hero.pos) return false;
		float roll = Random.Float(100);
		Char target = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(cell);

		if (target != null && target != hero && roll < deathChance()
				&& !Char.hasProp(target, Char.Property.BOSS) && !Char.hasProp(target, Char.Property.MINIBOSS)){
			hero.sprite.zap(cell);
			target.sprite.emitter().burst(ShadowParticle.UP, 12);
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
			GLog.n( Messages.get(this, "doom", target.name()) );
			target.die(this);
		} else if (roll < 50 || target == null) {
			ElderEyes.deathRay(hero, cell, 5 + level(), 12 + 3*level(), this);
		} else if (roll < 80) {
			hero.sprite.zap(cell);
			ElderEyes.gaze(target, 8 + level());
			ElderEyes.handFollows(hero, target);
		} else {
			hero.sprite.zap(cell);
			ElderEyes.gaze(target, 4);
			ElderEyes.cripple(target, 6 + level());
			ElderEyes.handFollows(hero, target);
		}
		ElderEyes.mayActAlone(hero);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", deathChance()) + "\n\n" + ElderEyes.newtDesc() + "\n\n" + ElderEyes.wholeDesc();
	}
}
