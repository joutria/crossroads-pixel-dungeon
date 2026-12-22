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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import java.util.ArrayList;

/** The Rat King's crown: once he has won his crown, he picks here which subclass power he wears. */
public class RoyalCrown extends Item {

	public static final String AC_WEAR = "WEAR_POWER";

	{
		image = ItemSpriteSheet.FORK_ROYAL_CROWN;
		defaultAction = AC_WEAR;
		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_WEAR);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (!action.equals(AC_WEAR)) return;
		if (hero.heroClass != HeroClass.RAT_KING || hero.subClass == HeroSubClass.NONE){
			GLog.w(Messages.get(this, "not_yet"));
		} else if (hero.buff(Settling.class) != null){
			GLog.w(Messages.get(this, "settling"));
		} else {
			chooseClass(hero);
		}
	}

	private void chooseClass( final Hero hero ){
		final HeroClass[] classes = RatKing.classes();
		String[] names = new String[classes.length];
		for (int i = 0; i < names.length; i++) names[i] = Messages.titleCase(classes[i].title());
		GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(name()), Messages.get(this, "choose_class", hero.subClass.title()), names){
			@Override
			protected void onSelect( int index ){
				choosePower(hero, classes[index]);
			}
		});
	}

	private void choosePower( final Hero hero, HeroClass cls ){
		final HeroSubClass[] subs = cls.subClasses();
		String[] names = new String[subs.length];
		StringBuilder text = new StringBuilder();
		for (int i = 0; i < names.length; i++){
			names[i] = Messages.titleCase(subs[i].title());
			text.append(i == 0 ? "" : "\n\n").append("_").append(names[i]).append(":_ ").append(subs[i].shortDesc());
		}
		GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(cls.title()), text.toString(), names){
			@Override
			protected void onSelect( int index ){
				wear(hero, subs[index]);
			}
		});
	}

	public void wear( Hero hero, HeroSubClass sub ){
		if (sub == hero.subClass) return;
		RatKing.wear(hero, sub);
		Buff.affect(hero, Settling.class, Settling.DURATION);
		GLog.p(Messages.get(this, "worn", sub.title()));
		if (hero.sprite != null){
			hero.sprite.centerEmitter().burst(Speck.factory(Speck.MASK), 12);
			hero.sprite.operate(hero.pos);
		}
		Sample.INSTANCE.play(Assets.Sounds.MASTERY);
		hero.spendAndNext(1f);
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	public static class Settling extends FlavourBuff {
		public static final float DURATION = 20f;
		@Override public int icon(){ return BuffIndicator.TIME; }
		@Override public void tintIcon( Image icon ){ icon.hardlight(1f, 0.8f, 0.2f); }
		@Override public float iconFadePercent(){ return Math.max(0, visualcooldown() / DURATION); }
	}
}
