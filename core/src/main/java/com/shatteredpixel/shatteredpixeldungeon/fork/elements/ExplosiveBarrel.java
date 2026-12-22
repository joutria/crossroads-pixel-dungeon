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

package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

/**
 * A barrel of lamp oil. Any damage or fire makes it explode, scattering burning oil.
 * Enemies ignore it, so luring them next to one and lighting it is the trick.
 */
public class ExplosiveBarrel extends Mob {

	{
		spriteClass = ExplosiveBarrelSprite.class;

		HP = HT = 1;
		defenseSkill = 0;
		EXP = 0;
		maxLvl = -2;

		alignment = Alignment.NEUTRAL;
		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);
		properties.add(Property.STATIC);
	}

	private boolean exploded = false;

	@Override
	protected boolean act() {
		if (fireNear(pos) || buff(Burning.class) != null){
			die(new Burning());
			return true;
		}
		spend(TICK);
		return true;
	}

	//flames on or next to the barrel set it off
	private static boolean fireNear( int cell ){
		Blob fire = Dungeon.level.blobs.get(Fire.class);
		Blob inferno = Dungeon.level.blobs.get(Inferno.class);
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (ForkBlobs.at(fire, c) > 0
					|| ForkBlobs.at(inferno, c) > 0){
				return true;
			}
		}
		return false;
	}

	@Override
	public int damageRoll() {
		return 0;
	}

	@Override
	public int drRoll() {
		return 0;
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		if (!exploded){
			exploded = true;
			ElementReactions.explode(pos, 1, this);
			com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.barrelBlown(pos);
			com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates.explosion(pos);
			//spill the rest of the oil around, already burning
			for (int n : PathFinder.NEIGHBOURS8){
				int c = pos + n;
				if (!Dungeon.level.solid[c] && Dungeon.level.insideMap(c)){
					Blob.seed(c, 1, Oil.class);
				}
			}
		}
	}

	@Override
	public boolean interact( Char c ) {
		if (c == Dungeon.hero){
			GLog.w(Messages.get(this, "careful"));
			sprite.showStatus(CharSprite.WARNING, "!");
		}
		return true;
	}

	@Override
	public boolean reset() {
		//stays in place when the hero returns to the floor
		return true;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}
}
