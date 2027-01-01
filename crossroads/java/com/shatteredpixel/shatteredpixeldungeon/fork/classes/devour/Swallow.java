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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** Glutton: an enemy next to them that is nearly beaten goes down whole. */
public class Swallow extends Skill {

	public static final int REST = 30;
	public static final int WEAK = 25; //percent of its health

	{
		image = ForkItemSprites.FORK_SWALLOW;
		usesTargeting = true;
	}

	@Override
	public int restAfterUse(){
		return REST;
	}

	static int weak( Hero hero ){
		return WEAK + 5*hero.pointsInTalent(Talent.GLUT_MAW);
	}

	static boolean fits( Hero hero, Char ch ){
		return ch instanceof Mob && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && !ModClasses.big(ch)
				&& Belly.edible((Mob) ch) && ch.HP * 100 <= ch.HT * weak(hero);
	}

	@Override
	protected void use( Hero hero ){
		if (hero.subClass == HeroSubClass.GLUTTON) GameScene.selectCell(aim);
	}

	/** Whether it happened. */
	public boolean swallow( Hero hero, int cell ){
		Char ch = Actor.findChar(cell);
		if (ch == null || ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.adjacent(hero.pos, cell)){
			GLog.w(Messages.get(this, "no_target"));
			return false;
		}
		if (!fits(hero, ch)){
			GLog.w(Messages.get(this, ModClasses.big(ch) ? "too_big" : "too_strong", weak(hero)));
			return false;
		}
		rested();
		Invisibility.dispel(hero);
		Belly.of(hero).swallow((Mob) ch);
		hero.spendAndNext(Actor.TICK);
		return true;
	}

	private final CellSelector.Listener aim = new CellSelector.Listener(){
		@Override
		public void onSelect( Integer cell ){
			if (cell != null) swallow(Dungeon.hero, cell);
		}

		@Override
		public String prompt(){
			return Messages.get(Swallow.class, "prompt");
		}
	};

	@Override
	public String desc(){
		return Messages.get(this, "desc", Dungeon.hero == null ? WEAK : weak(Dungeon.hero));
	}
}
