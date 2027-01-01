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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;

/** What the expedition is, how far each goal is, and whether the next run goes there. */
public class WndWorkshop extends WndOptions {

	private final Runnable after;

	public WndWorkshop( Runnable after ){
		super(Workshop.icon(), text("title"), text("explain") + "\n\n" + goals(), options());
		this.after = after;
	}

	private static String text( String key, Object... args ){
		return Messages.get(Workshop.class, key, args);
	}

	private static String[] options(){
		return new String[]{ text("go"), text(Workshop.wins() > 0 ? "go_night" : "night_shut"), text("normal") };
	}

	static String goals(){
		return text("goal_elf", Workshop.elves(), Workshop.ELVES) + "\n"
				+ text("goal_grumbler", Workshop.catches(), Workshop.CATCHES) + "\n"
				+ text(Workshop.wins() > 0 ? "goal_santa_done" : "goal_santa") + "\n"
				+ text(Workshop.nights() > 0 ? "goal_krampus_done" : "goal_krampus")
				+ "\n\n" + text("later");
	}

	@Override
	protected boolean enabled( int index ){
		return index != 1 || Workshop.wins() > 0;
	}

	@Override
	protected String lockedReason( int index ){
		return text("night_why");
	}

	@Override
	protected void onSelect( int index ){
		Workshop.picked = index == 0 ? Workshop.EXPEDITION : index == 1 ? Workshop.KRAMPUS_NIGHT : Workshop.NOT;
		Rush.picked = false; //whatever was chosen here, a boss rush chosen before and still waiting for a hero is off
		com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.picked = com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.NOT; //and so is Lantern Night
		after.run();
		//going is going: the run starts now, or the player is told to pick a hero first
		if (Workshop.picked != Workshop.NOT) com.shatteredpixel.shatteredpixeldungeon.fork.ui.NewRun.start();
	}

	/** Among the options of the hero screen. */
	public static class Button extends StyledButton {

		public Button(){
			super(Chrome.Type.BLANK, WndWorkshop.text("title"), 6);
			leftJustify = true;
			icon(Workshop.icon());
			show();
		}

		private int shown = Workshop.NOT;

		private void show(){
			shown = Workshop.picked;
			if (Workshop.picked != Workshop.NOT) icon().hardlight(1f, 1.5f, 0.67f);
			else icon().resetColor();
		}

		//the boss rush next to it can take its place
		@Override
		public void update(){
			super.update();
			if (shown != Workshop.picked) show();
		}

		@Override
		protected void onClick(){
			ShatteredPixelDungeon.scene().addToFront(Workshop.open() ? new WndWorkshop(this::show)
					: new WndTitledMessage(Workshop.icon(), WndWorkshop.text("title"), Workshop.whyShut()));
		}
	}
}
