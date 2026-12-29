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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Season;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameSettings;

/**
 * Santa's workshop: the Christmas expedition, a run of its own with five floors, picked on the hero screen
 * (branch 23). Krampus holds the workshop bell and the toys obey him. Each floor is worth two of the
 * dungeon's, so floor n is made at depth 2n. What it unlocks is kept between attempts, whatever happens.
 */
public class Workshop {

	public static final int BRANCH = 23, FLOORS = 5;
	public static final int ELVES = 6, CATCHES = 3;

	//kept for ever, in the settings
	private static final String FREED = "workshop_elves", CAUGHT = "workshop_caught", WINS = "workshop_wins", NIGHTS = "workshop_nights";
	//of the run
	private static final String NIGHT = "workshop_night";

	public static final int NOT = 0, EXPEDITION = 1, KRAMPUS_NIGHT = 2;
	//set on the hero screen, used up by the next new run
	public static int picked = NOT;

	public static boolean in(){
		return Dungeon.branch == BRANCH;
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.WORKSHOP);
	}

	public static int floor(){
		return floor(Dungeon.depth);
	}

	public static int floor( int depth ){
		return Math.max(1, Math.min(FLOORS, (depth + 1) / 2));
	}

	//open to everybody from December 15 to 31 by the device's date and time zone (Jose, 2026-12-28: "until 31st dec"),
	//or all year to whoever keeps Christmas on in the holiday calendar; the rest of the year, to whoever has beaten a
	//first boss once. By the date itself, so that keeping another holiday on all year doesn't shut it at Christmas
	public static final int OPEN_FROM = 15, OPEN_TO = 31; //days of December

	public static boolean christmas(){
		if (Season.on() && Season.chosen() == Season.CHRISTMAS) return true;
		java.util.GregorianCalendar d = Season.date();
		int day = d.get(java.util.Calendar.DAY_OF_MONTH);
		return d.get(java.util.Calendar.MONTH) == java.util.Calendar.DECEMBER && day >= OPEN_FROM && day <= OPEN_TO;
	}

	public static boolean open(){
		if (DeviceCompat.isDebug() || ForkSettings.devMenu() || wins() > 0 || christmas()) return true;
		return Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_1);
	}

	//why it is shut, and what opens it (fork/ui/Locks)
	public static String whyShut(){
		String why = Messages.get(Workshop.class, "shut", OPEN_FROM, OPEN_TO);
		if (Season.on()) why += "\n\n" + Messages.get(Workshop.class, "shut_calendar");
		return why;
	}

	//--- what is kept between attempts ---

	public static int elves(){
		return Integer.bitCount(GameSettings.getInt(FREED, 0));
	}

	public static boolean freed( int elf ){
		return (GameSettings.getInt(FREED, 0) & 1 << elf) != 0;
	}

	static void free( int elf ){
		boolean had = Skins.Skin.ELF.unlocked();
		GameSettings.put(FREED, GameSettings.getInt(FREED, 0) | 1 << elf);
		announce(Skins.Skin.ELF, had);
	}

	public static int catches(){
		return GameSettings.getInt(CAUGHT, 0);
	}

	static void caught(){
		boolean had = Skins.Skin.GRUMBLER.unlocked();
		GameSettings.put(CAUGHT, Math.min(CATCHES, catches() + 1));
		announce(Skins.Skin.GRUMBLER, had);
	}

	private static void announce( Skins.Skin skin, boolean had ){
		if (!had && skin.unlocked()) GLog.p(Messages.get(Skins.class, "unlocked", skin.title()));
	}

	//times Krampus was beaten, and how many of those on his Night
	public static int wins(){
		return GameSettings.getInt(WINS, 0);
	}

	public static int nights(){
		return GameSettings.getInt(NIGHTS, 0);
	}

	static void won(){
		GameSettings.put(WINS, wins() + 1);
		if (night()) GameSettings.put(NIGHTS, nights() + 1);
	}

	//--- a run ---

	//the run that is about to be made is an expedition
	public static boolean starting(){
		return Dungeon.hero == null && picked != NOT && !Dungeon.daily && on();
	}

	//Dungeon.init, once the hero is ready
	public static void newRun(){
		if (picked != NOT && !Dungeon.daily && on()){
			if (picked == KRAMPUS_NIGHT) ForkQuests.set(NIGHT, 1);
			Dungeon.depth = 2;
			Dungeon.branch = BRANCH;
		}
		picked = NOT;
	}

	//Krampus Night: the same floors, with everybody in them tougher
	public static boolean night(){
		return ForkQuests.get(NIGHT) > 0;
	}

	public static final float NIGHT_MULT = 1.4f;

	//AscensionChallenge.statModifier
	public static float mult( Char ch ){
		return in() && ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY && night() ? NIGHT_MULT : 1f;
	}

	public static Level newLevel( int depth ){
		return floor(depth) == FLOORS ? new BellHall() : new WorkshopLevel();
	}

	//Extras.floorEntered
	public static void floorEntered(){
		Hero hero = Dungeon.hero;
		if (!in() || hero == null) return;
		int floor = floor();
		//whoever ran past everything still gets there with a chance
		for (int i = 0; i < 20 && hero.lvl < 2*floor - 2 && hero.isAlive(); i++){
			hero.earnExp(Math.max(1, hero.maxExp() - hero.exp), Workshop.class);
		}
		if (floor == 1) GLog.p(Messages.get(Workshop.class, night() ? "welcome_night" : "welcome"));
		GLog.w(Messages.get(Workshop.class, "floor" + floor));
	}

	//ForkWorld.closed: true if these stairs don't take you to another floor
	public static boolean stairs( LevelTransition t ){
		if (!in() || t.type != LevelTransition.Type.SURFACE) return false;
		ask("leave", "leave_yes", "leave_no");
		return true;
	}

	static void ask( final String text, final String yes, final String no ){
		//stairs are used on the actor thread
		Game.runOnRenderThread(new Callback(){
			@Override
			public void call(){
				GameScene.show(new WndOptions(icon(), Messages.get(Workshop.class, "title"), Messages.get(Workshop.class, text),
						Messages.get(Workshop.class, yes), Messages.get(Workshop.class, no)){
					@Override
					protected void onSelect( int index ){
						if (index == 0) leave();
					}
				});
			}
		});
	}

	//the floor number in the corner: where the hero is, and what is left to do
	public static void showGoals(){
		GameScene.show(new WndTitledMessage(icon(), Messages.get(Workshop.class, "title"),
				"_" + Messages.get(Workshop.class, "floor" + floor()) + "_ (" + floor() + "/" + FLOORS + ")\n\n" + WndWorkshop.goals()));
	}

	public static ItemSprite icon(){
		return new ItemSprite(ForkItemSprites.WORKSHOP_BELL);
	}

	//the run ends here. What it unlocked was already kept
	static void leave(){
		Dungeon.deleteGame(GamesInProgress.curSlot, true);
		GamesInProgress.selectedClass = null;
		GamesInProgress.curSlot = GamesInProgress.firstEmpty();
		ShatteredPixelDungeon.switchScene(HeroSelectScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate(){
				Dungeon.hero = null; //only once the floor is closed: a turn may still be going on
			}

			@Override
			public void afterCreate(){}
		});
	}
}
