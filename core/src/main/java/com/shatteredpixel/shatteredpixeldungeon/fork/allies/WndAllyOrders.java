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

package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;

/**
 * Orders for one ally: opens when you examine (long-press / right-click) an ally,
 * or when you pick it in the command whistle's list.
 */
public class WndAllyOrders extends WndOptions {

	private static final int FOLLOW = 0, HOLD = 1, GOTO = 2, ROAM = 3, RETREAT = 4, STANCE = 5, SKILLS = 6, GEAR = 7, DETAILS = 8;

	private final Mob ally;

	public WndAllyOrders( Mob ally ){
		super(ally.sprite(),
				Messages.titleCase(ally.name()) + " (" + ally.HP + "/" + ally.HT + ")"
						+ (AllyProgress.on() ? " " + Messages.get(WndAllyOrders.class, "lvl", AllyProgress.data(ally).lvl) : ""),
				Messages.get(WndAllyOrders.class, "status", AllyOrders.orderName(ally),
						AllyOrders.stanceName(AllyOrders.stanceOf(ally))),
				Messages.get(WndAllyOrders.class, "follow"),
				Messages.get(WndAllyOrders.class, "hold"),
				Messages.get(WndAllyOrders.class, "goto"),
				Messages.get(WndAllyOrders.class, "roam"),
				Messages.get(WndAllyOrders.class, "retreat"),
				Messages.get(WndAllyOrders.class, "stance", AllyOrders.stanceName(next(AllyOrders.stanceOf(ally)))),
				Messages.get(WndAllyOrders.class, "skills"),
				Messages.get(WndAllyOrders.class, "gear"),
				Messages.get(WndAllyOrders.class, "details"));
		this.ally = ally;
	}

	static AllyOrders.Stance next( AllyOrders.Stance s ){
		AllyOrders.Stance[] all = AllyOrders.Stance.values();
		return all[(s.ordinal() + 1) % all.length];
	}

	@Override
	protected boolean hasInfo( int index ) {
		return index <= STANCE;
	}

	@Override
	protected void onInfo( int index ) {
		String[] keys = {"follow_info", "hold_info", "goto_info", "roam_info", "retreat_info", "stance_info"};
		String title = index == STANCE ? Messages.get(WndAllyOrders.class, "stance_title")
				: Messages.get(WndAllyOrders.class, keys[index].replace("_info", ""));
		GameScene.show(new WndOptions(title, Messages.get(WndAllyOrders.class, keys[index])));
	}

	@Override
	protected boolean enabled( int index ) {
		return index != GEAR || AllyProgress.on();
	}

	@Override
	protected void onSelect( int index ) {
		if (!ally.isAlive()) return;
		ArrayList<Mob> one = new ArrayList<>();
		one.add(ally);
		switch (index){
			case FOLLOW:  AllyOrders.follow(ally); break;
			case HOLD:    AllyOrders.hold(ally); break;
			case GOTO:    pickCell(one); break;
			case ROAM:    AllyOrders.roam(ally); break;
			case RETREAT: AllyOrders.retreat(ally); break;
			case SKILLS:  GameScene.show(new AllySkills.WndAllySkills(ally)); break;
			case GEAR:    GameScene.show(new AllyProgress.WndAllyGear(ally)); break;
			case STANCE:
				AllyOrders.stance(ally, next(AllyOrders.stanceOf(ally)));
				GameScene.show(new WndAllyOrders(ally));
				break;
			case DETAILS: GameScene.show(new WndInfoMob(ally)); break;
		}
	}

	//shared with the whistle: send these allies to a spot
	static void pickCell( final ArrayList<Mob> allies ){
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null) return;
				if (!Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell]){
					GLog.w(Messages.get(WndAllyOrders.class, "bad_cell"));
					return;
				}
				Char ch = Actor.findChar(cell);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY){
					for (Mob m : allies) AllyOrders.attack(m, ch);
					return;
				}
				for (Mob m : allies) AllyOrders.goTo(m, cell);
			}
			@Override
			public String prompt() {
				return Messages.get(WndAllyOrders.class, "goto_prompt");
			}
		});
	}

	//shared with the whistle: pick an enemy for these allies
	static void pickTarget( final ArrayList<Mob> allies ){
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null) return;
				Char ch = Actor.findChar(cell);
				if (ch == null || ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[cell]){
					GLog.w(Messages.get(WndAllyOrders.class, "no_target"));
					return;
				}
				for (Mob m : allies) AllyOrders.attack(m, ch);
			}
			@Override
			public String prompt() {
				return Messages.get(WndAllyOrders.class, "attack_prompt");
			}
		});
	}
}
