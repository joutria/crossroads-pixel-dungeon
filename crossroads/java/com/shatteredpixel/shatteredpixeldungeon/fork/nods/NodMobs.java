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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.Dragon;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.SpellBook;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorEvents;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.DeathKnight;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.SkeletonWarrior;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GuardSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SlimeSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ThiefSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WarlockSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** The enemies of the challenges in Nods. All of them are as tough as the floor they are met on. */
public class NodMobs {

	/** Belongs to a wave of the seal. Gives no experience, so that starting over is never worth it. */
	public static class Called extends FloorEvents.Brood {}

	public static abstract class Foe extends RegionMob {

		protected int depth = Dungeon.scalingDepth();

		{
			scale();
			HP = HT;
			state = SLEEPING;
		}

		//1 is a mini boss
		protected float tough(){
			return 1f;
		}

		//what it leaves the first time it is beaten
		protected Nods.Nod prize(){
			return null;
		}

		private void scale(){
			HT = Math.round((20 + 6*depth) * tough());
			defenseSkill = 4 + 4*depth/5;
			acc = 9 + 6*depth/5;
			dmgMin = 1 + depth/2;
			dmgMax = 5 + depth;
			armor = 1 + depth/2;
			EXP = Math.max(1, Math.round((4 + depth/2) * tough()));
			maxLvl = depth + 6;
			if (tough() >= 1f) properties.add(Property.MINIBOSS);
		}

		//it belongs to its floor, like what it guards
		@Override
		public boolean reset(){
			return true;
		}

		@Override
		public void die( Object cause ){
			super.die(cause);
			if (prize() != null && prize().state() != Nods.WON) Nods.win(prize(), pos);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("foe_depth", depth);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			depth = bundle.getInt("foe_depth");
			scale();
			super.restoreFromBundle(bundle);
		}
	}

	//------------------------------------------------------------------
	// level 2

	/** Sleeps on duty around the box. */
	public static class Watchman extends Foe {

		{ spriteClass = GuardSprite.class; }

		@Override protected float tough(){ return 0.7f; }

		@Override
		public void notice(){
			super.notice();
			if (Dungeon.level.heroFOV[pos] && sprite != null) sprite.showAlert();
			//one shout wakes the others
			for (Mob m : Dungeon.level.mobs){
				if (!(m instanceof Watchman) || m == this || m.state != m.SLEEPING) continue;
				m.state = m.WANDERING; //first, or they would keep waking each other
				m.beckon(pos);
			}
		}
	}

	/** Something from the laboratory that got used to the gas. */
	public static class LabBeast extends Foe {

		{
			spriteClass = Looks.class;
			baseSpeed = 1.5f;
			immunities.add(ToxicGas.class);
			immunities.add(ParalyticGas.class);
			immunities.add(ConfusionGas.class);
			immunities.add(CorrosiveGas.class);
		}

		@Override protected float tough(){ return 0.5f; }

		@Override
		public void die( Object cause ){
			super.die(cause);
			if (count(LabBeast.class) == 0 && Nods.Nod.CROWBAR.state() != Nods.WON) Nods.win(Nods.Nod.CROWBAR, pos);
		}

		public static class Looks extends CrabSprite {
			public Looks(){ super(); resetColor(); }
			@Override public void resetColor(){ super.resetColor(); hardlight(0xFFD9A0); }
		}
	}

	/** Made of light: only something that has eaten a dot can hurt it, and it never leaves its maze. */
	public static class MazeGhost extends Foe {

		static final int[] COLOURS = { 0xFF5555, 0xFFAADD, 0x66EEFF, 0xFFBB55 };

		int colour = 0;
		int[] room = new int[0];

		{
			spriteClass = Looks.class;
			WANDERING = new Round();
			state = WANDERING;
			flying = true;
			EXP = 0;
			properties.add(Property.INORGANIC);
		}

		@Override protected float tough(){ return 0.4f; }

		private boolean scared(){
			return buff(Terror.class) != null;
		}

		@Override
		public boolean isInvulnerable( Class effect ){
			return !scared() || super.isInvulnerable(effect);
		}

		@Override
		protected Char chooseEnemy(){
			Char e = super.chooseEnemy();
			return e != null && Dig.inside(room, e.pos) ? e : null;
		}

		@Override
		protected boolean getCloser( int target ){
			int before = pos;
			if (!super.getCloser(target)) return false;
			if (Dig.inside(room, pos)) return true;
			//out of the door is out of its world
			if (sprite != null) sprite.move(pos, before);
			int door = pos;
			pos = before;
			if (Dungeon.level.map[door] == Terrain.OPEN_DOOR) Door.leave(door);
			return true;
		}

		@Override
		public int damageRoll(){
			return Math.max(1, super.damageRoll() * 2/3);
		}

		private class Round extends Mob.Wandering {
			@Override
			protected int randomDestination(){
				int w = Dungeon.level.width();
				for (int i = 0; i < 20 && room.length == 4; i++){
					int c = Random.IntRange(room[0], room[2]) + w * Random.IntRange(room[1], room[3]);
					if (Dungeon.level.passable[c]) return c;
				}
				return pos;
			}
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("colour", colour);
			bundle.put("room", room);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			colour = bundle.getInt("colour");
			room = bundle.getIntArray("room");
		}

