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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/**
 * Elf: a volley of arrows rains down on an area.
 * Scout: true volley, a wider area, harder hits, and the targets stay marked in your mind.
 * Shaman: thorn arrows, the arrows sprout: enemies are rooted and the ground turns to tall grass.
 */
public class ArrowStorm extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 17;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.SCOUT, HeroSubClass.SHAMAN};
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int targetedPos( Char user, int dst ) {
		return dst;
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		if (target == null) return;
		if (!Dungeon.level.heroFOV[target]){
			GLog.w(Messages.get(this, "no_sight"));
			return;
		}
		pay(armor, hero);
		hero.sprite.zap(target);

		boolean scout = is(hero, HeroSubClass.SCOUT);
		boolean shaman = is(hero, HeroSubClass.SHAMAN);
		int radius = scout ? 2 : 1;
		float multi = 1f + 0.125f*hero.pointsInTalent(Talent.VOLLEY);
		if (scout) multi *= 1.25f;

		PathFinder.buildDistanceMap(target, com.watabou.utils.BArray.not(Dungeon.level.solid, null), radius);
		for (int cell = 0; cell < PathFinder.distance.length; cell++){
			if (PathFinder.distance[cell] == Integer.MAX_VALUE) continue;
			CellEmitter.get(cell).burst(Speck.factory(Speck.STAR), 2);
			if (shaman && (Dungeon.level.map[cell] == Terrain.EMPTY || Dungeon.level.map[cell] == Terrain.GRASS
					|| Dungeon.level.map[cell] == Terrain.EMBERS) && Actor.findChar(cell) == null){
				Dungeon.level.set(cell, Terrain.HIGH_GRASS);
				GameScene.updateMap(cell);
			}
			Char ch = enemyAt(cell);
			if (ch == null) continue;
			int hits = Random.Float() < 0.1f*hero.pointsInTalent(Talent.ECHO_ARROWS) ? 2 : 1;
			for (int i = 0; i < hits && ch.isAlive(); i++){
				int dmg = Math.max(1, Math.round(spellDamage(hero) * multi) - ch.drRoll()/2);
				ch.damage(dmg, hero);
				if (ch.sprite != null) ch.sprite.bloodBurstA(ch.sprite.center(), dmg);
			}
			if (!ch.isAlive()) continue;
			if (hero.hasTalent(Talent.PINNING_SHOTS)){
				Buff.prolong(ch, Cripple.class, 2f*hero.pointsInTalent(Talent.PINNING_SHOTS));
			}
			if (scout){
				Buff.append(hero, com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight.CharAwareness.class, 15f).charID = ch.id();
			}
			if (shaman) Buff.prolong(ch, Roots.class, 3f);
		}
		Dungeon.observe();
		Sample.INSTANCE.play(Assets.Sounds.HIT_ARROW);
		finish(hero);
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.VOLLEY, Talent.PINNING_SHOTS, Talent.ECHO_ARROWS, Talent.HEROIC_ENERGY};
	}
}
