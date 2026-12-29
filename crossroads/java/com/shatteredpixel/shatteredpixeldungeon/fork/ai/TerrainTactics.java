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

import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Caster;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.BruteThrower;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.GnollSlinger;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.MonkShuriken;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.SkeletonArcher;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.MagmaColossus;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Salamander;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.FriendlyFire;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ExplosiveBarrel;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Oil;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Clever enemies use the floor against the hero, Divinity-style: they set off an explosive
 * barrel next to the hero, shock the water the hero stands in, or light the grass or oil
 * under the hero. Only enemies that adapt (see MobTraits) do this, and not too often.
 *
 * Each tactic needs a power the enemy already has (see canShock, canIgnite, canShoot):
 * only lightning users shock water, only fire creatures light grass, and only enemies with
 * a ranged attack set off barrels. Beasts like rats never use the terrain, cunning or not. Shocking the water is telegraphed: the enemy spends a turn charging (sparks, a warning in
 * the log) and only zaps on its next turn if the hero is still standing in water. The shock
 * is short (2 turns), and each enemy waits a long while before trying it again.
 */
public class TerrainTactics {

	public static class Cooldown extends FlavourBuff {}

	//the enemy is charging a shock and will zap the water next turn
	public static class Charging extends FlavourBuff {}

	private static final float COOLDOWN = 12f;
	private static final float SHOCK_COOLDOWN = 40f;
	private static final int SHOCK_POWER = 2;
	private static final int RANGE = 6;

	//hook from Mob.act: returns true if the mob spent its turn on a tactic
	public static boolean tryAct( Mob mob ){
		if (!ForkSettings.on(ForkSettings.Feature.TERRAIN_TACTICS)) return false;
		if (mob.alignment != Char.Alignment.ENEMY || mob.state != mob.HUNTING){
			Buff.detach(mob, Charging.class);
			return false;
		}
		//a charged shock goes off (or fizzles) on the turn after the warning
		if (mob.buff(Charging.class) != null){
			return releaseShock(mob);
		}
		if (mob.buff(Cooldown.class) != null || !MobTraits.adapts(mob)) return false;
		if (!canShoot(mob) && !canShock(mob) && !canIgnite(mob)) return false;
		Char hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || mob.fieldOfView == null || !mob.fieldOfView[hero.pos]) return false;
		int dist = Dungeon.level.distance(mob.pos, hero.pos);
		if (dist > RANGE || dist < 2) return false;
		if (Random.Int(2) == 0) return false;
		if (new Ballistica(mob.pos, hero.pos, Ballistica.MAGIC_BOLT).collisionPos != hero.pos) return false;

		//1: an explosive barrel right next to the hero, and far enough from the mob
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (canShoot(mob) && m instanceof ExplosiveBarrel && Dungeon.level.adjacent(m.pos, hero.pos)
					&& Dungeon.level.distance(m.pos, mob.pos) >= 2 && mob.fieldOfView[m.pos]
					&& !FriendlyFire.holdsBack(mob, m.pos, 2, null)){
				announce(mob, "barrel");
				if (mob.sprite != null && mob.sprite.parent != null){
					MagicMissile.boltFromChar(mob.sprite.parent, canIgnite(mob) ? MagicMissile.FIRE : MagicMissile.MAGIC_MISSILE,
							mob.sprite, m.pos, null);
				}
				m.damage(1, mob);
				return used(mob);
			}
		}

		//2: charge up to shock the water the hero stands in (it fires next turn, see releaseShock)
		if (ForkSettings.on(ForkSettings.Feature.WATER_SHOCK) && canShock(mob)
				&& Dungeon.level.water[hero.pos] && !Dungeon.level.water[mob.pos] && !hero.flying
				&& !FriendlyFire.holdsBack(mob, hero.pos, 2, Electricity.class)){
			Buff.affect(mob, Charging.class, 3f);
			if (mob.sprite != null && Dungeon.level.heroFOV[mob.pos]){
				announce(mob, "charge");
				mob.sprite.centerEmitter().burst(SparkParticle.FACTORY, 8);
				GLog.w(Messages.get(TerrainTactics.class, "charge_warn", Messages.capitalize(mob.name())));
			}
			//the water around the hero is marked until the shock comes, like the attacks of SPD's bosses
			for (int n : PathFinder.NEIGHBOURS9){
				if (Dungeon.level.water[hero.pos + n]) GameScene.targetedCell(hero.pos + n, Actor.TICK);
			}
			Dungeon.hero.interrupt();
			return true;
		}

		//3: light the grass or oil under the hero, as long as the mob isn't standing in it too
		boolean oilHere = com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.at(Oil.class, hero.pos) > 0;
		int t = Dungeon.level.map[hero.pos];
		boolean grass = t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS;
		if (canIgnite(mob) && (oilHere || grass) && !Dungeon.level.flamable[mob.pos]
				&& !FriendlyFire.holdsBack(mob, hero.pos, 1, Fire.class)){
			announce(mob, "ignite");
			MagicMissile.boltFromChar(mob.sprite.parent, MagicMissile.FIRE, mob.sprite, hero.pos, null);
			GameScene.add(Blob.seed(hero.pos, 4, Fire.class));
			return used(mob);
		}

		return false;
	}

	//each tactic needs a power the enemy already has, so a cunning rat stays a rat.
	//shocking water: only enemies that already throw lightning
	static boolean canShock( Mob mob ){
		return mob instanceof DM100 || mob instanceof Elemental.ShockElemental;
	}

	//lighting grass or oil: only enemies made of or throwing fire
	static boolean canIgnite( Mob mob ){
		return mob instanceof Elemental.FireElemental || mob instanceof Salamander || mob instanceof MagmaColossus;
	}

	//setting off a barrel from afar: anything with a ranged attack, magic or thrown
	static boolean canShoot( Mob mob ){
		return canShock(mob) || canIgnite(mob)
				|| mob instanceof Shaman || mob instanceof Warlock || mob instanceof Elemental
				|| mob instanceof Caster || mob instanceof Scorpio || mob instanceof GnollTrickster
				|| mob instanceof GnollSlinger || mob instanceof SkeletonArcher
				|| mob instanceof BruteThrower || mob instanceof MonkShuriken;
	}

	private static boolean releaseShock( Mob mob ){
		Buff.detach(mob, Charging.class);
		Char hero = Dungeon.hero;
		boolean canHit = hero != null && hero.isAlive()
				&& Dungeon.level.water[hero.pos] && !hero.flying && !Dungeon.level.water[mob.pos]
				&& mob.fieldOfView != null && mob.fieldOfView[hero.pos]
				&& Dungeon.level.distance(mob.pos, hero.pos) <= RANGE
				&& new Ballistica(mob.pos, hero.pos, Ballistica.MAGIC_BOLT).collisionPos == hero.pos;
		if (!canHit){
			//the hero got out of the water in time: the charge fizzles, try again much later
			Buff.affect(mob, Cooldown.class, COOLDOWN);
			return false;
		}
		announce(mob, "shock");
		if (mob.sprite != null && mob.sprite.parent != null){
			mob.sprite.parent.addToFront(new Lightning(mob.pos, hero.pos, null));
		}
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		GameScene.add(Blob.seed(hero.pos, SHOCK_POWER, Electricity.class));
		Buff.affect(mob, Cooldown.class, SHOCK_COOLDOWN);
		Dungeon.hero.interrupt();
		return true;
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
