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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/** From Renewed Pixel Dungeon: a rod with retractable spikes. Long and slow, or short and quick. */
public class Brandistock extends MeleeWeapon {

	public static final String AC_RETRACT = "RETRACT";

	private boolean retracted = false;

	{
		image = ForkItemSprites.FORK_BRANDISTOCK;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1f;

		tier = 2;
		mode(false);
	}

	private void mode( boolean retracted ){
		this.retracted = retracted;
		DLY = retracted ? 0.75f : 1.25f;
		RCH = retracted ? 1 : 2;
		image = retracted ? ForkItemSprites.FORK_BRANDISTOCK_RETRACTED : ForkItemSprites.FORK_BRANDISTOCK;
	}

	@Override
	public int max( int lvl ) {
		return retracted ? 10 + lvl*2 : 16 + lvl*(tier+1);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_RETRACT);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals(AC_RETRACT)) return Messages.get(this, retracted ? "ac_extend" : "ac_retract");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_RETRACT)){
			mode(!retracted);
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK, 1f, 1.4f);
			updateQuickslot();
			hero.spendAndNext(0.5f);
		}
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	private int boost( int lvl ){
		return 6 + 2*lvl;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ) {
		//the spikes spring out for the strike
		mode(false);
		updateQuickslot();
		Spear.spikeAbility(hero, target, 1, augment.damageFactor(boost(buffedLvl())), this);
	}

	@Override
	public String abilityInfo() {
		int lvl = levelKnown ? buffedLvl() : 0;
		int b = boost(lvl);
		return Messages.get(this, "ability_desc", augment.damageFactor(tier + lvl + b), augment.damageFactor(16 + 3*lvl + b));
	}

	@Override
	public String upgradeAbilityStat( int level ) {
		int b = boost(level);
		return augment.damageFactor(tier + level + b) + "-" + augment.damageFactor(16 + 3*level + b);
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("retracted", retracted);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		mode(bundle.getBoolean("retracted"));
	}
}
