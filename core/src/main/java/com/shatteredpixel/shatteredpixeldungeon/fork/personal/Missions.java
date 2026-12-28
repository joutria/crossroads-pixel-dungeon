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

package com.shatteredpixel.shatteredpixeldungeon.fork.personal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Pressure;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RewardParcel;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * Every hero has a mission of their own in three chapters, and ends it by turning down the dream the Amulet
 * sends them, or by taking it. The people who saw them off can also give them an errand: the farewell sets
 * "errand_[class]" to 1 and the rest happens here.
 *
 * What is pending is put on the floor when the hero arrives, not when the floor is made, so runs already
 * started get their mission too, and nothing is lost by walking past it: it turns up again further down.
 */
public class Missions {

	//0 = not started, 1-3 = chapter, then how it ended
	private static final String STATE = "personal", BEGAN = "personal_began", ERRAND = "errand_";
	public static final int CHAPTERS = 3, CHOOSING = 4, REFUSED = 5, ACCEPTED = 6;

	//errands: 1 is set by the farewell
	public static final int ERRAND_ON = 1, ERRAND_DONE = 3;

	//how many floors down something is left behind before it turns up again
	private static final int GIVE_UP = 3;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.PERSONAL_MISSIONS);
	}

	public static int state(){
		return ForkQuests.noted(STATE);
	}

	public static String id( HeroClass cls ){
		return cls.name().toLowerCase(java.util.Locale.ENGLISH);
	}

	private static String errandKey(){
		return ERRAND + id(Dungeon.hero.heroClass);
	}

	private static String txt( String key, Object... args ){
		return Messages.get(Missions.class, key, args);
	}

	//--- what is pending ---

	public static Task chapter(){
		int s = state();
		return s >= 1 && s <= CHAPTERS ? MissionTable.chapters(Dungeon.hero.heroClass)[s - 1] : null;
	}

	public static Task errand(){
		if (ForkQuests.noted(errandKey()) != ERRAND_ON) return null;
		return MissionTable.errand(Dungeon.hero.heroClass);
	}

	//what they were asked for on the way out is in their hands
	public static boolean errandDelivered(){
		return ForkQuests.noted(errandKey()) == ERRAND_DONE;
	}

	private static ArrayList<Task> pending(){
		ArrayList<Task> all = new ArrayList<>();
		if (chapter() != null) all.add(chapter());
		if (errand() != null) all.add(errand());
		return all;
	}

	//a task by its name, only while it is the one to do; null if it is over or belongs to later
	public static Task active( String id ){
		if (Dungeon.hero == null) return null;
		for (Task t : pending()) if (t.id.equals(id)) return t;
		return null;
	}

	//--- arriving on a floor ---

	//floors of the way down, alternate paths included; no bosses, side areas or shops of their own
	private static boolean fits( Level level ){
		if (!(level instanceof RegularLevel) || Dungeon.bossLevel() || ForkRegions.bossFloor()) return false;
		return Dungeon.branch == 0 || ForkRegions.inRegion()
				|| ForkZones.current() != null && !ForkZones.current().isLastFloor();
	}

	//ForkHooks.levelSwitched
	public static void levelSwitched( Hero hero ){
		if (!on() || hero.buff(LostInventory.class) != null || Dungeon.level instanceof VaultLevel) return;
		Level level = Dungeon.level;
		boolean first = state() == 0;
		if (first){
			if (!fits(level)) return;
			ForkQuests.set(STATE, 1);
			ForkQuests.set(BEGAN, RouteMap.here());
			Skills.learn(hero, new Keepsake());
			GLog.p(txt("start", txt(id(hero.heroClass) + "_title")));
		}
		clearOld(level);
		if (fits(level)) for (Task t : pending()) place(level, t);
		if (state() == CHOOSING) offerChoice();
	}

	//ForkHooks.windowsRestored: the screen was turned while choosing
	public static void windowsRestored(){
		if (on() && Dungeon.hero != null && Dungeon.hero.isAlive() && state() == CHOOSING) offerChoice();
	}

	//what no longer has anything to do here
	private static void clearOld( Level level ){
		for (Mob m : level.mobs.toArray(new Mob[0])){
			if (!(m instanceof MissionSpot)) continue;
			Task t = active(((MissionSpot) m).taskId);
			if (t == null || t.floor() != RouteMap.here()){
				level.mobs.remove(m);
				Actor.remove(m);
			}
		}
		for (Heap h : level.heaps.valueList()){
			for (Item i : h.items.toArray(new Item[0])){
				if (i instanceof MissionItem && active(((MissionItem) i).taskId) == null) h.remove(i);
			}
		}
	}

	//the way down is over: whatever is left can turn up on the way back
	private static boolean goingBack(){
		return Statistics.amuletObtained || Statistics.deepestFloor >= 25;
	}

	private static void place( Level level, Task t ){
		int here = RouteMap.here(), shown = ForkRegions.displayDepth();
		if (t.floor() == here || t.last() == here || shown < t.from()) return;
		if (!goingBack() && shown < ForkRegions.deepestShown()) return;
		//things to gather lie on every new floor; anything else waits a few floors before turning up again
		if (t.floor() != 0 && !(t.kind == Task.Kind.FIND && t.times > 1)
				&& Math.abs(shown - RouteMap.shown(t.floor())) < GIVE_UP) return;

		if (t.kind == Task.Kind.FIND){
			if (ForkQuests.noted("mt_" + t.id + "_t" + here) > 0) return;
			int cell = cell(level);
			if (cell < 0) return;
			level.drop(new MissionItem(t.id), cell);
			ForkQuests.set("mt_" + t.id + "_t" + here, 1);
		} else {
			int cell = cell(level);
			if (cell < 0) return;
			MissionSpot spot = new MissionSpot(t.id);
			spot.pos = cell;
			level.mobs.add(spot);
			Actor.add(spot);
			spot.placed(level);
		}
		t.floor(here);
		if (t.kind != Task.Kind.RESCUE) GLog.h(txt(t.id.startsWith(ERRAND) ? "near_errand" : "near"));
	}

	//in a room a bit closer rather than in a corridor farther away
	private static int cell( Level level ){
		int corridor = -1;
		for (int dist = 10; dist >= 2; dist -= 4){
			int cell = QuestNPC.freeCell(level, Dungeon.hero.pos, dist);
			if (cell >= 0 && com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement.inRoom(level, cell)) return cell;
			if (corridor < 0) corridor = cell;
		}
		return corridor;
	}

	//--- progress ---

	//MissionItem.collect
	static void found( final MissionItem item ){
		Task t = active(item.taskId);
		if (t == null) return;
		complete(t, new ItemSprite(t.image));
	}

	//one of the things to do of a task is done: tells about it and moves on
	static void complete( final Task t, final Image icon ){
		final int n = t.count();
		final String text = t.numbered("done", n);
		final String title = Messages.titleCase(t.text("name"));
		t.count(n + 1);
		t.leaveFloor();
		Runnable after = null;
		if (t.done()) after = t.id.startsWith(ERRAND) ? errandDone() : chapterDone();
		final Runnable then = after;
		Game.runOnRenderThread(() -> GameScene.show(new WndTitledMessage(icon, title, text){
			@Override
			public void hide() {
				super.hide();
				if (then != null) then.run();
			}
		}));
		Dungeon.hero.interrupt();
	}

	//what is saved changes at once; only the window waits for the one before it
	private static Runnable chapterDone(){
		int next = state() + 1;
		ForkQuests.set(STATE, next);
		Item.updateQuickslot();
		if (next == CHOOSING) return Missions::offerChoice;
		//the next chapter starts on another floor
		ForkQuests.set("mt_" + chapter().id + "_last", RouteMap.here());
		if (Keepsake.carried() == null) return null;
		return () -> GLog.p(txt("chapter", Keepsake.called()));
	}

	private static Runnable errandDone(){
		ForkQuests.set(errandKey(), ERRAND_DONE);
		Fame.questDone(errandKey());
		ArrayList<Item> rewards = new ArrayList<>();
		rewards.add(Generator.randomUsingDefaults(Generator.Category.POTION));
		rewards.add(Generator.randomUsingDefaults(Generator.Category.SCROLL));
		rewards.add(Generator.randomUsingDefaults(Generator.Category.STONE));
		final String title = txt("parcel"), text = txt("parcel_text", txt(errandKey() + "_giver"));
		//in the pack before any window: closing the game now loses nothing
		RewardParcel.leave(title, text, rewards);
		return () -> GLog.p(txt("parcel_open", txt(errandKey() + "_giver")));
	}

	//--- the end: the dream ---

	private static WndOptions choice;

	static void offerChoice(){
		final String c = id(Dungeon.hero.heroClass);
		Game.runOnRenderThread(() -> {
			if (state() != CHOOSING || choice != null && choice.parent != null) return;
			choice = new WndOptions(new Keepsake().bigIcon(), txt("dream"),
					txt("dream_lead") + "\n\n" + txt(c + "_dream") + "\n\n" + txt("choice", Keepsake.called()),
					txt(c + "_refuse"), txt(c + "_accept")){
				@Override
				protected void onSelect( int index ) {
					choose(index == 1);
				}
				//it has to be answered
				@Override
				public void onBackPressed() {}
			};
			GameScene.show(choice);
		});
	}

	/** A text about a hero's mission, for its scene: title, dream, accept, refuse, accepted or refused. */
	public static String about( HeroClass cls, String what ){
		return txt(id(cls) + "_" + what);
	}

	public static String keepsakeName( HeroClass cls ){
		return Messages.get(Keepsake.class, id(cls) + "_name");
	}

	public static void choose( final boolean accept ){
		if (state() != CHOOSING) return;
		choice = null;
		Hero hero = Dungeon.hero;
		final String c = id(hero.heroClass);
		ForkQuests.set(STATE, accept ? ACCEPTED : REFUSED);
		if (accept){
			Skills.forget(hero, Keepsake.class);
			Item up = new ScrollOfUpgrade().quantity(2);
			up.identify();
			if (!up.collect(hero.belongings.backpack)) Dungeon.level.drop(up, hero.pos);
			Pressure p = hero.buff(Pressure.class);
			if (p != null) p.add(30f);
		} else {
			Fame.questDone(STATE);
		}
		Item.updateQuickslot();
		//who skips the scene still gets its outcome
		StoryScene.MISSION.play(skipped -> {
			if (skipped) GameScene.show(new WndTitledMessage(new Keepsake().bigIcon(), txt(c + "_title"),
					txt(accept ? "accepted_lead" : "refused_lead") + "\n\n" + txt(c + (accept ? "_accepted" : "_refused"))));
		});
	}

	//--- the journal and the route map ---

	public static ArrayList<QuestNote> notes(){
		ArrayList<QuestNote> all = new ArrayList<>();
		if (Dungeon.hero == null) return all;
		HeroClass cls = Dungeon.hero.heroClass;
		String c = id(cls);
		int s = state();
		if (s > 0){
			QuestNote n = new QuestNote(STATE, QuestNote.Kind.PERSONAL, txt(c + "_title")){
				@Override
				public Image icon() {
					return new Keepsake().bigIcon();
				}
			};
			n.about(txt(c + "_about")).began(ForkQuests.noted(BEGAN));
			Task[] chapters = MissionTable.chapters(cls);
			for (int i = 0; i < CHAPTERS; i++) n.step(i + 1 > s ? "???" : step(chapters[i]));
			n.now(Math.min(s, CHAPTERS) - 1);
			if (s > CHOOSING) n.state(QuestNote.State.DONE).about(n.about + "\n\n" + txt(c + (s == ACCEPTED ? "_accepted" : "_refused")));
			else if (s == CHOOSING) n.state(QuestNote.State.READY).hint(txt("dream"));
			else {
				where(n, chapters[s - 1]);
				//questions are answered with what was found on the way, so it can be read again
				if (chapters[s - 1].kind == Task.Kind.RIDDLE || chapters[s - 1].kind == Task.Kind.FIND) n.about(n.about + clues(chapters, s));
			}
			all.add(n);
		}
		int e = ForkQuests.noted(errandKey());
		final Task t = MissionTable.errand(cls);
		if (e > 0 && t != null){
			QuestNote n = new QuestNote(errandKey(), QuestNote.Kind.QUEST, txt(t.id + "_title")){
				@Override
				public Image icon() {
					return t.image >= 0 ? new ItemSprite(t.image) : new Image(t.sprite());
				}
			};
			n.about(txt(t.id + "_about")).giver(txt(t.id + "_giver")).step(step(t)).began(RouteMap.code(1, 0));
			if (e >= ERRAND_DONE) n.state(QuestNote.State.DONE);
			else where(n, t);
			all.add(n);
		}
		return all;
	}

	//everything read in the chapters so far
	private static String clues( Task[] chapters, int s ){
		StringBuilder all = new StringBuilder();
		for (int i = 0; i < s; i++){
			for (int j = 0; j < chapters[i].count(); j++) all.append("\n\n").append(chapters[i].numbered("done", j));
		}
		return all.toString();
	}

	private static String step( Task t ){
		String s = t.text("step");
		return t.times > 1 ? s + " (" + Math.min(t.count(), t.times) + "/" + t.times + ")" : s;
	}

	private static void where( QuestNote n, Task t ){
		if (t.floor() != 0){
			n.at(t.floor());
			return;
		}
		int next = Math.max(t.from(), ForkRegions.deepestShown() + 1);
		n.hint(goingBack() ? txt("where_back") : next == t.from() ? txt("where_from", next) : txt("where_next"));
	}
}
