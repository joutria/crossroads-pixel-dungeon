package com.shatteredpixel.shatteredpixeldungeon.fork.story;

import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.RoseEnding;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.Cutscene;
import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.EndingScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.Tale;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Missions;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/**
 * The Amulet calls people down in dreams, promising each one what they lack. It speaks to the hero four
 * times on the way down (each class has a dream of its own), makes its offer when it is picked up, and
 * has two endings: using it grants the wish the way Rodney got his, carrying it to the surface ends the
 * dream and lets the people helped in this run go home.
 */
public class AmuletVoice {

	//the last line heard, 0-4
	private static final String KEY = "amulet_voice";

	//the floor each line is heard from, as shown to the player; without the new regions, SPD's depths
	private static final int[] FLOORS     = {21, 31, 41, 46};
	private static final int[] SPD_FLOORS = {11, 16, 21, 24};

	//people named per page of the surface ending, so the window fits small screens
	private static final int PER_PAGE = 4;

	//GameScene: the hero has just come down to a floor
	public static void arrive(){
		if (Statistics.amuletObtained || Rush.in() || Tutorial.in()) return;
		if (Dungeon.branch != 0 && !ForkRegions.inRegion()) return;
		int stage = stage(ForkRegions.on() ? FLOORS : SPD_FLOORS, ForkRegions.displayDepth() + nearer());
		if (stage <= ForkQuests.get(KEY)) return;
		//a run that was already deep hears only the newest line
		ForkQuests.set(KEY, stage);
		GLog.w(Messages.get(AmuletVoice.class, "speaks" + stage, txt("voice" + stage + "_" + hero())));
		Sample.INSTANCE.play(Assets.Sounds.GHOST, 0.5f, 0.7f);
	}

	//what you look at looks back: each glimpse of the Talisman of Foresight and the Crystal Ball draws the voice nearer.
	//Every two glimpses it speaks one floor sooner, up to five floors
	private static final String PULL = "amulet_pull";
	public static final int MAX_NEARER = 5;

	public static void drawNearer(){
		ForkQuests.add(PULL, 1);
	}

	public static int nearer(){
		return Math.min(MAX_NEARER, ForkQuests.get(PULL) / 2);
	}

	private static int stage( int[] floors, int floor ){
		int stage = 0;
		while (stage < floors.length && floor >= floors[stage]) stage++;
		return stage;
	}

	//AmuletScene: what it says when it is first picked up
	public static String offer(){
		String offer = txt("offer_" + hero());
		if (Missions.state() == Missions.REFUSED)       offer += " " + txt("offer_refused");
		else if (Missions.state() == Missions.ACCEPTED) offer += " " + txt("offer_accepted");
		return Messages.get(AmuletVoice.class, "found", offer);
	}

	//AmuletScene: the wish is granted, then the run ends
	public static void showUsed( PixelScene scene, Callback after ){
		final Tale tale = Tale.finish(false);
		if (EndingScene.plays(tale)){
			Cutscene.play(scene, EndingScene.used(tale), skipped -> after.call());
			return;
		}
		ArrayList<String> pages = new ArrayList<>();
		pages.add(txt("use_lead") + "\n\n" + txt("use_" + hero()));
		show(scene, txt("use_title"), pages, 0, after);
	}

	//SurfaceScene: the dream ends, and those who can go home do
	public static void showSurface( PixelScene scene ){
		final Tale tale = Tale.finish(true);
		if (EndingScene.plays(tale)){
			Cutscene.play(scene, EndingScene.surface(tale), skipped -> {});
			return;
		}
		ArrayList<String> pages = new ArrayList<>();
		pages.add(txt("surface") + "\n\n" + home());
		StringBuilder page = new StringBuilder();
		int onPage = 0;
		for (String who : tale.helped()){
			if (onPage == PER_PAGE){
				pages.add(page.toString());
				page.setLength(0);
				onPage = 0;
			}
			if (onPage++ > 0) page.append("\n\n");
			page.append(txt("back_" + who));
		}
		pages.add(onPage == 0 ? txt("back_nobody") : page.toString());
		//the dried rose left in the dungeon or fused: told after those who came out
		for (String who : tale.left()) if (RoseEnding.is(who)) pages.add(txt("below_" + who));
		show(scene, txt("surface_title"), pages, 0, null);
	}

	//what waits at home, which depends on how far the hero's own mission and errand got
	private static String home(){
		StringBuilder home = new StringBuilder();
		for (String key : homeKeys()) home.append(home.length() == 0 ? "" : "\n\n").append(txt(key));
		return home.toString();
	}

	public static ArrayList<String> homeKeys(){
		ArrayList<String> home = new ArrayList<>();
		home.add("home_" + hero() + (Missions.state() > Missions.CHAPTERS ? "_done" : ""));
		if (Missions.errandDelivered()) home.add("errand_" + hero());
		if (Missions.state() == Missions.ACCEPTED) home.add("home_accepted");
		return home;
	}

	private static void show( PixelScene scene, String title, ArrayList<String> pages, int at, Callback after ){
		scene.add(new WndTitledMessage(new ItemSprite(new Amulet()), at == 0 ? title : txt("back_title"), pages.get(at)){
			private boolean closed = false;

			@Override
			public void hide() {
				super.hide();
				if (closed) return;
				closed = true;
				if (at + 1 < pages.size()) show(scene, title, pages, at + 1, after);
				else if (after != null) after.call();
			}
		});
	}

	//everyone whose errand was done in this run and is still alive, as the ends of the "back_" keys
	public static ArrayList<String> helped(){
		ArrayList<String> who = new ArrayList<>();
		if (finishedAny("ash1", "ash2", "ash3")) who.add("ash");
		if (finishedAny("hunter1", "hunter2", "hunter3", "hunter4", "hunter5")) who.add("hunter");
		for (String quest : new String[]{"chronicler", "tamer", "alchemist", "prisoner"}){
			if (ForkQuests.finished(quest)) who.add(quest);
		}
		if (ForkQuests.get("adventurer") == 3) who.add("adventurer"); //4 = died on the way
		for (String zone : new String[]{"cisterns", "quarantine", "volcanic", "cold", "veil"}){
			if (ForkQuests.finished("zq_" + zone)) who.add(zone);
		}
		if (Rival.befriended()) who.add("rival");
		return who;
	}

	private static boolean finishedAny( String... quests ){
		for (String quest : quests) if (ForkQuests.finished(quest)) return true;
		return false;
	}

	private static String hero(){
		return Dungeon.hero.heroClass.name().toLowerCase(java.util.Locale.ENGLISH);
	}

	public static String txt( String key ){
		return Messages.get(AmuletVoice.class, key);
	}
}
