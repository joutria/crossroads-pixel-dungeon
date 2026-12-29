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

package com.shatteredpixel.shatteredpixeldungeon.fork.nods;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.VineRope;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Living;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalArena;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalBoss;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.PassiveSkill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** Lasting prizes: abilities the hero has, not items (fork/skills). Nods.look finds out once a turn which ones. */
public class NodRelics {

	private static int quiet = 0, beat = 0;

	//Nods.reset: another run, or another save
	static void reset(){
		quiet = beat = 0;
		Rope.lastHP = -1;
		Ochre.actions = 0;
	}

	//Nods.turn
	static void turn( Hero hero ){
		if (Nods.dongfus && ++beat >= Dongfus.EVERY){
			beat = 0;
			Dongfus.guard(hero);
		}
		boolean calm = hero.visibleEnemies() == 0;
		if (calm) quiet++;
		else {
			//a fight begins
			int part = Math.round(hero.HT * Rope.share(Rope.COURAGE));
			if (quiet >= 10 && part > 0) shield(hero, part);
			quiet = 0;
		}
		Rope.watchFight(hero);
		NodItems.Hungry hungry = hero.buff(NodItems.Hungry.class);
		if (hungry != null) hungry.scare(hero);
	}

	private static void shield( Hero hero, int amount ){
		Barrier b = Buff.affect(hero, Barrier.class);
		if (b.shielding() < amount) b.setShield(amount);
	}

	//Nods.mobDied
	static void mobDied( Mob mob ){
		Ochre.beaten(mob);
		if (mob instanceof RivalBoss && Dungeon.level instanceof RivalArena){
			if (ForkQuests.get("rope_healed_" + Dungeon.depth) == 0) Rope.strand(Rope.POWER);
			int rivals = 1;
			for (int d : new int[]{ 5, 15, 20, 25 }) if (d != Dungeon.depth && ForkQuests.get("rival_" + d) >= 2) rivals++;
			if (rivals >= 2 && Nods.Nod.CANNON.open()) Nods.win(Nods.Nod.CANNON, mob.pos);
		}
	}

	//------------------------------------------------------------------

	/** More health, and a shield as thick as the crowd around you. */
	public static class Dongfus extends PassiveSkill {

		public static final float HEALTH = 0.12f, SHIELD = 0.03f;
		static final int EVERY = 5;

		{ image = ForkItemSprites.NOD_DONGFUS; }

		@Override
		public String state(){
			return Messages.get(this, "brief");
		}

		static void guard( Hero hero ){
			int near = 0;
			for (Mob m : Nods.foes(hero)) if (Dungeon.level.adjacent(m.pos, hero.pos)) near++;
			if (near > 0) shield(hero, Math.max(1, Math.round(hero.HT * SHIELD * near)));
		}

		@Override
		public ItemSprite.Glowing glowing(){
			return new ItemSprite.Glowing(0x33FF77);
		}
	}

	//------------------------------------------------------------------

	/** Three golden ropes, one for each virtue. Together they are worth double. */
	public static class Rope extends PassiveSkill {

		public static final int POWER = 1, WISDOM = 2, COURAGE = 4, ALL = 7;
		public static final float SHARE = 0.08f;

		private int strands = 0;

		{ image = ForkItemSprites.NOD_ROPE; }

		int strands(){
			return strands;
		}

		//the strands won in this run
		static int won(){
			return ForkQuests.get("rope_strands") & ALL;
		}

		//what one virtue gives, with what the hero carries
		static float share( int strand ){
			if ((Nods.rope & strand) == 0) return 0f;
			return Nods.rope == ALL ? 2*SHARE : SHARE;
		}

		//wins a strand; the ones already carried are knotted to it
		static void strand( int strand ){
			if (!Nods.on() || Dungeon.hero == null || (won() & strand) != 0) return;
			ForkQuests.set("rope_strands", won() | strand);
			Rope rope = new Rope();
			rope.strands = won();
			Skills.learn(Dungeon.hero, rope);
			GLog.p(Messages.get(Rope.class, "strand_" + strand));
			Sample.INSTANCE.play(Assets.Sounds.MASTERY);
			if (won() != ALL) return;
			GLog.p(Messages.get(Rope.class, "whole"));
			VineRope vine = new VineRope();
			vine.quantity(20);
			if (!vine.collect(Dungeon.hero.belongings.backpack)) Dungeon.level.drop(vine, Dungeon.hero.pos);
			Nods.won(Nods.Nod.ROPE);
		}

		private static int lastHP = -1;

		//the strand of power is for beating a rival with no healing: what grows back by itself doesn't count
		static void watchFight( Hero hero ){
			if (!(Dungeon.level instanceof RivalArena) || !BossHealthBar.isAssigned()){
				lastHP = -1;
				return;
			}
			String key = "rope_healed_" + Dungeon.depth;
			boolean healed = hero.buff(Healing.class) != null || lastHP >= 0 && hero.HP - lastHP > Math.max(2, hero.HT/20);
			lastHP = hero.HP;
			if (!healed || ForkQuests.get(key) > 0 || (won() & POWER) != 0) return;
			ForkQuests.set(key, 1);
			GLog.w(Messages.get(Rope.class, "healed"));
		}

