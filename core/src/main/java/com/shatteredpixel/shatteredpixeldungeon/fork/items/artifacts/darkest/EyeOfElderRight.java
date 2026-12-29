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
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Darkest PD's right Eye of the Elder: its gaze leaves a foe vulnerable and weakened.
 * It can't be upgraded, but charges faster than the left eye.
 */
public class EyeOfElderRight extends DarkestArtifact {

	{
		image = ForkItemSprites.DARKEST_EYE_RIGHT;
		levelCap = 0;
		chargeCap = 3;
		charge = chargeCap;
	}

	public static final int GAZE_TURNS = 8;

	@Override
	protected float turnsPerCharge() {
		return 40f;
	}

	@Override
	protected boolean targeted() {
		return true;
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		Char target = ElderEyes.targetAt(hero, cell);
		if (target == null) return false;
		hero.sprite.zap(cell);
		Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
		ElderEyes.gaze(target, GAZE_TURNS);
		artifactProc(target, 0, 1);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (ElderEyes.canMerge(hero)) actions.add(EyeOfElderLeft.AC_MERGE);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals(EyeOfElderLeft.AC_MERGE)) return Messages.get(ElderEyes.class, "ac_merge");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals(EyeOfElderLeft.AC_MERGE)) { ElderEyes.merge(hero); return; }
		super.execute(hero, action);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", GAZE_TURNS) + "\n\n" + Messages.get(ElderEyes.class, "pair")
				+ "\n\n" + ElderEyes.newtDesc();
	}
}
