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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * The Diamond Knight, in the caves: a king among mimics. It sends lines of crystal through the ground. At two
 * thirds of its health it raises crystals that heal it; at one third it opens a portal that keeps it from
 * all harm, and steps through it to your side, until the portal is broken.
 */
public class DiamondKnight extends RivalBoss {

	private int phase = 0;

	{
		spriteClass = Sprite.class;
		HP = HT = 300;
		defenseSkill = 16;
		acc = 28;
		dmgMin = 12; dmgMax = 24;
		armor = 10;
		EXP = 40;
		maxLvl = 30;
		specialCooldown = 5f;
		properties.add(Property.INORGANIC);
	}

	@Override
	public boolean isInvulnerable( Class effect ){
		return any(Portal.class) || super.isInvulnerable(effect);
	}

	@Override
	public void damage( int dmg, Object src ){
		super.damage(dmg, src);
		if (!isAlive()) return;
		if (phase == 0 && HP*3 <= HT*2){
			phase = 1;
			HP = Math.max(HP, HT/3 + 1);
			for (int i = 0; i < 3; i++) put(new Crystal(), spot(4));
			yell(Messages.get(this, "crystals"));
		} else if (phase == 1 && HP*3 <= HT){
			phase = 2;
			put(new Portal(), spot(5));
			yell(Messages.get(this, "portal"));
		}
	}

	@Override
	protected boolean special( Char enemy ){
		if (any(Portal.class) && !Dungeon.level.adjacent(pos, enemy.pos)){
			int cell = QuestNPC.freeNeighbour(Dungeon.level, enemy.pos);
			if (cell >= 0){
				ScrollOfTeleportation.appear(this, cell);
				Dungeon.level.occupyCell(this);
				spend(TICK);
				return true;
			}
		}
		Ballistica line = new Ballistica(pos, enemy.pos, Ballistica.STOP_SOLID);
		warn(new ArrayList<>(line.subPath(1, Math.min(8, line.dist))));
		return true;
	}

	@Override
	protected void strike( int cell, Char ch ){
		if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 4);
		hurt(ch, 18, 30);
	}

	@Override
	protected void struck( int[] cells ){
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
	}

	@Override
	public void die( Object cause ){
		super.die(cause);
		clear(Thing.class);
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("phase", phase);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		phase = bundle.getInt("phase");
	}

	/** Heals the knight wherever it stands. */
	public static class Crystal extends Thing {
		{
			spriteClass = CrystalSprite.class;
			HP = HT = 25;
			defenseSkill = 0;
		}

		@Override
		protected void turn(){
			for (Mob m : Dungeon.level.mobs){
				if (!(m instanceof DiamondKnight) || !m.isAlive() || m.HP >= m.HT) continue;
				m.HP = Math.min(m.HT, m.HP + 2);
				if (sprite != null && sprite.visible) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			}
		}
	}

	/** While it stands, nothing hurts the knight. */
	public static class Portal extends Thing {
		{
			spriteClass = PortalSprite.class;
			HP = HT = 60;
			defenseSkill = 0;
		}
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/mods/diamond_knight.png", 24, 24, f(0, 0, 0, 1), 3, f(2, 3), f(4, 5, 6, 7, 8), f(9, 10, 11));
		}

		@Override
		public int blood(){
			return 0xFF66DDEE;
		}
	}

	public static class CrystalSprite extends ForkMobSprite {
		public CrystalSprite(){
			super();
			setup("custom/mods/healing_crystal.png", 16, 16, f(0, 1, 2, 1), 4, f(0), f(0), f(2, 1, 0));
		}

		@Override
		public int blood(){
			return 0xFF88BBFF;
		}
	}

	public static class PortalSprite extends ForkMobSprite {
		public PortalSprite(){
			super();
			setup("custom/mods/diamond_portal.png", 16, 16, f(0, 1, 2), 8, f(0), f(0), f(2, 1, 0));
			scale.set(1.25f);
		}

		@Override
		public int blood(){
			return 0xFFCC66FF;
		}
	}
}
