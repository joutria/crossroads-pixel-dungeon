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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.Books;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.SpellBook;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RewardParcel;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/** Waits on the pedestal in the temple's last hall: picking it up lets you choose one of several rewards. */
public class TempleTreasure extends Item {
	{
		image = ItemSpriteSheet.LOCKED_CHEST;
		unique = true;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ){
		GameScene.pickUp(this, pos);
		Sample.INSTANCE.play(Assets.Sounds.MASTERY);
		hero.spendAndNext(pickupDelay());
		Temple.finished();
		final ArrayList<Item> rewards = rewards();
		final String title = Messages.titleCase(name()), text = Messages.get(this, "pick");
		Game.runOnRenderThread(new Callback(){
			@Override
			public void call(){
				RewardParcel.offer(new ItemSprite(ItemSpriteSheet.LOCKED_CHEST), title, text, rewards);
			}
		});
		return true;
	}

	//deeper temples give better things
	public static ArrayList<Item> rewards(){
		int plus = 1 + Dungeon.scalingDepth()/12;
		ArrayList<Item> rewards = new ArrayList<>();
		rewards.add(good(Generator.random(Generator.Category.RING), plus));
		rewards.add(good(Generator.random(Generator.Category.WAND), plus));
		Item artifact = Generator.random(Generator.Category.ARTIFACT);
		if (artifact != null) rewards.add(good(artifact, 0));
		if (SpellBook.on()) rewards.add(Books.random());
		return rewards;
	}

	private static Item good( Item i, int plus ){
		i.cursed = false;
		if (plus > 0) i.level(plus);
		i.identify(false);
		return i;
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
