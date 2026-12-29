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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

/**
 * Given to everybody who walks into the temple: pull it and you're back by the stairs, with the stone blocks
 * where they started. It means no chamber can ever lock you in. It stays behind when you leave.
 */
public class TempleThread extends Item {

	private static final String AC_PULL = "PULL";

	{
		image = ForkItemSprites.FORK_VINE_ROPE;
		unique = true;
		defaultAction = AC_PULL;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_PULL);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (!action.equals(AC_PULL) || !Temple.in()) return;
		TempleLevel level = (TempleLevel) Dungeon.level;
		if (ScrollOfTeleportation.teleportToLocation(hero, level.hall())){
			level.resetBlocks();
			com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.threadPulled();
			hero.spendAndNext(1f);
		}
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return new ItemSprite.Glowing(0xFFDD66);
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}
}
