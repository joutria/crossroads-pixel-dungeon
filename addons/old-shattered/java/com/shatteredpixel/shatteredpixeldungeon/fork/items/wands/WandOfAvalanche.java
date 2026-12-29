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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Restored from SPD before v0.3.0: brings down rocks around the target, damaging and stunning.
 */
public class WandOfAvalanche extends DamageWand {

	{
		image = ForkItemSprites.WAND_AVALANCHE;

		collisionProperties = Ballistica.MAGIC_BOLT;
	}

	@Override
	public int min( int lvl ){
		return 1 + lvl;
	}

	@Override
	public int max( int lvl ){
		return 4 + 2*lvl;
	}

	public static int radius( int lvl ){
		return lvl >= 4 ? 2 : 1;
	}

	public static float stunTurns( int lvl ){
		return 1 + lvl/3;
	}

	@Override
	public void onZap( Ballistica bolt ) {
		int center = bolt.collisionPos;
		if (Dungeon.level.solid[center] && bolt.dist > 0){
			center = bolt.path.get(bolt.dist-1);
		}
		int lvl = buffedLvl();

		PathFinder.buildDistanceMap( center, BArray.not( Dungeon.level.solid, null ), radius(lvl) );
		for (int cell = 0; cell < PathFinder.distance.length; cell++){
			if (PathFinder.distance[cell] == Integer.MAX_VALUE) continue;

			CellEmitter.get( cell ).start( Speck.factory( Speck.ROCK ), 0.07f, 3 );

			Char ch = Actor.findChar(cell);
			if (ch != null && ch != curUser && ch.alignment != Char.Alignment.ALLY){
				wandProc(ch, chargesPerCast());
				ch.damage(damageRoll(), this);
				if (ch.isAlive()){
					Paralysis.prolong(ch, Paralysis.class, stunTurns(lvl));
				}
			}
		}

		PixelScene.shake( 2, 0.5f );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
	}

	@Override
	public void fx( Ballistica bolt, Callback callback ) {
		MagicMissile.boltFromChar( curUser.sprite.parent,
				MagicMissile.EARTH,
				curUser.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 14%, lvl 1 - 25%, lvl 2 - 33%
		float procChance = (buffedLvl()+1f)/(buffedLvl()+7f) * procChanceMultiplier(attacker);
		if (defender.isAlive() && Random.Float() < procChance){
			CellEmitter.get( defender.pos ).start( Speck.factory( Speck.ROCK ), 0.07f, 3 );
			Paralysis.prolong(defender, Paralysis.class, 1f);
			Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.5f );
		}
	}

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "stats_desc", min(lvl), max(lvl), radius(lvl), (int)stunTurns(lvl));
	}

	@Override
	public String upgradeStat2( int level ) {
		return Integer.toString(radius(level));
	}

	@Override
	public String upgradeStat3( int level ) {
		return Integer.toString((int)stunTurns(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( 0x997755 );
		particle.am = 0.8f;
		particle.setLifespan(1.5f);
		particle.speed.set( Random.Float(-1f, 1f), 0f );
		particle.acc.set( 0f, 8f );
		particle.setSize( 1.5f, 1f );
		particle.radiateXY( 1f );
	}
}
