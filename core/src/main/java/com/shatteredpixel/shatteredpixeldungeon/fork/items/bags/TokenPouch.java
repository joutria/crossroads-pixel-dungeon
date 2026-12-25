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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoShard;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.EnchantEssence;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DwarfToken;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * A bag every hero starts with, for everything that works like a coin: relics, gems, enchantment runes, echo shards, dark
 * gold and dwarf tokens. A new kind of token only has to be added to holds(). Runs from before get it when they are opened.
 */
public class TokenPouch extends Bag {

	{
		image = ItemSpriteSheet.FORK_TOKEN_POUCH;
	}

	public static boolean holds( Item item ){
		return item instanceof Relic || item instanceof Gem || item instanceof EnchantEssence
				|| item instanceof EchoShard || item instanceof DarkGold || item instanceof DwarfToken
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake;
	}

	@Override
	public boolean canHold( Item item ) {
		return holds(item) && super.canHold(item);
	}

	//room for every gem of every grade and the stacking tokens; what does not fit stays in the backpack.
	//With the bigger backpack it is as big as the other bags
	@Override
	public int capacity(){
		return Math.max(20, 19 + ForkHooks.extraBackpackSlots());
	}

	//it comes for free with every hero, so it can't be left behind or sold
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		return actions;
	}

	@Override
	public int value() {
		return 0;
	}

	//small icon for tabs and buttons
	public static Image icon(){
		return new ItemSprite(ItemSpriteSheet.FORK_TOKEN_ICON);
	}

	//ForkHooks.levelSwitched. Nothing is added inside the vault, where the hero's own things are put away
	public static void check( Hero hero ){
		if (!ForkSettings.on(ForkSettings.Feature.TOKEN_POUCH)) return;
		if (Dungeon.level instanceof VaultLevel || hero.buff(LostInventory.class) != null) return;
		if (hero.belongings.getItem(TokenPouch.class) != null) return;
		//collecting a bag also moves what it can hold out of the backpack
		if (new TokenPouch().collect(hero.belongings.backpack) && Statistics.duration > 0){
			GLog.p(Messages.get(TokenPouch.class, "found"));
		}
	}
}
