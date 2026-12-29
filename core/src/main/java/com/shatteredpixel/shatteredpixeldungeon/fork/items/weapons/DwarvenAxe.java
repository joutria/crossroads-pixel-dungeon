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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** From Renewed Pixel Dungeon: heavy dwarven steel, so its weakest hits are still strong. */
public class DwarvenAxe extends MeleeWeapon {

	{
		image = ForkItemSprites.FORK_DWARVEN_AXE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.85f;

		tier = 4;
	}

	@Override
	public int min( int lvl ) {
		return 8 + 2*lvl;
	}

	@Override
	public int max( int lvl ) {
		return 21 + lvl*(tier+1);
	}

	@Override
	public int STRReq( int lvl ) {
		return super.STRReq(lvl) + 1;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	private int boost( int lvl ){
		return 6 + Math.round(1.5f*lvl);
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
