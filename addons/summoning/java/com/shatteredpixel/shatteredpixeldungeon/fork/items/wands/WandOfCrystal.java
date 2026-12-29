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
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Collections;

/** From Summoning Pixel Dungeon: a crystal that shatters on impact, throwing shards at whoever is around. */
public class WandOfCrystal extends DamageWand {

	{
		image = ForkItemSprites.FORK_WAND_CRYSTAL;
	}

	@Override
	public int min( int lvl ){
		return 2 + lvl;
	}

	@Override
	public int max( int lvl ){
		return 7 + 4*lvl;
	}

	public static int shards( int lvl ){
		return Math.min(8, 3 + lvl/2);
	}

	@Override
	public void onZap( Ballistica bolt ) {
		int cell = bolt.collisionPos;
		Char main = Actor.findChar(cell);
		if (main != null){
			wandProc(main, chargesPerCast());
			main.damage(damageRoll(), this);
		} else {
			Dungeon.level.pressCell(cell);
		}
		Splash.at(cell, 0xFFE380E3, 8);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		if (Dungeon.level.solid[cell] && bolt.dist > 0) cell = bolt.path.get(bolt.dist-1);

		//shards look for the closest enemies in sight of the impact, up to 4 tiles away
		ArrayList<Char> near = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch != main && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()
					&& Dungeon.level.distance(cell, ch.pos) <= 4
					&& new Ballistica(cell, ch.pos, Ballistica.MAGIC_BOLT).collisionPos == ch.pos) near.add(ch);
		}
		final int from = cell;
		Collections.sort(near, (a, b) -> Dungeon.level.distance(from, a.pos) - Dungeon.level.distance(from, b.pos));
		int left = shards(buffedLvl());
		for (Char ch : near){
			if (left-- <= 0) break;
			if (curUser != null && curUser.sprite != null && curUser.sprite.parent != null){
				((MagicMissile) curUser.sprite.parent.recycle(MagicMissile.class)).reset(MagicMissile.LIGHT_MISSILE, from, ch.pos, null);
			}
			ch.damage(Math.round(damageRoll() * 0.6f), this);
		}
	}

	@Override
	public void fx( Ballistica bolt, Callback callback ) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.LIGHT_MISSILE, curUser.sprite, bolt.collisionPos, callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 25%, lvl 1 - 40%, lvl 2 - 50%
		float chance = (buffedLvl()+1f)/(buffedLvl()+4f) * procChanceMultiplier(attacker);
		if (Random.Float() >= chance) return;
		for (int n : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar(defender.pos + n);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) ch.damage(Math.max(1, damage/2), this);
		}
		Splash.at(defender.pos, 0xFFE380E3, 5);
	}

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "stats_desc", min(lvl), max(lvl), shards(lvl));
	}

	@Override
	public String upgradeStat2( int level ) {
		return Integer.toString(shards(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( Random.oneOf(0xE380E3, 0x9485C9) );
		particle.am = 0.5f;
		particle.setLifespan(1f);
		particle.speed.polar( Random.Float(PointF.PI2), 2f );
		particle.setSize( 1f, 2f );
		particle.radiateXY( 0.5f );
	}
}
