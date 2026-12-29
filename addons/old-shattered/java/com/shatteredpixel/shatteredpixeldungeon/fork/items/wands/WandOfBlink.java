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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * Restored from SPD before v0.3.0: teleports the user a short distance along the bolt.
 */
public class WandOfBlink extends Wand {

	{
		image = ForkItemSprites.WAND_BLINK;

		collisionProperties = Ballistica.PROJECTILE;
	}

	public static int range( int lvl ){
		return 4 + 2*lvl;
	}

	//the cell the user will land on, or the user's own cell if there is nowhere to go
	private int landingCell( Ballistica bolt ){
		int dist = Math.min(bolt.dist, range(buffedLvl()));
		while (dist > 0){
			int cell = bolt.path.get(dist);
			Char ch = Actor.findChar(cell);
			if ((ch == null || ch == curUser)
					&& (Dungeon.level.passable[cell] || Dungeon.level.avoid[cell])){
				return cell;
			}
			dist--;
		}
		return bolt.sourcePos;
	}

	@Override
	public void onZap( Ballistica bolt ) {
		int cell = landingCell(bolt);
		if (cell == curUser.pos) return;
		ScrollOfTeleportation.teleportToLocation(curUser, cell);
	}

	@Override
	public void fx( Ballistica bolt, Callback callback ) {
		MagicMissile.boltFromChar( curUser.sprite.parent,
				MagicMissile.BEACON,
				curUser.sprite,
				landingCell(bolt),
				callback);
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 20%, lvl 1 - 33%, lvl 2 - 43%
		float procChance = (buffedLvl()+1f)/(buffedLvl()+5f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance){
			Buff.prolong(attacker, Haste.class, 2f * Math.max(1f, procChance));
		}
	}

	@Override
	public String statsDesc() {
		if (levelKnown)
			return Messages.get(this, "stats_desc", range(buffedLvl()));
		else
			return Messages.get(this, "stats_desc", range(0));
	}

	@Override
	public String upgradeStat1( int level ) {
		return Integer.toString(range(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( 0xCC88FF );
		particle.am = 0.6f;
		particle.setLifespan(0.8f);
		particle.speed.polar( Random.Float(PointF.PI2), 6f );
		particle.setSize( 1f, 0.5f );
		particle.radiateXY( 1f );
	}
}
