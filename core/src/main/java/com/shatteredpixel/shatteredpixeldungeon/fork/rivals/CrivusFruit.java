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

package com.shatteredpixel.shatteredpixeldungeon.fork.rivals;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RotLasherSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The Crivus Fruit, in the sewers. It never moves and nothing can pierce its rind: what hurts it is losing
 * its tentacles. They reach two cells and hold you; fire eats them up. It answers with clouds of toxic gas.
 */
public class CrivusFruit extends RivalBoss {

	private static final int PER_TENTACLE = 20;
	private float regrow = 0;

	{
		spriteClass = Sprite.class;
		HP = HT = 100;
		defenseSkill = 0;
		EXP = 15;
		maxLvl = 20;
		stationary = true;
		specialCooldown = 9f;
		properties.add(Property.IMMOVABLE);
		immunities.add(ToxicGas.class);
	}

	/** What cutting a tentacle does to the fruit. */
	private static class Cut {}

	@Override
	public boolean isInvulnerable( Class effect ){
		return effect != Cut.class;
	}

	void wither(){
		if (!isAlive()) return;
		sprite.burst(0xFFAA2222, 8);
		damage(PER_TENTACLE, new Cut());
	}

	private int most(){
		return HP*2 > HT ? 4 : 6;
	}

	@Override
	protected void firstSeen(){
		for (int i = 0; i < 3; i++) grow();
	}

	private void grow(){
		if (Dungeon.hero == null || count(Tentacle.class) >= most()) return;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			int d = Dungeon.level.distance(c, Dungeon.hero.pos);
			if (d < 1 || d > 4 || !Dungeon.level.passable[c] || Actor.findChar(c) != null || QuestNPC.onTransition(Dungeon.level, c)) continue;
			if (Dungeon.level.distance(c, pos) <= 9) cells.add(c);
		}
		if (cells.isEmpty()) return;
		Tentacle t = new Tentacle();
		t.state = t.HUNTING;
		put(t, Random.element(cells));
	}

	@Override
	protected boolean act(){
		if (state == HUNTING && Dungeon.hero != null && Dungeon.hero.isAlive()){
			regrow += 1;
			if (regrow >= (HP*2 > HT ? 6 : 4)){
				regrow = 0;
				grow();
			}
		}
		return super.act();
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return false;
	}

	@Override
	protected boolean special( Char enemy ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS9) cells.add(enemy.pos + i);
		warn(cells);
		return true;
	}

	@Override
	protected void strike( int cell, Char ch ){
		GameScene.add(Blob.seed(cell, 8, ToxicGas.class));
	}

	@Override
	protected void struck( int[] cells ){
		Sample.INSTANCE.play(Assets.Sounds.GAS);
	}

	@Override
	public void die( Object cause ){
		super.die(cause);
		clear(Tentacle.class);
	}

	public static class Tentacle extends RegionMob {
		{
			spriteClass = RotLasherSprite.class;
			HP = HT = 18;
			defenseSkill = 0;
			acc = 14;
			dmgMin = 2; dmgMax = 7;
			EXP = 0;
			stationary = true;
			properties.add(Property.IMMOVABLE);
			immunities.add(ToxicGas.class);
		}

		@Override
		protected boolean canAttack( Char enemy ){
			return Dungeon.level.distance(pos, enemy.pos) <= 2
					&& new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			damage = super.attackProc(enemy, damage);
			if (Random.Int(4) == 0) Buff.affect(enemy, Roots.class, 2f);
			return damage;
		}

		@Override
		public void damage( int dmg, Object src ){
			super.damage(src instanceof Burning || src instanceof Fire ? dmg*2 : dmg, src);
		}

		@Override
		public void die( Object cause ){
			super.die(cause);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m instanceof CrivusFruit) ((CrivusFruit) m).wither();
		}
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/mods/crivus.png", 16, 16, f(0), 2, f(0), f(0, 1, 0), f(1, 2, 3, 4, 5, 6));
			scale.set(1.5f);
		}

		@Override
		public int blood(){
			return 0xFFAA2222;
		}
	}
}
