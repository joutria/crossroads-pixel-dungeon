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
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

/** From Cursed Pixel Dungeon: stops the blow that would nearly kill you, then needs a long rest. */
public class PanicShield extends Shield {
	public static final int WAIT = 200;

	{ image = ForkItemSprites.FORK_SHIELD_PANIC; }

	//shielding given, in percent of the hero's health
	@Override
	public float effect( int lvl ){
		return effect(15, 35, lvl);
	}

	@Override
	int block( Hero hero, int dmg, Object src, boolean magic ){
		dmg = super.block(hero, dmg, src, magic);
		if (cursed || dmg <= 0 || hero.HP + hero.shielding() - dmg > hero.HT / 5 || hero.buff(Calm.class) != null) return dmg;
		Buff.affect(hero, Calm.class, WAIT);
		Buff.affect(hero, Barrier.class).setShield(Math.round(hero.HT * effect(buffedLvl()) / 100f));
		if (hero.sprite != null){
			hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "saved"));
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, 0.7f);
		}
		return 0;
	}

	/** Until it can save the hero again. */
	public static class Calm extends FlavourBuff {
		{ type = buffType.NEUTRAL; }

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0xB04030);
		}
	}
}
