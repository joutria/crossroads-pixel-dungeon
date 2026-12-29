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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Helmet;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasControl;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** The weapons and the helmet of Nods. */
public class NodGear {

	private static boolean usedOn( int floor ){
		return floor == NodRelics.Race.here();
	}

	/** Light, and it opens what is nailed shut: one barricade or locked chest a floor. */
	public static class Crowbar extends Shortsword {

		private static final String AC_PRY = "PRY";
		private int floor = 0;

		{
			image = ForkItemSprites.NOD_CROWBAR;
			hitSound = Assets.Sounds.HIT_CRUSH;
			hitSoundPitch = 1.2f;
			DLY = 0.8f;
			unique = true;
			bones = false;
		}

		@Override
		public ArrayList<String> actions( Hero hero ){
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_PRY);
			return actions;
		}

		@Override
		public void execute( Hero hero, String action ){
			super.execute(hero, action);
			if (!action.equals(AC_PRY)) return;
			if (usedOn(floor)) GLog.w(Messages.get(this, "once"));
			else GameScene.selectCell(target);
		}

		void pry( Hero hero, int cell ){
			Heap heap = Dungeon.level.heaps.get(cell);
			if (!Dungeon.level.adjacent(hero.pos, cell)) GLog.w(Messages.get(this, "far"));
			else if (Dungeon.level.map[cell] == Terrain.BARRICADE){
				Level.set(cell, Terrain.EMPTY_DECO);
				GameScene.updateMap(cell);
				CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 4);
				opened(hero, cell);
			} else if (heap != null && heap.type == Heap.Type.LOCKED_CHEST){
				heap.type = Heap.Type.CHEST;
				if (heap.sprite != null) heap.sprite.view(heap);
				opened(hero, cell);
			} else GLog.w(Messages.get(this, "nothing"));
		}

		private void opened( Hero hero, int cell ){
			floor = NodRelics.Race.here();
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			Dungeon.observe();
			hero.sprite.attack(cell);
			hero.spendAndNext(1f);
		}

		private final CellSelector.Listener target = new CellSelector.Listener(){
			@Override
			public void onSelect( Integer cell ){
				if (cell != null) pry(Dungeon.hero, cell);
			}

			@Override
			public String prompt(){
				return Messages.get(Crowbar.class, "prompt");
			}
		};

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("used_floor", floor);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			floor = bundle.getInt("used_floor");
		}
	}

	/** Digs tunnels, but never into a place that is still shut. */
	public static class DiamondPick extends Mace {

		private static final String AC_DIG = "DIG";
		public static final int WALLS = 5;
		private int floor = 0, dug = 0;

		{
			image = ForkItemSprites.NOD_PICK;
			unique = true;
			bones = false;
		}

		@Override
		public ArrayList<String> actions( Hero hero ){
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_DIG);
			return actions;
		}

		private int left(){
			return usedOn(floor) ? WALLS - dug : WALLS;
		}

		@Override
		public void execute( Hero hero, String action ){
			super.execute(hero, action);
			if (!action.equals(AC_DIG)) return;
			if (left() <= 0) GLog.w(Messages.get(this, "tired"));
			else GameScene.selectCell(target);
		}

		//null if the wall can be dug, or why not. What lies behind must be more rock or a place the hero can already
		//walk to: vaults, secret rooms and everything behind a lock stay shut
		static String refusal( Level level, int cell ){
			if (!(level instanceof RegularLevel) || Dungeon.bossLevel() || !level.insideMap(cell)) return "not_here";
			if (level.map[cell] != Terrain.WALL && level.map[cell] != Terrain.WALL_DECO) return "no_wall";
			if (!GasControl.rock(level)[cell] || level.findMob(cell) != null) return "not_here";
			boolean[] reach = Placement.reachable(level);
			for (int n : PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (level.map[c] != Terrain.WALL && level.map[c] != Terrain.WALL_DECO && !reach[c]) return "hollow";
			}
			return null;
		}

		boolean dig( Hero hero, int cell ){
			String no = Dungeon.level.adjacent(hero.pos, cell) ? refusal(Dungeon.level, cell) : "far";
			if (no != null){
				GLog.w(Messages.get(this, no));
				return false;
			}
			if (!usedOn(floor)) dug = 0;
			floor = NodRelics.Race.here();
			dug++;
			Level.set(cell, Terrain.EMPTY_DECO);
			Dungeon.level.cleanWalls();
			for (int n : PathFinder.NEIGHBOURS9) GameScene.updateMap(cell + n);
			CellEmitter.get(cell).start(Speck.factory(Speck.ROCK), 0.07f, 6);
			Sample.INSTANCE.play(Assets.Sounds.MINE);
			Dungeon.observe();
			GameScene.updateFog();
			GLog.i(Messages.get(this, "left", left()));
			hero.sprite.attack(cell);
			hero.spendAndNext(2f);
			return true;
		}

		private final CellSelector.Listener target = new CellSelector.Listener(){
			@Override
			public void onSelect( Integer cell ){
				if (cell != null) dig(Dungeon.hero, cell);
			}

			@Override
			public String prompt(){
				return Messages.get(DiamondPick.class, "prompt");
			}
		};

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("used_floor", floor);
			bundle.put("dug", dug);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			floor = bundle.getInt("used_floor");
			dug = bundle.getInt("dug");
		}
	}

	/** A whip with a grudge against the undead. */
	public static class VampireWhip extends Whip {

		public static final float GRUDGE = 0.4f;

		{
			image = ForkItemSprites.NOD_WHIP;
			unique = true;
			bones = false;
		}

		@Override
		public int proc( Char attacker, Char defender, int damage ){
			if (Char.hasProp(defender, Char.Property.UNDEAD) || Char.hasProp(defender, Char.Property.DEMONIC)){
				damage = Math.round(damage * (1f + GRUDGE));
				if (defender.sprite != null) defender.sprite.emitter().burst(ShadowParticle.UP, 4);
			}
			return super.proc(attacker, defender, damage);
		}
	}

	/** Wands hit harder. See Nods.wandDamage. */
	public static class RabbitHat extends Helmet {

		{
			image = ForkItemSprites.NOD_HAT;
			unique = true;
		}

		@Override
		public float effect( int lvl ){
			return effect(25, 25, lvl);
		}

		@Override
		public Item random(){
			super.random();
			cursed = false;
			return this;
		}
	}

	/** With full health its edge reaches across the room. */
	public static class AlmostSword extends Longsword {

		public static final int BEAM = 5;

		{
			image = ForkItemSprites.NOD_SWORD;
			unique = true;
			bones = false;
		}

		@Override
		public int reachFactor( Char owner ){
			return owner.HP >= owner.HT ? Math.max(BEAM, super.reachFactor(owner)) : super.reachFactor(owner);
		}

		@Override
		public int proc( Char attacker, Char defender, int damage ){
			if (Dungeon.level.distance(attacker.pos, defender.pos) > 1 && attacker.sprite != null && attacker.sprite.parent != null){
				attacker.sprite.parent.add(new Beam.LightRay(attacker.sprite.center(), defender.sprite.center()));
				Sample.INSTANCE.play(Assets.Sounds.RAY, 0.6f, 1.5f);
			}
			return super.proc(attacker, defender, damage);
		}
	}

	/** Slow, huge, and with room for five gems (Sockets.baseSockets). */
	public static class BusterSword extends Greatsword {

		public static final int SOCKETS = 5;

		{
			image = ForkItemSprites.NOD_BUSTER;
			unique = true;
			bones = false;
		}
	}

	/** Three named weapons melted into one. Each comes back for a moment with every blow. */
	public static class Zenith extends Greatsword {

		public static final int SWORDS = 3, RANGE = 4;
		public static final float SHARE = 0.25f;

		//the pictures of what went into it
		private int[] swords = new int[0];

		{
			image = ForkItemSprites.NOD_ZENITH;
			unique = true;
			bones = false;
		}

		public static boolean fits( Item item ){
			return item instanceof MeleeWeapon && item instanceof Uniques.Unique;
		}

		public static Zenith of( ArrayList<Item> parts ){
			Zenith z = new Zenith();
			int level = 0;
			z.swords = new int[parts.size()];
			for (int i = 0; i < z.swords.length; i++){
				z.swords[i] = parts.get(i).image();
				level = Math.max(level, parts.get(i).level());
				//what the best of them learned counts, so melting never gives the same levels twice
				if (parts.get(i) instanceof MeleeWeapon) z.forkKills = Math.max(z.forkKills, ((MeleeWeapon) parts.get(i)).forkKills);
			}
			z.level(level);
			z.identify();
			return z;
		}

		@Override
		public int proc( Char attacker, Char defender, int damage ){
			damage = super.proc(attacker, defender, damage);
			if (!(attacker instanceof Hero)) return damage;
			int copies = swords.length == 0 ? SWORDS : swords.length, extra = Math.max(1, Math.round(damage * SHARE));
			ArrayList<Char> near = new ArrayList<>();
			for (Mob m : Nods.foes((Hero) attacker)) if (Dungeon.level.distance(attacker.pos, m.pos) <= RANGE) near.add(m);
			if (!near.contains(defender)) near.add(defender);
			for (int i = 0; i < copies; i++){
				Char ch = Random.element(near);
				fly(attacker, ch, swords.length == 0 ? image : swords[i]);
				if (ch == defender) damage += extra;
				else if (ch.isAlive()) ch.damage(extra, this);
			}
			return damage;
		}

		private void fly( Char from, Char to, int picture ){
			if (from.sprite == null || to.sprite == null || from.sprite.parent == null) return;
			Item copy = new Item();
			copy.image = picture;
			((MissileSprite) from.sprite.parent.recycle(MissileSprite.class)).reset(from.sprite, to.sprite, copy, null);
		}

		@Override
		public ItemSprite.Glowing glowing(){
			return enchantment != null ? super.glowing() : new ItemSprite.Glowing(0x66FFCC);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("swords", swords);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			swords = bundle.getIntArray("swords");
			if (swords == null) swords = new int[0];
		}
	}

}
