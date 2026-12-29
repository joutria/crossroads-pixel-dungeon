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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

/** Blocks answer with a random element, and the shield grows by itself up to four times. */
public class ChaosShield extends Shield {
	{
		image = ForkItemSprites.FORK_SHIELD_CHAOS;
	}

	private static final int[] BLOCKS = { 10, 25, 50, 90 };

	private int blocks = 0;
	private int growth = 0;

	@Override
	public int image(){
		return ForkItemSprites.FORK_SHIELD_CHAOS + growth;
	}

	@Override
	public float effect( int lvl ){
		return effect(40, 40, lvl);
	}

	@Override
	protected void onBlock( Hero hero, int blocked, Object src ){
		if (growth < BLOCKS.length && ++blocks >= BLOCKS[growth]){
			growth++;
			level(trueLevel() + 1);
			GLog.p(Messages.get(this, "grows"));
			updateQuickslot();
		}
		if (!(src instanceof Char) || !((Char) src).isAlive() || Random.Float(100) >= effect(buffedLvl())) return;
		Char foe = (Char) src;
		switch (Random.Int(4)){
			case 0: Buff.affect(foe, Burning.class).reignite(foe, 4f); break;
			case 1: Buff.affect(foe, Chill.class, 4f); break;
			case 2: Buff.affect(foe, Blindness.class, 3f); break;
			case 3: Buff.affect(foe, Cripple.class, 4f); break;
		}
	}

	@Override
	protected String effectText( int lvl ){
		return super.effectText(lvl) + (growth < BLOCKS.length ? " " + Messages.get(this, "growth", BLOCKS[growth] - blocks) : "");
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("blocks", blocks);
		bundle.put("growth", growth);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		blocks = bundle.getInt("blocks");
		growth = (int) GameMath.gate(0, bundle.getInt("growth"), BLOCKS.length);
	}
}
