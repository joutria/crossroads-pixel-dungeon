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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/**
 * The beast that comes for the end of the year. Its hide takes half of every blow, unless it is afraid: burning,
 * close to a firecracker that just went off, or standing in a red lantern's light. Afraid, it takes blows in full
 * and half again. It pounces along a line it marks a turn before. At two thirds and one third of its health it
 * roars: the red lanterns go out and two cubs come. It is never killed: beaten, it runs back into the old year.
 */
public class Nian extends RegionMob implements LanternNight.Fearful {

	public static final int SCARE_RANGE = 3;
	static final int POUNCE_MIN = 2, POUNCE_MAX = 5;

	private int phase = 1;
	private float pounce = 4;
	private int aim = -1;

	{
		spriteClass = LanternSprites.NianSprite.class;
		HP = HT = 220;
		defenseSkill = 10;
		dmgMin = 6;
		dmgMax = 14;
		acc = 20;
		armor = 4;
		EXP = 30;
		maxLvl = 30;
		properties.add(Property.BOSS);
		immunities.add(Terror.class);
		immunities.add(Dread.class);
		viewDistance = 6; //it smells you further than it sees
	}

	public boolean afraid(){
		return buff(LanternMobs.Afraid.class) != null || buff(Burning.class) != null;
	}

	@Override
	public void scare( int from ){
		Buff.prolong(this, LanternMobs.Afraid.class, LanternMobs.Afraid.TIME);
		if (sprite != null) sprite.showStatus(CharSprite.WARNING, Messages.get(LanternMobs.Afraid.class, "name"));
		if (aim >= 0) aim = -1; //it forgets the pounce
	}

	@Override
	public void damage( int dmg, Object src ){
		if (dmg > 0 && !(src instanceof Buff)) dmg = afraid() ? Math.round(dmg * 1.5f) : Math.max(1, dmg / 2);
		super.damage(dmg, src);
		BossHealthBar.bleed(HP <= HT/3);
	}

	@Override
	public boolean add( Buff buff ){
		boolean added = super.add(buff);
		if (added && buff instanceof Burning) yell(Messages.get(this, "burns"));
		return added;
	}

	@Override
	protected boolean act(){
		if (paralysed > 0) return super.act();
		if (RedLanterns.lightAt(Dungeon.level, pos)) Buff.prolong(this, LanternMobs.Afraid.class, 1f);
		if (phase < 2 && HP <= HT*2/3) return roar(2);
		if (phase < 3 && HP <= HT/3) return roar(3);
		if (aim >= 0) return leap();
		if (state == HUNTING && enemy != null && enemy.isAlive() && fieldOfView != null && fieldOfView[enemy.pos] && pounce <= 0 && !afraid()){
			int far = Dungeon.level.distance(pos, enemy.pos);
			if (far >= POUNCE_MIN && far <= POUNCE_MAX
					&& new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos) return aimAt(enemy.pos);
		}
		return super.act();
	}

	//it won't step into red light if it can help it
	@Override
	protected boolean getCloser( int target ){
		boolean[] dark = Dungeon.level.passable.clone();
		for (int c = 0; c < dark.length; c++) if (dark[c] && c != pos && RedLanterns.lightAt(Dungeon.level, c)) dark[c] = false;
		int step = Dungeon.findStep(this, target, dark, fieldOfView, true);
		if (step != -1){
			move(step);
			return true;
		}
		return !RedLanterns.lightAt(Dungeon.level, pos) && super.getCloser(target);
	}

	private boolean roar( int to ){
		phase = to;
		yell(Messages.get(this, "roar"));
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE, 1f, 0.7f);
		if (sprite != null) sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
		int out = RedLanterns.snuffAll(Dungeon.level);
		if (out > 0) GLog.w(Messages.get(this, "snuffed", out));
		for (int i = 0; i < 2; i++){
			int c = LanternMobs.freeNear(pos);
			if (c < 0) break;
			LanternMobs.Cub cub = new LanternMobs.Cub();
			cub.pos = c;
			cub.state = cub.HUNTING;
			GameScene.add(cub, 1f);
		}
		if (Dungeon.hero != null) PaperLantern.refresh(Dungeon.hero);
		spend(TICK);
		return true;
	}

	//--- the pounce ---

	private boolean aimAt( int cell ){
		aim = cell;
		Ballistica line = new Ballistica(pos, cell, Ballistica.PROJECTILE);
		if (sprite != null && sprite.parent != null){
			for (int c : line.subPath(1, line.dist)) GameScene.targetedCell(c, TICK);
			sprite.turnTo(pos, cell);
		}
		if (enemy == Dungeon.hero){
			Dungeon.hero.interrupt();
			GLog.w(Messages.get(this, "crouches"));
		}
		spend(TICK);
		return true;
	}

	private boolean leap(){
		int cell = aim;
		aim = -1;
		pounce = 6;
		Ballistica line = new Ballistica(pos, cell, Ballistica.PROJECTILE);
		int land = pos;
		Char hit = null;
		for (int c : line.subPath(1, line.dist)){
			Char ch = Actor.findChar(c);
			if (ch != null && ch != this){
				hit = ch;
				break;
			}
			if (!Dungeon.level.passable[c]) break;
			land = c;
		}
		if (land != pos){
			int from = pos;
			move(land);
			if (sprite != null) sprite.jump(from, land, 0, 0.2f, null);
			Dungeon.level.occupyCell(this);
		}
		if (hit != null && hit.alignment != alignment){
			int dmg = damageRoll() - hit.drRoll();
			if (dmg > 0) hit.damage(dmg, this);
			CellEmitter.get(hit.pos).burst(Speck.factory(Speck.BONE), 4);
			if (hit == Dungeon.hero && !hit.isAlive()){
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "ondeath"));
			}
		} else if (sprite != null && sprite.visible){
			GLog.i(Messages.get(this, "missed"));
		}
		spend(TICK);
		return true;
	}

	@Override
	protected void spend( float time ){
		pounce -= time;
		super.spend(time);
	}

	@Override
	public void notice(){
		super.notice();
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, LanternNight.night() ? "notice_night" : "notice"));
		}
	}

	@Override
	public String description(){
		return super.description() + "\n\n" + Messages.get(this, afraid() ? "desc_afraid" : "desc_hide");
	}

	@Override
	public void die( Object cause ){
		super.die(cause);
		yell(Messages.get(this, "flees"));
		if (Dungeon.level instanceof NianDen) ((NianDen) Dungeon.level).won();
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("phase", phase);
		bundle.put("pounce", pounce);
		bundle.put("aim", aim);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		phase = bundle.getInt("phase");
		pounce = bundle.getFloat("pounce");
		aim = bundle.getInt("aim");
		if (state == HUNTING) BossHealthBar.assignBoss(this);
	}
}
