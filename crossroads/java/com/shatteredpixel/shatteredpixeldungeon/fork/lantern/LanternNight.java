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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Season;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Skins;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameSettings;

import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Lantern Night: the Lunar New Year expedition, a run of its own with five floors, picked on the hero screen
 * (branch 24). Nian has blown out the lantern street and shut the twelve animals of the calendar in paper lanterns.
 * Each floor is worth two of the dungeon's, so floor n is made at depth 2n, as in Santa's workshop.
 *
 * It is apart from the main expedition, and the place where the game tries things it has nowhere else: the dark and
 * the paper lantern (sight), red envelope blessings (Blessings), an animal that walks with you (Spirit), cooking
 * (Hearth) and one rule a year, by that year's animal (year()). What it unlocks is kept between attempts.
 */
public class LanternNight {

	public static final int BRANCH = 24, FLOORS = 5;
	public static final int STREET = 1, KITCHEN = 2, YARD = 3, GATES = 4, DEN = 5;

	//kept for ever, in the settings
	static final String FREED = "lantern_spirits", WINS = "lantern_wins", NIGHTS = "lantern_nights";
	//of the run
	static final String NIGHT = "lantern_night", YEAR = "lantern_year", KIT = "lantern_kit";

	public static final int NOT = 0, EXPEDITION = 1, NIAN_NIGHT = 2;
	//set on the hero screen, used up by the next new run
	public static int picked = NOT;

