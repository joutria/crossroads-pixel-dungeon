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

package com.shatteredpixel.shatteredpixeldungeon.fork.farewell;

import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

/**
 * The farewell: a small closed place (branch 22) where a new run starts once the tutorial has been completed.
 * Those who love the hero see them off, each hero in a place of their own (FarewellScene).
 * It is not part of the dungeon: it counts for nothing and it can't be gone back to.
 */
public class Farewell {

	public static final int BRANCH = 22;

	public static boolean in(){
		return Dungeon.branch == BRANCH;
	}

	private static boolean on( HeroClass cls ){
		return ForkSettings.on(ForkSettings.Feature.FAREWELL)
				&& Badges.isUnlocked(Badges.Badge.TUTORIAL)
				&& cls != null && FarewellScene.of(cls) != null;
	}

	//InterlevelScene: the run about to be made starts here, so the dungeon's own introduction waits for floor 1
	public static boolean next(){
		return Dungeon.hero == null && !Rush.picked
				&& com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop.picked == com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop.NOT
				&& com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.picked == com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.NOT && !Tutorial.starting() && on(GamesInProgress.selectedClass);
	}

	//Dungeon.init, once the hero is ready. It goes last (ForkHooks.runStarted) and only takes a run that starts in the
	//dungeon: one that another start already sent elsewhere (tutorial, boss rush, workshop, any new one) stays there.
	//Until v2.7.39 it named the starts it left alone, missed the workshop, and sent every workshop run here instead
	public static void newRun(){
		if (Dungeon.branch == 0 && Dungeon.depth == 1 && on(Dungeon.hero.heroClass)) Dungeon.branch = BRANCH;
	}

	//ForkHooks.levelSwitched, in place of the trackers of the dungeon
	public static void levelSwitched(){
		//never on the route map, nor among the floors that can be visited
		Dungeon.generatedLevels.remove((Integer) (Dungeon.depth + 1000*BRANCH));
	}

	//ForkHooks.floorEntered
	public static void floorEntered(){
		//the night before, for a hero who has never set out
		StoryScene.setOut(Farewell::welcome);
	}

	private static void welcome(){
		Game.runOnRenderThread(new Callback(){
			@Override
			public void call(){
				if (!(ShatteredPixelDungeon.scene() instanceof GameScene)) return;
				GameScene.show(new WndTitledMessage(HeroSprite.avatar(Dungeon.hero), Messages.get(Farewell.class, "title"),
						Messages.get(Farewell.class, Dungeon.hero.heroClass.name()) + "\n\n" + Messages.get(Farewell.class, "hint")));
			}
		});
	}

	//ForkWorld.closed: where the hero came from is not a way out
	public static boolean shut( LevelTransition t ){
		if (!in() || t.type != LevelTransition.Type.SURFACE) return false;
		GLog.i(Messages.get(Farewell.class, "no_return"));
		return true;
	}

	//what someone asked for on the way out: 1 once the hero has said yes. The rest of the errand counts on from there
	static String errand(){
		return "errand_" + Dungeon.hero.heroClass.name().toLowerCase(java.util.Locale.ENGLISH);
	}
}
