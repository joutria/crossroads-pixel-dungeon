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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.BoneMinion;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Skills you can tell an ally to use, from its orders window. Every ally knows the three
 * basic ones; the pet has one per shape and the necromancer's skeletons can blow themselves up.
 * Each skill has its own cooldown, counted in the ally's turns.
 */
public class AllySkills {

	public enum Skill {
		//every ally
		TAUNT        ( 30,  false ),
		CHARGE       ( 25,  true ),
		SECOND_WIND  ( 120, false ),
		//pet, by shape
		BITE         ( 15,  true ),
		SHELL        ( 40,  false ),
		SWOOP        ( 20,  true ),
		FIRE_BREATH  ( 30,  true ),
		WEB          ( 25,  true ),
		VENOM        ( 18,  true ),
		//necromancer's skeletons
		BONE_BURST   ( 0,   false );

		public final int cooldown;
		public final boolean targeted;

		Skill( int cooldown, boolean targeted ){
			this.cooldown = cooldown;
			this.targeted = targeted;
		}

		public String title(){
			return Messages.get(AllySkills.class, name().toLowerCase());
		}

		public String desc(){
			return Messages.get(AllySkills.class, name().toLowerCase() + "_desc");
		}
	}

	//the active skills this ally knows (its tree's roots plus what it learned), species first
	public static ArrayList<Skill> skillsOf( Mob m ){
		return AllyTree.actives(m);
	}

	public static int cooldown( Mob m, Skill s ){
		AllyProgress.AllyData d = m.buff(AllyProgress.AllyData.class);
		AllyOrders.OrderBuff b = m.buff(AllyOrders.OrderBuff.class);
		//older saves kept cooldowns with the orders
		return Math.max(d == null ? 0 : d.cooldowns[s.ordinal()], b == null ? 0 : b.cooldowns[s.ordinal()]);
	}

