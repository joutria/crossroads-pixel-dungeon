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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** Everybody on the street on Lantern Night who isn't on your side. */
public class LanternMobs {

	public static Class<?>[] all(){
		return new Class<?>[]{ LionHead.class, ColdWisp.class, SteamSpirit.class, Dumpling.class, SparkImp.class,
				StoneGuardian.class, Cub.class };
	}

	/** They give about twice the experience of the dungeon's, since each floor here is worth two; half again in the Tiger's year. */
	static abstract class Dweller extends RegionMob {

		{
			maxLvl = 30;
			//the street is dark for them too: they see as far as your lantern does
			viewDistance = LanternNight.LANTERN;
		}

		@Override
		public float lootChance(){
			return 0;
		}

		//Mob.EXP is read when it dies
		@Override
		public void die( Object cause ){
			if (LanternNight.isYear(Animal.TIGER)) EXP = Math.round(EXP * 1.5f);
			super.die(cause);
		}
	}

	//--- the lantern street ---

	/** The head of a lion dance that lost its dancers. It charges, and is dizzy a moment after it bites. */
	public static class LionHead extends Dweller {

		{
			spriteClass = LanternSprites.LionHead.class;
			HP = HT = 14;
			defenseSkill = 5;
			dmgMin = 2;
			dmgMax = 6;
			acc = 11;
			EXP = 3;
			baseSpeed = 1.5f;
			properties.add(Property.INORGANIC);
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			damage = super.attackProc(enemy, damage);
			Buff.prolong(this, Paralysis.class, 1f);
			return damage;
		}

		//paper and paint: fire eats it
		@Override
		public boolean add( Buff buff ){
			boolean added = super.add(buff);
			if (added && buff instanceof Burning && isAlive()) damage(HT / 2, buff);
			return added;
		}
	}

	/** One of the lights Nian blew out, gone cold. Its touch chills, and drinks your lantern's oil. */
	public static class ColdWisp extends Dweller {

		static final int DRINKS = 15;

		{
			spriteClass = LanternSprites.ColdWisp.class;
			HP = HT = 10;
			defenseSkill = 10;
			dmgMin = 1;
			dmgMax = 4;
			acc = 12;
			EXP = 3;
			flying = true;
			properties.add(Property.INORGANIC);
			immunities.add(Chill.class);
			immunities.add(Frost.class);
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			damage = super.attackProc(enemy, damage);
			Buff.prolong(enemy, Chill.class, 2f);
			if (enemy instanceof Hero){
				PaperLantern l = PaperLantern.of((Hero) enemy);
				if (l != null && l.oil > 0){
					l.oil = Math.max(0, l.oil - DRINKS);
					if (l.oil <= 0) l.lit = false;
					GLog.w(Messages.get(this, "drinks"));
				}
			}
			return damage;
		}
	}

	//--- the reunion kitchen ---

	/** Steam from the pots, angry at being left on the fire. Scalds from afar, and leaves you weak. */
	public static class SteamSpirit extends Dweller {

		{
			spriteClass = LanternSprites.Steam.class;
			HP = HT = 18;
			defenseSkill = 9;
			dmgMin = 2;
			dmgMax = 6;
			acc = 13;
			EXP = 5;
			flying = true;
			zapRange = 4;
			zapCooldown = 4f;
			properties.add(Property.INORGANIC);
			immunities.add(Burning.class);
		}

		@Override
		protected void onZap( Char enemy ){
			int dmg = zapDamage(3, 7) - enemy.drRoll();
			if (dmg > 0) enemy.damage(dmg, this);
			Buff.prolong(enemy, Weakness.class, 4f);
			CellEmitter.get(enemy.pos).burst(Speck.factory(Speck.STEAM), 5);
			if (enemy == Dungeon.hero && !enemy.isAlive()) Dungeon.fail(this);
		}
	}

	/** A dumpling that ran off the board. They come three at a time. */
	public static class Dumpling extends Dweller {

		{
			spriteClass = LanternSprites.Dumpling.class;
			HP = HT = 7;
			defenseSkill = 7;
			dmgMin = 1;
			dmgMax = 4;
			acc = 11;
			EXP = 2;
			baseSpeed = 2f;
		}

