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
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** From Renewed Pixel Dungeon: a tier 2 fist weapon, twice as fast. */
public class SpikedKnuckles extends MeleeWeapon {

	{
		image = ForkItemSprites.FORK_SPIKED_KNUCKLES;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.2f;

		tier = 2;
		DLY = 0.5f;
	}

	@Override
	public int max( int lvl ) {
		return 8 + lvl + lvl/2;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	private int boost( int lvl ){
		return 3 + Math.round(0.75f*lvl);
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ) {
		Sai.comboStrikeAbility(hero, target, 0, augment.damageFactor(boost(buffedLvl())), this);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", augment.damageFactor(boost(levelKnown ? buffedLvl() : 0)));
	}

	@Override
	public String upgradeAbilityStat( int level ) {
		return "+" + augment.damageFactor(boost(level));
	}
}