	public static void use( final Mob m, final Skill s ){
		if (!m.isAlive() || cooldown(m, s) > 0) return;
		if (s.targeted){
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect( Integer cell ) {
					if (cell == null || !m.isAlive()) return;
					if (perform(m, s, cell)) done(m, s);
				}
				@Override
				public String prompt() {
					return Messages.get(AllySkills.class, "prompt", s.title());
				}
			});
		} else if (perform(m, s, -1)){
			done(m, s);
		}
	}

	static void done( Mob m, Skill s ){
		AllyProgress.data(m).cooldowns[s.ordinal()] = s.cooldown;
		if (m.isAlive()){
			m.forkSpend(1f);
			if (m.sprite != null && m.sprite.visible) m.sprite.showStatus(CharSprite.NEUTRAL, s.title());
		}
	}

	//skills used by the ally on its own stay quiet when the moment passed
	static boolean quiet = false;

	private static void warn( String msg ){
		if (!quiet) GLog.w(msg);
	}

	private static Char enemyAt( int cell, int range, Mob m ){
		Char ch = Actor.findChar(cell);
		if (ch == null || ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[cell]){
			warn(Messages.get(AllySkills.class, "no_target"));
			return null;
		}
		if (Dungeon.level.distance(m.pos, cell) > range){
			warn(Messages.get(AllySkills.class, "too_far"));
			return null;
		}
		return ch;
	}

	//does the skill; false if it couldn't be used (nothing spent)
	public static boolean perform( Mob m, Skill s, int cell ){
		switch (s){
			case TAUNT: {
				int n = 0;
				for (Mob e : Dungeon.level.mobs.toArray(new Mob[0])){
					if (e.alignment == Char.Alignment.ENEMY && e.isAlive()
							&& Dungeon.level.distance(e.pos, m.pos) <= 5 && e.state != e.PASSIVE){
						e.aggro(m);
						n++;
					}
				}
				if (m.sprite != null) m.sprite.centerEmitter().burst(Speck.factory(Speck.SCREAM), 3);
				if (n == 0) GLog.i(Messages.get(AllySkills.class, "taunt_none"));
				return true;
			}
			case SECOND_WIND: {
				int heal = Math.min(m.HT - m.HP, Math.max(1, Math.round(m.HT * 0.35f)));
				if (heal <= 0){
					warn(Messages.get(AllySkills.class, "full_hp"));
					return false;
				}
				m.HP += heal;
				if (m.sprite != null) m.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				return true;
			}
			case SHELL:
				Buff.affect(m, Barrier.class).setShield(Math.max(5, m.HT / 2));
				return true;
			case BONE_BURST: {
				int power = Math.max(4, m.HT / 2);
				for (int n : PathFinder.NEIGHBOURS8){
					Char ch = Actor.findChar(m.pos + n);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY){
						ch.damage(Random.NormalIntRange(power / 2, power), m);
					}
				}
				if (m.sprite != null) m.sprite.emitter().burst(Speck.factory(Speck.BONE), 12);
				m.die(null);
				return true;
			}
			case CHARGE: case SWOOP: {
				Char e = enemyAt(cell, 5, m);
				if (e == null) return false;
				int spot = landingSpot(m, e);
				if (spot == -1){
					warn(Messages.get(AllySkills.class, "no_path"));
					return false;
				}
				if (spot != m.pos){
					int from = m.pos;
					m.move(spot);
					if (m.sprite != null) m.sprite.move(from, spot);
				}
				int before = e.HP;
				m.attack(e, s == Skill.CHARGE ? 1.5f : 1.2f, 0, 2f);
				if (s == Skill.SWOOP && before > e.HP){
					int heal = Math.min(m.HT - m.HP, (before - Math.max(0, e.HP)) / 2);
					if (heal > 0){
						m.HP += heal;
						if (m.sprite != null) m.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
					}
				}
				return true;
			}
			case VENOM: {
				Char e = enemyAt(cell, 1, m);
				if (e == null) return false;
				m.attack(e, 1f, 0, 2f);
				if (e.isAlive()) Buff.affect(e, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class).set(4 + m.HT / 5);
				return true;
			}
			case BITE: {
				Char e = enemyAt(cell, 1, m);
				if (e == null) return false;
				m.attack(e, 1.3f, 0, 2f);
				if (e.isAlive()) Buff.affect(e, Bleeding.class).set(Math.max(3, m.HT / 6));
				return true;
			}
			case FIRE_BREATH: {
				if (Dungeon.level.distance(m.pos, cell) > 4 || !Dungeon.level.heroFOV[cell]){
					warn(Messages.get(AllySkills.class, "too_far"));
					return false;
				}
				Ballistica path = new Ballistica(m.pos, cell, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
				for (int c : path.subPath(1, path.dist)){
					if (c == Dungeon.hero.pos) break;
					if (!Dungeon.level.water[c]) GameScene.add(Blob.seed(c, 3, Fire.class));
				}
				if (m.sprite != null) m.sprite.zap(cell);
				return true;
			}
			case WEB: {
				if (Dungeon.level.distance(m.pos, cell) > 5 || !Dungeon.level.heroFOV[cell] || Dungeon.level.solid[cell]){
					warn(Messages.get(AllySkills.class, "too_far"));
					return false;
				}
				GameScene.add(Blob.seed(cell, 20, Web.class));
				for (int n : PathFinder.NEIGHBOURS4){
					int c = cell + n;
					if (!Dungeon.level.solid[c] && c != Dungeon.hero.pos) GameScene.add(Blob.seed(c, 10, Web.class));
				}
				return true;
			}
		}
		return false;
	}

	//a free cell next to the enemy that the ally can reach in a few steps
	private static int landingSpot( Mob m, Char e ){
		if (Dungeon.level.adjacent(m.pos, e.pos)) return m.pos;
		boolean[] pass = Dungeon.findPassable(m, Dungeon.level.passable, Dungeon.level.heroFOV, true).clone();
		pass[m.pos] = true;
		PathFinder.buildDistanceMap(m.pos, pass, 6);
		int best = -1, bestDist = Integer.MAX_VALUE;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = e.pos + n;
			if (c < 0 || c >= Dungeon.level.length() || !pass[c] || Actor.findChar(c) != null) continue;
			if (PathFinder.distance[c] < bestDist){
				best = c;
				bestDist = PathFinder.distance[c];
			}
		}
		return bestDist <= 6 ? best : -1;
	}

	/** The skill tree window for one ally (kept under this name for the windows that open it). */
	public static class WndAllySkills extends WndSkillTree {
		public WndAllySkills( Mob ally ){
			super(ally);
		}
	}
}
