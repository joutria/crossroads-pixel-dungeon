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
package com.shatteredpixel.shatteredpixeldungeon.fork.lantern;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonItems;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

/** What Lin gives you, and what the street leaves lying about: lamp oil, red envelopes, flour, fillings and the dishes cooked from them. */
public class LanternItems {

	//what Lin hands over at the start
	static void kit( Hero hero ){
		for (Item i : new Item[]{ new PaperLantern(), new SeasonItems.Firecrackers().quantity(3), new RedEnvelope(),
				new Flour(), new Filling().kind(Filling.Kind.PORK) }){
			if (!i.collect(hero.belongings.backpack)) Dungeon.level.drop(i, hero.pos);
		}
		Buff.affect(hero, PaperLantern.Flame.class);
	}

	/** Base of the small things of the event: stack, can't be upgraded, are known. */
	static abstract class Thing extends Item {

		{
			stackable = true;
			bones = false;
		}

		@Override
		public boolean isUpgradable(){
			return false;
		}

		@Override
		public boolean isIdentified(){
			return true;
		}
	}

	/** A flask of lamp oil for the paper lantern. */
	public static class LampOil extends Thing {

		public static final String AC_POUR = "POUR";
		public static final float AMOUNT = 150;

		{
			image = ForkItemSprites.LANTERN_OIL;
			defaultAction = AC_POUR;
		}

		@Override
		public ArrayList<String> actions( Hero hero ){
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_POUR);
			return actions;
		}

		@Override
		public String actionName( String action, Hero hero ){
			return action.equals(AC_POUR) ? Messages.get(this, "ac_pour") : super.actionName(action, hero);
		}

