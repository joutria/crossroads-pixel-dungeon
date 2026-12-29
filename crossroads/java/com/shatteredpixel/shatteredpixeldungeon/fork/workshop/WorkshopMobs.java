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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** The creatures of Santa's workshop, floor by floor. */
public class WorkshopMobs {

	public static Class<?>[] all(){
		return new Class<?>[]{ Snowman.class, Snowling.class, Wolf.class, Biter.class, PaperBird.class, TinSoldier.class,
				WindUp.class, CoalImp.class, Helper.class, Grumbler.class, Bell.class };
	}

	/** They give about twice the experience of the dungeon's, since each floor here is worth two. */
	static abstract class Dweller extends RegionMob {

		{
			maxLvl = 30;
		}

		//reading about one in the mail room tells you where to hit it
		@Override
		public int defenseProc( Char enemy, int damage ){
			damage = super.defenseProc(enemy, damage);
			return enemy == Dungeon.hero ? WorkshopProps.Letters.known(this, damage) : damage;
		}
	}

	//--- the snowy forest ---

	/** Falls apart into two small ones. */
	public static class Snowman extends Dweller {

		{
			spriteClass = WorkshopSprites.Snowman.class;
			HP = HT = 11;
			defenseSkill = 3;
			dmgMax = 5;
			EXP = 2;
			properties.add(Property.ICY);
			immunities.add(Chill.class);
			immunities.add(Frost.class);
		}

		//fire melts it whole
		@Override
		public void die( Object cause ){
			int at = pos;
			super.die(cause);
			if (cause instanceof Burning || buff(Burning.class) != null || cause == com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm.class) return;
			for (int i = 0; i < 2; i++) summon(Snowling.class, at);
		}
	}

	public static class Snowling extends Dweller {

		{
			spriteClass = WorkshopSprites.Snowling.class;
			HP = HT = 4;
			defenseSkill = 5;
			dmgMax = 3;
			EXP = 1;
			properties.add(Property.ICY);
			immunities.add(Chill.class);
			immunities.add(Frost.class);
		}

		@Override
		public float spawningWeight(){
			return 0.5f;
		}
	}

	/** Alone it is not much. Each other wolf next to you makes all of them bite harder. */
	public static class Wolf extends Dweller {

		{
			spriteClass = WorkshopSprites.Wolf.class;
			HP = HT = 9;
			defenseSkill = 5;
			dmgMax = 4;
			EXP = 3;
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			damage = super.attackProc(enemy, damage);
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(enemy.pos + n);
				if (ch != this && ch instanceof Wolf && ch.alignment == alignment) damage++;
			}
			return damage;
		}

		//it howls, and the pack comes. Those it calls notice too, but don't call the others back
		private static boolean howling = false;

