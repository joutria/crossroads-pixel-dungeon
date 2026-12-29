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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.time;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/** What the Time Shifter knows how to do from the start. They work with the Minute Hand in the backpack too. */
public class TimeSkills {

	public static void learn( Hero hero ){
		Skills.learn(hero, new SlowTime());
		Skills.learn(hero, new Rewind());
		Skills.learn(hero, new SandPouch());
	}

	/** An ability that is paid in hours. */
	public static abstract class TimeSkill extends Skill {

		public abstract int cost();

		protected boolean affordable(){
			Hours h = Hours.of(Dungeon.hero);
			return h != null && h.hours() >= cost();
		}

		@Override
		public boolean ready(){
			return super.ready() && affordable();
		}

		@Override
		public String state(){
			Hours h = Hours.of(Dungeon.hero);
			if (rest() > 0 || h == null) return super.state();
			return Messages.get(TimeSkills.class, "state", cost(), h.hours());
		}

		protected boolean canPay( Hero hero ){
			Hours h = Hours.of(hero);
			if (h == null) return false;
			if (affordable()) return true;
			GLog.w(Messages.get(TimeSkills.class, h.hours() + h.hoursFromSand() >= cost() ? "short_sand" : "short", cost(), h.hours()));
			return false;
		}
	}

	/** The target and those next to it act at half speed. */
	public static class SlowTime extends TimeSkill {

		public static final int COST = 3, TURNS = 6;

		{
			image = ForkItemSprites.FORK_SLOW;
			usesTargeting = true;
		}

		@Override
		public int cost(){
			return COST;
		}

		@Override
		protected void use( Hero hero ){
			if (canPay(hero)) GameScene.selectCell(aim);
		}

		//the hourglass in the quickslot shows the hours left, as the pouch shows the sand
		@Override
		public String status(){
			String rest = super.status();
			if (rest != null) return rest;
			Hours h = Hours.of(Dungeon.hero);
			return h == null ? null : Integer.toString(h.hours());
		}

		private void slow( Hero hero, int cell ){
			Char target = Actor.findChar(cell);
			if (target == null || target.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[cell]){
				GLog.w(Messages.get(this, "no_target"));
				return;
			}
			if (!canPay(hero)) return;
			Hours.of(hero).spendHours(COST);
			int range = hero.subClass == HeroSubClass.TIMEBINDER ? 2 : 1;
			for (Char ch : ModClasses.enemiesNear(cell, range)){
				Hours.slow(ch, TURNS + hero.pointsInTalent(Talent.TIME_BORROWED));
				CellEmitter.center(ch.pos).burst(Speck.factory(Speck.LIGHT), 4);
			}
			Sample.INSTANCE.play(Assets.Sounds.DEGRADE, 1f, 0.7f);
			Invisibility.dispel(hero);
			hero.sprite.zap(cell);
			hero.spendAndNext(Actor.TICK);
		}

		private final CellSelector.Listener aim = new CellSelector.Listener(){
			@Override
			public void onSelect( Integer cell ){
				if (cell != null) slow(Dungeon.hero, cell);
			}

			@Override
			public String prompt(){
				return Messages.get(SlowTime.class, "prompt");
			}
		};
	}

	/**
	 * Back to the place and the health of 5 turns ago, without spending a turn. Only the hero goes back:
	 * enemies keep their wounds and used items stay used. Never to another floor or out of a closed boss room.
	 */
	public static class Rewind extends TimeSkill {

		public static final int COST = 8, REST = 100;
		public static final float MOST_HEALTH = 0.5f;

		//what a few turns can undo
		private static final Class<?>[] HARM = { Poison.class, Bleeding.class, Burning.class, Ooze.class, Corrosion.class,
				Cripple.class, Weakness.class, Vulnerable.class, Hex.class, Degrade.class, Daze.class, Blindness.class,
				Vertigo.class, Slow.class, Chill.class, Roots.class, Charm.class, Terror.class };

		{
			image = ForkItemSprites.FORK_REWIND;
		}

		@Override
		public int cost(){
			return COST;
		}

		@Override
		public int restAfterUse(){
			return REST;
		}

		@Override
		protected void use( Hero hero ){
			if (!canPay(hero)) return;
			Hours h = Hours.of(hero);
			Hours.Moment then = h.oldest();
			if (then == null){
				GLog.w(Messages.get(this, "no_past"));
				return;
			}
			ArrayList<Integer> path = h.wayBack();
			h.spendHours(COST);
			h.forget();

			for (Class<?> c : HARM){
				for (Object b : hero.buffs().toArray()) if (c.isInstance(b)) ((Buff) b).detach();
			}
			//it never takes health away
			ModClasses.heal(hero, Math.min(then.health - hero.HP, Math.round(hero.HT * MOST_HEALTH)));

			int cell = landing(hero, then.cell);
			if (cell != hero.pos && cell >= 0){
				path.add(cell);
				LeapFx.rewind(hero, path);
				Leap.put(hero, cell);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();
			}
			if (hero.hasTalent(Talent.TIME_BACKSTEP)) Buff.prolong(hero, Haste.class, 1f + 2f*hero.pointsInTalent(Talent.TIME_BACKSTEP));
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT, 1f, 0.7f);
			hero.interrupt();
			rested();
		}

		//someone may be standing there now, or the ground may be gone
		private static int landing( Hero hero, int cell ){
			if (cell == hero.pos) return cell;
			boolean ground = Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell];
			if (ground && Actor.findChar(cell) == null) return cell;
			return QuestNPC.freeNeighbour(Dungeon.level, cell);
		}
	}

	/** Opens what the sand can be spent on. */
	public static class SandPouch extends Skill {

		{
			image = ForkItemSprites.FORK_SAND;
		}

		@Override
		public String state(){
			Hours h = Hours.of(Dungeon.hero);
			return h == null ? super.state() : Messages.get(this, "state", h.sand());
		}

		@Override
		public String status(){
			Hours h = Hours.of(Dungeon.hero);
			return h == null ? null : Integer.toString(h.sand());
		}

		@Override
		protected void use( Hero hero ){
			if (Hours.is(hero)) WndSand.open(hero);
		}
	}
}
