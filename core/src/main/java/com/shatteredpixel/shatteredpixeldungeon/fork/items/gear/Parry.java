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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Parrying, from Cursed Pixel Dungeon: spend a turn raising the shield, and the next blow before your following
 * turn is mostly stopped and answered. The shield's own random block works as always.
 */
public class Parry {

	public static final String AC_PARRY = "PARRY";
	//turns before the shield can be raised again
	public static final int REST = 5;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.PARRY) && Gear.on();
	}

	public static boolean ready( Hero hero ){
		return hero.buff(ArmRest.class) == null && hero.buff(Guard.class) == null;
	}

	//share of the blow that is stopped
	static float stopped( Hero hero ){
		return Shield.twoHanded(hero) ? 0.5f : 0.75f;
	}

	static void raise( Hero hero, Shield shield ){
		if (!ready(hero)){
			GLog.w(Messages.get(Parry.class, "resting"));
			return;
		}
		//covers everything that happens until the hero can act again
		Buff.affect(hero, Guard.class, Math.max(1f, hero.cooldown() + 1f));
		Buff.affect(hero, ArmRest.class, shield.parryRest() + 1f);
		Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 0.5f, 1.4f);
		if (hero.sprite != null) hero.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(Parry.class, "raised"));
		hero.spendAndNext(1f);
	}

	//Shield.block: what is left of the damage, or -1 if the hero isn't parrying it
	static int parry( Hero hero, Shield shield, int dmg, Object src, boolean magic ){
		Guard guard = hero.buff(Guard.class);
		if (guard == null || !on() || hero.paralysed > 0) return -1;
		if (magic ? !shield.blocksMagic() : !(src instanceof Char)) return -1;
		guard.detach();
		int blocked = Math.round(dmg * stopped(hero));
		if (hero.sprite != null && hero.sprite.visible){
			hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Parry.class, "parried"));
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, Random.Float(0.9f, 1.1f));
		}
		if (!shield.cursed) shield.onBlock(hero, blocked, src);
		if (src instanceof Char) riposte(hero, shield, (Char) src);
		return dmg - blocked;
	}

	private static void riposte( Hero hero, Shield shield, Char foe ){
		if (!foe.isAlive() || foe == hero || !Dungeon.level.adjacent(hero.pos, foe.pos)) return;
		int dmg = Math.round((hero.damageRoll() - foe.drRoll()) * shield.riposte());
		if (dmg <= 0) return;
		foe.damage(dmg, hero);
		if (foe.sprite != null) foe.sprite.bloodBurstA(hero.sprite == null ? foe.sprite.center() : hero.sprite.center(), dmg);
	}

	/** The shield is up. */
	public static class Guard extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
			//lasts until the enemies have had their turn
			actPriority = HERO_PRIO + 1;
		}

		@Override
		public int icon(){
			return BuffIndicator.DUEL_GUARD;
		}
	}

	/** The arm needs a moment. */
	public static class ArmRest extends FlavourBuff {
		{ type = buffType.NEUTRAL; }

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0x9FB6C8);
		}
	}
}
