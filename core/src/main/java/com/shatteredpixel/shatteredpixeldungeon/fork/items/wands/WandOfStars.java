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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * From Summoning Pixel Dungeon: each zap hangs a star in the air; zapping any star (for free) blows them all up.
 */
public class WandOfStars extends DamageWand {

	{
		image = ForkItemSprites.FORK_WAND_STARS;
		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	private boolean detonating = false;

	@Override
	public int min( int lvl ){
		return 3 + lvl;
	}

	@Override
	public int max( int lvl ){
		return 9 + 4*lvl;
	}

	public static int maxStars( int lvl ){
		return 3 + lvl/2;
	}

	private int targetCell( Hero owner, int target ){
		return new Ballistica(owner.pos, target, collisionProperties).collisionPos;
	}

	@Override
	public boolean tryToZap( Hero owner, int target ) {
		detonating = !cursed && Stars.at(targetCell(owner, target));
		return super.tryToZap(owner, target);
	}

	@Override
	protected int chargesPerCast() {
		return detonating ? 0 : super.chargesPerCast();
	}

	@Override
	public void onZap( Ballistica bolt ) {
		int cell = bolt.collisionPos;
		if (detonating){
			detonate();
			return;
		}
		if (Dungeon.level.solid[cell] && bolt.dist > 0) cell = bolt.path.get(bolt.dist-1);
		Stars stars = (Stars) Dungeon.level.blobs.get(Stars.class);
		if (stars != null && stars.count() >= maxStars(buffedLvl())){
			//no room for another one: the new star sets the others off
			GameScene.add(Blob.seed(cell, Stars.LIFE, Stars.class));
			detonate();
		} else if (!Stars.at(cell)){
			GameScene.add(Blob.seed(cell, Stars.LIFE, Stars.class));
		}
	}

	private void detonate(){
		Stars stars = (Stars) Dungeon.level.blobs.get(Stars.class);
		if (stars == null || stars.volume <= 0) return;
		HashMap<Char, Float> hit = new HashMap<>();
		for (int cell : stars.takeAll()){
			for (int n : PathFinder.NEIGHBOURS9){
				int c = cell + n;
				if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.STAR), 2);
				Char ch = Actor.findChar(c);
				if (ch != null && ch.alignment != Char.Alignment.ALLY){
					//every extra star on the same enemy adds half as much as the one before
					Float f = hit.get(ch);
					hit.put(ch, f == null ? 1f : f + (2f - f)*0.5f);
				}
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.8f, 1.4f);
		for (Char ch : hit.keySet()){
			wandProc(ch, 1);
			ch.damage(Math.round(damageRoll() * hit.get(ch)), this);
		}
	}

	@Override
	public void fx( Ballistica bolt, Callback callback ) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.SPECK + Speck.STAR, curUser.sprite, bolt.collisionPos, callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 25%, lvl 1 - 40%, lvl 2 - 50%
		float chance = (buffedLvl()+1f)/(buffedLvl()+4f) * procChanceMultiplier(attacker);
		if (Random.Float() < chance && !Stars.at(defender.pos)){
			GameScene.add(Blob.seed(defender.pos, Stars.LIFE, Stars.class));
		}
	}

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "stats_desc", min(lvl), max(lvl), maxStars(lvl));
	}

	@Override
	public String upgradeStat2( int level ) {
		return Integer.toString(maxStars(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( 0x6DE8E4 );
		particle.am = 0.6f;
		particle.setLifespan(1.2f);
		particle.speed.polar( Random.Float(PointF.PI2), 5f );
		particle.setSize( 0f, 3f );
		particle.radiateXY( Random.Float(1f) );
	}

	//the stars hanging on this floor. They don't spread, and burn out after a while
	public static class Stars extends Blob {

		public static final int LIFE = 60;

		public static boolean at( int cell ){
			return ForkBlobs.at(Stars.class, cell) > 0;
		}

		public int count(){
			int n = 0;
			if (ForkBlobs.live(this)){
				for (int c : cur) if (c > 0) n++;
			}
			return n;
		}

		public ArrayList<Integer> takeAll(){
			ArrayList<Integer> cells = new ArrayList<>();
			for (int c = 0; c < cur.length; c++) if (cur[c] > 0) cells.add(c);
			for (int c : cells) clear(c);
			return cells;
		}

		@Override
		protected void evolve() {
			int w = Dungeon.level.width();
			for (int i = area.top; i < area.bottom; i++){
				for (int j = area.left; j < area.right; j++){
					int cell = j + i*w;
					off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;
					volume += off[cell];
				}
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.start(Speck.factory(Speck.STAR), 0.15f, 0);
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}
	}
}
