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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.DarkestArtifact;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** From Cursed Pixel Dungeon: gathers the blood of what you wound, and gives it back as health. */
public class CupOfSuffering extends DarkestArtifact {

	private float blood = 0;

	{
		image = ItemSpriteSheet.FORK_CUP_SUFFERING;
		levelCap = 10;
		charge = 0;
		chargeCap = 100;
	}

	//the cup never holds more than part of the hero's health, so it stays useful but never replaces potions
	private int room(){
		int ht = Dungeon.hero == null ? 20 : Dungeon.hero.HT;
		return Math.round(ht * (0.15f + 0.025f * level()));
	}

	private int share(){
		return 10 + level();
	}

	//filled by fighting, not by time
	@Override
	public void charge( Hero target, float amount ){
		fill(amount * room() / 50f);
	}

	@Override protected float turnsPerCharge(){ return 1_000_000f; }
	@Override protected int useCost(){ return 20; }

	private void fill( float amount ){
		blood = Math.min(room(), blood + amount);
		charge = Math.min(100, Math.round(100 * blood / room()));
		updateQuickslot();
	}

	//Extras.attackProc
	public static void wounded( Hero hero, Char enemy, int damage ){
		if (damage <= 0 || Char.hasProp(enemy, Char.Property.INORGANIC) || Char.hasProp(enemy, Char.Property.UNDEAD)) return;
		CupOfSuffering cup = Extras.worn(hero, CupOfSuffering.class);
		if (cup != null) cup.fill(Math.min(damage, enemy.HP) * cup.share() / 100f);
	}

	@Override
	protected boolean use( Hero hero, Integer cell ){
		if (hero.HP >= hero.HT){
			GLog.w(Messages.get(this, "healthy"));
			return false;
		}
		int heal = Math.min(Math.max(1, Math.round(blood)), hero.HT - hero.HP);
		hero.HP += heal;
		hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
		hero.sprite.emitter().burst(BloodParticle.BURST, 8);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		blood = 0;
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	protected void spendCharge(){
		super.spendCharge();
		charge = 0;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "stats", Math.round(blood), room(), share());
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("blood", blood);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		blood = bundle.getFloat("blood");
	}
}
