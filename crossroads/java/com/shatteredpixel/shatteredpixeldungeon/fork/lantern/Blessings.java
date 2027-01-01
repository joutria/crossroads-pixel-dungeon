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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonItems;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

/**
 * The red envelopes' blessings: each envelope shows three (four in the Monkey's year), and the one picked stays
 * for the rest of the run. The same one can be picked again, and then it counts twice.
 */
public class Blessings extends Buff {

	public enum Kind {
		LONG_LIFE,   //+10 most health, now
		IRON_SKIN,   //10% less damage taken
		STRONG_ARM,  //10% more damage dealt
		SHARP_EYES,  //see one cell further
		WARM_LIGHT,  //the lantern lights one cell further
		SLOW_WICK,   //the lantern burns a quarter slower
		LOUD_LUCK,   //two firecrackers now, and they scare from one cell further
		GOOD_HARVEST,//dishes do half again
		LOYAL_FRIEND;//your animal has half again its health

		public String id(){
			return name().toLowerCase(Locale.ENGLISH);
		}

		public String title(){
			return Messages.get(Blessings.class, id());
		}

		public String desc(){
			return Messages.get(Blessings.class, id() + "_desc");
		}
	}

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private final int[] counts = new int[Kind.values().length];

	public static int count( Char ch, Kind k ){
		if (ch == null) return 0;
		Blessings b = ch.buff(Blessings.class);
		return b == null ? 0 : b.counts[k.ordinal()];
	}

	public int total(){
		int n = 0;
		for (int c : counts) n += c;
		return n;
	}

	//ForkHooks.resistedDamage: iron skin on the hero, strong arm on whatever the hero hits
	public static float damageMulti( Char ch, Object src ){
		if (!LanternNight.in()) return 1f;
		float m = 1f;
		if (ch instanceof Hero) for (int i = count(ch, Kind.IRON_SKIN); i > 0; i--) m *= 0.9f;
		if (src instanceof Hero) m *= 1f + 0.1f * count((Hero) src, Kind.STRONG_ARM);
		return m;
	}

	//the envelope's choices: different ones, picked at random
	static ArrayList<Kind> draw( int n ){
		ArrayList<Kind> all = new ArrayList<>();
		Collections.addAll(all, Kind.values());
		Random.shuffle(all);
		return new ArrayList<>(all.subList(0, Math.min(n, all.size())));
	}

	static int choices(){
		return LanternNight.isYear(Animal.MONKEY) ? 4 : 3;
	}

	//RedEnvelope: shows what is inside; nothing is spent until one is picked
	static void offer( final Hero hero, final Item envelope ){
		final ArrayList<Kind> inside = draw(choices());
		String[] names = new String[inside.size()];
		for (int i = 0; i < names.length; i++) names[i] = inside.get(i).title();
		GameScene.show(new WndOptions(new ItemSprite(ForkItemSprites.LANTERN_ENVELOPE),
				Messages.get(Blessings.class, "title"), Messages.get(Blessings.class, "pick"), names){
			@Override
			protected boolean hasInfo( int index ){
				return true;
			}

			@Override
			protected void onInfo( int index ){
				GameScene.show(new WndTitledMessage(new ItemSprite(ForkItemSprites.LANTERN_ENVELOPE),
						inside.get(index).title(), inside.get(index).desc()));
			}

			@Override
			protected void onSelect( int index ){
				if (envelope.quantity() <= 0 || !hero.isAlive()) return;
				envelope.detach(hero.belongings.backpack);
				grant(hero, inside.get(index));
				hero.sprite.operate(hero.pos);
				hero.spendAndNext(1f);
			}
		});
	}

	public static void grant( Hero hero, Kind k ){
		Blessings b = Buff.affect(hero, Blessings.class);
		b.counts[k.ordinal()]++;
		Sample.INSTANCE.play(Assets.Sounds.CHARMS, 0.6f, 1.2f);
		hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
		GLog.p(Messages.get(Blessings.class, "granted", k.title()));
		switch (k){
			case LONG_LIFE:
				hero.HTBoost += 10;
				hero.updateHT(true);
				break;
			case LOUD_LUCK:
				Item f = new SeasonItems.Firecrackers().quantity(2);
				if (!f.collect(hero.belongings.backpack)) com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.drop(f, hero.pos).sprite.drop();
				break;
			case LOYAL_FRIEND:
				Spirit s = Spirit.with(hero);
				if (s != null) s.scale(true);
				break;
			case SHARP_EYES: case WARM_LIGHT:
				PaperLantern.refresh(hero);
				break;
			default:
				break;
		}
	}

	@Override
	public int icon(){
		return BuffIndicator.HEART;
	}

	@Override
	public void tintIcon( Image icon ){
		icon.hardlight(1f, 0.3f, 0.25f);
	}

	@Override
	public String name(){
		return Messages.get(this, "name");
	}

	@Override
	public String desc(){
		StringBuilder s = new StringBuilder(Messages.get(this, "desc"));
		for (Kind k : Kind.values()){
			int n = counts[k.ordinal()];
			if (n > 0) s.append("\n\n_").append(k.title()).append(n > 1 ? " x" + n : "").append(":_ ").append(k.desc());
		}
		return s.toString();
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("counts", counts);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		int[] saved = bundle.getIntArray("counts");
		if (saved != null) System.arraycopy(saved, 0, counts, 0, Math.min(saved.length, counts.length));
	}
}