		@Override
		public float spawningWeight(){
			return 0.5f;
		}

		//sometimes there is still flour on it
		@Override
		public void die( Object cause ){
			int at = pos;
			super.die(cause);
			if (Random.Int(4) == 0 && Dungeon.level != null) Dungeon.level.drop(new LanternItems.Flour(), at).sprite.drop();
		}
	}

	//--- the fireworks yard ---

	/** Lives in the rockets. Throws sparks that set things alight, and keeps away from water. */
	public static class SparkImp extends Dweller {

		{
			spriteClass = LanternSprites.SparkImp.class;
			HP = HT = 24;
			defenseSkill = 11;
			dmgMin = 2;
			dmgMax = 7;
			acc = 14;
			EXP = 6;
			zapRange = 5;
			zapCooldown = 3f;
			properties.add(Property.FIERY);
			immunities.add(Burning.class);
		}

		@Override
		protected void onZap( Char enemy ){
			int dmg = zapDamage(2, 6) - enemy.drRoll();
			if (LanternNight.isYear(Animal.DRAGON)) dmg *= 2;
			if (dmg > 0) enemy.damage(dmg, this);
			if (Dungeon.level.map[enemy.pos] != Terrain.WATER && Random.Int(3) == 0) Buff.affect(enemy, Burning.class).reignite(enemy, 3f);
			if (enemy == Dungeon.hero && !enemy.isAlive()) Dungeon.fail(this);
		}

		@Override
		protected boolean act(){
			if (Dungeon.level.map[pos] == Terrain.WATER && isAlive()){
				damage(3, this);
				if (!isAlive()) return true;
			}
			return super.act();
		}
	}

	//--- the twelve gates ---

	/** A stone animal that guards a gate. It sleeps until you come close (in the Ox's year, until it is struck), and hits hard and slowly. */
	public static class StoneGuardian extends Dweller {

		{
			spriteClass = LanternSprites.Guardian.class;
			HP = HT = 40;
			defenseSkill = 4;
			dmgMin = 5;
			dmgMax = 11;
			acc = 15;
			armor = 6;
			EXP = 9;
			baseSpeed = 0.75f;
			state = SLEEPING;
			properties.add(Property.INORGANIC);
		}

		@Override
		protected boolean act(){
			if (state == SLEEPING && !LanternNight.isYear(Animal.OX) && Dungeon.hero != null
					&& Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2){
				notice();
				state = HUNTING;
			}
			return super.act();
		}

		@Override
		public float attackDelay(){
			return super.attackDelay() * 1.5f;
		}
	}

	//--- Nian's den ---

	/** Nian's young. They fear what Nian fears: red light and firecrackers send them running. */
	public static class Cub extends Dweller implements LanternNight.Fearful {

		{
			spriteClass = LanternSprites.Cub.class;
			HP = HT = 16;
			defenseSkill = 9;
			dmgMin = 2;
			dmgMax = 6;
			acc = 14;
			EXP = 0;
		}

		@Override
		public void scare( int from ){
			Buff.prolong(this, Afraid.class, Afraid.TIME);
			if (sprite != null) sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.WARNING, Messages.get(Afraid.class, "name"));
		}

		@Override
		protected boolean act(){
			if (RedLanterns.lightAt(Dungeon.level, pos)) Buff.prolong(this, Afraid.class, 1f);
			if (buff(Afraid.class) != null && Dungeon.hero != null){
				if (state != FLEEING) state = FLEEING;
				enemy = Dungeon.hero;
			} else if (state == FLEEING){
				state = HUNTING;
			}
			return super.act();
		}
	}

	/** Frightened: noise, fire or red light. Nian loses its hide's protection, cubs run. */
	public static class Afraid extends FlavourBuff {

		public static final float TIME = 3f;

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.TERROR;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(1f, 0.35f, 0.3f);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (TIME - visualcooldown()) / TIME);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", dispTurns());
		}
	}

	//near a cell, a free one for a cub
	static int freeNear( int cell ){
		for (int n : PathFinder.NEIGHBOURS8){
			int c = cell + n;
			if (Dungeon.level.insideMap(c) && Dungeon.level.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null) return c;
		}
		return -1;
	}
}