		@Override
		protected void absorb( Skill other ){
			strands |= ((Rope) other).strands;
		}

		@Override
		public String state(){
			if (strands == ALL) return Messages.get(this, "brief_whole", Math.round(200 * SHARE));
			StringBuilder s = new StringBuilder();
			for (int i : new int[]{ POWER, WISDOM, COURAGE }){
				if ((strands & i) != 0) s.append(s.length() > 0 ? ", " : "").append(Messages.get(this, "brief_" + i, Math.round(100 * SHARE)));
			}
			return s.toString();
		}

		@Override
		public int image(){
			switch (Integer.bitCount(strands)){
				case 3:  return ForkItemSprites.NOD_ROPE + 2;
				case 2:  return ForkItemSprites.NOD_ROPE + 1;
				default: return ForkItemSprites.NOD_ROPE;
			}
		}

		@Override
		public String desc(){
			StringBuilder s = new StringBuilder(super.desc());
			int part = Math.round(100 * (strands == ALL ? 2*SHARE : SHARE));
			for (int i : new int[]{ POWER, WISDOM, COURAGE }){
				s.append("\n\n").append(Messages.get(this, (strands & i) != 0 ? "has_" + i : "missing_" + i, part));
			}
			return s.toString();
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("strands", strands);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			strands = bundle.getInt("strands");
		}

		//the dev menu hands out a whole one
		public Rope whole(){
			strands = ALL;
			return this;
		}
	}

	//------------------------------------------------------------------

	/** Up to seven pieces, each won in a race. With all of them, a golden form once a floor. */
	public static class Cacao extends Skill {

		public static final int ALL = 7;
		public static final float SPEED = 0.02f;

		private int pieces = 1;

		{ image = ForkItemSprites.NOD_CACAO; }

		int pieces(){
			return pieces;
		}

		static int won(){
			return Math.min(ALL, ForkQuests.get("cacao_won"));
		}

		//how many races this run should have had by now: one a region, or two if the run has only five
		static int due(){
			int each = Living.lastRegion() > 4 ? 1 : 2;
			return Math.min(ALL, each * (Living.region() + 1)) - won();
		}

		static void piece( Hero hero ){
			ForkQuests.add("cacao_won", 1);
			Cacao c = new Cacao();
			c.pieces = won();
			Skills.learn(hero, c);
			GLog.p(Messages.get(Cacao.class, "piece", won(), ALL));
			if (won() < ALL) return;
			//only now it has a button
			Skills.toFreeSlot(Skills.get(hero, Cacao.class));
			GLog.p(Messages.get(Cacao.class, "whole"));
			Nods.won(Nods.Nod.CACAO);
		}

		static int price(){
			return 10 * ForkRegions.displayDepth();
		}

		//the speed always works; the golden form is a button, once they are all there
		@Override
		public Kind kind(){
			return pieces >= ALL ? Kind.ACTIVE : Kind.PASSIVE;
		}

		@Override
		protected void absorb( Skill other ){
			pieces = Math.max(pieces, ((Cacao) other).pieces);
		}

		@Override
		public boolean ready(){
			return !usedHere() && Dungeon.gold >= price();
		}

		@Override
		public String state(){
			if (pieces < ALL) return Messages.get(this, "brief", Math.round(100 * SPEED * pieces), pieces, ALL);
			if (usedHere()) return Messages.get(Skill.class, "state_floor");
			return Messages.get(this, "state", price());
		}

		@Override
		protected void use( Hero hero ){
			if (usedHere()) GLog.w(Messages.get(Skill.class, "once"));
			else if (Dungeon.gold < price()) GLog.w(Messages.get(this, "poor", price()));
			else {
				Dungeon.gold -= price();
				useHere();
				Buff.affect(hero, Golden.class, Golden.LENGTH);
				GameScene.flash(0x80FFE040);
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
				hero.spendAndNext(1f);
			}
		}

		@Override
		public int image(){
			return pieces >= ALL ? ForkItemSprites.NOD_CACAO_GOLD : ForkItemSprites.NOD_CACAO;
		}

		@Override
		public String status(){
			return pieces >= ALL ? null : pieces + "/" + ALL;
		}

		@Override
		public String desc(){
			return super.desc() + "\n\n" + (pieces >= ALL ? Messages.get(this, "golden", price())
					: Messages.get(this, "count", pieces, Math.round(100 * SPEED * pieces)));
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("pieces", pieces);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			pieces = bundle.getInt("pieces");
		}

		public Cacao whole(){
			pieces = ALL;
			return this;
		}
	}

	/** Twice as fast, and almost nothing hurts. */
	public static class Golden extends NodItems.Boost {

