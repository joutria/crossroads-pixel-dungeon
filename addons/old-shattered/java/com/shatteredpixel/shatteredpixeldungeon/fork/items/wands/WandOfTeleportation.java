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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * Restored from SPD before v0.3.0: sends the target to a random spot on the floor.
 * Upgrades leave the target blinded for longer, so it loses track of the user.
 */
public class WandOfTeleportation extends Wand {

	{
		image = ForkItemSprites.WAND_TELEPORTATION;

		collisionProperties = Ballistica.MAGIC_BOLT;
	}

	public static int blindTurns( int lvl ){
		return 1 + lvl;
	}

	@Override
	public void onZap( Ballistica bolt ) {
		Char ch = Actor.findChar(bolt.collisionPos);
		if (ch == null || ch == curUser) return;

		wandProc(ch, chargesPerCast());
		sendAway(ch, buffedLvl());
	}

	//true if the char was moved
	public static boolean sendAway( Char ch, int lvl ){
		if (Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS)){
			ch.sprite.emitter().burst(MagicMissile.WardParticle.UP, 6);
			GLog.w( Messages.get(WandOfTeleportation.class, "resists") );
			return false;
		}
		if (!ScrollOfTeleportation.teleportChar(ch, WandOfTeleportation.class)){
			return false;
		}
		if (ch.isAlive() && ch instanceof Mob){
			Mob mob = (Mob) ch;
			if (mob.alignment == Char.Alignment.ENEMY && mob.state != mob.PASSIVE) {
				mob.state = mob.WANDERING;
				Buff.prolong(mob, Blindness.class, blindTurns(lvl));
			}
		}
		return true;
	}

	@Override
	public void fx( Ballistica bolt, Callback callback ) {
		MagicMissile.boltFromChar( curUser.sprite.parent,
				MagicMissile.WARD,
				curUser.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 11%, lvl 1 - 20%, lvl 2 - 27%
		float procChance = (buffedLvl()+1f)/(buffedLvl()+9f) * procChanceMultiplier(attacker);
		if (defender.isAlive() && Random.Float() < procChance){
			sendAway(defender, buffedLvl());
		}
	}

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "stats_desc", blindTurns(lvl));
	}

	@Override
	public String upgradeStat1( int level ) {
		return Integer.toString(blindTurns(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( 0x66FFEE );
		particle.am = 0.6f;
		particle.setLifespan(1f);
		particle.speed.polar( Random.Float(PointF.PI2), 3f );
		particle.setSize( 0.5f, 2f );
		particle.radiateXY( 1f );
	}
}
