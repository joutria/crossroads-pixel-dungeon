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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.restored;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * The Potion of Might from SPD before v0.7.0: +1 strength and +5 max HP, for good.
 * It lives outside SPD's potion pool (always identified, its own look), so SPD's
 * random potion colours and lists are untouched.
 */
public class PotionOfMight extends Item {

	public static final String AC_DRINK = "DRINK";
	public static final int HT_BONUS = 5;

	{
		image = ForkItemSprites.FORK_POTION_MIGHT;
		stackable = true;
		defaultAction = AC_DRINK;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_DRINK);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_DRINK)){
			detach(hero.belongings.backpack);
			hero.STR++;
			hero.HTBoost += HT_BONUS;
			hero.updateHT(true);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, "1",
					com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.STRENGTH);
			hero.sprite.emitter().start(Speck.factory(Speck.UP), 0.2f, 3);
			GLog.p( Messages.get(this, "msg", hero.STR()) );
			Badges.validateStrengthAttained();
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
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
		return 75 * quantity;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", HT_BONUS);
	}
}
