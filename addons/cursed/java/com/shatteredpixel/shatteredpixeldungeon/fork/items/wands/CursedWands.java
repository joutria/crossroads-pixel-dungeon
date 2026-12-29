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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.PuddleParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorrosion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/** Six wands from Cursed Pixel Dungeon. */
public class CursedWands {

	public static final Class<?>[] ALL = { WandOfAcid.class, WandOfLifeDrain.class, WandOfBonds.class, WandOfVoltage.class,
			WandOfThornvine.class, WandOfChaos.class };

	private static void particles( MagesStaff.StaffParticle p, int colorA, int colorB ){
		p.color(ColorMath.random(colorA, colorB));
		p.am = 0.7f;
		p.setLifespan(1f);
		p.acc.set(0, -20);
		p.setSize(0.5f, 2.5f);
		p.shuffleXY(1.5f);
	}

	private static boolean procs( Wand wand, Char attacker, float base ){
		int lvl = Math.max(0, wand.buffedLvl());
		return Random.Float() < (lvl + base) / (lvl + base + 3) * Wand.procChanceMultiplier(attacker);
	}

	/** Burns what it hits and leaves a puddle that eats at enemies. */
	public static class WandOfAcid extends DamageWand {
		{
			image = ForkItemSprites.FORK_WAND_ACID;
			collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
		}

		@Override public int min( int lvl ){ return 2 + lvl; }
		@Override public int max( int lvl ){ return 6 + 4 * lvl; }

		static int pool( int lvl ){ return 1 + lvl; }

		@Override
		public void onZap( Ballistica bolt ){
			int cell = bolt.collisionPos;
			if (Dungeon.level.solid[cell] && bolt.dist > 0) cell = bolt.path.get(bolt.dist - 1);
			Char ch = Actor.findChar(cell);
			if (ch != null){
				wandProc(ch, chargesPerCast());
				ch.damage(damageRoll(), this);
				Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC, 1, Random.Float(0.87f, 1.15f));
				if (ch.sprite != null) ch.sprite.burst(0xFF7FCF2A, buffedLvl() / 2 + 2);
			}
			for (int n : PathFinder.NEIGHBOURS9){
				if (n == 0 || Random.Int(2) == 0) AcidPool.pour(cell + n, pool(buffedLvl()));
			}
			Splash.at(cell, 0x7FCF2A, 8);
		}

