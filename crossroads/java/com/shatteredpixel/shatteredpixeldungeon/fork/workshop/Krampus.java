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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/**
 * The boss of the workshop, in three parts. First his chain: he marks a line, and a turn later drags whoever is
 * still on it. At two thirds of his health he rings the bell, which calls toys until it is broken. At one third
 * he puts the hero in his basket and walks to the fire: three blows cut a way out.
 */
public class Krampus extends RegionMob {

	static final int CUTS = 3;

	private int phase = 1;
	private float chain = 3, basket = 0;
	private int aim = -1;
	private int fire = -1, cuts = 0;

	{
		spriteClass = WorkshopSprites.Krampus.class;
		HP = HT = 190;
		defenseSkill = 12;
		dmgMin = 5;
		dmgMax = 13;
		acc = 18;
		armor = 6;
		EXP = 30;
		maxLvl = 30;
		properties.add(Property.BOSS);
		immunities.add(Terror.class);
		immunities.add(Dread.class);
	}

	@Override
	public int defenseProc( Char enemy, int damage ){
		damage = super.defenseProc(enemy, damage);
		return enemy == Dungeon.hero ? WorkshopProps.Letters.known(this, damage) : damage;
	}

	private boolean carrying(){
		return Dungeon.hero != null && Dungeon.hero.buff(Basket.class) != null;
	}

	@Override
	protected boolean act(){
		if (paralysed > 0) return super.act();
		if (carrying()) return carry();
		if (phase < 2 && HP <= HT*2/3){
			phase = 2;
			yell(Messages.get(this, "rings"));
			for (Mob m : Dungeon.level.mobs) if (m instanceof WorkshopMobs.Bell) ((WorkshopMobs.Bell) m).ring();
		}
		if (phase < 3 && HP <= HT/3){
			phase = 3;
			yell(Messages.get(this, "basket"));
		}
		if (aim >= 0) return thrown();
		if (state == HUNTING && enemy != null && enemy.isAlive() && fieldOfView != null && fieldOfView[enemy.pos]){
			int far = Dungeon.level.distance(pos, enemy.pos);
			if (phase == 3 && basket <= 0 && far == 1 && enemy == Dungeon.hero && Dungeon.level instanceof BellHall) return grab(Dungeon.hero);
			if (chain <= 0 && far >= 2 && far <= 8
					&& new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos) return aimAt(enemy.pos);
		}
		return super.act();
	}

	//--- the chain ---

	private boolean aimAt( int cell ){
		aim = cell;
		Ballistica line = new Ballistica(pos, cell, Ballistica.PROJECTILE);
		if (sprite != null && sprite.parent != null){
			for (int c : line.subPath(1, line.dist)) GameScene.targetedCell(c, TICK);
			sprite.turnTo(pos, cell);
		}
		Sample.INSTANCE.play(Assets.Sounds.CHAINS, 0.7f, 0.8f);
		if (enemy == Dungeon.hero){
			Dungeon.hero.interrupt();
			GLog.w(Messages.get(this, "aims"));
		}
		spend(TICK);
		return true;
	}

	private boolean thrown(){
		int cell = aim;
		aim = -1;
		chain = 6;
		Char caught = WorkshopMobs.pull(this, cell);
		if (caught == null){
			if (sprite != null && sprite.visible) GLog.i(Messages.get(this, "missed"));
		} else {
			int dmg = damageRoll()/2 - caught.drRoll();
			if (dmg > 0) caught.damage(dmg, this);
			dead(caught);
		}
		spend(TICK);
		return true;
	}