		public static class Looks extends GhostSprite {

			private int colour = 0xFFFFFF;

			@Override
			public void link( Char ch ){
				super.link(ch);
				if (ch instanceof MazeGhost) colour = COLOURS[((MazeGhost) ch).colour];
				resetColor();
			}

			@Override
			public void resetColor(){
				super.resetColor();
				hardlight(colour);
			}
		}
	}

	/** One of the three travellers once the masks are off. */
	public static class Impostor extends Foe {

		int colour = 0;
		boolean real = false;

		{ spriteClass = Looks.class; }

		@Override protected float tough(){ return 0.8f; }

		@Override
		protected Nods.Nod prize(){
			return real ? Nods.Nod.PASS : null;
		}

		@Override
		public String name(){
			return real ? super.name() : Messages.get(this, "fooled");
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("colour", colour);
			bundle.put("real", real);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			colour = bundle.getInt("colour");
			real = bundle.getBoolean("real");
		}

		public static class Looks extends ThiefSprite {

			private int colour = 0xFFFFFF;

			@Override
			public void link( Char ch ){
				super.link(ch);
				if (ch instanceof Impostor) colour = NodProps.Suspect.COLOURS[((Impostor) ch).colour];
				resetColor();
			}

			@Override
			public void resetColor(){
				super.resetColor();
				if (colour != 0xFFFFFF) tint(colour, 0.35f);
			}
		}
	}

	//------------------------------------------------------------------
	// level 3

	/** Guards the first bonfire. Slow and heavy: every fourth blow is a big one, and you can see it coming. */
	public static class HollowKnight extends Foe {

		private int blows = 0;

		{
			spriteClass = Looks.class;
			properties.add(Property.UNDEAD);
		}

		@Override protected float tough(){ return 1.3f; }
		@Override protected Nods.Nod prize(){ return Nods.Nod.FLASK; }

		@Override
		protected boolean doAttack( Char enemy ){
			if (++blows % 4 == 3 && Dungeon.level.adjacent(pos, enemy.pos)){
				if (sprite != null) sprite.showStatus(CharSprite.WARNING, Messages.get(this, "raises"));
				if (enemy == Dungeon.hero) Dungeon.hero.interrupt();
				spend(TICK);
				return true;
			}
			return super.doAttack(enemy);
		}

		@Override
		public int damageRoll(){
			return blows % 4 == 0 ? super.damageRoll() * 2 : super.damageRoll();
		}

		public static class Looks extends DeathKnight.Sprite {
			public Looks(){ super(); resetColor(); }
			@Override public void resetColor(){ super.resetColor(); hardlight(0xD8C49A); }
		}
	}

	/** Asleep in front of a wall of words. */
	public static class Sleeper extends Foe {

		{
			spriteClass = SkeletonWarrior.Sprite.class;
			properties.add(Property.UNDEAD);
		}
	}

	/** Green, silent, and it blows up. Two turns next to you are enough. */
	public static class Fizzler extends Foe {

		private boolean lit = false;

		{
			spriteClass = SlimeSprite.class;
			state = HUNTING;
		}

		@Override protected float tough(){ return 0.35f; }

		@Override
		protected boolean canAttack( Char enemy ){
			return Dungeon.level.adjacent(pos, enemy.pos);
		}

		@Override
		protected boolean doAttack( Char enemy ){
			if (!lit){
				lit = true;
				if (sprite != null) sprite.showStatus(CharSprite.WARNING, Messages.get(this, "hiss"));
				if (enemy == Dungeon.hero) Dungeon.hero.interrupt();
				Sample.INSTANCE.play(Assets.Sounds.BURNING, 1f, 1.6f);
				spend(TICK);
			} else {
				explode(pos, dmgMax, dmgMax * 2);
				HP = 0;
				die(null);
			}
			return true;
		}

		@Override
		protected boolean getCloser( int target ){
			lit = false;
			return super.getCloser(target);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("lit", lit);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			lit = bundle.getBoolean("lit");
		}
	}

	/** Lives on what it bites, breaks into bats at half health, and can't stand light. */
	public static class Vampire extends Foe {

		private boolean broken = false;

		{
			spriteClass = Looks.class;
			properties.add(Property.UNDEAD);
		}

		@Override protected float tough(){ return 1.2f; }
		@Override protected Nods.Nod prize(){ return Nods.Nod.WHIP; }

		@Override
		public int attackProc( Char enemy, int damage ){
			damage = super.attackProc(enemy, damage);
			HP = Math.min(HT, HP + damage/2);
			return damage;
		}

