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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.books;

import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Spellbooks, from ARranged Pixel Dungeon: they are never used up, but after reading any of them
 * the mind needs a rest before the next one. Their effects grow with the hero's level.
 */
public abstract class SpellBook extends Item {

	public static final String AC_READ = "READ";
	public static final int COOLDOWN = 100;

	{
		defaultAction = AC_READ;
		unique = true;
		bones = false;
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.SPELL_BOOKS);
	}

	//past level 30 the effects keep growing, three times slower, so that they never outlast the rest
	public static int power(){
		int lvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
		return lvl <= 30 ? lvl : 30 + (lvl - 30) / 3;
	}

	protected abstract void read( Hero hero );

	//what each reading takes from the hero, so that no book is ever free
	protected abstract void price( Hero hero );

	//part of the hero's health, in percent; it never kills
	static void bleed( Hero hero, int percent ){
		int loss = Math.min(hero.HP - 1, Math.round(hero.HT * percent / 100f));
		if (loss <= 0) return;
		hero.HP -= loss;
		if (hero.sprite != null) hero.sprite.showStatus(CharSprite.NEGATIVE, Integer.toString(loss));
	}

	//numbers for the "effect" text
	protected Object[] numbers(){
		return new Object[]{ duration() };
	}

	protected int duration(){
		return 5 + power() / 2;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_READ);
		if (BorrowedSpells.canFeed(hero, this)) actions.add(BorrowedSpells.AC_FEED);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (action.equals(BorrowedSpells.AC_FEED)) return Messages.get(BorrowedSpells.class, "ac_feed");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(BorrowedSpells.AC_FEED)){
			BorrowedSpells.feed(hero, this);
			return;
		}
		if (!action.equals(AC_READ)) return;
		Rest rest = hero.buff(Rest.class);
		if (rest != null){
			GLog.w(Messages.get(SpellBook.class, "resting", rest.turns()));
		} else if (hero.buff(Blindness.class) != null){
			GLog.w(Messages.get(SpellBook.class, "blinded"));
		} else if (hero.buff(MagicImmune.class) != null){
			GLog.w(Messages.get(SpellBook.class, "no_magic"));
		} else {
			open(hero);
		}
	}

	public void open( Hero hero ){
		curUser = hero;
		curItem = this;
		Invisibility.dispel();
		Buff.affect(hero, Rest.class, COOLDOWN);
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).read();
		Sample.INSTANCE.play(Assets.Sounds.READ);
		read(hero);
		price(hero);
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public String info(){
		return super.info() + "\n\n" + Messages.get(this, "effect", numbers())
				+ "\n\n" + Messages.get(SpellBook.class, "price", Messages.get(this, "price"))
				+ "\n\n" + Messages.get(SpellBook.class, "how", COOLDOWN);
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return 75 * quantity;
	}

	@Override
	public int energyVal(){
		return 6 * quantity;
	}

	/** The mind rests after reading: no spellbook can be opened. */
	public static class Rest extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		public int turns(){
			return Math.max(1, (int) Math.ceil(visualcooldown()));
		}

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0xD4A04F);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (COOLDOWN - visualcooldown()) / COOLDOWN);
		}
	}
}
