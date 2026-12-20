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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Base for the armor abilities of the borrowed classes. Each ability has a plain form and
 * a different form for each of its class's two subclasses.
 */
public abstract class ForkAbility extends ArmorAbility {

	//index in hero_icons_custom.png
	protected int iconIndex = 0;

	//which subclasses change this ability, in the order of the class's subClasses()
	protected abstract HeroSubClass[] forms();

	@Override
	public int icon() {
		return HeroIcon.CUST + iconIndex;
	}

	@Override
	public String desc() {
		HeroSubClass[] f = forms();
		String txt = Messages.get(this, "desc");
		HeroSubClass current = Dungeon.hero != null ? Dungeon.hero.subClass : null;
		for (int i = 0; i < f.length; i++){
			String line = "_" + Messages.titleCase(f[i].title()) + ":_ " + Messages.get(this, "form" + (i+1));
			if (current == f[i]) line += " " + Messages.get(ForkAbility.class, "active");
			txt += "\n\n" + line;
		}
		return txt + "\n\n" + Messages.get(ArmorAbility.class, "cost", (int)baseChargeUse);
	}

	protected static boolean is( Hero hero, HeroSubClass sub ){
		return hero.subClass == sub;
	}

	//a magic hit that grows with hero level
	protected static int spellDamage( Hero hero ){
		return Random.NormalIntRange(4 + hero.lvl/2, 10 + hero.lvl);
	}

	protected static boolean isEnemy( Char ch ){
		return ch != null && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY;
	}

	protected static Char enemyAt( int cell ){
		Char ch = Actor.findChar(cell);
		return isEnemy(ch) ? ch : null;
	}

	//visible enemies within range of a cell, nearest first
	protected static ArrayList<Char> enemiesNear( int cell, int range ){
		ArrayList<Char> out = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (isEnemy(m) && Dungeon.level.heroFOV[m.pos] && Dungeon.level.distance(cell, m.pos) <= range){
				out.add(m);
			}
		}
		out.sort((a, b) -> Dungeon.level.distance(cell, a.pos) - Dungeon.level.distance(cell, b.pos));
		return out;
	}

	protected void pay( ClassArmor armor, Hero hero ){
		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
	}

	protected static void refund( Hero hero, float amount ){
		if (hero.belongings.armor() instanceof ClassArmor){
			ClassArmor armor = (ClassArmor) hero.belongings.armor();
			armor.charge = Math.min(100, armor.charge + amount);
			armor.updateQuickslot();
		}
	}

	protected static void finish( Hero hero ){
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}
}
