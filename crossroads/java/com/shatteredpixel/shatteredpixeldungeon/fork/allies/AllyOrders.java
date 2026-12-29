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

import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.BoneMinion;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Orders for pets, summons and every other ally (ideas from Dungeon Crawl's shouts, Brogue's
 * allies and the follow / stay / attack commands of pet games).
 *
 * Each ally can be told to follow you, hold a spot, go somewhere, attack one enemy or retreat
 * to your side, and has a stance: aggressive (SPD's normal behaviour), defensive (only fights
 * what threatens you or it, and backs off when badly hurt) or passive (never starts a fight).
 * An ally that was never given an order behaves exactly as in SPD.
 *
 * Hooks: Mob.act (filterEnemy), Mob.Wandering (wanderTarget), Mob.holdAllies (followsHero),
 * DirectableAlly's own commands (directed), GameScene.examineObject (examine), Hero.rest (heroRested).
 */
public class AllyOrders {

	public enum Order { FOLLOW, HOLD, GOTO, ATTACK, RETREAT, ROAM }
	public enum Stance { AGGRESSIVE, DEFENSIVE, PASSIVE }

	//returned by wanderTarget: the ally should stand still this turn
	public static final int STAY = -2;

	//a defensive ally backs off below this share of its health, and goes back in above the second one
	private static final float HURT = 0.3f, RECOVERED = 0.6f;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ALLY_ORDERS);
	}

	//allies the hero can give orders to
	public static boolean commandable( Char ch ){
		if (!(ch instanceof Mob) || !ch.isAlive() || ch.alignment != Char.Alignment.ALLY) return false;
		if (Char.hasProp(ch, Char.Property.IMMOVABLE) || Char.hasProp(ch, Char.Property.STATIC)
				|| Char.hasProp(ch, Char.Property.OBJECT)) return false;
		return ((Mob) ch).state != ((Mob) ch).PASSIVE || ch.buff(OrderBuff.class) != null;
	}

	//every ally on this floor the hero can command, nearest first
	public static ArrayList<Mob> allies(){
		ArrayList<Mob> list = new ArrayList<>();
		if (Dungeon.level == null || Dungeon.hero == null) return list;
		for (Mob m : Dungeon.level.mobs){
			if (commandable(m)) list.add(m);
		}
		final int heroPos = Dungeon.hero.pos;
		java.util.Collections.sort(list, (a, b) -> Dungeon.level.distance(heroPos, a.pos) - Dungeon.level.distance(heroPos, b.pos));
		return list;
	}

	public static OrderBuff orders( Mob m ){
		OrderBuff b = m.buff(OrderBuff.class);
		return b != null ? b : Buff.affect(m, OrderBuff.class);
	}

	public static Order orderOf( Mob m ){
		OrderBuff b = m.buff(OrderBuff.class);
		return b == null ? Order.FOLLOW : b.order;
	}

	public static Stance stanceOf( Mob m ){
		OrderBuff b = m.buff(OrderBuff.class);
		return b == null ? Stance.AGGRESSIVE : b.stance;
	}

	// ---- giving orders ----

	public static void follow( Mob m ){
		if (m instanceof DirectableAlly) ((DirectableAlly) m).followHero();
		OrderBuff b = orders(m);
		b.set(Order.FOLLOW, -1, null);
		m.clearEnemy();
		acknowledge(m, "ack_follow");
	}

	public static void hold( Mob m ){
		goTo(m, m.pos, "ack_hold");
	}

	public static void goTo( Mob m, int cell ){
		goTo(m, cell, "ack_goto");
	}

	private static void goTo( Mob m, int cell, String ack ){
		if (m instanceof DirectableAlly) ((DirectableAlly) m).defendPos(cell);
		orders(m).set(cell == m.pos ? Order.HOLD : Order.GOTO, cell, null);
		m.clearEnemy();
		acknowledge(m, ack);
	}

	public static void attack( Mob m, Char target ){
		if (target == null || !target.isAlive() || target.alignment == Char.Alignment.ALLY || target == Dungeon.hero) return;
		if (m instanceof DirectableAlly) ((DirectableAlly) m).targetChar(target);
		else m.aggro(target);
		orders(m).set(Order.ATTACK, -1, target);
		m.forkTarget(target.pos);
		acknowledge(m, "ack_attack");
	}

	public static void retreat( Mob m ){
		if (m instanceof DirectableAlly) ((DirectableAlly) m).followHero();
		orders(m).set(Order.RETREAT, -1, null);
		m.clearEnemy();
		acknowledge(m, "ack_retreat");
	}

	//roams the floor freely, hunting every enemy it finds (sleeping ones too)
	public static void roam( Mob m ){
		if (m instanceof DirectableAlly) ((DirectableAlly) m).followHero();
		orders(m).set(Order.ROAM, -1, null);
		m.clearEnemy();
		if (!(m instanceof DirectableAlly)) m.state = m.WANDERING;
		acknowledge(m, "ack_roam");
	}

	//an ally that comes to another floor (stairs, Stasis, a pet that had fled) forgets every cell it remembers
	//from the last one: floors have different sizes, so an old cell can be outside the new map
	public static void arrived( Mob m ){
		m.forkTarget(-1);
		OrderBuff b = m.buff(OrderBuff.class);
		if (b != null){
			b.cell = -1;
			if (b.order == Order.HOLD || b.order == Order.GOTO) b.order = Order.FOLLOW;
		}
		if (m instanceof DirectableAlly) ((DirectableAlly) m).clearDefensingPos();
	}

	//ForkHooks.levelSwitched, also when a game is loaded: saves made with a cell outside the map
	public static void checkCells(){
		int len = Dungeon.level.length();
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment != Char.Alignment.ALLY) continue;
			OrderBuff b = m.buff(OrderBuff.class);
			if (m.forkTargetCell() >= len || b != null && b.cell >= len
					|| m instanceof DirectableAlly && ((DirectableAlly) m).forkDefending() >= len) arrived(m);
		}
	}

	//DirectableAlly.Wandering: where a roaming directable ally heads (otherwise the given fallback)
	public static int roamTarget( Mob m, int fallback ){
		if (!on()) return fallback;
		OrderBuff b = m.buff(OrderBuff.class);
		if (b == null || b.order != Order.ROAM) return fallback;
		int loot = AllySenses.target(m);
		if (loot != -1) return loot;
		if (b.cell < 0 || b.cell >= Dungeon.level.length() || b.cell == m.pos || !Dungeon.level.passable[b.cell] || Random.Int(15) == 0){
			b.cell = Dungeon.level.randomDestination(m);
		}
		return b.cell == -1 ? fallback : b.cell;
	}

	public static void stance( Mob m, Stance s ){
		orders(m).stance = s;
		if (s != Stance.AGGRESSIVE) m.clearEnemy();
		acknowledge(m, "ack_stance");
	}

	private static void acknowledge( Mob m, String key ){
		com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial.ordered();
		ForkFx.heard(m.sprite);
		if (m.sprite != null && m.sprite.visible){
			m.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(AllyOrders.class, key));
		}
	}

	//SPD's own ways of directing allies (re-using Spirit Hawk, Shadow Clone, the Dried Rose...) keep the orders in step
	public static void directed( Mob m, Order order, int cell, Char target ){
		if (!on()) return;
		OrderBuff b = m.buff(OrderBuff.class);
		if (b == null) return;
		if (b.order == order && b.cell == cell && b.targetId == (target == null ? -1 : target.id())) return;
		b.set(order, cell, target);
	}

	// ---- AI hooks ----

	//Mob.act, right after the mob picks its enemy: orders and stances can change that choice
	public static Char filterEnemy( Mob m, Char chosen, Collection<Char> recentlyAttackedBy ){
		if (m.alignment != Char.Alignment.ALLY) return chosen;
		//every ally gets its progress tracker (levels, skill tree, using skills on its own)
		if (AllyProgress.on() && m.buff(AllyProgress.AllyData.class) == null) AllyProgress.data(m);
		if (!on()) return chosen;
		WhistleGiver.check();
		OrderBuff b = m.buff(OrderBuff.class);
		if (b == null) return chosen;

		Char result = pick(m, b, chosen);
		if (result == null){
			recentlyAttackedBy.clear();
			if (m.state == m.HUNTING) m.state = m.WANDERING;
		}
		return result;
	}

	private static Char pick( Mob m, OrderBuff b, Char chosen ){
		//an explicit target comes first, whatever the stance
		if (b.order == Order.ATTACK){
			Char t = b.target();
			if (t != null && t.isAlive() && t.alignment != Char.Alignment.ALLY && Actor.chars().contains(t)){
				if (m instanceof DirectableAlly) m.forkTarget(t.pos);
				return t;
			}
			//target gone: back to following
			b.set(Order.FOLLOW, -1, null);
			if (m instanceof DirectableAlly) ((DirectableAlly) m).followHero();
			acknowledge(m, "ack_done");
		}

		if (b.order == Order.RETREAT || b.stance == Stance.PASSIVE) return null;

		if (b.stance == Stance.DEFENSIVE){
			if (m.HP < m.HT * HURT) b.hurt = true;
			else if (m.HP >= m.HT * RECOVERED) b.hurt = false;
			if (b.hurt) return null;
		}

		boolean holding = b.order == Order.HOLD || b.order == Order.GOTO;
		if (acceptable(m, b, chosen, holding)) return chosen;

		//the closest enemy didn't fit the orders; look for another one that does
		Char best = null;
		int bestDist = Integer.MAX_VALUE;
		for (Mob e : Dungeon.level.mobs){
			if (e.alignment != Char.Alignment.ENEMY || !e.isAlive() || e.invisible > 0) continue;
			if (m.fieldOfView == null || m.fieldOfView.length != Dungeon.level.length() || !m.fieldOfView[e.pos]) continue;
			if (e.state == e.PASSIVE || e.isInvulnerable(m.getClass())) continue;
			//only a roaming ally goes looking for sleeping or unaware enemies
			if (b.order != Order.ROAM && (e.state == e.SLEEPING || e.state == e.WANDERING)) continue;
			if (!acceptable(m, b, e, holding)) continue;
			int d = Dungeon.level.distance(m.pos, e.pos);
			if (d < bestDist){
				best = e;
				bestDist = d;
			}
		}
		return best;
	}

	private static boolean acceptable( Mob m, OrderBuff b, Char e, boolean holding ){
		if (e == null || !e.isAlive() || e.alignment == Char.Alignment.ALLY || e == Dungeon.hero) return false;
		//holding a spot: only what it can hit from where it stands
		if (holding && !m.canAttackFrom(e)) return false;
		if (b.stance == Stance.DEFENSIVE){
			Hero hero = Dungeon.hero;
			boolean threat = Dungeon.level.distance(e.pos, hero.pos) <= 2
					|| Dungeon.level.distance(e.pos, m.pos) <= 1;
			if (e instanceof Mob) threat = threat || ((Mob) e).isTargeting(hero) && ((Mob) e).state == ((Mob) e).HUNTING
					|| ((Mob) e).isTargeting(m);
			if (!threat) return false;
		}
		return true;
	}

	//Mob.Wandering.continueWandering: where an ally with orders goes when it has nobody to fight.
	//-1 = no orders (SPD's own wandering), STAY = stand still this turn
	public static int wanderTarget( Mob m ){
		if (m.alignment != Char.Alignment.ALLY || !on()) return -1;
		OrderBuff b = m.buff(OrderBuff.class);
		if (b == null) return -1;
		Hero hero = Dungeon.hero;
		switch (b.order){
			case ROAM:
				return AllySenses.target(m); //SPD's own wandering, unless it's fetching loot
			case HOLD: case GOTO:
				if (m.pos == b.cell) return STAY;
				return b.cell;
			case FOLLOW: case RETREAT: case ATTACK: default:
				int keep = b.order == Order.RETREAT || b.hurt ? 1 : 2;
				if (Dungeon.level.distance(m.pos, hero.pos) <= keep) return STAY;
				return hero.pos;
		}
	}

	//Mob.holdAllies: allies told to follow, retreat or explore come along to the next floor if they're close
	public static boolean followsHero( Mob m, int heroPos ){
		if (!on() || m.alignment != Char.Alignment.ALLY) return false;
		if (m.buff(com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodItems.Captured.class) != null) return false; //it belongs to its floor
		OrderBuff b = m.buff(OrderBuff.class);
		if (b == null || (b.order != Order.FOLLOW && b.order != Order.RETREAT && b.order != Order.ATTACK
				&& b.order != Order.ROAM)) return false;
		if (b.order == Order.ATTACK) b.set(Order.FOLLOW, -1, null);
		return Dungeon.level.distance(heroPos, m.pos) <= 5;
	}

	//GameScene.examineObject: examining an ally opens its orders
	public static boolean examine( Object o ){
		if (!on() || !commandable((Char) (o instanceof Char ? o : null))) return false;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(new WndAllyOrders((Mob) o));
		return true;
	}

	//Hero.rest: allies close to a resting hero lick their wounds (Brogue's allies heal between fights)
	public static void heroRested( Hero hero ){
		if (!ForkSettings.on(ForkSettings.Feature.ALLY_CARE) || Dungeon.level == null) return;
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive()
					&& Dungeon.level.heroFOV[m.pos] && m.state == m.HUNTING) return; //no resting in a fight
		}
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (!commandable(m) || m.HP >= m.HT) continue;
			if (m.buff(Corruption.class) != null) continue; //corruption eats them away by design
			if (m instanceof BoneMinion && ((BoneMinion) m).kind() != BoneMinion.ETERNAL) continue; //crumbling bones
			if (Dungeon.level.distance(m.pos, hero.pos) > 3) continue;
			if (Random.Int(2) != 0) continue;
			int heal = Math.max(1, m.HT / 30);
			heal = Math.min(heal, m.HT - m.HP);
			m.HP += heal;
			if (m.sprite != null && m.sprite.visible){
				m.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			}
		}
	}

	public static String orderName( Mob m ){
		return Messages.get(AllyOrders.class, "order_" + orderOf(m).name().toLowerCase());
	}

	public static String stanceName( Stance s ){
		return Messages.get(AllyOrders.class, "stance_" + s.name().toLowerCase());
	}

	/** Hidden buff that stores an ally's current order and stance (saved with the ally). */
	public static class OrderBuff extends Buff {

		public Order order = Order.FOLLOW;
		public Stance stance = Stance.AGGRESSIVE;
		public int cell = -1;
		public int targetId = -1;
		public boolean hurt = false;
		//turns left before each ally skill can be used again, by AllySkills.Skill ordinal
		public int[] cooldowns = new int[AllySkills.Skill.values().length];

		public void set( Order order, int cell, Char target ){
			this.order = order;
			this.cell = cell;
			this.targetId = target == null ? -1 : target.id();
		}

		public Char target(){
			if (targetId == -1) return null;
			Actor a = Actor.findById(targetId);
			return a instanceof Char ? (Char) a : null;
		}

		@Override
		public boolean act() {
			for (int i = 0; i < cooldowns.length; i++) if (cooldowns[i] > 0) cooldowns[i]--;
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put("order", order.name());
			bundle.put("stance", stance.name());
			bundle.put("cell", cell);
			bundle.put("target", targetId);
			bundle.put("hurt", hurt);
			bundle.put("cooldowns", cooldowns);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			try { order = Order.valueOf(bundle.getString("order")); } catch (Exception e){ order = Order.FOLLOW; }
			try { stance = Stance.valueOf(bundle.getString("stance")); } catch (Exception e){ stance = Stance.AGGRESSIVE; }
			cell = bundle.getInt("cell");
			targetId = bundle.getInt("target");
			hurt = bundle.getBoolean("hurt");
			if (bundle.contains("cooldowns")){
				int[] cd = bundle.getIntArray("cooldowns");
				System.arraycopy(cd, 0, cooldowns, 0, Math.min(cd.length, cooldowns.length));
			}
		}
	}

	/** Teaches the hero to give orders the first time they have an ally (once per run). It was a whistle. */
	public static class WhistleGiver {
		private static final String KEY = "command_whistle_given";

		public static void check(){
			Hero hero = Dungeon.hero;
			if (hero == null || !hero.isAlive() || ForkQuests.get(KEY) > 0) return;
			ForkQuests.set(KEY, 1);
			if (Skills.get(hero, CommandWhistle.class) != null) return;
			GLog.p(Messages.get(AllyOrders.class, "whistle_given"));
			Skills.learn(hero, new CommandWhistle());
		}
	}
}
