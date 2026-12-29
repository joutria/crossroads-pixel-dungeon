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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.ClassArtifact;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import java.util.ArrayList;

/** The Conjurer's book: its owner can lead one more summon, and stir them all up. */
public class ConjurerBook extends ClassArtifact {

	public static final String AC_ROUSE = "ROUSE";

	{
		image = ForkItemSprites.FORK_CONJURER_BOOK;
		defaultAction = AC_ROUSE;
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
		if (isEquipped(hero) && !cursed) actions.add(AC_ROUSE);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (!action.equals(AC_ROUSE) || !canUse(hero)) return;

		ArrayList<Char> allies = ModClasses.alliesNear(hero.pos, 10);
		if (allies.isEmpty()){
			GLog.w(Messages.get(this, "nobody"));
			return;
		}
		for (Char ch : allies){
			ModClasses.heal(ch, Math.round(ch.HT * (0.25f + 0.02f*level())));
			Buff.prolong(ch, Adrenaline.class, 6f + level()/2f);
		}
		spendCharge(1);
		if (hero.sprite != null) hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		hero.spendAndNext(1f);
	}
}
