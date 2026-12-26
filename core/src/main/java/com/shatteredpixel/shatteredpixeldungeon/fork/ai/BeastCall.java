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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Cunning beasts can't use the terrain (see TerrainTactics), so instead, when one is badly
 * hurt, it cries out for help: enemies nearby come running and one or two of its kind show
 * up from out of sight. This happens at most once per floor.
 */
public class BeastCall {

	private static final float HP_THRESHOLD = 0.3f;
	private static final int HEAR_RANGE = 10;

	private static String key(){
		return "beast_call_" + Dungeon.branch + "_" + Dungeon.depth;
	}

	//a cunning enemy that has none of the terrain powers
	public static boolean isBeast( Mob mob ){
		//water-bound, disguised or object-like enemies can't bring friends in from the corridor
		if (mob instanceof Piranha || mob instanceof Mimic || mob instanceof Statue) return false;
		//a transmogrified enemy is only a rat on the outside: another one with nobody inside would break the game
		if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify.TransmogRat) return false;
		if (Char.hasProp(mob, Char.Property.IMMOVABLE) || Char.hasProp(mob, Char.Property.STATIC)) return false;
		return MobTraits.isCunning(mob) && !TerrainTactics.canShoot(mob)
				&& !Char.hasProp(mob, Char.Property.BOSS) && !Char.hasProp(mob, Char.Property.MINIBOSS);
	}

	//hook from Mob.damage, after the damage is dealt
	public static void afterDamage( Mob mob ){
		if (!ForkSettings.on(ForkSettings.Feature.BEAST_CALL)) return;
		//in the tutorial, help would wake up or fill the rooms ahead
		if (com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial.in()) return;
		if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY) return;
		if (mob.HP > mob.HT * HP_THRESHOLD || !isBeast(mob)) return;
		if (Dungeon.level == null || Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		if (ForkQuests.get(key()) != 0) return;
		ForkQuests.set(key(), 1);

		if (mob.sprite != null && Dungeon.level.heroFOV[mob.pos]){
			mob.sprite.showStatus(CharSprite.WARNING, Messages.get(BeastCall.class, "cry"));
			mob.sprite.emitter().burst(Speck.factory(Speck.SCREAM), 3);
			GLog.w(Messages.get(BeastCall.class, "warn", Messages.capitalize(mob.name())));
		} else {
			GLog.w(Messages.get(BeastCall.class, "warn_far"));
		}
		Sample.INSTANCE.play(Assets.Sounds.ALERT);
		Dungeon.hero.interrupt();

		//everything that hears it comes running
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m != mob && m.alignment == Char.Alignment.ENEMY
					&& Dungeon.level.distance(m.pos, mob.pos) <= HEAR_RANGE){
				m.beckon(Dungeon.hero.pos);
			}
		}

		//one or two of its kind arrive, from cells the hero can't see if possible
		int count = Random.Int(2) == 0 ? 1 : 2;
		for (int i = 0; i < count; i++){
			int cell = helperCell(mob);
			if (cell == -1) break;
			Mob helper = Reflection.newInstance(mob.getClass());
			if (helper == null) break;
			helper.pos = cell;
			helper.state = helper.HUNTING;
			GameScene.add(helper);
			helper.beckon(Dungeon.hero.pos);
		}
	}

	private static int helperCell( Mob mob ){
		ArrayList<Integer> hidden = new ArrayList<>();
		ArrayList<Integer> seen = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			int d = Dungeon.level.distance(c, mob.pos);
			if (d < 2 || d > 6) continue;
			if (!Dungeon.level.passable[c] || Dungeon.level.solid[c] || Actor.findChar(c) != null) continue;
			if (Char.hasProp(mob, Char.Property.LARGE) && !Dungeon.level.openSpace[c]) continue;
			if (Dungeon.level.distance(c, Dungeon.hero.pos) < 2) continue;
			if (Dungeon.level.heroFOV[c]) seen.add(c); else hidden.add(c);
		}
		if (!hidden.isEmpty()) return Random.element(hidden);
		if (!seen.isEmpty()) return Random.element(seen);
		return -1;
	}
}
