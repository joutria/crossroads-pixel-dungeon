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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

/** Heals a share of max health every few turns. The clock only exists while it is worn. */
public class FeatherHeaddress extends Helmet {
	{
		image = ForkItemSprites.FORK_HELM_HEADDRESS;
	}

	public static final int EVERY = 20;

	@Override
	public float effect( int lvl ){
		return effect(0.5f, 1.5f, lvl);
	}

	@Override
	protected String effectText( int lvl ){
		return Messages.get(this, "effect", Messages.decimalFormat("#.#", effect(lvl)), EVERY);
	}

	@Override
	public String effectStat( int lvl ){
		return Messages.decimalFormat("#.#", effect(lvl)) + "%";
	}

	@Override
	public void activate( Char ch ){
		Buff.affect(ch, Warmth.class);
	}

	public static class Warmth extends Buff {

		{
			revivePersists = true;
		}

		private float saved = 0;

		@Override
		public boolean act(){
			Hero hero = target instanceof Hero ? (Hero) target : null;
			Helmet h = hero == null ? null : hero.belongings.helmet;
			if (!(h instanceof FeatherHeaddress)){
				detach();
				return true;
			}
			if (on() && !h.cursed && hero.belongings.helmet() == h && Regeneration.regenOn()
					&& hero.HP < hero.HT && !hero.isStarving()){
				//fractions add up, so that it also works with little health
				saved += hero.HT * h.effect(h.buffedLvl()) / 100f;
				int heal = (int) saved;
				saved -= heal;
				hero.HP = Math.min(hero.HT, hero.HP + heal);
			}
			spend(EVERY);
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("saved", saved);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			saved = bundle.getFloat("saved");
		}
	}
}
