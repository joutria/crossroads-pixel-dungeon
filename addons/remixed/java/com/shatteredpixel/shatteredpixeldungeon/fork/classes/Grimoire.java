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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The Necromancer's grimoire (Remixed PD's necromancer summons the dead): raises a skeleton
 * that fights for you and slowly falls apart. Kills feed it charge. The Bone Lord keeps two.
 */
public class Grimoire extends ClassArtifact {

	public static final String AC_SUMMON = "SUMMON";

	{
		image = ForkItemSprites.FORK_GRIMOIRE;
		defaultAction = AC_SUMMON;
	}

	@Override
	protected int capFor( int lvl ) {
		return 2 + lvl/4;
	}

	@Override
	protected float turnsPerCharge( int lvl ) {
		return 120f * (1f - 0.04f*lvl);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) actions.add(AC_SUMMON);
		return actions;
	}

	public static int maxMinions( Hero hero ){
		int max = 1;
		if (hero.subClass == HeroSubClass.BONELORD) max++;
		return max;
	}

	public static int minionCount(){
		int count = 0;
		if (Dungeon.level == null) return 0;
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof BoneMinion && m.isAlive()) count++;
		}
		return count;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_SUMMON)){
			if (!canUse(hero)) return;
			if (minionCount() >= maxMinions(hero)){
				GLog.w( Messages.get(this, "too_many") );
				return;
			}
			ArrayList<Integer> spots = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				int c = hero.pos + n;
				if (Dungeon.level.passable[c] && !Dungeon.level.solid[c] && Actor.findChar(c) == null){
					spots.add(c);
				}
			}
			if (spots.isEmpty()){
				GLog.w( Messages.get(this, "no_space") );
				return;
			}
			BoneMinion minion = new BoneMinion();
			minion.setup(hero, level());
			minion.pos = Random.element(spots);
			GameScene.add(minion);
			ScrollOfTeleportation.appear(minion, minion.pos);

			spendCharge(1);
			GLog.i( Messages.get(this, "summoned") );
			hero.sprite.zap(minion.pos);
			Sample.INSTANCE.play(Assets.Sounds.BONES);
			hero.spendAndNext(1f);
		}
	}
}