	private void dead( Char ch ){
		if (ch == Dungeon.hero && !ch.isAlive()){
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "ondeath"));
		}
	}

	//--- the basket ---

	private boolean grab( Hero hero ){
		//to the fire that is farther away, so there is time to get out
		fire = -1;
		for (int f : BellHall.FIRES) if (fire < 0 || Dungeon.level.distance(pos, f) > Dungeon.level.distance(pos, fire)) fire = f;
		cuts = 0;
		basket = 14;
		Buff.affect(hero, Basket.class);
		if (!carrying()) { //something keeps the hero out of it
			spend(TICK);
			return true;
		}
		hero.interrupt();
		yell(Messages.get(this, "grabs"));
		GLog.n(Messages.get(this, "inside", CUTS));
		spend(TICK);
		return true;
	}

	private boolean carry(){
		Hero hero = Dungeon.hero;
		aim = -1;
		if (!Dungeon.level.adjacent(pos, hero.pos) || fire < 0){
			letGo();
			spend(TICK);
			return true;
		}
		if (Dungeon.level.distance(pos, fire) <= 1){
			letGo();
			yell(Messages.get(this, "burn"));
			CellEmitter.get(hero.pos).burst(FlameParticle.FACTORY, 12);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			hero.damage(Math.round(hero.HT/5f * Workshop.mult(this)), this);
			dead(hero);
			if (hero.isAlive()) Buff.affect(hero, Burning.class).reignite(hero, 4f);
			spend(TICK);
			return true;
		}
		int step = Dungeon.findStep(this, fire, Dungeon.level.passable, fieldOfView != null ? fieldOfView : new boolean[Dungeon.level.length()], true);
		if (step < 0 || Actor.findChar(step) != null){
			spend(TICK);
			return true;
		}
		int was = pos;
		move(step);
		if (sprite != null) sprite.move(was, step);
		//the basket drags behind him
		if (hero.pos != was) WorkshopMobs.drag(hero, was);
		spend(TICK);
		return true;
	}

	private void letGo(){
		Buff.detach(Dungeon.hero, Basket.class);
		fire = -1;
	}

	@Override
	public void damage( int dmg, Object src ){
		boolean was = carrying();
		int before = HP;
		super.damage(dmg, src);
		BossHealthBar.bleed(HP <= HT/3);
		if (!was || HP >= before || src instanceof Buff) return;
		if (++cuts >= CUTS || !isAlive()){
			letGo();
			if (isAlive()){
				GLog.p(Messages.get(this, "out"));
				Buff.prolong(this, Paralysis.class, 2f);
			}
		} else GLog.i(Messages.get(this, "cut", CUTS - cuts));
	}

	@Override
	protected void spend( float time ){
		chain -= time;
		basket -= time;
		super.spend(time);
	}

	@Override
	public void notice(){
		super.notice();
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, Workshop.night() ? "notice_night" : "notice"));
		}
	}

	@Override
	public void die( Object cause ){
		if (Dungeon.hero != null) letGo();
		super.die(cause);
		yell(Messages.get(this, "defeated"));
		if (Dungeon.level instanceof BellHall) ((BellHall) Dungeon.level).won();
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("phase", phase);
		bundle.put("chain", chain);
		bundle.put("basket", basket);
		bundle.put("aim", aim);
		bundle.put("fire", fire);
		bundle.put("cuts", cuts);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		phase = bundle.getInt("phase");
		chain = bundle.getFloat("chain");
		basket = bundle.getFloat("basket");
		aim = bundle.getInt("aim");
		fire = bundle.getInt("fire");
		cuts = bundle.getInt("cuts");
		if (state == HUNTING) BossHealthBar.assignBoss(this);
	}

	/** In the basket: you can hit him, but not walk. */
	public static class Basket extends Buff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public boolean attachTo( Char target ){
			if (!super.attachTo(target)) return false;
			target.rooted = true;
			return true;
		}

		//nobody is left tied to a Krampus who isn't there
		@Override
		public boolean act(){
			boolean held = false;
			for (int n : PathFinder.NEIGHBOURS8) if (Actor.findChar(target.pos + n) instanceof Krampus) held = true;
			if (!held) detach();
			else target.rooted = true;
			spend(TICK);
			return true;
		}

		@Override
		public void detach(){
			target.rooted = false;
			super.detach();
		}

		@Override
		public int icon(){
			return BuffIndicator.ROOTS;
		}
	}
}
