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

package com.shatteredpixel.shatteredpixeldungeon.fork.ai;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ExplosiveBarrel;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Oil;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Clever enemies use the floor against the hero, Divinity-style: they set off an explosive
 * barrel next to the hero, shock the water the hero stands in, or light the grass or oil
 * under the hero. Only enemies that adapt (see MobTraits) do this, and not too often.
 */
public class TerrainTactics {

	public static class Cooldown extends FlavourBuff {}

	private static final float COOLDOWN = 12f;
	private static final int RANGE = 6;

	//hook from Mob.act: returns true if the mob spent its turn on a tactic
	public static boolean tryAct( Mob mob ){
		if (!ForkSettings.on(ForkSettings.Feature.TERRAIN_TACTICS)) return false;
		if (mob.alignment != Char.Alignment.ENEMY || mob.state != mob.HUNTING) return false;
		if (mob.buff(Cooldown.class) != null || !MobTraits.adapts(mob)) return false;
		Char hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || mob.fieldOfView == null || !mob.fieldOfView[hero.pos]) return false;
		int dist = Dungeon.level.distance(mob.pos, hero.pos);
		if (dist > RANGE || dist < 2) return false;
		if (Random.Int(2) == 0) return false;
		if (new Ballistica(mob.pos, hero.pos, Ballistica.MAGIC_BOLT).collisionPos != hero.pos) return false;

		//1: an explosive barrel right next to the hero, and far enough from the mob
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof ExplosiveBarrel && Dungeon.level.adjacent(m.pos, hero.pos)
					&& Dungeon.level.distance(m.pos, mob.pos) >= 2 && mob.fieldOfView[m.pos]){
				announce(mob, "barrel");
				MagicMissile.boltFromChar(mob.sprite.parent, MagicMissile.FIRE, mob.sprite, m.pos, null);
				m.damage(1, mob);
				return used(mob);
			}
		}

		//2: shock the water the hero stands in (spreads through connected water)
		if (Dungeon.level.water[hero.pos] && !Dungeon.level.water[mob.pos]){
			announce(mob, "shock");
			mob.sprite.parent.addToFront(new Lightning(mob.pos, hero.pos, null));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			GameScene.add(Blob.seed(hero.pos, 6, Electricity.class));
			return used(mob);
		}

		//3: light the grass or oil under the hero, as long as the mob isn't standing in it too
		boolean oilHere = Dungeon.level.blobs.get(Oil.class) != null && Dungeon.level.blobs.get(Oil.class).cur[hero.pos] > 0;
		int t = Dungeon.level.map[hero.pos];
		boolean grass = t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS;
		if ((oilHere || grass) && !Dungeon.level.flamable[mob.pos]){
			announce(mob, "ignite");
			MagicMissile.boltFromChar(mob.sprite.parent, MagicMissile.FIRE, mob.sprite, hero.pos, null);
			GameScene.add(Blob.seed(hero.pos, 4, Fire.class));
			return used(mob);
		}

		return false;
	}

	private static void announce( Mob mob, String key ){
		if (Dungeon.level.heroFOV[mob.pos] && mob.sprite != null){
			mob.sprite.showStatus(CharSprite.WARNING, Messages.get(TerrainTactics.class, key));
		}
	}

	private static boolean used( Mob mob ){
		Buff.affect(mob, Cooldown.class, COOLDOWN);
		Dungeon.hero.interrupt();
		return true;
	}
}
