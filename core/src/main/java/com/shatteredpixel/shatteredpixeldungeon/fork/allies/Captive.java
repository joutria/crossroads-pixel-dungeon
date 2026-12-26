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

package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

/**
 * Brogue's captives: now and then a floor holds a shackled monster that its own kind keeps
 * prisoner, with a guard asleep beside it. Free it (a few turns of work) and it fights
 * beside you as an ally you can give orders to. It doesn't grow, so it falls behind after
 * a few floors.
 */
public class Captive {

	public static final float CHANCE = 0.2f;
	public static final float FREE_TIME = 3f;

	private static final Class<?>[] TYPES = { Gnoll.class, Crab.class, Guard.class, DM100.class, Brute.class, Bat.class,
			Monk.class, Golem.class, Scorpio.class, Succubus.class, DevSample.class };

	private static Class<? extends Mob> pickType( int depth ){
		if (depth <= 4)  return Random.oneOf(Gnoll.class, Crab.class);
		if (depth <= 9)  return Random.oneOf(Guard.class, DM100.class);
		if (depth <= 14) return Random.oneOf(Brute.class, Bat.class);
		if (depth <= 19) return Random.oneOf(Monk.class, Golem.class);
		return Random.oneOf(Scorpio.class, Succubus.class);
	}

	//ForkFloor.decorate, new main-path floors only
	public static void place( Level level ){
		if (!ForkSettings.on(ForkSettings.Feature.CAPTIVES)) return;
		if (!(level instanceof RegularLevel) || Dungeon.branch != 0 || Dungeon.depth < 3) return;
		if (Random.Float() >= CHANCE) return;

		for (int tries = 0; tries < 80; tries++){
			int cell = level.randomRespawnCell(null);
			if (cell == -1 || level.findMob(cell) != null) continue;
			//chained up for good: not in a corridor, nor behind a lock
			if (!com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement.good(level, cell)) continue;
			Mob m = Reflection.newInstance(pickType(Dungeon.depth));
			if (m == null) return;
			m.pos = cell;
			shackle(m);
			level.mobs.add(m);

			//a jailer sleeps next to it
			for (int n : PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (c >= 0 && c < level.length() && level.passable[c] && !level.solid[c] && level.findMob(c) == null){
					Mob guard = level.createMob();
					if (guard != null){
						guard.pos = c;
						guard.state = guard.SLEEPING;
						level.mobs.add(guard);
					}
					break;
				}
			}
			return;
		}
	}

	public static void shackle( Mob m ){
		m.alignment = Char.Alignment.NEUTRAL;
		m.state = m.PASSIVE;
		m.HP = Math.max(1, Math.round(m.HT * 0.6f));
		Buff.affect(m, Shackles.class);
	}

	//Char.interact: tapping a captive asks whether to free it
	public static boolean interact( Char self, Char c ){
		if (!(self instanceof Mob) || !(c instanceof Hero) || self.buff(Shackles.class) == null) return false;
		final Mob m = (Mob) self;
		final Hero hero = (Hero) c;
		//interact runs on the actor thread: windows (and their text) must be built on the render thread
		com.watabou.noosa.Game.runOnRenderThread(new com.watabou.utils.Callback() {
			@Override
			public void call() {
				showFreeWindow(m, hero);
			}
		});
		return true;
	}

	private static void showFreeWindow( final Mob m, final Hero hero ){
		GameScene.show(new WndOptions(m.sprite(), Messages.titleCase(Messages.get(Captive.class, "title", m.name())),
				Messages.get(Captive.class, "ask", m.name()),
				Messages.get(Captive.class, "free"), Messages.get(Captive.class, "leave")){
			@Override
			protected void onSelect( int index ) {
				if (index != 0 || !m.isAlive() || m.buff(Shackles.class) == null) return;
				hero.sprite.operate(m.pos);
				Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
				free(m);
				hero.spendAndNext(FREE_TIME);
			}
		});
	}

	public static void free( Mob m ){
		Shackles s = m.buff(Shackles.class);
		if (s != null) s.detach();
		Buff.affect(m, Freed.class);
		m.state = m.WANDERING;
		AllyOrders.orders(m).set(AllyOrders.Order.FOLLOW, -1, null);
		if (m.sprite != null){
			m.sprite.emitter().burst(Speck.factory(Speck.HEART), 4);
			m.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Captive.class, "thanks"));
		}
		GLog.p(Messages.get(Captive.class, "freed", m.name()));
	}

	//ForkHooks.levelSwitched: captives freed before Freed existed turned on the hero when the game was loaded.
	//Only allies are ever given orders, so those that carry some were friends
	public static void checkFreed(){
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == Char.Alignment.ENEMY && m.buff(AllyOrders.OrderBuff.class) != null && m.buff(Shackles.class) == null && canBeCaptive(m)){
				Buff.affect(m, Freed.class);
				m.state = m.WANDERING;
			}
		}
	}

	private static boolean canBeCaptive( Mob m ){
		for (Class<?> c : TYPES) if (m.getClass() == c) return true;
		return false;
	}

	/** A freed captive is a friend for good: mobs don't save their side, so this sets it again on loading. */
	public static class Freed extends Buff {

		{
			revivePersists = true;
		}

		@Override
		public boolean attachTo( Char target ){
			if (!super.attachTo(target)) return false;
			target.alignment = Char.Alignment.ALLY;
			return true;
		}
	}

	/** The chains: keeps the captive still, neutral and passive. */
	public static class Shackles extends Buff {

		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo(target)){
				//also when a saved game is loaded, or it would be an enemy until its first turn
				target.alignment = Char.Alignment.NEUTRAL;
				target.rooted = true;
				return true;
			}
			return false;
		}

		@Override
		public void detach() {
			super.detach();
			target.rooted = false;
		}

		@Override
		public boolean act() {
			//alarms and such can wake it up: chains say otherwise
			if (target instanceof Mob){
				Mob m = (Mob) target;
				m.alignment = Char.Alignment.NEUTRAL;
				if (m.state != m.PASSIVE) m.state = m.PASSIVE;
			}
			target.rooted = true;
			spend(TICK);
			return true;
		}

		@Override
		public void fx( boolean on ) {
			if (on) target.sprite.add(CharSprite.State.PARALYSED);
			else target.sprite.remove(CharSprite.State.PARALYSED);
		}

		@Override
		public int icon() {
			return BuffIndicator.ROOTS;
		}

		@Override
		public String name() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}
	}

	/** Dev menu: a gnoll in chains. */
	public static class DevSample extends Gnoll {
		private boolean shackled = false;

		@Override
		protected void onAdd() {
			super.onAdd();
			if (!shackled && buff(Shackles.class) == null && alignment == Alignment.ENEMY){
				shackled = true;
				shackle(this);
			}
		}

		@Override
		public void storeInBundle( com.watabou.utils.Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put("shackled", shackled);
		}

		@Override
		public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
			super.restoreFromBundle(bundle);
			shackled = bundle.getBoolean("shackled");
		}
	}
}
