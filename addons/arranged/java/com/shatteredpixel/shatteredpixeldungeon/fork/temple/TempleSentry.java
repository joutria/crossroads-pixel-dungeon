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

package com.shatteredpixel.shatteredpixeldungeon.fork.temple;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SentrySprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** The temple's sentries: like the ones in SPD's sentry rooms, but they come in groups, so each one stings less. */
public class TempleSentry extends SentryRoom.Sentry {

	private static final float WARMUP = 3.1f;
	private float charge = WARMUP;

	@Override
	protected boolean act(){
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()){
			spend(1f);
			return true;
		}
		//far from the hero there is nothing to look at
		if (Dungeon.level.distance(pos, hero.pos) > SIGHT){
			charge = WARMUP;
			spend(1f);
			return true;
		}
		Dungeon.level.updateFieldOfView(this, fieldOfView);
		throwItems();
		if (fieldOfView[hero.pos] && Dungeon.level.map[hero.pos] == Terrain.EMPTY_SP && hero.invisible <= 0
				&& !hero.belongings.lostInventory()){
			if (charge == WARMUP){
				((SentrySprite) sprite).charge();
				hero.interrupt();
			}
			if (charge > 0.001f) charge -= hero.cooldown();
			if (charge <= 0.001f){
				charge = 1f;
				sprite.zap(hero.pos);
				((SentrySprite) sprite).charge();
			}
		} else {
			charge = WARMUP;
			sprite.idle();
		}
		spend(Math.max(0.1f, hero.cooldown()));
		return true;
	}

	private static final int SIGHT = 16;

	@Override
	public void onZapComplete(){
		Hero hero = Dungeon.hero;
		if (hit(this, hero, true)){
			hero.damage(Random.NormalIntRange(1 + Dungeon.scalingDepth()/8, 3 + Dungeon.scalingDepth()/4), new Eye.DeathGaze());
			if (!hero.isAlive()){
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail(this);
				GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", name())));
			}
		} else {
			hero.sprite.showStatus(CharSprite.NEUTRAL, hero.defenseVerb());
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("temple_charge", charge);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		charge = bundle.getFloat("temple_charge");
	}
}
