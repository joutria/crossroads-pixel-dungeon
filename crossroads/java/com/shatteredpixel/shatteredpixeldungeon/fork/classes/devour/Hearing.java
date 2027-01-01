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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/**
 * The gnoll's trait (Jose, Jan 1 2027: "you dont see behind walls but hear the steps of close by enemies"). Each turn, where an
 * enemy out of sight has just stepped shows as a ring over the fog: not who it is. What stands still, sleeps or flies is silent.
 */
public class Hearing {

	private Level level;
	private final HashMap<Integer, Integer> places = new HashMap<>();
	private final HashSet<Integer> known = new HashSet<>(); //heard on this floor: only the first step stops the hero
	private final ArrayList<Integer> steps = new ArrayList<>();

	/** The cells of the steps heard this turn. */
	public List<Integer> steps(){
		return steps;
	}

	void listen( Hero hero, int range ){
		steps.clear();
		if (range <= 0){
			level = null;
			return;
		}
		if (level != Dungeon.level){
			level = Dungeon.level;
			places.clear();
			known.clear();
		}
		boolean news = false;
		float nearest = range;
		for (Mob mob : level.mobs.toArray(new Mob[0])){
			if (mob.alignment != Char.Alignment.ENEMY || !mob.isAlive()) continue;
			Integer before = places.put(mob.id(), mob.pos);
			if (before == null || before == mob.pos || mob.flying) continue;
			float far = level.trueDistance(hero.pos, mob.pos);
			if (far > range || level.heroFOV[mob.pos] && mob.invisible <= 0) continue;
			steps.add(mob.pos);
			nearest = Math.min(nearest, far);
			news |= known.add(mob.id());
			show(hero, mob.pos);
		}
		if (steps.isEmpty()) return;
		if (hero.sprite != null) Sample.INSTANCE.play(Assets.Sounds.STEP, 0.8f - 0.5f*nearest/range, 0.8f);
		if (news){
			hero.interrupt();
			GLog.w(Messages.get(Belly.class, "steps"));
		}
	}

	private static void show( Hero hero, final int cell ){
		if (hero.sprite == null || hero.sprite.parent == null) return;
		Game.runOnRenderThread(() -> GameScene.effectOverFog(new Step(cell)));
	}

	//two rings that open and fade
	private static class Step extends Image {

		private static final float ONE = 0.45f;
		private float time = 0;

		Step( int cell ){
			super(Effects.get(Effects.Type.RIPPLE));
			tint(0xFFC04D, 1f); //the ring itself is nearly black
			origin.set(width/2, height/2);
			point(DungeonTilemap.tileToWorld(cell));
			scale.set(0);
		}

		@Override
		public void update(){
			super.update();
			if ((time += Game.elapsed) >= 2*ONE){
				killAndErase();
				return;
			}
			float p = time % ONE / ONE;
			scale.set(0.3f + p);
			alpha(Math.min(1f, 1.6f*(1 - p)));
		}
	}
}
