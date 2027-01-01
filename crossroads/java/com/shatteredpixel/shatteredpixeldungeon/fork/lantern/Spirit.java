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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * An animal of the calendar, freed from its lantern, that walks with the hero. One at a time. Each has its own power,
 * and grows with the hero as the dwarf of the exodus does.
 */
public class Spirit extends DirectableAlly {

	public Animal animal = Animal.RAT;

	{
		spriteClass = LanternSprites.SpiritSprite.class;
		HP = HT = 24;
		defenseSkill = 8;
		flying = true; //a spirit: it doesn't spring traps
	}

	private int lvl = 0;
	private float power = 0; //turns until its power works again
	private int lastDepth = -1;

	public static Spirit with( Hero hero ){
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Spirit && m.alignment == Alignment.ALLY) return (Spirit) m;
		return null;
	}

	public Spirit animal( Animal a ){
		animal = a;
		scale(true);
		return this;
	}

	@Override
	public String name(){
		return animal.title();
	}

	@Override
	public String description(){
		return Messages.get(Spirit.class, "desc", animal.title()) + "\n\n" + animal.power();
	}

	//grows with the hero; the Dog's year and the loyal friend blessing give it more health
	void scale( boolean heal ){
		int heroLvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
		float ratio = HT > 0 ? HP / (float) HT : 1f;
		lvl = heroLvl;
		int ht = 16 + 4 * lvl;
		if (animal == Animal.OX) ht *= 2;
		if (LanternNight.isYear(Animal.DOG)) ht *= 2;
		ht = Math.round(ht * (1f + 0.5f * Blessings.count(Dungeon.hero, Blessings.Kind.LOYAL_FRIEND)));
		HT = ht;
		HP = heal ? HT : Math.max(1, Math.round(HT * ratio));
		defenseSkill = 6 + lvl;
	}

	@Override
	protected boolean act(){
		if (Dungeon.hero != null && lvl != Dungeon.hero.lvl) scale(false);
		if (lastDepth != Dungeon.depth){
			lastDepth = Dungeon.depth;
			arrived();
		}
		power -= 1;
		if (power <= 0 && usePower()) return true;
		return super.act();
	}

	//on each new floor
	private void arrived(){
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		switch (animal){
			case HORSE: //it knows the way: the stairs down are marked
				int exit = Dungeon.level.exit();
				if (exit >= 0){
					Dungeon.level.mapped[exit] = Dungeon.level.visited[exit] = true;
					GameScene.updateFog(exit, 1);
					GLog.i(Messages.get(Spirit.class, "horse_way"));
				}
				break;
			case PIG: //it digs up food
				Item food = Random.Int(2) == 0 ? new LanternItems.Flour() : LanternItems.Filling.any();
				Dungeon.level.drop(food, pos).sprite.drop();
				GLog.i(Messages.get(Spirit.class, "pig_dug", food.name()));
				break;
			default:
				break;
		}
	}

	//true if it spent its turn on it
	private boolean usePower(){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return false;
		switch (animal){
			case RAT: { //sniffs out hidden doors and traps close by
				power = 10;
				boolean found = false;
				for (int c = 0; c < Dungeon.level.length(); c++){
					if (Dungeon.level.secret[c] && Dungeon.level.distance(c, pos) <= 5){
						Dungeon.level.discover(c);
						found = true;
					}
				}
				if (found){
					CellEmitter.get(pos).burst(Speck.factory(Speck.QUESTION), 3);
					GLog.i(Messages.get(Spirit.class, "rat_found"));
				}
				return false;
			}
			case RABBIT: //mends the hero, a little at a time
				power = 4;
				if (hero.HP < hero.HT && Dungeon.level.distance(pos, hero.pos) <= 3){
					hero.HP++;
					hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
				}
				return false;
			case ROOSTER: //crows, and everybody near shows
				power = 15;
				Buff.prolong(hero, MindVision.class, 2f);
				return false;
			case DRAGON: { //breathes fire at an enemy it sees
				Char target = enemy();
				if (target == null || Dungeon.level.distance(pos, target.pos) > 4) return false;
				Ballistica line = new Ballistica(pos, target.pos, Ballistica.PROJECTILE);
				if (line.collisionPos != target.pos) return false;
				power = 8;
				for (int c : line.subPath(1, line.dist)){
					if (Dungeon.level.map[c] == Terrain.WATER) continue;
					CellEmitter.get(c).burst(FlameParticle.FACTORY, 5);
				}
				Buff.affect(target, Burning.class).reignite(target, 4f);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				if (sprite != null) sprite.zap(target.pos);
				spend(1f);
				return true;
			}
			default:
				power = 100;
				return false;
		}
	}

	private Char enemy(){
		if (enemy != null && enemy.isAlive() && enemy.alignment == Alignment.ENEMY && fieldOfView != null && fieldOfView[enemy.pos]) return enemy;
		return null;
	}

	@Override
	public int attackSkill( Char target ){
		int a = 10 + lvl;
		if (animal == Animal.DOG) a += 6;
		return a;
	}

	@Override
	public int damageRoll(){
		int d = Random.NormalIntRange(2 + lvl / 3, 5 + lvl / 2);
		if (animal == Animal.TIGER) d *= 2;
		return d;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + (animal == Animal.OX ? Random.NormalIntRange(2, 4 + lvl / 3) : Random.NormalIntRange(0, 2));
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		damage = super.attackProc(enemy, damage);
		if (animal == Animal.SNAKE || LanternNight.isYear(Animal.SNAKE)) Buff.affect(enemy, Poison.class).set(3 + lvl / 3);
		if (animal == Animal.DOG && Dungeon.hero != null && Dungeon.level.adjacent(enemy.pos, Dungeon.hero.pos)) damage = Math.round(damage * 1.3f);
		if (animal == Animal.GOAT && enemy.isAlive() && !enemy.properties().contains(Property.IMMOVABLE)){
			Ballistica away = new Ballistica(enemy.pos, enemy.pos + (enemy.pos - pos), Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(enemy, away, 1, false, false, this);
		}
		if (animal == Animal.MONKEY && Random.Int(4) == 0 && enemy.alignment == Alignment.ENEMY && enemy instanceof Mob
				&& !enemy.properties().contains(Property.BOSS)){
			Item snatched = Generator.randomUsingDefaults(Random.Int(2) == 0 ? Generator.Category.POTION : Generator.Category.SCROLL);
			Dungeon.level.drop(snatched, pos).sprite.drop();
			GLog.i(Messages.get(Spirit.class, "monkey_snatched", snatched.name()));
		}
		return damage;
	}

	//the goat eats the grass it stands on to mend itself
	@Override
	public void move( int step, boolean travelling ){
		super.move(step, travelling);
		if (animal == Animal.GOAT && isAlive() && HP < HT
				&& (Dungeon.level.map[pos] == Terrain.GRASS || Dungeon.level.map[pos] == Terrain.HIGH_GRASS)){
			HP = Math.min(HT, HP + 2);
		}
	}

	@Override
	public void die( Object cause ){
		super.die(cause);
		GLog.n(Messages.get(Spirit.class, "gone", name()));
	}

	//when another takes its place: it goes back up the street, to wait for midnight
	void goHome(){
		GLog.i(Messages.get(Spirit.class, "home", name()));
		CellEmitter.get(pos).burst(Speck.factory(Speck.STAR), 6);
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("animal", animal);
		bundle.put("lvl", lvl);
		bundle.put("power", power);
		bundle.put("depth", lastDepth);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		animal = bundle.getEnum("animal", Animal.class);
		lvl = bundle.getInt("lvl");
		power = bundle.getFloat("power");
		lastDepth = bundle.getInt("depth");
	}
}
