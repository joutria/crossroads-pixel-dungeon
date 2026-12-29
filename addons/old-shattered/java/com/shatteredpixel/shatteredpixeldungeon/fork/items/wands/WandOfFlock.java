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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Restored from SPD before v0.3.0: summons a flock of magical sheep that block enemies.
 */
public class WandOfFlock extends Wand {

	{
		image = ForkItemSprites.WAND_FLOCK;

		collisionProperties = Ballistica.PROJECTILE;
	}

	public static int sheepCount( int lvl ){
		return 3 + lvl;
	}

	public static int duration( int lvl ){
		return 6 + 2*lvl;
	}

	@Override
	public void onZap( Ballistica bolt ) {
		int center = bolt.collisionPos;
		if (Dungeon.level.solid[center] && bolt.dist > 0){
			center = bolt.path.get(bolt.dist-1);
		}
		spawnSheep(center, sheepCount(buffedLvl()), duration(buffedLvl()));
		Sample.INSTANCE.play( Assets.Sounds.PUFF );
		Sample.INSTANCE.play( Assets.Sounds.SHEEP );
	}

	//places sheep on the free cells nearest to center
	public static int spawnSheep( int center, int count, float lifespan ){
		PathFinder.buildDistanceMap( center, BArray.not( Dungeon.level.solid, null ), 3 );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int d = 0; d <= 3; d++){
			ArrayList<Integer> ring = new ArrayList<>();
			for (int i = 0; i < PathFinder.distance.length; i++) {
				if (PathFinder.distance[i] == d) ring.add(i);
			}
			Random.shuffle(ring);
			cells.addAll(ring);
		}

		int placed = 0;
		for (int cell : cells){
			if (placed >= count) break;
			if (Dungeon.level.insideMap(cell)
					&& Actor.findChar(cell) == null
					&& !Dungeon.level.pit[cell]
					&& (Dungeon.level.passable[cell] || Dungeon.level.avoid[cell])) {
				Sheep sheep = new Sheep();
				sheep.initialize(lifespan);
				sheep.pos = cell;
				GameScene.add(sheep);
				Dungeon.level.occupyCell(sheep);
				CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 4);
				placed++;
			}
		}
		return placed;
	}

	@Override
	public void fx( Ballistica bolt, Callback callback ) {
		MagicMissile.boltFromChar( curUser.sprite.parent,
				MagicMissile.MAGIC_MISSILE,
				curUser.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 20%, lvl 1 - 33%, lvl 2 - 43%
		float procChance = (buffedLvl()+1f)/(buffedLvl()+5f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance){
			//a sheep pops up next to the enemy, hemming it in
			ArrayList<Integer> free = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				int cell = defender.pos + n;
				if (cell != attacker.pos && Actor.findChar(cell) == null
						&& Dungeon.level.passable[cell] && !Dungeon.level.pit[cell]){
					free.add(cell);
				}
			}
			if (!free.isEmpty()){
				int cell = Random.element(free);
				Sheep sheep = new Sheep();
				sheep.initialize(3);
				sheep.pos = cell;
				GameScene.add(sheep);
				Dungeon.level.occupyCell(sheep);
				CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 4);
				Sample.INSTANCE.play( Assets.Sounds.SHEEP );
			}
		}
	}

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "stats_desc", sheepCount(lvl), duration(lvl));
	}

	@Override
	public String upgradeStat1( int level ) {
		return Integer.toString(sheepCount(level));
	}

	@Override
	public String upgradeStat2( int level ) {
		return Integer.toString(duration(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( 0xFFFFFF );
		particle.am = 0.5f;
		particle.setLifespan(1.5f);
		particle.speed.polar( Random.Float(PointF.PI2), 1.5f );
		particle.acc.set( 0f, -1f );
		particle.setSize( 1.5f, 0.5f );
		particle.radiateXY( 1f );
	}
}