		@Override
		public void notice(){
			super.notice();
			if (howling || Dungeon.level == null) return;
			howling = true;
			try {
				for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs){
					if (m != this && m instanceof Wolf && m.state != m.HUNTING && Dungeon.level.distance(pos, m.pos) <= 12) m.beckon(pos);
				}
			} finally {
				howling = false;
			}
		}
	}

	//--- the mail room ---

	/** A present that bites. */
	public static class Biter extends Mimic {

		{
			spriteClass = WorkshopSprites.Biter.class;
			EXP = 4;
			maxLvl = 30;
		}

		Biter filled(){
			items = new ArrayList<>();
			items.add(WorkshopLevel.gift());
			if (Random.Int(2) == 0) items.add(WorkshopLevel.gift());
			setLevel(3);
			return this;
		}

		@Override
		public String name(){
			return alignment == Alignment.NEUTRAL ? Messages.get(this, "hidden_name") : super.name();
		}

		@Override
		public String description(){
			if (alignment == Alignment.NEUTRAL) return Messages.get(this, stealthy() ? "hidden_desc" : "hidden_desc_hint");
			return super.description();
		}
	}

	/** Steals a scroll and flies off with it. Paper burns at once. */
	public static class PaperBird extends Dweller {

		Item letter = null;

		{
			spriteClass = WorkshopSprites.Bird.class;
			HP = HT = 14;
			defenseSkill = 10;
			dmgMin = 2;
			dmgMax = 6;
			acc = 12;
			EXP = 5;
			flying = true;
			FLEEING = new Off();
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			damage = super.attackProc(enemy, damage);
			if (letter == null && enemy instanceof Hero && alignment == Alignment.ENEMY){
				ArrayList<Scroll> scrolls = new ArrayList<>();
				for (Item i : ((Hero) enemy).belongings) if (i instanceof Scroll && !i.unique) scrolls.add((Scroll) i);
				if (!scrolls.isEmpty()){
					letter = Random.element(scrolls).detach(((Hero) enemy).belongings.backpack);
					Item.updateQuickslot();
					if (letter != null){
						GLog.w(Messages.get(this, "stole", letter.name()));
						state = FLEEING;
					}
				}
			}
			return damage;
		}

		@Override
		public boolean add( Buff buff ){
			boolean added = super.add(buff);
			if (added && buff instanceof Burning && isAlive()) damage(HP, buff);
			return added;
		}

		@Override
		public void rollToDropLoot(){
			if (letter != null) Dungeon.level.drop(letter, pos).sprite.drop();
			letter = null;
			super.rollToDropLoot();
		}

		@Override
		public String description(){
			return letter == null ? super.description() : super.description() + "\n\n" + Messages.get(this, "carries", letter.name());
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("letter", letter);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			letter = (Item) bundle.get("letter");
		}

		//it keeps the scroll until you bring it down: it tires, and comes back to look for more
		private class Off extends Fleeing {
			@Override
			protected void escaped(){
				state = WANDERING;
			}
		}
	}

	//--- the toy factory ---

	/** Shoots, but only along a straight line: side step and it can't. */
	public static class TinSoldier extends Dweller {

		{
			spriteClass = WorkshopSprites.Soldier.class;
			HP = HT = 20;
			defenseSkill = 7;
			dmgMin = 2;
			dmgMax = 7;
			acc = 13;
			armor = 3;
			EXP = 6;
			zapRange = 6;
			zapCooldown = 2f;
			properties.add(Property.INORGANIC);
		}

		static boolean aligned( int a, int b ){
			int w = Dungeon.level.width(), dx = Math.abs(a % w - b % w), dy = Math.abs(a / w - b / w);
			return dx == 0 || dy == 0 || dx == dy;
		}

		@Override
		protected boolean canZap( Char enemy ){
			return enemy != null && aligned(pos, enemy.pos) && super.canZap(enemy);
		}

		@Override
		protected void onZap( Char enemy ){
			if (!hit(this, enemy, true)){
				if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
				return;
			}
			int dmg = zapDamage(3, 8) - enemy.drRoll();
			if (dmg <= 0) return;
			enemy.damage(dmg, this);
			if (enemy == Dungeon.hero && !enemy.isAlive()){
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "kill"));
			}
		}
	}

	/** Once it sees you its spring starts to run down, and at the end it blows up. */
	public static class WindUp extends Dweller {

		private static final int SPRING = 8;
		private int spring = SPRING;

		{
			spriteClass = WorkshopSprites.Toy.class;
			HP = HT = 18;
			defenseSkill = 8;
			dmgMin = 1;
			dmgMax = 5;
			acc = 12;
			EXP = 6;
			properties.add(Property.INORGANIC);
		}

		@Override
		protected boolean act(){
			if (state == HUNTING && enemy != null && paralysed <= 0){
				if (spring <= 0){
					int at = pos;
					die(null);
					explode(at, Math.round(7 * strength()), Math.round(14 * strength()));
					return true;
				}
				if (sprite != null && Dungeon.level.heroFOV[pos] && spring <= 5) sprite.showStatus(CharSprite.WARNING, Integer.toString(spring));
				spring--;
			}
			return super.act();
		}

		private float strength(){
			return Workshop.mult(this);
		}

		@Override
		public String description(){
			return super.description() + "\n\n" + Messages.get(this, "spring", spring);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("spring", spring);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			spring = bundle.getInt("spring");
		}
	}

	//--- the coal cellar ---

	/** Sets you alight. Water puts it out, and it hates that. */
	public static class CoalImp extends Dweller {

		{
			spriteClass = WorkshopSprites.Imp.class;
			HP = HT = 28;
			defenseSkill = 10;
			dmgMin = 2;
			dmgMax = 9;
			acc = 15;
			armor = 3;
			EXP = 8;
			properties.add(Property.FIERY);
			immunities.add(Burning.class);
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			damage = super.attackProc(enemy, damage);
			if (Random.Int(4) == 0 && Dungeon.level.map[enemy.pos] != Terrain.WATER) Buff.affect(enemy, Burning.class).reignite(enemy, 4f);
			return damage;
		}

		@Override
		protected boolean act(){
			if (Dungeon.level.map[pos] == Terrain.WATER && isAlive()){
				if (Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 4);
				damage(3, new Doused());
				if (!isAlive()) return true;
			}
			return super.act();
		}

		public static class Doused {}
	}

	/** One of those who go with Krampus. Pulls you in with its chain. */
	public static class Helper extends Dweller {

		{
			spriteClass = WorkshopSprites.Helper.class;
			HP = HT = 34;
			defenseSkill = 9;
			dmgMin = 3;
			dmgMax = 10;
			acc = 15;
			armor = 4;
			EXP = 9;
		}

		private float chain = 0;

		@Override
		protected boolean act(){
			if (state == HUNTING && chain <= 0 && enemy != null && enemy.isAlive() && fieldOfView != null && fieldOfView[enemy.pos]
					&& Dungeon.level.distance(pos, enemy.pos) >= 2 && Dungeon.level.distance(pos, enemy.pos) <= 5
					&& paralysed <= 0 && pull(this, enemy.pos) != null){
				chain = 8;
				spend(TICK);
				return true;
			}
			return super.act();
		}

		@Override
		protected void spend( float time ){
			chain -= time;
			super.spend(time);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("chain", chain);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			chain = bundle.getFloat("chain");
		}
	}

	//throws a chain at a cell and drags whoever it meets first next to the thrower. Null if it catches nobody
	static Char pull( Char from, int cell ){
		Ballistica line = new Ballistica(from.pos, cell, Ballistica.PROJECTILE);
		Char caught = Actor.findChar(line.collisionPos);
		if (caught == null || caught == from || line.dist < 2 || caught.alignment == from.alignment
				|| Char.hasProp(caught, Char.Property.IMMOVABLE)) return null;
		int to = line.path.get(1);
		if (Dungeon.level.solid[to] || Dungeon.level.pit[to] || Actor.findChar(to) != null) return null;
		if (from.sprite != null && from.sprite.parent != null && caught.sprite != null && (from.sprite.visible || caught.sprite.visible)){
			from.sprite.parent.add(new Chains(from.sprite.center(), caught.sprite.center(), Effects.Type.CHAIN, null));
			Sample.INSTANCE.play(Assets.Sounds.CHAINS);
		}
		drag(caught, to);
		Buff.prolong(caught, Cripple.class, 2f);
		return caught;
	}

	static void drag( Char ch, int to ){
		int was = ch.pos;
		if (ch.sprite != null) Actor.add(new Pushing(ch, was, to));
		ch.pos = to;
		Dungeon.level.occupyCell(ch);
		if (ch == Dungeon.hero){
			Dungeon.hero.interrupt();
			Dungeon.observe();
			GameScene.updateFog();
		} else if (ch.sprite != null) ch.sprite.visible = Dungeon.level.heroFOV[to];
	}

	//--- everywhere ---

	/** Takes a present and runs, stopping now and then to get his breath back. One touch is enough to catch him. */
	public static class Grumbler extends RegionMob {

		private static final int GIVES_UP = 45;
		private int steps = 0, running = 0;

		{
			spriteClass = WorkshopSprites.Grumbler.class;
			HP = HT = 10;
			defenseSkill = 4;
			dmgMin = dmgMax = 0;
			EXP = 0;
			state = WANDERING;
			FLEEING = new Run();
		}

		//never fights
		@Override
		protected boolean canAttack( Char enemy ){
			return false;
		}

		@Override
		protected boolean act(){
			if (state == HUNTING){
				state = FLEEING;
				if (running == 0) yell(Messages.get(this, "mine"));
			}
			if (running > 0 && ++running > GIVES_UP && !Dungeon.level.heroFOV[pos]){
				GLog.i(Messages.get(this, "gone"));
				destroy();
				if (sprite != null) sprite.killAndErase();
				return true;
			}
			if (state == FLEEING){
				if (running == 0) running = 1;
				if (++steps % 4 == 0 && paralysed <= 0){
					if (sprite != null && Dungeon.level.heroFOV[pos]) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "puff"));
					spend(2 * TICK);
					return true;
				}
			}
			return super.act();
		}

		@Override
		public void damage( int dmg, Object src ){
			if (!isAlive()) return;
			caught();
		}

		private void caught(){
			int at = pos;
			yell(Messages.get(this, "caught" + (1 + Random.Int(3))));
			Bestiary.setSeen(getClass());
			Bestiary.countEncounter(getClass());
			HP = 0;
			destroy();
			if (sprite != null){
				CellEmitter.get(at).burst(Speck.factory(Speck.WOOL), 8);
				sprite.killAndErase();
			}
			for (int i = 0; i < 2; i++){
				com.shatteredpixel.shatteredpixeldungeon.items.Heap h = Dungeon.level.drop(WorkshopLevel.gift(), at);
				if (h.sprite != null) h.sprite.drop();
			}
			int before = Workshop.catches();
			Workshop.caught();
			if (before < Workshop.CATCHES && Workshop.catches() < Workshop.CATCHES){
				GLog.p(Messages.get(this, "count", Workshop.catches(), Workshop.CATCHES));
			}
		}

		@Override
		public float spawningWeight(){
			return 0;
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("steps", steps);
			bundle.put("running", running);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			steps = bundle.getInt("steps");
			running = bundle.getInt("running");
		}

		private class Run extends Fleeing {
			@Override
			protected void nowhereToRun(){
			}
		}
	}

	//--- the bell hall ---

	/** Hangs there, out of reach, until Krampus rings it. Then it calls toys until somebody breaks it. */
	public static class Bell extends RegionMob {

		private static final int EVERY = 7, MOST = 3;
		private int clock = 2;

		{
			spriteClass = WorkshopSprites.Bell.class;
			HP = HT = 40;
			defenseSkill = 0;
			EXP = 0;
			stationary = true;
			alignment = Alignment.NEUTRAL;
			state = PASSIVE;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
			properties.add(Property.MINIBOSS);
		}

		@Override
		public boolean isInvulnerable( Class effect ){
			return alignment == Alignment.NEUTRAL || super.isInvulnerable(effect);
		}

		void ring(){
			alignment = Alignment.ENEMY;
			sound();
		}

		private void sound(){
			Sample.INSTANCE.play(Assets.Sounds.BOSS, 0.6f, 1.6f);
			if (sprite instanceof WorkshopSprites.Bell) ((WorkshopSprites.Bell) sprite).swing();
		}

		@Override
		protected boolean canAttack( Char enemy ){
			return false;
		}

		@Override
		protected boolean act(){
			if (alignment == Alignment.ENEMY && --clock <= 0 && paralysed <= 0){
				clock = EVERY;
				int toys = count(TinSoldier.class) + count(WindUp.class) + count(Snowman.class);
				if (toys < MOST){
					sound();
					Class<?>[] of = { TinSoldier.class, WindUp.class, Snowman.class };
					@SuppressWarnings("unchecked")
					Class<? extends com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob> toy
							= (Class<? extends com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob>) of[Random.Int(3)];
					com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m = summon(toy, pos);
					if (m != null) m.EXP = 0;
				}
			}
			spend(TICK);
			return true;
		}

		@Override
		public void die( Object cause ){
			super.die(cause);
			GLog.p(Messages.get(this, "broken"));
			toysStop();
		}

		static void toysStop(){
			for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs.toArray(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob[0])){
				if ((m instanceof TinSoldier || m instanceof WindUp || m instanceof Snowman || m instanceof Snowling)
						&& m.isAlive() && m.alignment == Alignment.ENEMY){
					m.destroy();
					if (m.sprite != null) m.sprite.die();
				}
			}
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("clock", clock);
			bundle.put("rung", alignment == Alignment.ENEMY);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			clock = bundle.getInt("clock");
			alignment = bundle.getBoolean("rung") ? Alignment.ENEMY : Alignment.NEUTRAL;
		}
	}
}
