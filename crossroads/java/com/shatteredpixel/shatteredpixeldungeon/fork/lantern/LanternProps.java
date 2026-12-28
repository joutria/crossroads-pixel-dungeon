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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Who is on the street besides the beasts: the animals in their lanterns, Lin, and the hearths. */
public class LanternProps {

	/** One of the twelve, shut in a paper lantern. Tearing it open is loud. */
	public static class CagedSpirit extends QuestNPC {

		static final int NOISE = 12;

		public Animal animal = Animal.RAT;
		public boolean free = false;
		//the year's own animal, on Nian's horn: it can't be reached until Nian is gone
		public boolean held = false;

		{
			spriteClass = LanternSprites.CagedSprite.class;
		}

		@Override
		protected String txt( String key, Object... args ){
			return Animal.join(super.txt(key, args));
		}

		@Override
		public String name(){
			return free ? animal.title() : txt("name", animal.title());
		}

		@Override
		public String description(){
			if (free) return Messages.get(this, "desc_free", animal.title());
			return Messages.get(this, held ? "desc_held" : "desc", animal.title()) + "\n\n" + animal.power();
		}

		@Override
		protected void talk(){
			//freed but not walking with you (the year's own, or the window was closed): it asks again
			if (free){
				offer();
				return;
			}
			if (held){
				say("held", animal.title());
				return;
			}
			ask(txt("locked", animal.title()), index -> {
				if (index == 0) open(true);
			}, txt("opt_yes"), txt("opt_no"));
		}

		//byHero: torn open on the hero's turn, loudly; otherwise set free when Nian runs
		public void open( boolean byHero ){
			if (free) return;
			free = true;
			held = false;
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			if (sprite != null && sprite.parent != null) CellEmitter.get(pos).burst(Speck.factory(Speck.STAR), 8);
			if (byHero){
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
					if (m.alignment == Alignment.ENEMY && Dungeon.level.distance(pos, m.pos) <= NOISE) m.beckon(pos);
				}
				Dungeon.hero.spendAndNext(1f);
			}
			boolean again = LanternNight.freed(animal);
			LanternNight.free(animal);
			GLog.p(txt(again ? "again" : "freed", animal.title(), LanternNight.spirits(), Animal.values().length));
			if (sprite instanceof LanternSprites.CagedSprite) ((LanternSprites.CagedSprite) sprite).show(this);
			if (!byHero) return; //the year's own, set free as Nian runs: talk to it to take it along
			if (Random.Int(3) == 0) give(new PotionOfHealing());
			offer();
		}

		//it asks to walk with you; whoever walked with you before goes home
		private void offer(){
			final Spirit now = Spirit.with(Dungeon.hero);
			if (now == null){
				join();
				return;
			}
			ask(txt("swap", animal.title(), now.name(), animal.power()), index -> {
				if (index == 0){
					now.goHome();
					join();
				} else leave();
			}, txt("opt_swap", animal.title()), txt("opt_keep", now.name()));
		}

		private void join(){
			Spirit s = new Spirit().animal(animal);
			int at = pos;
			destroy();
			if (sprite != null) sprite.killAndErase();
			s.pos = at;
			com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(s);
			s.followHero();
			GLog.p(Messages.get(this, "joins", animal.title(), animal.power()));
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("animal", animal);
			bundle.put("free", free);
			bundle.put("held", held);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			animal = bundle.getEnum("animal", Animal.class);
			free = bundle.getBoolean("free");
			held = bundle.getBoolean("held");
		}
	}

	/** The last lantern maker of the street. In the den, once Nian is gone, she takes you home. */
	public static class Lin extends QuestNPC {

		{
			spriteClass = LanternSprites.LinSprite.class;
		}

		@Override
		protected void talk(){
			ask(txt(LanternNight.night() ? "thanks_night" : LanternNight.wins() > 1 ? "thanks_again" : "thanks", LanternNight.year().title()), index -> {
				if (index == 0) LanternNight.leave();
			}, txt("opt_home"), txt("opt_stay"));
		}
	}

	/** A street cook's hearth: flour and a filling make a dish. */
	public static class Hearth extends QuestNPC {

		{
			spriteClass = LanternSprites.HearthSprite.class;
		}

		@Override
		public boolean isObject(){
			return true;
		}

		@Override
		protected void talk(){
			final ArrayList<LanternItems.Filling> have = LanternItems.fillings(Dungeon.hero);
			int flour = Dungeon.hero.belongings.getItem(LanternItems.Flour.class) == null ? 0
					: Dungeon.hero.belongings.getItem(LanternItems.Flour.class).quantity();
			if (have.isEmpty() || flour == 0){
				say("nothing", flour);
				return;
			}
			String[] options = new String[have.size() + 1];
			for (int i = 0; i < have.size(); i++){
				LanternItems.Dish d = new LanternItems.Dish().kind(LanternItems.Dish.of(have.get(i).kind));
				options[i] = Messages.get(this, "make", d.name(), have.get(i).quantity());
			}
			options[have.size()] = txt("opt_leave");
			ask(txt("cook", flour), index -> {
				if (index < have.size()) LanternItems.cook(Dungeon.hero, have.get(index));
			}, options);
		}
	}
}
