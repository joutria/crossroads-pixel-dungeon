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

package com.shatteredpixel.shatteredpixeldungeon.fork.temple;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkWorld;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkPortal;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** Where the temple of riddles opens: two of them in a run, one in the prison's floors and one in the city's. */
public class Temple {

	private static final int[] FROM = {7, 17};
	private static final String KEY = "temple_";

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.TEMPLE);
	}

	public static boolean in(){
		return Dungeon.level instanceof TempleLevel;
	}

	//ForkWorld.decorate, on new floors of both paths. A run saved before this existed, or one that went
	//past those floors, finds the temple on its next new floor.
	public static void place( Level level ){
		if (!on() || Dungeon.depth % 5 == 0) return;
		for (int i = 0; i < FROM.length; i++){
			int depth = Dungeon.depth;
			if (depth < FROM[i] || ForkQuests.get(KEY + i) > 0) continue;
			if (i + 1 < FROM.length && depth >= FROM[i + 1]) continue; //too late for this one
			if (depth < FROM[i] + 2 && Random.Int(FROM[i] + 3 - depth) != 0) return;
			if (open(level)) ForkQuests.set(KEY + i, depth);
			return;
		}
	}

	public static boolean open( Level level ){
		int cell = ForkWorld.stairsCell(level, level.entrance(), 6, level.exit());
		if (cell < 0) return false;
		openAt(level, cell);
		return true;
	}

	public static void openAt( Level level, int cell ){
		Level.set(cell, Terrain.EXIT, level);
		level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.BRANCH_EXIT,
				Dungeon.depth, TempleLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE));
		Blob.seed(cell, 1, ForkPortal.Temple.class, level);
	}

	//Extras.levelSwitched
	public static void levelSwitched( Hero hero ){
		TempleThread thread = hero.belongings.getItem(TempleThread.class);
		if (in()){
			if (thread == null && !new TempleThread().collect(hero.belongings.backpack)){
				Dungeon.level.drop(new TempleThread(), hero.pos);
			}
		} else if (thread != null) thread.detachAll(hero.belongings.backpack);
	}

	//Extras.floorEntered
	public static void announce(){
		if (in()){
			GLog.p(Messages.get(Temple.class, "welcome"));
			return;
		}
		for (LevelTransition t : Dungeon.level.transitions){
			String line = announcement(t);
			if (line != null) GLog.p(line);
		}
	}

	//what entering a floor says about a way down to the temple or a rival's den; nothing for a rival already beaten
	public static String announcement( LevelTransition t ){
		if (t.destBranch != TempleLevel.BRANCH || t.type != LevelTransition.Type.BRANCH_EXIT) return null;
		if (t.destDepth % 5 != 0) return Messages.get(Temple.class, "near");
		if (com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RiftMarks.beaten(t.destDepth)) return null;
		return Messages.get(Temple.class, "rival_near");
	}

	static void finished(){
		com.shatteredpixel.shatteredpixeldungeon.fork.badges.BadgeGrants.validateStory(com.shatteredpixel.shatteredpixeldungeon.Badges.Badge.TEMPLE_CLEARED);
		GLog.p(Messages.get(Temple.class, "finished"));
		com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.templeFinished();
	}
}
