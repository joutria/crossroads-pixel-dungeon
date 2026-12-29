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

package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * The Abyss Warrior summoned by the Handle of Abyss. It follows the hero and can be
 * directed like other allies. It fades away after a while.
 */
public class AbyssWarrior extends DirectableAlly {

	{
		spriteClass = Sprite.class;
		properties.add(Property.UNDEAD);
		properties.add(Property.INORGANIC);
		HP = HT = 15;
		defenseSkill = 5;
	}

	public int power = 0;
	private float lifespan = 100;

	public void setPower( int lvl ){
		power = lvl;
		HP = HT = 15 + 5*lvl + 2*Dungeon.scalingDepth();
		defenseSkill = 4 + Dungeon.scalingDepth();
		lifespan = 60 + 10*lvl;
	}

	@Override
	protected boolean act() {
		lifespan -= 1;
		if (lifespan <= 0){
			die(null);
			return true;
		}
		return super.act();
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + Dungeon.scalingDepth() + power;
	}

	@Override
	public int damageRoll() {
		int d = Dungeon.scalingDepth();
		return Random.NormalIntRange(1 + d/3 + power/2, 4 + d/2 + power);
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 1 + Dungeon.scalingDepth()/4);
	}

	private static final String POWER = "power";
	private static final String LIFESPAN = "lifespan";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(POWER, power);
		bundle.put(LIFESPAN, lifespan);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		power = bundle.getInt(POWER);
		lifespan = bundle.getFloat(LIFESPAN);
	}

	//Darkest Pixel Dungeon's original abyss hero sprite (GPL-3.0), custom/dpd_abyss_hero.png
	public static class Sprite extends com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite {
		public Sprite(){
			super();
			texture("custom/dpd_abyss_hero.png");
			com.watabou.noosa.TextureFilm frames = new com.watabou.noosa.TextureFilm(texture, 16, 16);
			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 1, 0);
			run = new Animation(2, true);
			run.frames(frames, 0, 2);
			attack = new Animation(10, false);
			attack.frames(frames, 0, 2, 3, 4, 4);
			die = new Animation(8, false);
			die.frames(frames, 0, 2);
			play(idle);
		}
	}

	//the hostile version a cursed Handle of Abyss calls up
	public static class Hostile extends com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob {
		{
			spriteClass = Sprite.class;
			properties.add(Property.UNDEAD);
			properties.add(Property.INORGANIC);
			HP = HT = 10 + 3*Dungeon.scalingDepth();
			defenseSkill = 3 + Dungeon.scalingDepth();
			EXP = 0;
			maxLvl = -2;
			state = HUNTING;
		}

		@Override
		public int attackSkill( Char target ) {
			return 8 + Dungeon.scalingDepth();
		}

		@Override
		public int damageRoll() {
			int d = Dungeon.scalingDepth();
			return Random.NormalIntRange(1 + d/4, 3 + d/2);
		}
	}
}
