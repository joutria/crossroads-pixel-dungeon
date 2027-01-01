/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.Game;

public enum HeroSubClass {

	NONE(HeroIcon.NONE),

	BERSERKER(HeroIcon.BERSERKER),
	GLADIATOR(HeroIcon.GLADIATOR),

	BATTLEMAGE(HeroIcon.BATTLEMAGE),
	WARLOCK(HeroIcon.WARLOCK),
	
	ASSASSIN(HeroIcon.ASSASSIN),
	FREERUNNER(HeroIcon.FREERUNNER),
	
	SNIPER(HeroIcon.SNIPER),
	WARDEN(HeroIcon.WARDEN),

	CHAMPION(HeroIcon.CHAMPION),
	MONK(HeroIcon.MONK),

	PRIEST(HeroIcon.PRIEST),
	PALADIN(HeroIcon.PALADIN),

	//fork: subclasses of the classes borrowed from Darkest PD and Remixed PD
	ASTROLOGER(HeroIcon.CUST+0),
	WITCH(HeroIcon.CUST+1),

	LANCER(HeroIcon.CUST+2),
	DRUNKARD(HeroIcon.CUST+3),

	LICH(HeroIcon.CUST+4),
	BONELORD(HeroIcon.CUST+5),

	SCOUT(HeroIcon.CUST+6),
	SHAMAN(HeroIcon.CUST+7),

	//fork: third subclasses for SPD's classes, from Renewed PD (see fork/classes/ThirdSubs)
	KNIGHT(HeroIcon.CUST+20),
	SCRIBE(HeroIcon.CUST+21),
	CRAWLER(HeroIcon.CUST+22),
	CHASER(HeroIcon.CUST+23),

	//fork: classes from Remixed, Summoning and Rat King PD (see fork/classes/mods)
	GUARDIAN(HeroIcon.CUST+24),
	WITCHDOCTOR(HeroIcon.CUST+25),
	SURGEON(HeroIcon.CUST+26),
	PLAGUE_DOCTOR(HeroIcon.CUST+27),
	EXORCIST(HeroIcon.CUST+28),
	ORACLE(HeroIcon.CUST+29),
	REAVER(HeroIcon.CUST+30),
	OCCULTIST(HeroIcon.CUST+31),
	KING(HeroIcon.CUST+32),
	TIMEBINDER(HeroIcon.CUST+46),
	SWIFTHAND(HeroIcon.CUST+47),
	CHIMERA(HeroIcon.CUST+52), GLUTTON(HeroIcon.CUST+53);

	int icon;

	HeroSubClass(int icon){
		this.icon = icon;
	}
	
	public String title() {
		return Messages.get(this, name());
	}

	public String shortDesc() {
		return Messages.get(this, name()+"_short_desc") + ForkHooks.subclassInfo(this); //fork: combat styles
	}

	public String desc() {
		//Include the staff effect description in the battlemage's desc if possible
		if (this == BATTLEMAGE){
			String desc = Messages.get(this, name() + "_desc");
			if (Game.scene() instanceof GameScene){
				MagesStaff staff = Dungeon.hero.belongings.getItem(MagesStaff.class);
				if (staff != null && staff.wandClass() != null){
					desc += "\n\n" + Messages.get(staff.wandClass(), "bmage_desc");
					desc = desc.replaceAll("_", "");
				}
			}
			return desc;
		} else {
			return Messages.get(this, name() + "_desc") + ForkHooks.subclassInfo(this); //fork: combat styles
		}
	}

	public int icon(){
		return icon;
	}

}
