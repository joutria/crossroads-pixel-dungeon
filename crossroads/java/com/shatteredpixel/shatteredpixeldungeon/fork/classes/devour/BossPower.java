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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Summon;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

/** What the Devourer learns from eating a boss: one power from each, with a long rest. */
public class BossPower extends Skill {

	//the order is that of the icons
	public enum Boss {
		GOO      (  80, false, "Goo EchoGoo" ),
		TENGU    (  80, true,  "Tengu EchoTengu" ),
		DM300    ( 120, false, "DM300 EchoDM300" ),
		KING     ( 150, false, "DwarfKing EchoKing" ),
		YOG      ( 120, true,  "YogDzewa EchoYog" ),
		LICH     ( 150, false, "Lich" ),
		ICE      ( 120, false, "IceGuardian" ),
		PRIMAL   ( 120, false, "PrimalGolem" ),
		QUEEN    ( 100, true,  "SpiderQueen" ),
		HEART    ( 300, false, "YogsHeart" ),
		CRIVUS   ( 100, false, "CrivusFruit" ),
		DIAMOND  (  90, true,  "DiamondKnight" ),
		GENERAL  ( 120, false, "DwarfGeneral" ),
		CERBERUS (  80, true,  "Cerberus" );

		final int rest;
		final boolean aimed;
		private final String[] species;

		Boss( int rest, boolean aimed, String species ){
			this.rest = rest;
			this.aimed = aimed;
			this.species = species.split(" ");
		}

		private static final HashMap<String, Boss> BY_SPECIES = new HashMap<>();
		static {
			for (Boss b : values()) for (String s : b.species) BY_SPECIES.put(s, b);
		}

		public String[] species(){
			return species.clone();
		}

		//null for everyone else
		static Boss of( Char ch ){
			for (Class<?> c = ch.getClass(); c != null && c != Char.class; c = c.getSuperclass()){
				Boss b = BY_SPECIES.get(c.getSimpleName());
				if (b != null) return b;
			}
			return null;
		}

		String key(){
			return name().toLowerCase(Locale.ENGLISH);
		}

		public String title(){
			return Messages.get(BossPower.class, key());
		}
	}

	private Boss boss = Boss.GOO;

	{
		image = ForkItemSprites.FORK_BOSS_POWERS;
	}

	public static BossPower of( Boss boss ){
		BossPower p = new BossPower();
		p.set(boss);
		return p;
	}

	private void set( Boss b ){
		boss = b;
		image = ForkItemSprites.FORK_BOSS_POWERS + b.ordinal();
		usesTargeting = b.aimed;
	}

	static void learn( Hero hero, Boss boss ){
		Skills.learn(hero, of(boss));
	}

	public Boss boss(){
		return boss;
	}

	@Override
	protected boolean same( Skill other ){
		return other instanceof BossPower && ((BossPower) other).boss == boss;
	}

	@Override
	public String name(){
		return boss.title();
	}

	@Override
	public String desc(){
		return Messages.get(this, boss.key() + "_desc") + "\n\n" + Messages.get(this, "rests", restAfterUse());
	}

