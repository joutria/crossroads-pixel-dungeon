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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;

/** From Renewed Pixel Dungeon: swings faster the more enemies surround you. */
public class Cutlass extends MeleeWeapon {

	{
		image = ForkItemSprites.FORK_CUTLASS;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 2;
	}

	@Override
	public int max( int lvl ) {
		return 4*(tier+1) + lvl*(tier+1);
	}

	@Override
	protected float baseDelay( Char owner ) {
		float delay = super.baseDelay(owner);
		int near = 0;
		if (Dungeon.level != null){
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(owner.pos + n);
				if (ch != null && ch.alignment != owner.alignment && ch.alignment != Char.Alignment.NEUTRAL) near++;
			}
		}
		//1 enemy: 100%, 2: 83%, 3: 71%, 4 or more: 62% of the normal time
		return near < 2 ? delay : delay / (1f + 0.2f*Math.min(3, near-1));
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ) {
		beforeAbilityUsed(hero, null);
		Buff.prolong(hero, Scimitar.SwordDance.class, 3 + buffedLvl());
		hero.sprite.operate(hero.pos);
		hero.next();
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 4 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat( int level ) {
		return Integer.toString(4 + level);
	}
}
