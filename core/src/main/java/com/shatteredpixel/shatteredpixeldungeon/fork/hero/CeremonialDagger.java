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

package com.shatteredpixel.shatteredpixeldungeon.fork.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Darkest PD's Ceremonial Dagger. Not a weapon: prick yourself with it to let off pressure.
 */
public class CeremonialDagger extends Item {

	public static final String AC_PRICK = "PRICK";
	public static final float RELIEF = 25f;

	{
		image = ItemSpriteSheet.DARKEST_DAGGER;
		unique = true;
		defaultAction = AC_PRICK;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_PRICK);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_PRICK)){
			int dmg = Math.max(1, hero.HT/20);
			if (hero.HP <= dmg){
				GLog.w( Messages.get(this, "too_weak") );
				return;
			}
			hero.damage(dmg, this);
			hero.sprite.emitter().burst(BloodParticle.FACTORY, 6);
			Sample.INSTANCE.play(Assets.Sounds.HIT_STAB);
			Pressure p = Buff.affect(hero, Pressure.class);
			p.add(-RELIEF);
			GLog.i( Messages.get(this, "relief") );
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 15;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", Math.round(RELIEF));
	}
}
