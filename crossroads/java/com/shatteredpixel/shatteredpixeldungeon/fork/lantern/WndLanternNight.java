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

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;

/** What Lantern Night is, how far each goal is, and whether the next run goes there. */
public class WndLanternNight extends WndOptions {

	private final Runnable after;

	public WndLanternNight( Runnable after ){
		super(LanternNight.icon(), text("title"), text("explain") + "\n\n"
				+ text("year_rule", LanternNight.coming().title(), LanternNight.coming().rule()) + "\n\n" + goals(), options());
		this.after = after;
	}

	static String text( String key, Object... args ){
		return Messages.get(LanternNight.class, key, args);
	}

	private static String[] options(){
		return new String[]{ text("go"), text(LanternNight.wins() > 0 ? "go_night" : "night_shut"), text("normal") };
	}

	static String goals(){
		return text("goal_spirits", LanternNight.spirits(), Animal.values().length) + "\n"
				+ text(LanternNight.wins() > 0 ? "goal_nian_done" : "goal_nian") + "\n"
				+ text(LanternNight.nights() > 0 ? "goal_night_done" : "goal_night");
	}

	@Override
	protected boolean enabled( int index ){
		return index != 1 || LanternNight.wins() > 0;
	}

	//Nian Night stays shut until Nian has been driven off once: a tap says so
	@Override
	protected String lockedReason( int index ){
		return text("night_locked");
	}

	@Override
	protected void onSelect( int index ){
		LanternNight.picked = index == 0 ? LanternNight.EXPEDITION : index == 1 ? LanternNight.NIAN_NIGHT : LanternNight.NOT;
		//whatever was chosen here, a boss rush or a workshop chosen before and still waiting for a hero is off
		Rush.picked = false;
		Workshop.picked = Workshop.NOT;
		after.run();
		//going is going, as for the workshop (v2.7.40): the run starts now, or the player is told to pick a hero first
		if (LanternNight.picked != LanternNight.NOT) com.shatteredpixel.shatteredpixeldungeon.fork.ui.NewRun.start();
	}

	/** Among the options of the hero screen. Closed, it says when it opens and what opens it. */
	public static class Button extends StyledButton {

		public Button(){
			super(Chrome.Type.BLANK, WndLanternNight.text("title"), 6);
			leftJustify = true;
			icon(LanternNight.icon());
			show();
		}

		private int shown = LanternNight.NOT;

		private void show(){
			shown = LanternNight.picked;
			if (LanternNight.picked != LanternNight.NOT) icon().hardlight(1f, 1.5f, 0.67f);
			else icon().resetColor();
		}

		//the boss rush and the workshop next to it can take its place
		@Override
		public void update(){
			super.update();
			if (shown != LanternNight.picked) show();
		}

		@Override
		protected void onClick(){
			ShatteredPixelDungeon.scene().addToFront(LanternNight.open() ? new WndLanternNight(this::show)
					: new WndTitledMessage(LanternNight.icon(), WndLanternNight.text("title"), WndLanternNight.text("shut", LanternNight.windowDates())));
		}
	}
}
