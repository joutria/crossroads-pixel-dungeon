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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.time;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/** What the maker of the hourglass left written in it: a page of the Time Shifter's notes, that grows with its level. */
public class Timekeeper {

	private static final String KEY = "timekeeper";

	//the level of the hourglass that shows each part
	private static final int[] LEVELS = { 0, 2, 5 };

	//Hours.act. Parts already read stay even if the hourglass is lost
	static void check( Hero hero ){
		int read = ForkQuests.get(KEY);
		if (read >= LEVELS.length) return;
		TimekeepersHourglass glass = TimeGlass.carried(hero);
		if (glass == null || !glass.isIdentified()) return;
		int now = read;
		while (now < LEVELS.length && glass.level() >= LEVELS[now]) now++;
		if (now == read) return;
		ForkQuests.set(KEY, now);
		GLog.p(Messages.get(Timekeeper.class, read == 0 ? "found" : "more"));
	}

	//QuestLog.all
	public static void addNote( ArrayList<QuestNote> all ){
		int read = ForkQuests.get(KEY);
		if (read == 0 || !Hours.is(Dungeon.hero)) return;
		QuestNote n = new QuestNote(KEY, QuestNote.Kind.CHALLENGE, Messages.get(Timekeeper.class, "title")){
			@Override
			public Image icon(){
				return new ItemSprite(ItemSpriteSheet.ARTIFACT_HOURGLASS);
			}
		};
		StringBuilder pages = new StringBuilder();
		for (int i = 1; i <= read; i++){
			if (i > 1) pages.append("\n\n");
			pages.append(Messages.get(Timekeeper.class, "page" + i));
		}
		n.about(pages.toString());
		for (int i = 1; i <= LEVELS.length; i++) n.step(Messages.get(Timekeeper.class, "step" + i));
		n.now(read).state(read >= LEVELS.length ? QuestNote.State.DONE : QuestNote.State.ACTIVE);
		all.add(n);
	}
}
