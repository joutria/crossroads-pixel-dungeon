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

package com.shatteredpixel.shatteredpixeldungeon.fork.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * YAPD's lantern: while lit you see as far as with a torch, even at night,
 * but enemies notice you much more easily. Needs no fuel; light it and put it out at will.
 */
public class Lantern extends Item {

	public static final String AC_LIGHT = "LIGHT";
	public static final String AC_SNUFF = "SNUFF";

	{
		image = ItemSpriteSheet.DARKEST_LANTERN;
		unique = true;
		defaultAction = AC_LIGHT;
	}

	public boolean lit = false;

	public static boolean lit( Char ch ){
		if (!(ch instanceof Hero)) return false;
		Lantern l = ((Hero) ch).belongings.getItem(Lantern.class);
		return l != null && l.lit;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(lit ? AC_SNUFF : AC_LIGHT);
		return actions;
	}

	@Override
	public String defaultAction() {
		return lit ? AC_SNUFF : AC_LIGHT;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_LIGHT) || action.equals(AC_SNUFF)){
			lit = action.equals(AC_LIGHT);
			Sample.INSTANCE.play(Assets.Sounds.BURNING, lit ? 0.6f : 0.3f);
			GLog.i( Messages.get(this, lit ? "lit" : "snuffed") );
			hero.viewDistance = DayNight.heroSight(hero);
			Dungeon.observe();
			hero.spendAndNext(0.5f);
			updateQuickslot();
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return lit ? new ItemSprite.Glowing(0xFFCC44, 1f) : null;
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
		return 20;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc") + "\n\n" + Messages.get(this, lit ? "desc_lit" : "desc_unlit");
	}

	private static final String LIT = "lit";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(LIT, lit);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		lit = bundle.getBoolean(LIT);
	}
}
