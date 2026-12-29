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

package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickRecipe;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.watabou.noosa.Group;

import java.util.ArrayList;

//A recipe of the alchemy guide, tapped at a pot, fills the pot with what the hero has of it (a long press still shows
//the item). Used to be written inside QuickRecipe.
public class RecipeFill {

	public static void tapped( QuickRecipe recipe, boolean fillable, Item item, ArrayList<Item> ingredients ){
		if (fillable) fillPot(recipe, ingredients);
		else ShatteredPixelDungeon.scene().addToFront(new WndInfoItem(item));
	}

	private static void fillPot( QuickRecipe recipe, ArrayList<Item> ingredients ){
		//find the window this is inside of and close it
		Group parent = recipe.parent;
		while (parent != null){
			if (parent instanceof Window){
				((Window) parent).hide();
				break;
			} else {
				parent = parent.parent;
			}
		}

		((AlchemyScene)ShatteredPixelDungeon.scene()).fill(ingredients);
	}
}
