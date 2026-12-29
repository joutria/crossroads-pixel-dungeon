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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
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
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** From Summoning Pixel Dungeon: leaves a stinking cloud that slows and wears down enemies, but not you. */
public class WandOfStench extends Wand {

	{
		image = ForkItemSprites.FORK_WAND_STENCH;
		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	public static int volume( int lvl ){
		return 40 + 12*lvl;
	}

	public static int damage( int lvl ){
		return 1 + (lvl+1)/2;
	}

	@Override
	public void onZap( Ballistica bolt ) {
		int cell = bolt.collisionPos;
		if (Dungeon.level.solid[cell] && bolt.dist > 0) cell = bolt.path.get(bolt.dist-1);
		Miasma gas = Blob.seed(cell, volume(buffedLvl()), Miasma.class);
		gas.setStrength(damage(buffedLvl()));
		GameScene.add(gas);
		CellEmitter.get(cell).burst(Speck.factory(Speck.STENCH), 8);
		for (int n : PathFinder.NEIGHBOURS9){
			Char ch = Actor.findChar(bolt.collisionPos + n);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) wandProc(ch, chargesPerCast());
		}
		Sample.INSTANCE.play(Assets.Sounds.GAS);
	}

	@Override
	public void fx( Ballistica bolt, Callback callback ) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.POISON, curUser.sprite, bolt.collisionPos, callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 25%, lvl 1 - 40%, lvl 2 - 50%
		float chance = (buffedLvl()+1f)/(buffedLvl()+4f) * procChanceMultiplier(attacker);
		if (Random.Float() < chance){
			Miasma gas = Blob.seed(defender.pos, 12 + 2*buffedLvl(), Miasma.class);
			gas.setStrength(damage(buffedLvl()));
			GameScene.add(gas);
		}
	}

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "stats_desc", volume(lvl), damage(lvl));
	}

	@Override
	public String upgradeStat1( int level ) {
		return Integer.toString(damage(level));
	}

	@Override
	public String upgradeStat2( int level ) {
		return Integer.toString(volume(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( ColorMath.random(0x04733A, 0x009548) );
		particle.am = 0.75f;
		particle.setLifespan( 1.25f );
		particle.acc.set( 0, -30 );
		particle.setSize( 0.5f, 4f );
		particle.shuffleXY( 1f );
	}

	public static class Miasma extends Blob {

		private int strength = 1;

		public void setStrength( int s ){
			strength = Math.max(strength, s);
		}

		@Override
		protected void evolve() {
			super.evolve();
			if (volume <= 0){
				strength = 1;
				return;
			}
			int w = Dungeon.level.width();
			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					int cell = i + j*w;
					if (off[cell] <= 0) continue;
					Char ch = Actor.findChar(cell);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY && !ch.isImmune(getClass())){
						ch.damage(strength, this);
						if (ch.isAlive()) Buff.prolong(ch, Cripple.class, 2f);
					}
				}
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.STENCH), 0.4f);
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put("strength", strength);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			strength = Math.max(1, bundle.getInt("strength"));
		}
	}
}
