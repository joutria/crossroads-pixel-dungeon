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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.ClassArtifact;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import java.util.ArrayList;

/** The Gnoll's roar, from Remixed PD, made into an item: it scares enemies and wakes the fury. */
public class WarHorn extends ClassArtifact {

	public static final String AC_ROAR = "ROAR";

	{
		image = ForkItemSprites.FORK_WAR_HORN;
		defaultAction = AC_ROAR;
	}

	@Override
	protected int capFor( int lvl ){
		return 2 + lvl/4;
	}

	@Override
	protected float turnsPerCharge( int lvl ){
		return 100f * (1f - 0.04f*lvl);
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) actions.add(AC_ROAR);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (!action.equals(AC_ROAR) || !canUse(hero)) return;

		boolean guardian = hero.subClass == HeroSubClass.GUARDIAN, witch = hero.subClass == HeroSubClass.WITCHDOCTOR;
		int range = 4 + hero.pointsInTalent(Talent.GNOLL_ECHO);
		for (Char ch : ModClasses.enemiesNear(hero.pos, range)){
			if (guardian){
				if (ch instanceof Mob) ((Mob) ch).aggro(hero);
			} else if (!ModClasses.big(ch)){
				Buff.affect(ch, Terror.class, 5f + level()/2f).object = hero.id();
			}
			if (witch) ModClasses.curse(ch, 5f);
		}
		Buff.prolong(hero, ModClasses.Fury.class, 8f + level()/2f);
		if (guardian) ModClasses.shield(hero, Math.round(hero.HT * (0.15f + 0.05f*hero.pointsInTalent(Talent.GUARD_WALL))));
		if (witch && hero.hasTalent(Talent.WD_TOTEM)){
			float part = 0.05f*hero.pointsInTalent(Talent.WD_TOTEM);
			for (Char ch : ModClasses.alliesNear(hero.pos, range)) ModClasses.heal(ch, Math.round(ch.HT * part));
		}
		spendCharge(1);
		if (hero.sprite != null){
			hero.sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
			hero.sprite.operate(hero.pos);
		}
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		Invisibility.dispel(hero);
		hero.spendAndNext(1f);
	}
}
