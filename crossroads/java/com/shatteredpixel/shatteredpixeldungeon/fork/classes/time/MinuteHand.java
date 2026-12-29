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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.time;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

/**
 * The Time Shifter's own weapon, the only one that doesn't age: the minute hand of a tower clock.
 * Its blows alternate between a weak tick and a strong tock (Hours), it grows with the hero up to tier 3,
 * and from there only scrolls and the sand of other weapons make it better (Hours.wind: no level gate, a rising price).
 */
public class MinuteHand extends MeleeWeapon {

	public static final int STRENGTH = 10;
	public static final int TIER_2 = 6, TIER_3 = 12; //hero levels

	public static final String AC_WIND = "TIME_WIND";

	{
		image = ForkItemSprites.FORK_MINUTE_HAND;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.9f;
		tier = 1;
		unique = true;
		bones = false;
	}

	//it lights up when the next blow is a tock. Hours refreshes the slots each time that changes
	@Override
	public int image(){
		return Hours.showsTock(Dungeon.hero) ? ForkItemSprites.FORK_MINUTE_HAND_TOCK : super.image();
	}

	private void grow(){
		int lvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
		tier = lvl >= TIER_3 ? 3 : lvl >= TIER_2 ? 2 : 1;
	}

	@Override
	public int min( int lvl ){
		grow();
		return super.min(lvl);
	}

	@Override
	public int max( int lvl ){
		grow();
		return super.max(lvl);
	}

	@Override
	public int STRReq( int lvl ){
		grow();
		return masteryPotionBonus ? STRENGTH - 2 : STRENGTH;
	}

	void wind(){
		//not upgrade(), which could wash away its enchantment
		level(level() + 1);
		updateQuickslot();
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		if (Hours.is(hero)) actions.add(AC_WIND);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_WIND) && Hours.is(hero)) WndSand.open(hero);
	}

	@Override
	public String statsInfo(){
		return Messages.get(this, "stats_desc", TIER_2, TIER_3, Hours.WINDING_MORE);
	}
}
