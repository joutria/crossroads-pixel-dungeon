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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.DarkestArtifact;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** From Cursed Pixel Dungeon: put a price on an enemy's head, paid when it falls. */
public class TomeOfGreed extends DarkestArtifact {
	{
		image = ForkItemSprites.FORK_TOME_GREED;
		levelCap = 10;
		charge = 1;
		chargeCap = 1;
	}

	@Override protected float turnsPerCharge(){ return 90f; }
	@Override protected int chargeCapAt( int lvl ){ return 1 + lvl / 3; }
	@Override protected boolean targeted(){ return true; }

	private int percent(){
		return 100 + 15 * level();
	}

	@Override
	protected boolean use( Hero hero, Integer cell ){
		Char ch = Actor.findChar(cell);
		if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[cell]){
			GLog.w(Messages.get(this, "no_target"));
			return false;
		}
		if (ch.buff(Price.class) != null){
			GLog.w(Messages.get(this, "already"));
			return false;
		}
		Buff.affect(ch, Price.class).percent = percent();
		ch.sprite.emitter().burst(Speck.factory(Speck.COIN), 10);
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "stats", percent());
	}

	/** It drops gold when it dies: more from healthier, tougher enemies. */
	public static class Price extends Buff {
		int percent = 100;

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		//Extras.mobDied
		public static void pay( Mob mob ){
			Price p = mob.buff(Price.class);
			if (p == null) return;
			p.detach();
			if (mob.EXP <= 0) return;
			float multi = Char.hasProp(mob, Char.Property.BOSS) ? 4f : Char.hasProp(mob, Char.Property.MINIBOSS) ? 2f : 1f;
			int gold = Math.round(Random.IntRange(15 + 4 * Dungeon.scalingDepth(), 25 + 7 * Dungeon.scalingDepth()) * multi * p.percent / 100f);
			Heap heap = Dungeon.level.drop(new Gold(gold), mob.pos);
			if (heap.sprite != null) heap.sprite.drop();
		}

		@Override
		public int icon(){
			return BuffIndicator.MARK;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(1f, 0.8f, 0.1f);
		}

		@Override
		public boolean act(){
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("percent", percent);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			percent = Math.max(1, bundle.getInt("percent"));
		}
	}
}