		@Override
		public void fx( Ballistica bolt, Callback callback ){
			MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.CORROSION, curUser.sprite, bolt.collisionPos, callback);
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ){
			if (procs(this, attacker, 1f)) AcidPool.pour(defender.pos, pool(Math.max(0, buffedLvl())));
		}

		@Override
		public String statsDesc(){
			int lvl = levelKnown ? buffedLvl() : 0;
			return Messages.get(this, "stats_desc", min(lvl), max(lvl), pool(lvl));
		}

		@Override
		public String upgradeStat2( int lvl ){
			return Integer.toString(pool(lvl));
		}

		@Override
		public void staffFx( MagesStaff.StaffParticle p ){
			particles(p, 0x4E8C14, 0xB6F060);
		}
	}

	/** A puddle that hurts enemies walking through it and slowly dries up. Water washes it away. */
	public static class AcidPool extends Blob {
		private int strength = 1;

		public static void pour( int cell, int strength ){
			if (!Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell] || Dungeon.level.water[cell] || Dungeon.level.pit[cell]) return;
			AcidPool pool = Blob.seed(cell, Math.max(0, 10 - ForkBlobs.at(AcidPool.class, cell)), AcidPool.class);
			pool.strength = Math.max(pool.strength, strength);
			GameScene.add(pool);
		}

		@Override
		protected void evolve(){
			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					int cell = i + j * Dungeon.level.width();
					if (cur[cell] <= 0) continue;
					off[cell] = Dungeon.level.water[cell] ? 0 : cur[cell] - 1;
					volume += off[cell];
					Char ch = Actor.findChar(cell);
					if (ch == null || ch.flying || ch.alignment != Char.Alignment.ENEMY || !ch.isAlive() || ch.isImmune(Ooze.class)) continue;
					ch.damage(strength, this);
					if (ch.isAlive()) Buff.prolong(ch, Vulnerable.class, 2f);
				}
			}
			if (volume <= 0) strength = 1;
		}

		@Override
		public void use( BlobEmitter emitter ){
			super.use(emitter);
			emitter.pour(PuddleParticle.ACID_FACTORY, PuddleParticle.POUR);
		}

		@Override
		public String tileDesc(){
			return Messages.get(this, "desc");
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("strength", strength);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			strength = Math.max(1, bundle.getInt("strength"));
		}
	}

	private static boolean hasBlood( Char ch ){
		return !Char.hasProp(ch, Char.Property.INORGANIC) && !Char.hasProp(ch, Char.Property.UNDEAD);
	}

	private static void heal( Hero hero, int amount ){
		amount = Math.min(amount, hero.HT - hero.HP);
		if (amount <= 0) return;
		hero.HP += amount;
		if (hero.sprite != null) hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING);
	}

	/** Part of the damage comes back as health. */
	public static class WandOfLifeDrain extends DamageWand {
		{ image = ForkItemSprites.FORK_WAND_LIFE_DRAIN; }

		@Override public int min( int lvl ){ return 2 + lvl; }
		@Override public int max( int lvl ){ return 7 + 4 * lvl; }

		static int share( int lvl ){ return Math.round(25 + 25f * lvl / (lvl + 10)); }

		@Override
		public void onZap( Ballistica bolt ){
			Char ch = Actor.findChar(bolt.collisionPos);
			if (ch == null){
				Dungeon.level.pressCell(bolt.collisionPos);
				return;
			}
			wandProc(ch, chargesPerCast());
			int before = ch.HP;
			boolean blood = hasBlood(ch) && ch.alignment != Char.Alignment.ALLY;
			ch.damage(damageRoll(), this);
			int dealt = before - Math.max(0, ch.HP);
			if (ch.sprite != null) ch.sprite.emitter().burst(BloodParticle.BURST, 6);
			if (blood && dealt > 0 && curUser != null) heal(curUser, Math.max(1, Math.round(dealt * share(buffedLvl()) / 100f)));
			Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC, 1, Random.Float(0.87f, 1.15f));
		}

		@Override
		public void fx( Ballistica bolt, Callback callback ){
			curUser.sprite.parent.add(new Beam.HealthRay(curUser.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(bolt.collisionPos)));
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			callback.call();
		}

		@Override
		public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ){
			if (attacker instanceof Hero && hasBlood(defender) && procs(this, attacker, 1f)) heal((Hero) attacker, Math.max(1, damage / 5));
		}

		@Override
		public String statsDesc(){
			int lvl = levelKnown ? buffedLvl() : 0;
			return Messages.get(this, "stats_desc", min(lvl), max(lvl), share(lvl));
		}

		@Override
		public String upgradeStat2( int lvl ){
			return share(lvl) + "%";
		}

		@Override
		public void staffFx( MagesStaff.StaffParticle p ){
			particles(p, 0xAA0000, 0xFF4040);
		}
	}

	/** Ties you to an enemy, who then suffers half of what hurts you; or mends an ally. */
	public static class WandOfBonds extends DamageWand {
		{ image = ForkItemSprites.FORK_WAND_BINDING; }

		@Override public int min( int lvl ){ return 1 + lvl; }
		@Override public int max( int lvl ){ return 4 + 3 * lvl; }

		static int turns( int lvl ){ return 6 + lvl; }

		@Override
		public void onZap( Ballistica bolt ){
			Char ch = Actor.findChar(bolt.collisionPos);
			if (ch == null) return;
			int roll = damageRoll();
			Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC, 1, Random.Float(0.87f, 1.15f));
			if (ch.alignment == Char.Alignment.ALLY){
				int heal = Math.min(2 * roll, ch.HT - ch.HP);
				ch.HP += heal;
				if (ch.sprite != null && heal > 0) ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				return;
			}
			wandProc(ch, chargesPerCast());
			ch.damage(roll, this);
			if (!ch.isAlive() || curUser == null) return;
			//one tie at a time
			Bond old = curUser.buff(Bond.class);
			if (old != null) old.detach();
			Buff.affect(curUser, Bond.class, turns(buffedLvl())).object = ch.id();
		}

		@Override
		public void fx( Ballistica bolt, Callback callback ){
			curUser.sprite.parent.add(new Beam.HealthRay(curUser.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(bolt.collisionPos)));
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			callback.call();
		}

		@Override
		public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ){
			if (attacker instanceof Hero && attacker.buff(Bond.class) == null && procs(this, attacker, 1f)){
				Buff.affect(attacker, Bond.class, 4f).object = defender.id();
			}
		}

		@Override
		public String statsDesc(){
			int lvl = levelKnown ? buffedLvl() : 0;
			return Messages.get(this, "stats_desc", min(lvl), max(lvl), turns(lvl));
		}

		@Override
		public String upgradeStat2( int lvl ){
			return Integer.toString(turns(lvl));
		}

		@Override
		public void staffFx( MagesStaff.StaffParticle p ){
			particles(p, 0xC02060, 0xFF80B0);
		}
	}

	/** Half of what the hero suffers goes to the tied enemy. */
	public static class Bond extends FlavourBuff {
		public int object = 0;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		//Extras.incomingDamage
		public static int share( Hero hero, int dmg, Object src ){
			Bond bond = hero.buff(Bond.class);
			if (bond == null || dmg <= 1) return dmg;
			Actor a = Actor.findById(bond.object);
			if (!(a instanceof Char) || !((Char) a).isAlive()){
				bond.detach();
				return dmg;
			}
			int half = dmg / 2;
			((Char) a).damage(half, bond);
			return dmg - half;
		}

		@Override
		public int icon(){
			return BuffIndicator.HERB_HEALING;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(1f, 0.3f, 0.6f);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("object", object);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			object = bundle.getInt("object");
		}
	}

	/** Leaves its target charged; every bolt also jumps between charged enemies. */
	public static class WandOfVoltage extends DamageWand {
		{ image = ForkItemSprites.FORK_WAND_VOLTAGE; }

		@Override public int min( int lvl ){ return 2 + lvl; }
		@Override public int max( int lvl ){ return 7 + 4 * lvl; }

		@Override
		public void onZap( Ballistica bolt ){
			Char ch = Actor.findChar(bolt.collisionPos);
			if (ch == null) return;
			wandProc(ch, chargesPerCast());
			ch.damage(damageRoll(), new Electricity());
			Buff.prolong(ch, Charged.class, Charged.DURATION);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m == ch || m.buff(Charged.class) == null || !m.isAlive() || m.alignment == Char.Alignment.ALLY
						|| Dungeon.level.distance(ch.pos, m.pos) > 8) continue;
				if (m.sprite != null && ch.sprite != null && ch.sprite.parent != null && m.sprite.visible){
					ch.sprite.parent.add(new Lightning(ch.sprite.center(), m.sprite.center(), null));
				}
				int jump = Math.max(1, damageRoll() / 3);
				m.damage(jump, new Electricity());
				if (ch.isAlive()) ch.damage(jump, new Electricity());
			}
		}

		@Override
		public void fx( Ballistica bolt, Callback callback ){
			curUser.sprite.parent.add(new Lightning(curUser.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(bolt.collisionPos), callback));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		}

		@Override
		public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ){
			if (procs(this, attacker, 1f)) Buff.prolong(defender, Charged.class, Charged.DURATION);
		}

		@Override
		public void staffFx( MagesStaff.StaffParticle p ){
			particles(p, 0x60A0FF, 0xFFFFFF);
		}
	}

	public static class Charged extends FlavourBuff {
		public static final float DURATION = 12f;

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.RECHARGING;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0.3f, 0.7f, 1f);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}

	/** Plants a vine that lashes at enemies near it. */
	public static class WandOfThornvine extends Wand {
		{
			image = ForkItemSprites.FORK_WAND_THORNVINE;
			collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.STOP_CHARS;
		}

		@Override
		public void onZap( Ballistica bolt ){
			int cell = bolt.collisionPos;
			if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null) cell = bolt.dist > 0 ? bolt.path.get(bolt.dist - 1) : cell;
			if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null) cell = QuestNPC.freeNeighbour(Dungeon.level, bolt.collisionPos);
			if (cell < 0){
				GLog.w(Messages.get(this, "no_room"));
				return;
			}
			//two at once, the oldest withers
			ArrayList<ThornVine> vines = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs) if (m instanceof ThornVine) vines.add((ThornVine) m);
			if (vines.size() >= 2) vines.get(0).wither();
			ThornVine vine = new ThornVine();
			vine.grow(buffedLvl());
			vine.pos = cell;
			GameScene.add(vine, 1f);
			Dungeon.level.occupyCell(vine);
			CellEmitter.get(cell).burst(LeafParticle.GENERAL, 8);
			Sample.INSTANCE.play(Assets.Sounds.PLANT);
		}

		@Override
		public void fx( Ballistica bolt, Callback callback ){
			MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.FOLIAGE, curUser.sprite, bolt.collisionPos, callback);
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ){
			if (procs(this, attacker, 1f)) Buff.affect(defender, Bleeding.class).set(2 + Math.max(0, buffedLvl()));
		}

		@Override
		public String statsDesc(){
			int lvl = levelKnown ? buffedLvl() : 0;
			return Messages.get(this, "stats_desc", ThornVine.health(lvl), ThornVine.min(lvl), ThornVine.max(lvl), ThornVine.TURNS);
		}

		@Override
		public String upgradeStat1( int lvl ){
			return ThornVine.min(lvl) + "-" + ThornVine.max(lvl);
		}

		@Override
		public String upgradeStat2( int lvl ){
			return Integer.toString(ThornVine.health(lvl));
		}

		@Override
		public void staffFx( MagesStaff.StaffParticle p ){
			particles(p, 0x004D00, 0x5FA030);
		}
	}

	/** Rooted, lashes at anything hostile up to two tiles away. It stays on its floor. */
	public static class ThornVine extends NPC {
		public static final int TURNS = 30;

		static int health( int lvl ){ return 15 + 6 * lvl; }
		static int min( int lvl ){ return 1 + lvl; }
		static int max( int lvl ){ return 5 + 3 * lvl; }

		private int lvl = 0, life = TURNS;

		{
			spriteClass = VineSprite.class;
			alignment = Alignment.ALLY;
			properties.add(Property.IMMOVABLE);
			state = WANDERING;
			viewDistance = 4;
			HP = HT = 15;
		}

		void grow( int lvl ){
			this.lvl = lvl;
			HP = HT = health(lvl);
		}

		@Override
		protected boolean act(){
			if (life-- <= 0){
				wither();
				return true;
			}
			return super.act();
		}

		public void wither(){
			destroy();
			if (sprite != null) sprite.die();
		}

		@Override
		protected boolean canAttack( Char enemy ){
			return Dungeon.level.distance(pos, enemy.pos) <= 2
					&& new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
		}

		@Override protected boolean getCloser( int target ){ return false; }
		@Override protected boolean getFurther( int target ){ return false; }

		@Override
		public int attackSkill( Char target ){
			return 14 + 3 * lvl + (Dungeon.hero == null ? 0 : Dungeon.hero.lvl);
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange(min(lvl), max(lvl));
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			if (Random.Int(2) == 0) Buff.affect(enemy, Bleeding.class).set(1 + damage / 3f);
			Buff.prolong(enemy, Cripple.class, 2f);
			return super.attackProc(enemy, damage);
		}

		@Override
		public String description(){
			return super.description() + "\n\n" + Messages.get(this, "life", Math.max(0, life));
		}

		//tapping it takes it away, so that it never blocks a corridor
		@Override
		public boolean interact( Char c ){
			if (c != Dungeon.hero) return true;
			wither();
			return true;
		}

		{
			immunities.add(AllyBuff.class);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("lvl", lvl);
			bundle.put("life", life);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			lvl = bundle.getInt("lvl");
			life = bundle.getInt("life");
		}
	}

	public static class VineSprite extends ForkMobSprite {
		public VineSprite(){
			super();
			setup("custom/mods/thornvine.png", 16, 16, f(4, 5, 6, 7), 5, f(4, 5, 6, 7), f(8, 9, 10, 11, 12, 13), f(3, 2, 1, 0));
		}

		@Override
		public int blood(){
			return 0xFF515C20;
		}
	}

	/** Every zap is another wand's, chosen at random. */
	public static class WandOfChaos extends Wand {
		private static final Class<?>[] SPELLS = { WandOfMagicMissile.class, WandOfFrost.class, WandOfLightning.class,
				WandOfCorrosion.class, WandOfBlastWave.class, WandOfPrismaticLight.class, WandOfRegrowth.class,
				WandOfAcid.class, WandOfLifeDrain.class, WandOfVoltage.class, WandOfBonds.class, WandOfThornvine.class };

		private Wand spell;

		{ image = ForkItemSprites.FORK_WAND_CHAOS; }

		//Wand.zapper asks for this right before it aims, so the spell is picked here
		@Override
		public int collisionProperties( int target ){
			spell = (Wand) Reflection.newInstance(Random.element(SPELLS));
			//a little stronger than the wand it copies, since you can't choose
			spell.level(buffedLvl() + 1);
			spell.identify(false);
			spell.gainCharge(1);
			return spell.collisionProperties(target);
		}

		public Class<?> spell(){
			return spell == null ? null : spell.getClass();
		}

		@Override
		public void onZap( Ballistica bolt ){
			if (spell == null) collisionProperties(bolt.collisionPos);
			spell.onZap(bolt);
			spell = null;
		}

		@Override
		public void fx( Ballistica bolt, Callback callback ){
			if (spell == null) collisionProperties(bolt.collisionPos);
			if (curUser.sprite != null) curUser.sprite.showStatus(CharSprite.NEUTRAL, Messages.titleCase(spell.name()));
			spell.fx(bolt, callback);
		}

		@Override
		public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ){
			if (!procs(this, attacker, 1f)) return;
			switch (Random.Int(5)){
				case 0: Buff.affect(defender, Burning.class).reignite(defender, 4f); break;
				case 1: Buff.affect(defender, Chill.class, 4f); break;
				case 2: Buff.affect(defender, Poison.class).set(4 + Math.max(0, buffedLvl())); break;
				case 3: Buff.prolong(defender, Blindness.class, 3f); break;
				case 4: Buff.prolong(defender, Vertigo.class, 3f); break;
			}
		}

		@Override
		public String statsDesc(){
			return Messages.get(this, "stats_desc", (levelKnown ? buffedLvl() : 0) + 1);
		}

		@Override
		public String upgradeStat1( int lvl ){
			return "+" + (lvl + 1);
		}

		@Override
		public void staffFx( MagesStaff.StaffParticle p ){
			particles(p, 0x000000, 0xFFFFFF);
		}
	}
}
