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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.PassiveSkill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** Glutton: an enemy that their blow leaves nearly beaten goes down whole, by itself (Jose, Jan 1 2027: only bosses give
 *  abilities to press). In v2.9 it had a button; saves keep it and lose the button (Skills.adopt). */
public class Swallow extends PassiveSkill {

	public static final int REST = 30;
	public static final int WEAK = 25; //percent of its health

	{
		image = ForkItemSprites.FORK_SWALLOW;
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

	/** Traits.attack: a melee blow landed. Its damage isn't taken yet, so the enemy goes down right after it. */
	void afterBlow( final Hero hero, final Char enemy ){
		if (rest() > 0 || hero.subClass != HeroSubClass.GLUTTON || !(enemy instanceof Mob)) return;
		Actor.add(new Actor(){
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act(){
				Actor.remove(this);
				gulp(hero, enemy);
				return true;
			}
		});
	}

	//never one that would poison them: nobody asked
	private void gulp( Hero hero, Char enemy ){
		if (rest() > 0 || !hero.isAlive() || !fits(hero, enemy) || Belly.bad((Mob) enemy) || !Dungeon.level.adjacent(hero.pos, enemy.pos)) return;
		rested();
		Belly.of(hero).swallow((Mob) enemy);
	}

	@Override
	public String state(){
		return rest() > 0 ? Messages.get(Skill.class, "state_rest", rest()) : Messages.get(this, "ready");
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", Dungeon.hero == null ? WEAK : weak(Dungeon.hero), REST);
	}
}