		static final float LENGTH = 20f;

		@Override protected float length(){ return LENGTH; }
		@Override protected int colour(){ return 0xFFDD33; }

		@Override
		public void fx( boolean on ){
			if (on) target.sprite.add(CharSprite.State.ILLUMINATED);
			else target.sprite.remove(CharSprite.State.ILLUMINATED);
		}
	}

	/** Running for a piece of cacao before the sand runs out. */
	public static class Race extends Buff {

		int left = 0, total = 1, goal = -1, floor = 0, glass = -1;

		//the cells from the hero to the goal, for RaceMark: worked out here because PathFinder belongs to this thread
		volatile int[] way = new int[0];

		{ type = buffType.NEUTRAL; }

		static int here(){
			return Dungeon.branch * 1000 + Dungeon.depth;
		}

		@Override
		public boolean act(){
			if (floor != here()) lose("left");
			//close enough to grab it: an exact tap at a full run would be the hard part
			else if (Dungeon.level.adjacent(target.pos, goal) && Dungeon.level.heroFOV[goal]) win();
			else if (left-- <= 0) lose("late");
			else {
				findWay();
				spend(TICK);
			}
			return true;
		}

		//where one can run: a trap would end the race
		static boolean[] ways(){
			boolean[] open = Dungeon.level.passable.clone();
			for (Trap t : Dungeon.level.traps.valueList()) if (t.active) open[t.pos] = false;
			return open;
		}

		void findWay(){
			PathFinder.Path path = PathFinder.find(target.pos, goal, ways());
			if (path == null) return;
			int[] cells = new int[path.size()];
			int i = 0;
			for (int c : path) cells[i++] = c;
			way = cells;
		}

		@Override
		public void fx( boolean on ){
			if (!on || floor != here()) return;
			findWay();
			RaceMark.show(this);
		}

		void win(){
			detach();
			glass(true);
			//the next floor may have another one, if this run is still owed any
			ForkQuests.set("cacao_glass", 0);
			Cacao.piece(Dungeon.hero);
			Sample.INSTANCE.play(Assets.Sounds.MASTERY);
			clearGoal();
		}

		private void glass( boolean won ){
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof NodProps.Hourglass && m.pos == glass) ((NodProps.Hourglass) m).turned(won);
			}
		}

		void lose( String why ){
			detach();
			if (floor == here()) glass(false);
			GLog.n(Messages.get(this, why));
			Sample.INSTANCE.play(Assets.Sounds.DEGRADE);
			clearGoal();
		}

		void clearGoal(){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m instanceof NodProps.Prize) ((NodProps.Prize) m).leave();
		}

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public String iconTextDisplay(){
			return Integer.toString(left);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, 1f - left / (float) total);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", left);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("left", left);
			bundle.put("total", total);
			bundle.put("goal", goal);
			bundle.put("glass", glass);
			bundle.put("race_floor", floor);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			left = bundle.getInt("left");
			total = Math.max(1, bundle.getInt("total"));
			goal = bundle.getInt("goal");
			glass = bundle.contains("glass") ? bundle.getInt("glass") : -1;
			floor = bundle.getInt("race_floor");
		}
	}

	//------------------------------------------------------------------

	/** One action in six is free. For whoever has beaten 45 kinds of enemy in this run. */
	public static class Ochre extends PassiveSkill {

		public static final int SPECIES = 45, EVERY = 6;

		private static int actions = 0;

		{ image = ForkItemSprites.NOD_OCHRE; }

		@Override
		public String state(){
			return Messages.get(this, "brief");
		}

		static int species(){
			return ForkQuests.get("ochre_species");
		}

		//a run that was already deep when this arrived has fewer kinds left to meet
		static int need(){
			int need = ForkQuests.get("ochre_need");
			return need > 0 ? need : SPECIES;
		}

		static void beaten( Mob mob ){
			if (mob.EXP <= 0 || Char.hasProp(mob, Char.Property.OBJECT) || Nods.Nod.OCHRE.state() == Nods.WON) return;
			if (ForkQuests.get("ochre_need") == 0){
				ForkQuests.set("ochre_need", Math.max(20, SPECIES - Math.max(0, ForkRegions.displayDepth() - 3)));
			}
			String key = "sp_" + mob.getClass().getSimpleName();
			if (ForkQuests.get(key) > 0) return;
			ForkQuests.set(key, 1);
			ForkQuests.add("ochre_species", 1);
			int n = species();
			if (n >= need()) Nods.win(Nods.Nod.OCHRE, mob.pos);
			else if (n % 10 == 0) GLog.i(Messages.get(Ochre.class, "progress", n, need()));
		}

		//Hero.spend
		static float spend( Hero hero, float time ){
			if (++actions < EVERY) return time;
			actions = 0;
			if (hero.sprite != null && hero.sprite.emitter() != null) hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 2);
			return Math.max(0, time - 1f);
		}
	}

}
