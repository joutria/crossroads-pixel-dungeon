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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Summon;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Hours;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

/** What fallen heroes of these classes leave in their bones. */
public class ModRemains {

	public static class BrokenHorn extends RemainsItem {
		{ image = ForkItemSprites.FORK_REMAINS_HORN; }
		@Override
		protected void doEffect( Hero hero ){
			for (Char ch : ModClasses.enemiesNear(hero.pos, 5)){
				if (!ModClasses.big(ch)) Buff.affect(ch, Terror.class, 6f).object = hero.id();
			}
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		}
	}

	public static class EmptyVial extends RemainsItem {
		{ image = ForkItemSprites.FORK_REMAINS_VIAL; }
		@Override
		protected void doEffect( Hero hero ){
			PotionOfHealing.cure(hero);
			ModClasses.heal(hero, Math.round(hero.HT * 0.2f));
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
		}
	}

	public static class DimRelic extends RemainsItem {
		{ image = ForkItemSprites.FORK_REMAINS_RELIC; }
		@Override
		protected void doEffect( Hero hero ){
			Buff.prolong(hero, Bless.class, 20f);
			Sample.INSTANCE.play(Assets.Sounds.READ);
		}
	}

	public static class TornPages extends RemainsItem {
		{ image = ForkItemSprites.FORK_REMAINS_BOOK; }
		@Override
		protected void doEffect( Hero hero ){
			ModClasses.callAllies(hero, Summon.RAT, 2, 30, 0);
			Sample.INSTANCE.play(Assets.Sounds.MELD);
		}
	}

	public static class ChippedCrown extends RemainsItem {
		{ image = ForkItemSprites.FORK_ROYAL_CROWN; }
		@Override
		protected void doEffect( Hero hero ){
			ModClasses.callAllies(hero, Summon.RAT, 3, 30, 0);
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		}
	}

	public static class StoppedWatch extends RemainsItem {
		{ image = ForkItemSprites.FORK_REMAINS_WATCH; }
		@Override
		protected void doEffect( Hero hero ){
			for (Char ch : ModClasses.enemiesNear(hero.pos, 5)) Hours.slow(ch, 8f);
			Sample.INSTANCE.play(Assets.Sounds.DEGRADE, 1f, 0.7f);
		}
	}

	public static class GnawedBone extends RemainsItem {
		{ image = ForkItemSprites.FORK_REMAINS_BONE; }
		@Override
		protected void doEffect( Hero hero ){
			ModClasses.heal(hero, Math.round(hero.HT * 0.15f));
			Buff.affect(hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.class).affectHunger(60f);
			Sample.INSTANCE.play(Assets.Sounds.EAT);
		}
	}
}
