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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** A shield may block a hit, which halves its damage. Weapons that need both hands get in its way. */
public abstract class Shield extends Gear {

	@Override
	protected Gear worn( Hero hero ){
		return hero.belongings.shield;
	}

	@Override
	protected void wear( Hero hero, Gear gear ){
		hero.belongings.shield = (Shield) gear;
	}

	@Override
	public int DRMax( int lvl ){
		return Math.max(1, Math.round((tier + 1) * (2 + lvl) / 3f));
	}

	@Override
	public float effect( int lvl ){
		return blockChance(lvl);
	}

	public float blockChance( int lvl ){
		return effect(10, 20, lvl);
	}

	protected boolean blocksMagic(){
		return false;
	}

	//what else happens on a block
	protected void onBlock( Hero hero, int blocked, Object src ){}

	//slow or long weapons need both hands
	public static boolean twoHanded( Hero hero ){
		KindOfWeapon w = hero.belongings.weapon();
		return w instanceof MeleeWeapon && (((MeleeWeapon) w).RCH > 1 || ((MeleeWeapon) w).DLY > 1f);
	}

	//turns before it can parry again, and how hard the answer hits
	int parryRest(){
		return Parry.REST;
	}

	float riposte(){
		return 1f;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && Parry.on()) actions.add(Parry.AC_PARRY);
		return actions;
	}

	//in a quickslot, a worn shield parries
	@Override
	public String defaultAction(){
		return Dungeon.hero != null && isEquipped(Dungeon.hero) && Parry.on() ? Parry.AC_PARRY : super.defaultAction();
	}

	@Override
	public String actionName( String action, Hero hero ){
		return action.equals(Parry.AC_PARRY) ? Messages.get(Parry.class, "ac_parry") : super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(Parry.AC_PARRY) && isEquipped(hero)) Parry.raise(hero, this);
	}

	int block( Hero hero, int dmg, Object src, boolean magic ){
		int parried = Parry.parry(hero, this, dmg, src, magic);
		if (parried >= 0) return parried;
		if (hero.paralysed > 0 || (magic ? !blocksMagic() || cursed : !(src instanceof Char))) return dmg;
		float chance = blockChance(buffedLvl());
		if (GearSet.pieces(hero, GearSet.SENTINEL) >= 3) chance += 10;
		if (twoHanded(hero)) chance /= 2;
		if (Random.Float(100) >= chance) return dmg;

		int blocked = dmg - dmg / 2;
		if (hero.sprite != null && hero.sprite.visible){
			hero.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(Shield.class, "blocked"));
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 0.7f, Random.Float(0.9f, 1.1f));
		}
		if (!cursed) onBlock(hero, blocked, src);
		return dmg - blocked;
	}

	@Override
	protected String effectText( int lvl ){
		return Messages.get(Shield.class, "block", Math.round(blockChance(lvl)))
				+ (Dungeon.hero != null && twoHanded(Dungeon.hero) ? " " + Messages.get(Shield.class, "two_handed") : "")
				+ "\n\n" + Messages.get(this, "effect", Math.round(effect(lvl)))
				+ (Parry.on() ? "\n\n" + Messages.get(Parry.class, "how", parryRest()) : "");
	}
}