	@Override
	public int restAfterUse(){
		int faster = Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.DEV_PALATE);
		return Math.round(boss.rest * (1f - 0.15f*faster));
	}

	@Override
	protected void use( Hero hero ){
		if (boss.aimed) GameScene.selectCell(aim);
		else unleash(hero, hero.pos);
	}

	private final CellSelector.Listener aim = new CellSelector.Listener(){
		@Override
		public void onSelect( Integer cell ){
			if (cell != null) unleash(Dungeon.hero, cell);
		}

		@Override
		public String prompt(){
			return Messages.get(BossPower.class, "prompt");
		}
	};

	/** Whether it happened: with nobody to use it on it isn't spent. */
	public boolean unleash( Hero hero, int cell ){
		String why = power(hero, cell);
		if (why != null){
			GLog.w(Messages.get(this, why));
			return false;
		}
		rested();
		Invisibility.dispel(hero);
		if (hero.sprite != null && !boss.aimed) hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
		return true;
	}

	private static int magic( Hero hero ){
		return Random.NormalIntRange(4 + hero.lvl/2, 10 + hero.lvl);
	}

	private static Char enemyAt( int cell ){
		Char ch = Actor.findChar(cell);
		return ch != null && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[cell] ? ch : null;
	}

	//null if it worked, or the text that says why it didn't
	private String power( Hero hero, int cell ){
		ArrayList<Char> foes;
		switch (boss){

			case GOO: default:
				foes = ModClasses.enemiesNear(hero.pos, 2);
				if (foes.isEmpty()) return "nobody";
				for (Char ch : foes){
					CellEmitter.get(ch.pos).burst(Speck.factory(Speck.STEAM), 5);
					Buff.affect(ch, Ooze.class).set(Ooze.DURATION);
					ch.damage(magic(hero), this);
				}
				Sample.INSTANCE.play(Assets.Sounds.ATK_SPIRITBOW, 1f, 0.6f);
				return null;

			case TENGU: {
				if (hero.rooted) return "rooted";
				if (!Dungeon.level.heroFOV[cell] || !Dungeon.level.passable[cell] || Actor.findChar(cell) != null
						|| Dungeon.level.distance(hero.pos, cell) > 6) return "no_room";
				for (Char ch : ModClasses.enemiesNear(hero.pos, 2)) Buff.prolong(ch, Blindness.class, 5f);
				CellEmitter.get(hero.pos).burst(Speck.factory(Speck.WOOL), 10);
				ScrollOfTeleportation.appear(hero, cell);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();
				Sample.INSTANCE.play(Assets.Sounds.PUFF);
				return null;
			}

			case DM300:
				foes = ModClasses.enemiesNear(hero.pos, 3);
				if (foes.isEmpty()) return "nobody";
				for (Char ch : foes){
					CellEmitter.center(ch.pos).burst(SparkParticle.FACTORY, 8);
					ch.damage(Math.round(magic(hero) * 1.5f), this);
					if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, ModClasses.big(ch) ? 1f : 2f);
				}
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				return null;

			case KING:
				if (ModClasses.callAllies(hero, Summon.SKELETON, 3, 25, 2) == 0) return "no_room";
				Sample.INSTANCE.play(Assets.Sounds.CHALLENGE, 1f, 0.8f);
				return null;

			case YOG: {
				if (cell == hero.pos) return "nobody";
				Ballistica line = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID);
				for (int c : line.subPath(1, line.dist)){
					Char ch = Actor.findChar(c);
					if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
					ch.damage(magic(hero) * 2, this);
					if (ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch);
				}
				if (hero.sprite != null && hero.sprite.parent != null){
					hero.sprite.parent.add(new Beam.DeathRay(hero.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(line.collisionPos)));
				}
				Sample.INSTANCE.play(Assets.Sounds.RAY);
				return null;
			}

			case LICH: {
				foes = ModClasses.enemiesNear(hero.pos, 4);
				if (foes.isEmpty()) return "nobody";
				int taken = 0;
				for (Char ch : foes){
					int before = ch.HP;
					CellEmitter.get(ch.pos).burst(ShadowParticle.CURSE, 6);
					ch.damage(magic(hero), this);
					taken += before - Math.max(0, ch.HP);
				}
				ModClasses.heal(hero, taken/2);
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				return null;
			}

			case ICE:
				foes = ModClasses.enemiesNear(hero.pos, 3);
				if (foes.isEmpty()) return "nobody";
				for (Char ch : foes){
					CellEmitter.get(ch.pos).burst(SnowParticle.FACTORY, 6);
					if (ModClasses.big(ch)) Buff.prolong(ch, Chill.class, 10f);
					else Buff.affect(ch, Frost.class, 6f);
				}
				Sample.INSTANCE.play(Assets.Sounds.SHATTER);
				return null;

			case PRIMAL:
				Buff.affect(hero, Barkskin.class).set(4 + hero.lvl/2, 2);
				ModClasses.shield(hero, hero.HT/5);
				CellEmitter.get(hero.pos).burst(EarthParticle.FACTORY, 10);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
				return null;

			case QUEEN:
				if (!Dungeon.level.heroFOV[cell]) return "nobody";
				for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++){
					int c = cell + x + y*Dungeon.level.width();
					if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c] || c == hero.pos) continue;
					GameScene.add(Blob.seed(c, 15, Web.class));
					Char ch = enemyAt(c);
					if (ch != null) Buff.affect(ch, Poison.class).extend(5 + hero.lvl/3);
				}
				Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.6f);
				return null;

			case HEART:
				if (hero.HP >= hero.HT) return "healthy";
				ModClasses.heal(hero, Math.round(hero.HT * 0.35f));
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.HEALING), 6);
				Sample.INSTANCE.play(Assets.Sounds.HEALTH_WARN, 1f, 0.8f);
				return null;

			case CRIVUS:
				foes = ModClasses.enemiesNear(hero.pos, 4);
				if (foes.isEmpty()) return "nobody";
				for (Char ch : foes){
					if (!ch.flying) Buff.prolong(ch, Roots.class, 5f);
					ch.damage(magic(hero)/2, this);
					CellEmitter.get(ch.pos).burst(LeafParticle.GENERAL, 8);
				}
				Sample.INSTANCE.play(Assets.Sounds.PLANT);
				return null;

			case DIAMOND: {
				Char foe = enemyAt(cell);
				if (foe == null) return "nobody";
				if (hero.rooted) return "rooted";
				Ballistica line = new Ballistica(hero.pos, cell, Ballistica.PROJECTILE);
				if (line.collisionPos != cell || line.dist > 7) return "no_way";
				int to = line.path.get(line.dist - 1);
				if (to != hero.pos){
					if (!Dungeon.level.passable[to]) return "no_way";
					int from = hero.pos;
					hero.pos = to;
					Actor.add(new Pushing(hero, from, to));
					Dungeon.level.occupyCell(hero);
					Dungeon.observe();
					GameScene.updateFog();
				}
				foe.damage(Math.max(1, Math.round(hero.damageRoll() * 1.5f) + magic(hero)/2 - foe.drRoll()), hero);
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				return null;
			}

			case GENERAL:
				Buff.prolong(hero, Bless.class, 12f);
				Buff.prolong(hero, Haste.class, 5f);
				for (Char ch : ModClasses.alliesNear(hero.pos, 6)){
					Buff.prolong(ch, Bless.class, 12f);
					Buff.prolong(ch, Haste.class, 5f);
				}
				CellEmitter.center(hero.pos).start(Speck.factory(Speck.SCREAM), 0.3f, 3);
				Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
				return null;

			case CERBERUS: {
				Char foe = enemyAt(cell);
				if (foe == null || !Dungeon.level.adjacent(hero.pos, cell)) return "not_near";
				for (int i = 0; i < 3 && foe.isAlive(); i++){
					foe.damage(Math.max(1, Math.round(hero.damageRoll() * 0.6f) + hero.lvl/5 - foe.drRoll()/2), hero);
				}
				if (foe.isAlive()) Buff.affect(foe, Bleeding.class).set(3 + hero.lvl/3);
				if (hero.sprite != null) hero.sprite.attack(cell);
				Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
				return null;
			}
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("boss", boss);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		set(bundle.getEnum("boss", Boss.class));
	}
}
