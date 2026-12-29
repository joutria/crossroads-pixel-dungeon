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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** Those locked up in the workshop, and the letters nobody has answered. */
public class WorkshopProps {

	static abstract class Captive extends QuestNPC {

		boolean free = false;

		{
			properties.add(Property.IMMOVABLE);
		}

		void open(){
			free = true;
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			CellEmitter.get(pos).burst(Speck.factory(Speck.STAR), 6);
			if (sprite instanceof WorkshopSprites.Captive) ((WorkshopSprites.Captive) sprite).caged(false);
		}

		@Override
		public String description(){
			return Messages.get(this, free ? "desc_free" : "desc");
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("free", free);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			free = bundle.getBoolean("free");
		}
	}

	/** One of the six elves. Breaking the lock is loud. */
	public static class CagedElf extends Captive {

		static final int NOISE = 12;
		int who = 0;

		{
			spriteClass = WorkshopSprites.Elf.class;
		}

		@Override
		public String name(){
			return Messages.get(this, "name_" + who);
		}

		@Override
		protected void talk(){
			if (free){
				say("bye_" + who);
				return;
			}
			ask(txt("locked"), index -> {
				if (index == 0) rescue();
			}, txt("opt_yes"), txt("opt_no"));
		}

		void rescue(){
			if (free) return;
			open();
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m.alignment == Alignment.ENEMY && !(m instanceof WorkshopMobs.Grumbler) && Dungeon.level.distance(pos, m.pos) <= NOISE) m.beckon(pos);
			}
			Dungeon.hero.spendAndNext(1f);
			boolean again = Workshop.freed(who);
			Workshop.free(who);
			GLog.p(txt(again ? "again" : "freed", name(), Workshop.elves(), Workshop.ELVES));
			give(Random.Int(3) == 0 ? new PotionOfHealing() : WorkshopLevel.gift());
			say("bye_" + who);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("who", who);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			who = bundle.getInt("who");
		}
	}

	/** Behind Krampus. Once he is free, talking to him is the way home. */
	public static class Santa extends Captive {

		{
			spriteClass = WorkshopSprites.Santa.class;
		}

		@Override
		protected void talk(){
			if (!free) say("locked");
			else ask(txt(Workshop.night() ? "thanks_night" : Workshop.wins() > 1 ? "thanks_again" : "thanks"), index -> {
				if (index == 0) Workshop.leave();
			}, txt("opt_home"), txt("opt_stay"));
		}
	}

	/** A pile of letters. Each tells about one of those ahead, and knowing where to hit helps. */
	public static class Letters extends QuestNPC {

		static final String[] ABOUT = { "soldier", "windup", "imp", "helper", "krampus" };
		private static final Class<?>[] WHO = { WorkshopMobs.TinSoldier.class, WorkshopMobs.WindUp.class,
				WorkshopMobs.CoalImp.class, WorkshopMobs.Helper.class, Krampus.class };
		private static final String READ = "workshop_read_";

		int about = 0;

		{
			spriteClass = WorkshopSprites.Letters.class;
			properties.add(Property.INORGANIC);
			properties.add(Property.IMMOVABLE);
		}

		static int known( Mob mob, int damage ){
			for (int i = 0; i < WHO.length; i++){
				if (WHO[i] == mob.getClass()) return ForkQuests.get(READ + ABOUT[i]) > 0 ? Math.round(damage * 1.2f) : damage;
			}
			return damage;
		}

		@Override
		public boolean isObject(){
			return true;
		}

		@Override
		protected void talk(){
			ForkQuests.set(READ + ABOUT[about], 1);
			GameScene.show(new WndQuest(this, txt("about_" + ABOUT[about]) + "\n\n" + txt("bonus")));
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("about", about);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			about = bundle.getInt("about");
		}
	}
}