		@Override
		public void damage( int dmg, Object src ){
			Hero hero = Dungeon.hero;
			boolean light = hero != null && hero.buff(Light.class) != null && Dungeon.level.distance(pos, hero.pos) <= 6;
			if (light) dmg = Math.round(dmg * 1.5f);
			super.damage(dmg, src);
			if (broken || !isAlive() || HP > HT/2 || Dungeon.level == null) return;
			broken = true;
			int from = pos;
			for (int i = 0; i < 3; i++) summon(SmallBat.class, from);
			int to = QuestNPC.freeCell(Dungeon.level, from, 4);
			if (to < 0) return;
			CellEmitter.get(from).burst(Speck.factory(Speck.WOOL), 8);
			ScrollOfTeleportation.appear(this, to);
			state = HUNTING;
			if (hero != null) target = hero.pos;
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("broken", broken);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			broken = bundle.getBoolean("broken");
		}

		public static class Looks extends WarlockSprite {
			public Looks(){ super(); resetColor(); }
			@Override public void resetColor(){ super.resetColor(); hardlight(0xFF9090); }
		}
	}

	public static class SmallBat extends Foe {

		{
			spriteClass = BatSprite.class;
			baseSpeed = 2f;
			flying = true;
			EXP = 0;
			maxLvl = -5;
		}

		@Override protected float tough(){ return 0.25f; }

		@Override
		public int damageRoll(){
			return Math.max(1, super.damageRoll() / 2);
		}
	}

	/** Its robe turns blades aside: only half of any blow that isn't magic goes through. */
	public static class HatMage extends Foe {

		{
			spriteClass = Looks.class;
			zapRange = 6;
			zapCooldown = 2f;
		}

		@Override protected Nods.Nod prize(){ return Nods.Nod.HAT; }

		@Override
		protected void onZap( Char enemy ){
			if (!hit(this, enemy, true)){
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
				return;
			}
			enemy.damage(damageRoll(), new Bolt());
			if (enemy == Dungeon.hero && !enemy.isAlive()){
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "bolt_kill"));
			}
		}

		public static class Bolt {}

		@Override
		public void damage( int dmg, Object src ){
			boolean magic = src == null || src instanceof Wand || src instanceof SpellBook || AntiMagic.RESISTS.contains(src.getClass());
			super.damage(magic ? dmg : (dmg + 1)/2, src);
		}

		public static class Looks extends SummonSprites.Wizard {
			public Looks(){ super(); boltType = MagicMissile.SHADOW; resetColor(); }
			@Override public void resetColor(){ super.resetColor(); hardlight(0x9FA8FF); }
		}
	}

	//------------------------------------------------------------------
	// level 4

	/** A plump pink dragon. One lives in each region until it leaves its egg behind. */
	public static class DragonPig extends Foe {

		{
			spriteClass = Looks.class;
			zapRange = 5;
			zapCooldown = 4f;
		}

		@Override protected float tough(){ return 1.4f; }

		@Override
		protected void onZap( Char enemy ){
			enemy.damage(Math.max(1, damageRoll() - enemy.drRoll()), this);
			Buff.affect(enemy, Burning.class).reignite(enemy, 3f);
			if (enemy == Dungeon.hero && !enemy.isAlive()){
				Dungeon.fail(this);
				GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", name())));
			}
		}

		@Override
		public void die( Object cause ){
			super.die(cause);
			if (!Nods.Nod.EMERALD.open()) return;
			//one in eight, then one in four, then half, and the fourth always
			int beaten = ForkQuests.get("pigs_beaten");
			ForkQuests.set("pigs_beaten", beaten + 1);
			if (Random.Int(8 >> Math.min(3, beaten)) == 0) Nods.win(Nods.Nod.EMERALD, pos);
			else GLog.i(Messages.get(this, "nothing"));
		}

		public static class Looks extends Dragon.Sprites.Poison {
			public Looks(){ super(); boltType = MagicMissile.FIRE; scale.set(1.25f); resetColor(); }
			@Override public void resetColor(){ super.resetColor(); hardlight(0xFFC8DC); }
		}
	}

	/** Stands by the stone the sword is stuck in. */
	public static class StoneGuard extends Foe {

		{
			spriteClass = StatueSprite.class;
			properties.add(Property.INORGANIC);
		}

		@Override protected float tough(){ return 0.9f; }
	}

	/** Impossible hair, a sword longer than he is, and two cells of reach. */
	public static class ExSoldier extends Foe {

		{ spriteClass = Looks.class; }

		@Override protected float tough(){ return 1.6f; }
		@Override protected Nods.Nod prize(){ return Nods.Nod.BUSTER; }

		@Override
		protected boolean canAttack( Char enemy ){
			if (super.canAttack(enemy)) return true;
			return Dungeon.level.distance(pos, enemy.pos) == 2
					&& new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
		}

		@Override
		public float attackDelay(){
			return super.attackDelay() * 1.5f;
		}

		@Override
		public int damageRoll(){
			return Math.round(super.damageRoll() * 1.5f);
		}

		public static class Looks extends ForkMobSprite {
			public Looks(){
				super();
				//the row in blue
				setup("custom/mods/dpd_ranger.png", 12, 15, f(21, 21, 21, 22, 21, 21, 22, 22), 2,
						f(23, 24, 25, 26, 27, 28), f(34, 35, 36, 21), f(29, 30, 31, 32, 33, 32));
			}
		}
	}

}
