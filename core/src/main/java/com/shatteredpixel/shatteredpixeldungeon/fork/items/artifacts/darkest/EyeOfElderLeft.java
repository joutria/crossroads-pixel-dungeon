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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

/**
 * Darkest PD's left Eye of the Elder: fires a death ray. Grows stronger with use.
 */
public class EyeOfElderLeft extends DarkestArtifact {

	public static final String AC_MERGE = "MERGE";

	{
		image = ForkItemSprites.DARKEST_EYE_LEFT;
		levelCap = 10;
		chargeCap = 3;
		charge = 1;
	}

	@Override
	protected float turnsPerCharge() {
		return 80f;
	}

	public int minDmg(){
		return 4 + level();
	}

	public int maxDmg(){
		return 10 + 3*level();
	}

	@Override
	protected boolean targeted() {
		return true;
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		if (cell == hero.pos) return false;
		ElderEyes.deathRay(hero, cell, minDmg(), maxDmg(), this);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (ElderEyes.canMerge(hero)) actions.add(AC_MERGE);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals(AC_MERGE)) return Messages.get(ElderEyes.class, "ac_merge");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals(AC_MERGE)) { ElderEyes.merge(hero); return; }
		super.execute(hero, action);
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isIdentified()) desc += "\n\n" + Messages.get(this, "stats", minDmg(), maxDmg());
		return desc + "\n\n" + Messages.get(ElderEyes.class, "pair") + "\n\n" + ElderEyes.newtDesc();
	}
}
