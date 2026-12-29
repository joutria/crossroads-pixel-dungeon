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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.DarkestArtifact;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** From Cursed Pixel Dungeon: keeps part of the harm done to you, and lets it all out at once. */
public class GarbOfRetribution extends DarkestArtifact {

	private float harm = 0;

	{
		image = ForkItemSprites.FORK_GARB_RETRIBUTION;
		levelCap = 10;
		charge = 0;
		chargeCap = 100;
	}

	private int room(){
		int ht = Dungeon.hero == null ? 20 : Dungeon.hero.HT;
		return Math.round(ht * (0.4f + 0.06f * level()));
	}

	private int share(){
		return 40 + 6 * level();
	}

	@Override
	public void charge( Hero target, float amount ){
		fill(amount * room() / 50f);
	}

	@Override protected float turnsPerCharge(){ return 1_000_000f; }
	@Override protected int useCost(){ return 10; }

	private void fill( float amount ){
		harm = Math.min(room(), harm + amount);
		charge = Math.min(100, Math.round(100 * harm / room()));
		updateQuickslot();
	}

	//Extras.incomingDamage
	public static void hurt( Hero hero, int damage, Object src ){
		if (damage <= 0 || src == hero || src instanceof Hunger) return;
		GarbOfRetribution garb = Extras.worn(hero, GarbOfRetribution.class);
		if (garb != null) garb.fill(Math.min(damage, hero.HP) * garb.share() / 100f);
	}

	@Override
	protected boolean use( Hero hero, Integer cell ){
		boolean any = false;
		int dmg = Math.max(1, Math.round(harm));
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment != Char.Alignment.ENEMY || !m.isAlive() || Dungeon.level.distance(hero.pos, m.pos) > 2
					|| !Dungeon.level.heroFOV[m.pos]) continue;
			any = true;
			m.damage(dmg, this);
		}
		if (!any){
			GLog.w(Messages.get(this, "nobody"));
			return false;
		}
		harm = 0;
		WandOfBlastWave.BlastWave.blast(hero.pos, 2f, 0x8B2500);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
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
		return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "stats", Math.round(harm), room(), share());
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("harm", harm);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		harm = bundle.getFloat("harm");
	}
}
