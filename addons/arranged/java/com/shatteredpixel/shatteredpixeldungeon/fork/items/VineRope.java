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

package com.shatteredpixel.shatteredpixeldungeon.fork.items;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** From ARranged Pixel Dungeon: pulls you to a wall, or an enemy to you. Each tile of the way uses up one stretch. */
public class VineRope extends Item {

	public static final String AC_USE = "USE";

	{
		image = ForkItemSprites.FORK_VINE_ROPE;
		stackable = true;
		defaultAction = AC_USE;
		usesTargeting = true;
		bones = false;
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.VINE_ROPE);
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_USE)){
			curUser = hero;
			curItem = this;
			GameScene.selectCell(thrower);
		}
	}

	private final CellSelector.Listener thrower = new CellSelector.Listener(){
		@Override
		public void onSelect( Integer target ){
			if (target == null || !(Dungeon.level.visited[target] || Dungeon.level.mapped[target])) return;
			toss(Dungeon.hero, target);
		}
		@Override
		public String prompt(){
			return Messages.get(VineRope.class, "prompt");
		}
	};

	public void toss( Hero hero, int target ){
		//like the ethereal chains, it never takes you where you couldn't walk
		PathFinder.buildDistanceMap(target, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
		if (PathFinder.distance[hero.pos] == Integer.MAX_VALUE){
			GLog.w(Messages.get(this, "cant_reach"));
			return;
		}
		Ballistica path = new Ballistica(hero.pos, target, Ballistica.PROJECTILE);
		Char ch = Actor.findChar(path.collisionPos);
		if (ch != null && ch != hero) pull(hero, ch, path);
		else swing(hero, path.collisionPos);
	}

	private boolean spend( int tiles ){
		if (tiles <= 0 || tiles > quantity){
			GLog.w(Messages.get(this, tiles <= 0 ? "does_nothing" : "too_short", tiles));
			return false;
		}
		if (tiles == quantity) detachAll(Dungeon.hero.belongings.backpack);
		else quantity -= tiles;
		updateQuickslot();
		return true;
	}

	private void pull( Hero hero, Char enemy, Ballistica path ){
		if (Char.hasProp(enemy, Char.Property.IMMOVABLE)){
			GLog.w(Messages.get(this, "cant_pull"));
			return;
		}
		int best = enemy.pos;
		for (int i : path.subPath(1, path.dist)){
			if (!Dungeon.level.solid[i] && Actor.findChar(i) == null
					&& (!Char.hasProp(enemy, Char.Property.LARGE) || Dungeon.level.openSpace[i])){
				best = i;
				break;
			}
		}
		if (spend(Dungeon.level.distance(enemy.pos, best))) drag(hero, enemy, best);
	}

	private void swing( Hero hero, int cell ){
		if (hero.rooted){
			PixelScene.shake(1, 1f);
			GLog.w(Messages.get(this, "rooted"));
			return;
		}
		boolean wall = false;
		for (int n : PathFinder.NEIGHBOURS8) wall |= Dungeon.level.solid[cell + n];
		if (Dungeon.level.solid[cell] || !wall || !(Dungeon.level.passable[cell] || Dungeon.level.avoid[cell])){
			GLog.w(Messages.get(this, "no_grip"));
			return;
		}
		if (spend(Dungeon.level.distance(hero.pos, cell))) drag(hero, hero, cell);
	}

	private void drag( Hero hero, Char moved, int cell ){
		hero.busy();
		throwSound();
		Invisibility.dispel(hero);
		Catalog.countUse(getClass());
		Callback arrive = new Callback(){
			@Override
			public void call(){
				Actor.add(new Pushing(moved, moved.pos, cell, new Callback(){
					@Override
					public void call(){
						moved.pos = cell;
						Dungeon.level.occupyCell(moved);
						Dungeon.observe();
						GameScene.updateFog();
						hero.spendAndNext(1f);
					}
				}));
				hero.next();
			}
		};
		Chains rope = new Chains(hero.sprite.center(),
				moved == hero ? DungeonTilemap.raisedTileCenterToWorld(cell) : moved.sprite.center(), Effects.Type.CHAIN, arrive).tint(0x6FA83A);
		hero.sprite.parent.add(rope);
	}

	@Override
	public Item random(){
		quantity = Random.IntRange(8, 14);
		return this;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return 3 * quantity;
	}
}