		@Override
		public void execute( Hero hero, String action ){
			super.execute(hero, action);
			if (!action.equals(AC_POUR)) return;
			PaperLantern l = PaperLantern.of(hero);
			if (l == null){
				GLog.w(Messages.get(this, "no_lantern"));
				return;
			}
			if (l.oil >= PaperLantern.MAX){
				GLog.i(Messages.get(this, "full"));
				return;
			}
			detach(hero.belongings.backpack);
			l.refill(AMOUNT);
			GLog.p(Messages.get(this, "poured"));
			Sample.INSTANCE.play(Assets.Sounds.DRINK, 0.6f, 1.2f);
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
		}
	}

	/** One of the street's red envelopes: opening it shows three blessings, and the one you pick stays for the run. */
	public static class RedEnvelope extends Thing {

		public static final String AC_OPEN = "OPEN";

		{
			image = ForkItemSprites.LANTERN_ENVELOPE;
			defaultAction = AC_OPEN;
		}

		@Override
		public ArrayList<String> actions( Hero hero ){
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_OPEN);
			return actions;
		}

		@Override
		public String actionName( String action, Hero hero ){
			return action.equals(AC_OPEN) ? Messages.get(this, "ac_open") : super.actionName(action, hero);
		}

		@Override
		public void execute( Hero hero, String action ){
			super.execute(hero, action);
			if (!action.equals(AC_OPEN)) return;
			Blessings.offer(hero, this);
		}
	}

	/** Flour: with a filling, at a hearth, makes a dish. */
	public static class Flour extends Thing {
		{
			image = ForkItemSprites.LANTERN_FLOUR;
		}
	}

	/** What goes inside. Each makes its own dish. */
	public static class Filling extends Thing {

		public enum Kind {
			PORK( ForkItemSprites.LANTERN_PORK ), GREENS( ForkItemSprites.LANTERN_GREENS ), FISH( ForkItemSprites.LANTERN_FISH ),
			SHRIMP( ForkItemSprites.LANTERN_SHRIMP ), SESAME( ForkItemSprites.LANTERN_SESAME );

			final int image;
			Kind( int image ){ this.image = image; }

			public String id(){
				return name().toLowerCase(Locale.ENGLISH);
			}
		}

		Kind kind = Kind.PORK;

		{
			image = ForkItemSprites.LANTERN_PORK;
		}

		public Filling kind( Kind k ){
			kind = k;
			image = k.image;
			return this;
		}

		public static Filling any(){
			return new Filling().kind(Random.element(Kind.values()));
		}

		@Override
		public boolean isSimilar( Item item ){
			return item instanceof Filling && ((Filling) item).kind == kind;
		}

		@Override
		public String name(){
			return Messages.get(this, kind.id());
		}

		@Override
		public String desc(){
			return Messages.get(this, kind.id() + "_desc") + "\n\n" + Messages.get(this, "makes", new Dish().kind(Dish.of(kind)).nameOf());
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("kind", kind);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			kind(bundle.getEnum("kind", Kind.class));
		}
	}

	/** A dish from the hearth. Each filling makes one, and each does something besides feeding you. */
	public static class Dish extends Food {

		public enum Kind {
			PORK_DUMPLINGS( ForkItemSprites.LANTERN_DUMPLINGS ), GREENS_DUMPLINGS( ForkItemSprites.LANTERN_GREEN_DUMPLINGS ),
			STEAMED_FISH( ForkItemSprites.LANTERN_STEAMED_FISH ), SHRIMP_DUMPLINGS( ForkItemSprites.LANTERN_SHRIMP_DUMPLINGS ),
			RICE_BALLS( ForkItemSprites.LANTERN_RICE_BALLS );

			final int image;
			Kind( int image ){ this.image = image; }

			public String id(){
				return name().toLowerCase(Locale.ENGLISH);
			}
		}

		Kind kind = Kind.PORK_DUMPLINGS;

		{
			image = ForkItemSprites.LANTERN_DUMPLINGS;
			energy = Hunger.HUNGRY / 2f;
			stackable = true;
			bones = false;
		}

		public static Kind of( Filling.Kind f ){
			switch (f){
				case PORK: default: return Kind.PORK_DUMPLINGS;
				case GREENS: return Kind.GREENS_DUMPLINGS;
				case FISH:   return Kind.STEAMED_FISH;
				case SHRIMP: return Kind.SHRIMP_DUMPLINGS;
				case SESAME: return Kind.RICE_BALLS;
			}
		}

		public Dish kind( Kind k ){
			kind = k;
			image = k.image;
			return this;
		}

		//how much more a dish does: the Goat's year doubles it, the good harvest adds half each time
		static float bonus( Hero hero ){
			float b = LanternNight.isYear(Animal.GOAT) ? 2f : 1f;
			return b * (1f + 0.5f * Blessings.count(hero, Blessings.Kind.GOOD_HARVEST));
		}

		@Override
		protected void satisfy( Hero hero ){
			super.satisfy(hero);
			float b = bonus(hero);
			switch (kind){
				case PORK_DUMPLINGS:
					Buff.prolong(hero, Bless.class, 30f * b);
					break;
				case GREENS_DUMPLINGS:
					heal(hero, Math.round(hero.HT * 0.3f * b));
					break;
				case STEAMED_FISH:
					//in the old saying, fish is what is left over: one more envelope
					Item e = new RedEnvelope();
					if (!e.collect(hero.belongings.backpack)) Dungeon.level.drop(e, hero.pos).sprite.drop();
					GLog.p(Messages.get(Dish.class, "surplus"));
					break;
				case SHRIMP_DUMPLINGS:
					Buff.prolong(hero, Haste.class, 10f * b);
					break;
				case RICE_BALLS:
					heal(hero, Math.round(hero.HT * 0.15f * b));
					Spirit s = Spirit.with(hero);
					if (s != null && s.isAlive()){
						s.HP = s.HT;
						s.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
						GLog.p(Messages.get(Dish.class, "reunion", s.name()));
					}
					break;
			}
		}

		private static void heal( Hero hero, int amount ){
			if (amount <= 0) return;
			hero.HP = Math.min(hero.HT, hero.HP + amount);
			hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
			hero.sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.POSITIVE, Integer.toString(amount));
		}

		@Override
		public boolean isSimilar( Item item ){
			return item instanceof Dish && ((Dish) item).kind == kind;
		}

		String nameOf(){
			return Messages.get(Dish.class, kind.id());
		}

		@Override
		public String name(){
			return nameOf();
		}

		@Override
		public String desc(){
			return Messages.get(this, kind.id() + "_desc");
		}

		@Override
		public int value(){
			return 0;
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("kind", kind);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			kind(bundle.getEnum("kind", Kind.class));
		}
	}

	//what the hearth can make from what the hero carries
	static ArrayList<Filling> fillings( Hero hero ){
		ArrayList<Filling> list = new ArrayList<>();
		for (Item i : hero.belongings.backpack.items){
			if (i instanceof Filling) list.add((Filling) i);
		}
		return list;
	}

	public static boolean cook( Hero hero, Filling filling ){
		Flour flour = hero.belongings.getItem(Flour.class);
		if (flour == null || filling == null || filling.quantity() <= 0) return false;
		flour.detach(hero.belongings.backpack);
		filling.detach(hero.belongings.backpack);
		Dish d = new Dish().kind(Dish.of(filling.kind));
		if (!d.collect(hero.belongings.backpack)) Dungeon.level.drop(d, hero.pos).sprite.drop();
		Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.5f, 1.3f);
		GLog.p(Messages.get(LanternItems.class, "cooked", d.name()));
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(2f);
		GameScene.updateFog();
		return true;
	}
}
