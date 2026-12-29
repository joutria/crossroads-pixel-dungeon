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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;

/** From Renewed Pixel Dungeon: a massive blade on a pole that also catches everyone else next to you. */
public class Guandao extends MeleeWeapon {

	{
		image = ForkItemSprites.FORK_GUANDAO;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.7f;

		tier = 5;
		DLY = 1.5f;
	}

	@Override
	public int max( int lvl ) {
		return 40 + lvl*8;
	}

	@Override
	public int STRReq( int lvl ) {
		return super.STRReq(lvl) + 2;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		int sweep = Math.round(damage * 0.35f);
		if (sweep > 0){
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(attacker.pos + n);
				if (ch != null && ch != defender && ch.alignment == Char.Alignment.ENEMY && attacker.alignment == Char.Alignment.ALLY){
					ch.damage(sweep, this);
					ForkFx.sweep(attacker.pos, ch.pos);
				}
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	private int boost( int lvl ){
		return 10 + 2*lvl;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ) {
		Mace.heavyBlowAbility(hero, target, 1, augment.damageFactor(boost(buffedLvl())), this);
	}

	@Override
	public String abilityInfo() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "ability_desc", augment.damageFactor(min(lvl) + boost(lvl)), augment.damageFactor(max(lvl) + boost(lvl)));
	}

	@Override
	public String upgradeAbilityStat( int level ) {
		return augment.damageFactor(min(level) + boost(level)) + "-" + augment.damageFactor(max(level) + boost(level));
	}
}
