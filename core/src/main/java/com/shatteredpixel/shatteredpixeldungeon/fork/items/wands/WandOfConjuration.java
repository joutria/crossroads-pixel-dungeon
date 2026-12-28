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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** From Summoning Pixel Dungeon: conjures flying blades that fight for you for a while. */
public class WandOfConjuration extends Wand {

	{
		image = ForkItemSprites.FORK_WAND_CONJURATION;
		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	public static int maxBlades( int lvl ){
		return Math.min(6, 2 + lvl/3);
	}

	@Override
	public void onZap( Ballistica bolt ) {
		if (!conjure(bolt.collisionPos, buffedLvl())) GLog.w(Messages.get(this, "no_room"));
	}

	//puts a blade as close to the cell as possible. With too many blades the oldest one makes way
	public static boolean conjure( int target, int lvl ){
		int cell = -1;
		if (free(target)) cell = target;
		else {
			ArrayList<Integer> near = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) if (free(target + n)) near.add(target + n);
			if (near.isEmpty() && Dungeon.hero != null){
				for (int n : PathFinder.NEIGHBOURS8) if (free(Dungeon.hero.pos + n)) near.add(Dungeon.hero.pos + n);
			}
			if (!near.isEmpty()) cell = Random.element(near);
		}
		if (cell == -1) return false;

		ConjuredBlade oldest = null;
		int count = 0;
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof ConjuredBlade && m.isAlive()){
				count++;
				if (oldest == null || ((ConjuredBlade) m).left < oldest.left) oldest = (ConjuredBlade) m;
			}
		}
		if (count >= maxBlades(lvl) && oldest != null) oldest.die(null);

		ConjuredBlade blade = new ConjuredBlade();
		blade.setup(lvl);
		blade.pos = cell;
		GameScene.add(blade);
		Dungeon.level.occupyCell(blade);
		CellEmitter.get(cell).burst(MagicMissile.WardParticle.UP, 6);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 1f, 1.3f);
		return true;
	}

	private static boolean free( int cell ){
		return Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell] && !Dungeon.level.pit[cell] && Actor.findChar(cell) == null;
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 17%, lvl 1 - 29%, lvl 2 - 38%
		float chance = (buffedLvl()+1f)/(buffedLvl()+6f) * procChanceMultiplier(attacker);
		if (Random.Float() < chance) conjure(defender.pos, buffedLvl());
	}

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "stats_desc", ConjuredBlade.min(lvl), ConjuredBlade.max(lvl), ConjuredBlade.life(lvl), maxBlades(lvl));
	}

	@Override
	public String upgradeStat1( int level ) {
		return ConjuredBlade.min(level) + "-" + ConjuredBlade.max(level);
	}

	@Override
	public String upgradeStat2( int level ) {
		return Integer.toString(maxBlades(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( Random.oneOf(0xFF61AC, 0x3FA0FF, 0xFFFFFF) );
		particle.am = 0.8f;
		particle.setLifespan(1.5f);
		particle.setSize( 1f, 1.5f );
		particle.shuffleXY( 0.5f );
	}
}
