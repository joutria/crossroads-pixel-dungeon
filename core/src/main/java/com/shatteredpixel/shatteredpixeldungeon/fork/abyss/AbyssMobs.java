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

package com.shatteredpixel.shatteredpixeldungeon.fork.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import java.util.ArrayList;

/**
 * The shadows of the Abyss, from Summoning PD. Each does what its living self could do, only worse:
 * their numbers grow with the floor through Abyss.mult.
 */
public class AbyssMobs {

	@SuppressWarnings("unchecked")
	private static final Class<? extends Mob>[] KINDS = new Class[]{ SpectralRat.class, Phantom.class, DarkElf.class, Blinker.class, Drake.class };

	//two of each on every floor, drakes from the third on
	public static ArrayList<Class<? extends Mob>> rotation( int floor ){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		for (Class<? extends Mob> k : KINDS){
			if (k == Drake.class && floor < 3) continue;
			out.add(k);
			if (k != Drake.class) out.add(k);
		}
		Random.shuffle(out);
		return out;
	}

	public static abstract class Shadow extends RegionMob {
		{
			EXP = 24;
			maxLvl = Hero.MAX_LEVEL;
			viewDistance = 8;
			properties.add(Property.UNDEAD);
			properties.add(Property.DEMONIC);
		}

		protected void bolt( Char enemy, int min, int max ){
			enemy.damage(Math.round(Random.NormalIntRange(min, max) * AscensionChallenge.statModifier(this)), this);
			if (enemy == Dungeon.hero && !enemy.isAlive()){
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "kill"));
			}
		}
	}

	/** Fast and never alone in spirit: its bite saps strength. */
	public static class SpectralRat extends Shadow {
		{
			spriteClass = Sprites.Rat.class;
			HP = HT = 110;
			defenseSkill = 36;
			acc = 52;
			dmgMin = 24; dmgMax = 34;
			armor = 8;
			baseSpeed = 1.5f;
			loot = Generator.Category.POTION;
			lootChance = 0.15f;
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			damage = super.attackProc(enemy, damage);
			if (Random.Int(3) == 0) Buff.prolong(enemy, Weakness.class, 6f);
			return damage;
		}
	}

	/** Flies through the dark, and one blow in four finds only air. */
	public static class Phantom extends Shadow {
		{
			spriteClass = Sprites.Phantom.class;
			HP = HT = 95;
			defenseSkill = 40;
			acc = 54;
			dmgMin = 28; dmgMax = 40;
			armor = 4;
			flying = true;
			loot = Generator.Category.SCROLL;
			lootChance = 0.15f;
		}

		@Override
		public void damage( int dmg, Object src ){
			if (dmg > 0 && src instanceof Char && Random.Int(4) == 0){
				if (sprite != null) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "faded"));
				return;
			}
			super.damage(dmg, src);
		}
	}

	/** A sorcerer that curses from afar. */
	public static class DarkElf extends Shadow {
		{
			spriteClass = Sprites.Elf.class;
			HP = HT = 120;
			defenseSkill = 34;
			acc = 54;
			dmgMin = 22; dmgMax = 32;
			armor = 10;
			zapRange = 7;
			zapCooldown = 3f;
			loot = Generator.Category.WAND;
			lootChance = 0.03f;
		}

		@Override
		protected void onZap( Char enemy ){
			bolt(enemy, 20, 32);
			if (!enemy.isAlive()) return;
			switch (Random.Int(3)){
				case 0: Buff.prolong(enemy, Hex.class, 6f); break;
				case 1: Buff.prolong(enemy, Vulnerable.class, 6f); break;
				default: Buff.prolong(enemy, Slow.class, 3f); break;
			}
		}
	}

	/** Throws blades from a distance and jumps away when you get close. */
	public static class Blinker extends Shadow {

		private float blink = 0f;

		{
			spriteClass = Sprites.Blinker.class;
			HP = HT = 90;
			defenseSkill = 42;
			acc = 56;
			dmgMin = 20; dmgMax = 30;
			armor = 6;
			zapRange = 6;
			zapCooldown = 1f;
			loot = Generator.Category.MISSILE;
			lootChance = 0.1f;
		}

		@Override
		protected void onZap( Char enemy ){
			if (hit(this, enemy, false)) bolt(enemy, 20, 32);
			else if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}

		@Override
		protected boolean act(){
			if (state == HUNTING && blink <= 0 && enemy != null && enemy.isAlive() && paralysed <= 0 && !rooted
					&& Dungeon.level.adjacent(pos, enemy.pos)){
				int cell = farCell(enemy);
				if (cell >= 0){
					blink = 7f;
					if (Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);
					if (sprite != null) sprite.place(cell);
					pos = cell;
					Dungeon.level.occupyCell(this);
					spend(TICK);
					return true;
				}
			}
			return super.act();
		}

		//somewhere a few steps away that still sees its enemy
		private int farCell( Char enemy ){
			for (int tries = 0; tries < 20; tries++){
				int x = pos % Dungeon.level.width() + Random.IntRange(-4, 4), y = pos / Dungeon.level.width() + Random.IntRange(-4, 4);
				if (x < 1 || y < 1 || x >= Dungeon.level.width() - 1 || y >= Dungeon.level.height() - 1) continue;
				int c = x + y*Dungeon.level.width();
				if (Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar(c) == null
						&& Dungeon.level.distance(c, enemy.pos) >= 3
						&& new Ballistica(c, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos) return c;
			}
			return -1;
		}

		@Override
		protected void spend( float time ){
			blink -= time;
			super.spend(time);
		}
	}

	/** Breathes shadow: the bolt goes through everyone in its way. */
	public static class Drake extends Shadow {
		{
			spriteClass = Sprites.Drake.class;
			HP = HT = 170;
			defenseSkill = 34;
			acc = 56;
			dmgMin = 32; dmgMax = 46;
			armor = 16;
			EXP = 32;
			flying = true;
			zapRange = 6;
			zapCooldown = 4f;
			loot = Generator.Category.RING;
			lootChance = 0.03f;
		}

		@Override
		protected void onZap( Char enemy ){
			Ballistica path = new Ballistica(pos, enemy.pos, Ballistica.STOP_SOLID);
			for (int c : path.subPath(1, Math.min(path.dist, zapRange + 1))){
				Char ch = Actor.findChar(c);
				if (ch == null || ch.alignment == alignment) continue;
				bolt(ch, 26, 40);
				if (ch.isAlive()) Buff.prolong(ch, Blindness.class, 2f);
			}
		}
	}
}