	public static boolean in(){
		return Dungeon.branch == BRANCH;
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.LANTERN_NIGHT);
	}

	public static int floor(){
		return floor(Dungeon.depth);
	}

	public static int floor( int depth ){
		return Math.max(1, Math.min(FLOORS, (depth + 1) / 2));
	}

	//--- when it is open ---

	//today, or the day the tests chose
	static GregorianCalendar today(){
		return Season.today != null ? Season.today : (GregorianCalendar) GregorianCalendar.getInstance();
	}

	//the day of the year of Lunar New Year, from SPD's own table (it celebrates from four days before)
	static int newYearDay( int year ){
		for (int d = 1; d <= 366; d++) if (Holiday.isLunarNewYear(year, d)) return d + 4;
		return 31 + 5;
	}

	//from four days before Lunar New Year to the Lantern Festival, its 15th day
	public static final int BEFORE = 4, FESTIVAL = 14;

	public static boolean window( GregorianCalendar day ){
		int ny = newYearDay(day.get(Calendar.YEAR)), d = day.get(Calendar.DAY_OF_YEAR);
		return d >= ny - BEFORE && d <= ny + FESTIVAL;
	}

	//everybody during the festival, whoever keeps Lunar New Year on all year, and the rest once they have beaten a first boss
	public static boolean open(){
		if (DeviceCompat.isDebug() || ForkSettings.devMenu() || wins() > 0 || window(today())) return true;
		if (Season.active().contains(Season.LUNAR)) return true;
		return Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_1);
	}

	//"February 2 to February 20": the festival now, or the next one
	public static String windowDates(){
		GregorianCalendar day = today();
		int year = day.get(Calendar.YEAR);
		int ny = newYearDay(year);
		if (day.get(Calendar.DAY_OF_YEAR) > ny + FESTIVAL) ny = newYearDay(++year);
		GregorianCalendar from = new GregorianCalendar(year, Calendar.JANUARY, 1, 12, 0);
		from.set(Calendar.DAY_OF_YEAR, ny - BEFORE);
		GregorianCalendar to = new GregorianCalendar(year, Calendar.JANUARY, 1, 12, 0);
		to.set(Calendar.DAY_OF_YEAR, ny + FESTIVAL);
		return Messages.get(Season.class, "from_to", date(from), date(to));
	}

	private static String date( GregorianCalendar d ){
		String month = Messages.get(Season.class, "months").split(",")[d.get(Calendar.MONTH)].trim();
		return Messages.get(Season.class, "date", month, d.get(Calendar.DAY_OF_MONTH));
	}

	//the animal of the lunar year a day is in
	public static Animal animalOf( GregorianCalendar day ){
		int year = day.get(Calendar.YEAR);
		if (day.get(Calendar.DAY_OF_YEAR) < newYearDay(year)) year--;
		return Animal.ofLunarYear(year);
	}

	//the animal of this run's year, chosen when the run began; during the festival's first days, the one that is coming
	public static Animal year(){
		int y = ForkQuests.get(YEAR);
		if (y > 0) return Animal.values()[(y - 1) % 12];
		return coming();
	}

	public static Animal coming(){
		GregorianCalendar day = today();
		int year = day.get(Calendar.YEAR);
		int ny = newYearDay(year), d = day.get(Calendar.DAY_OF_YEAR);
		return Animal.ofLunarYear(d >= ny - BEFORE ? year : year - 1);
	}

	//"The year of the Goat: ..."
	static String yearRule( Animal a ){
		return Animal.join(Messages.get(LanternNight.class, "year_rule", a.title(), a.rule()));
	}

	public static boolean isYear( Animal a ){
		return in() && year() == a;
	}

	//--- what is kept between attempts ---

	public static int spirits(){
		return Integer.bitCount(GameSettings.getInt(FREED, 0) & 0xFFF);
	}

	public static boolean freed( Animal a ){
		return (GameSettings.getInt(FREED, 0) & 1 << a.ordinal()) != 0;
	}

	//the animals freed in this run, for the gates' scene
	public static java.util.List<Animal> freedThisRun(){
		java.util.ArrayList<Animal> list = new java.util.ArrayList<>();
		for (Animal a : Animal.values()) if (ForkQuests.get(RUN_FREED + a.id()) > 0) list.add(a);
		return list;
	}

	static final String RUN_FREED = "lantern_freed_";

	static void free( Animal a ){
		ForkQuests.set(RUN_FREED + a.id(), 1);
		boolean had = Skins.Skin.LION_DANCER.unlocked();
		GameSettings.put(FREED, GameSettings.getInt(FREED, 0) | 1 << a.ordinal());
		announce(Skins.Skin.LION_DANCER, had);
	}

	private static void announce( Skins.Skin skin, boolean had ){
		if (!had && skin.unlocked()) GLog.p(Messages.get(Skins.class, "unlocked", skin.title()));
	}

	//times Nian was driven off, and how many of those on Nian Night
	public static int wins(){
		return GameSettings.getInt(WINS, 0);
	}

	public static int nights(){
		return GameSettings.getInt(NIGHTS, 0);
	}

	static void won(){
		boolean had = Skins.Skin.NEW_YEAR.unlocked();
		GameSettings.put(WINS, wins() + 1);
		if (night()) GameSettings.put(NIGHTS, nights() + 1);
		announce(Skins.Skin.NEW_YEAR, had);
	}

	//--- a run ---

	public static boolean starting(){
		return Dungeon.hero == null && picked != NOT && !Dungeon.daily && on();
	}

	//Dungeon.init, once the hero is ready
	public static void newRun(){
		if (picked != NOT && !Dungeon.daily && on()){
			if (picked == NIAN_NIGHT) ForkQuests.set(NIGHT, 1);
			ForkQuests.set(YEAR, coming().ordinal() + 1);
			Dungeon.depth = 2;
			Dungeon.branch = BRANCH;
		}
		picked = NOT;
	}

	//Nian Night: the same floors, with everybody in them tougher
	public static boolean night(){
		return ForkQuests.get(NIGHT) > 0;
	}

	public static final float NIGHT_MULT = 1.4f;

	//AscensionChallenge.statModifier
	public static float mult( Char ch ){
		if (!in() || !(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY) return 1f;
		float m = night() ? NIGHT_MULT : 1f;
		//two years change how strong everybody is
		if (year() == Animal.TIGER) m *= 1.15f;
		if (year() == Animal.OX) m *= 0.9f;
		return m;
	}

	public static Level newLevel( int depth ){
		return floor(depth) == FLOORS ? new NianDen() : new StreetLevel();
	}

	//Extras.floorEntered
	public static void floorEntered(){
		Hero hero = Dungeon.hero;
		if (!in() || hero == null) return;
		int floor = floor();
		//whoever ran past everything still gets there with a chance
		for (int i = 0; i < 20 && hero.lvl < 2*floor - 2 && hero.isAlive(); i++){
			hero.earnExp(Math.max(1, hero.maxExp() - hero.exp), LanternNight.class);
		}
		if (ForkQuests.get(KIT) == 0){
			ForkQuests.set(KIT, 1);
			LanternItems.kit(hero);
			GLog.p(Messages.get(LanternNight.class, night() ? "welcome_night" : "welcome"));
			GLog.i(yearRule(year()));
		}
		GLog.w(Messages.get(LanternNight.class, "floor" + floor));
		String seen = "lantern_floor_" + floor;
		boolean first = ForkQuests.get(seen) == 0;
		ForkQuests.set(seen, 1);
		if (first){
			if (isYear(Animal.HORSE)) Buff.prolong(hero, Haste.class, 10f);
			if (isYear(Animal.ROOSTER)) Buff.prolong(hero, MindVision.class, 3f);
			LanternScenes.floor(floor);
		}
		hero.viewDistance = sight(hero);
	}

	//--- the dark ---

	public static final int DARK = 2, LANTERN = 4, RED_LIGHT = 3;

	//DayNight.heroSight: on Lantern Night, what you see is what your light reaches
	public static int sight( Hero hero ){
		int s = DARK;
		if (PaperLantern.burning(hero)) s = LANTERN + Blessings.count(hero, Blessings.Kind.WARM_LIGHT);
		if (Dungeon.level != null && RedLanterns.lightAt(Dungeon.level, hero.pos)) s = Math.max(s, LANTERN);
		if (hero.buff(Light.class) != null) s = Math.max(s, LANTERN + 1);
		s += Blessings.count(hero, Blessings.Kind.SHARP_EYES);
		return s;
	}

	//SeasonItems.Firecrackers: a bang scares Nian and its cubs
	public static void bang( int cell ){
		if (!in() || Dungeon.level == null) return;
		int range = Nian.SCARE_RANGE + Blessings.count(Dungeon.hero, Blessings.Kind.LOUD_LUCK);
		if (year() == Animal.DRAGON) range *= 2;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (!(m instanceof Fearful) || Dungeon.level.distance(cell, m.pos) > range) continue;
			((Fearful) m).scare(cell);
		}
	}

	/** Nian and its cubs: noise, fire and red light frighten them. */
	public interface Fearful {
		void scare( int from );
	}

	//--- leaving ---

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
				GameScene.show(new WndOptions(icon(), Messages.get(LanternNight.class, "title"), Messages.get(LanternNight.class, text),
						Messages.get(LanternNight.class, yes), Messages.get(LanternNight.class, no)){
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
		GameScene.show(new WndTitledMessage(icon(), Messages.get(LanternNight.class, "title"),
				"_" + Messages.get(LanternNight.class, "floor" + floor()) + "_ (" + floor() + "/" + FLOORS + ")\n\n"
						+ yearRule(year()) + "\n\n" + WndLanternNight.goals()));
	}

	//ForkHooks.loadingArt: Jose's pictures of the two looks, the lantern street and, from the fireworks yard on, the rooftops
	public static String loadingArt(){
		if (starting()) return "splashes/fork_skin_liondancer.png";
		if (Dungeon.hero == null || !in()) return null;
		return floor() < YARD ? "splashes/fork_skin_liondancer.png" : "splashes/fork_skin_newyear.png";
	}

	public static ItemSprite icon(){
		return new ItemSprite(ForkItemSprites.LANTERN_RED);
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
