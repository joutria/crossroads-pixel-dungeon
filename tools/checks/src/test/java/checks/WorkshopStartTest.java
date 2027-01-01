package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Season;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.NewRun;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.RushButton;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.WndLanternNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WndWorkshop;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Scene;
import com.watabou.utils.GameSettings;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;

/**
 * Dec 28 2026: "Tapping on Go to the workshop does nothing". The window's choices only marked the next run and closed,
 * so nothing seemed to happen. These checks tap the window's real buttons, the way a finger does.
 */
public class WorkshopStartTest extends Check {

	private GregorianCalendar before;

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	//the hero screen, made as the game makes it, with its workshop button
	private static HeroSelectScene heroScreen() throws Exception {
		HeroSelectScene screen = new HeroSelectScene();
		Field scene = Game.class.getDeclaredField("scene");
		scene.setAccessible(true);
		scene.set(Game.instance, screen);
		screen.create();
		return screen;
	}

	//taps the workshop button of the hero screen and returns the window it opens
	private static WndWorkshop openWindow() throws Exception {
		HeroSelectScene screen = heroScreen();
		WndWorkshop.Button button = null;
		for (Gizmo g : everything(screen)) if (g instanceof WndWorkshop.Button) button = (WndWorkshop.Button) g;
		Assert.assertNotNull("the hero screen has the workshop button", button);
		tap(button);
		WndWorkshop wnd = null;
		for (Gizmo g : everything(screen)) if (g instanceof WndWorkshop) wnd = (WndWorkshop) g;
		Assert.assertNotNull("the workshop button opens its window", wnd);
		return wnd;
	}

	@SuppressWarnings("unchecked")
	private static List<Gizmo> everything( Group g ) throws Exception {
		List<Gizmo> found = new ArrayList<>();
		for (Gizmo m : new ArrayList<>((ArrayList<Gizmo>) Arena.field(Group.class, "members").get(g))){
			if (m == null) continue;
			found.add(m);
			if (m instanceof Group) found.addAll(everything((Group) m));
		}
		return found;
	}

	@Before
	public void ready() throws Exception {
		before = Season.today;
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
		Season.today = new GregorianCalendar(2026, 11, 28, 12, 0); //open to everybody
		Workshop.picked = Workshop.NOT;
		Rush.picked = false;
		GamesInProgress.curSlot = 1;
		requested(Scene.class);
	}

	@After
	public void forget(){
		Workshop.picked = Workshop.NOT;
		LanternNight.picked = LanternNight.NOT;
		GamesInProgress.selectedClass = null;
		if (before != null) Season.today = before;
	}

	@Test
	public void goStartsTheExpedition() throws Exception {
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		tap(option(openWindow(), "go"));
		Assert.assertEquals("the run is the workshop's", Workshop.EXPEDITION, Workshop.picked);
		Assert.assertEquals("tapping Go starts the run", InterlevelScene.class, requested());
	}

	@Test
	public void withNoHeroItSaysWhatToDo() throws Exception {
		GamesInProgress.selectedClass = null;
		Locks.lastShown = null;
		tap(option(openWindow(), "go"));
		Assert.assertEquals("nothing starts without a hero", Scene.class, requested());
		Assert.assertEquals(Messages.get(NewRun.class, "pick_hero"), Locks.lastShown);
		Assert.assertEquals("the choice is kept for the Start button", Workshop.EXPEDITION, Workshop.picked);
	}

	@Test
	public void playTheDungeonStartsNothing() throws Exception {
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		tap(option(openWindow(), "normal"));
		Assert.assertEquals(Workshop.NOT, Workshop.picked);
		Assert.assertEquals(Scene.class, requested());
	}

	@Test
	public void bossRushStartsToo() throws Exception {
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		tap(rushOption("rush"));
		Assert.assertTrue(Rush.picked);
		Assert.assertEquals("tapping the boss rush starts the run", InterlevelScene.class, requested());
		Rush.picked = false;
	}

	//Dec 28 2026: workshop with no hero yet, then a hero and the boss rush: the workshop started. The last choice counts,
	//in every order, and "play the dungeon" in either window takes back what was chosen in the other
	@Test
	public void theLastChoiceCounts() throws Exception {
		String[] choices = { "go", "go_night", "rush", "workshop: normal", "rush: normal",
				"lantern: go", "lantern: go_night", "lantern: normal" };
		int wins = GameSettings.getInt("workshop_wins", 0), lanternWins = GameSettings.getInt("lantern_wins", 0);
		GameSettings.put("lantern_wins", 1); //opens Nian Night
		GameSettings.put("workshop_wins", 1); //opens Krampus Night
		try {
			for (String first : choices) for (String last : choices){
				String order = first + ", then " + last;
				Workshop.picked = Workshop.NOT;
				Rush.picked = false;
				LanternNight.picked = LanternNight.NOT;
				GamesInProgress.selectedClass = null; //the first choice waits for a hero
				choose(first);
				GamesInProgress.selectedClass = HeroClass.WARRIOR;
				choose(last);

				Assert.assertEquals(order + ": boss rush", last.equals("rush"), Rush.picked);
				Assert.assertEquals(order + ": workshop", last.equals("go") ? Workshop.EXPEDITION
						: last.equals("go_night") ? Workshop.KRAMPUS_NIGHT : Workshop.NOT, Workshop.picked);
				Assert.assertEquals(order + ": Lantern Night", last.equals("lantern: go") ? LanternNight.EXPEDITION
						: last.equals("lantern: go_night") ? LanternNight.NIAN_NIGHT : LanternNight.NOT, LanternNight.picked);

				//and that is the run that is made
				Dungeon.hero = null;
				Dungeon.level = null;
				Dungeon.daily = false;
				Dungeon.init();
				Assert.assertEquals(order + ": in the boss rush", last.equals("rush"), Rush.in());
				Assert.assertEquals(order + ": in the workshop", last.equals("go") || last.equals("go_night"), Workshop.in());
				Assert.assertEquals(order + ": Krampus Night", last.equals("go_night"), Workshop.night());
				Assert.assertEquals(order + ": on Lantern Night", last.startsWith("lantern: go"), LanternNight.in());
				Assert.assertEquals(order + ": Nian Night", last.equals("lantern: go_night"), LanternNight.night());
			}
		} finally {
			GameSettings.put("workshop_wins", wins);
			GameSettings.put("lantern_wins", lanternWins);
			Rush.picked = false;
			LanternNight.picked = LanternNight.NOT;
			Dungeon.hero = null;
		}
	}

	private static void choose( String choice ) throws Exception {
		if (choice.startsWith("rush")) tap(rushOption(choice.equals("rush") ? "rush" : "normal"));
		else if (choice.startsWith("lantern")) tap(lanternOption(openLantern(), choice.substring("lantern: ".length())));
		else tap(option(openWindow(), choice.startsWith("workshop") ? "normal" : choice));
	}

	//----

	//opens the boss rush's window from the hero screen and finds one of its options
	private static RedButton rushOption( String key ) throws Exception {
		HeroSelectScene screen = heroScreen();
		RushButton button = null;
		for (Gizmo g : everything(screen)) if (g instanceof RushButton) button = (RushButton) g;
		Assert.assertNotNull("the hero screen has the boss rush button", button);
		tap(button);
		for (Gizmo g : everything(screen)){
			if (g instanceof RedButton && ((RedButton) g).text().equals(Messages.get(Rush.class, key))) return (RedButton) g;
		}
		Assert.fail("the boss rush window has no option " + key);
		return null;
	}

	//Lantern Night's window on the hero screen works the same way (open to everybody during the festival)
	private static WndLanternNight openLantern() throws Exception {
		Season.today = new GregorianCalendar(2027, 1, 7, 12, 0);
		HeroSelectScene screen = heroScreen();
		WndLanternNight.Button button = null;
		for (Gizmo g : everything(screen)) if (g instanceof WndLanternNight.Button) button = (WndLanternNight.Button) g;
		Assert.assertNotNull("the hero screen has the Lantern Night button", button);
		tap(button);
		WndLanternNight wnd = null;
		for (Gizmo g : everything(screen)) if (g instanceof WndLanternNight) wnd = (WndLanternNight) g;
		Assert.assertNotNull("the Lantern Night button opens its window", wnd);
		return wnd;
	}

	private static RedButton lanternOption( Group wnd, String key ) throws Exception {
		String label = Messages.get(LanternNight.class, key);
		for (RedButton b : all(wnd)) if (b.text().equals(label)) return b;
		Assert.fail("no button \"" + label + "\"");
		return null;
	}

	@Test
	public void lanternNightGoStartsTheRun() throws Exception {
		GamesInProgress.selectedClass = HeroClass.MAGE;
		tap(lanternOption(openLantern(), "go"));
		Assert.assertEquals("the run is Lantern Night's", LanternNight.EXPEDITION, LanternNight.picked);
		Assert.assertEquals("tapping Go starts the run", InterlevelScene.class, requested());
	}

	@Test
	public void lanternNightWithNoHeroSaysWhatToDo() throws Exception {
		GamesInProgress.selectedClass = null;
		Locks.lastShown = null;
		tap(lanternOption(openLantern(), "go"));
		Assert.assertEquals("nothing starts without a hero", Scene.class, requested());
		Assert.assertEquals(Messages.get(NewRun.class, "pick_hero"), Locks.lastShown);
		Assert.assertEquals("the choice is kept for the Start button", LanternNight.EXPEDITION, LanternNight.picked);
	}

	@Test
	public void nianNightShutSaysWhy() throws Exception {
		GamesInProgress.selectedClass = HeroClass.MAGE;
		Locks.lastShown = null;
		int wins = GameSettings.getInt("lantern_wins", 0);
		GameSettings.put("lantern_wins", 0); //Nian not yet driven off (another check may have)
		try {
			tap(lanternOption(openLantern(), "night_shut"));
			Assert.assertEquals(Messages.get(LanternNight.class, "night_locked"), Locks.lastShown);
			Assert.assertEquals("a locked option starts nothing", Scene.class, requested());
			Assert.assertEquals(LanternNight.NOT, LanternNight.picked);
		} finally {
			GameSettings.put("lantern_wins", wins);
		}
	}

	//----

	private static RedButton option( Group wnd, String key ) throws Exception {
		String label = Messages.get(Workshop.class, key);
		for (RedButton b : all(wnd)) if (b.text().equals(label)) return b;
		Assert.fail("no button \"" + label + "\"");
		return null;
	}

	@SuppressWarnings("unchecked")
	private static List<RedButton> all( Group g ) throws Exception {
		List<RedButton> found = new ArrayList<>();
		for (Gizmo m : new ArrayList<>((ArrayList<Gizmo>) Arena.field(Group.class, "members").get(g))){
			if (m instanceof RedButton) found.add((RedButton) m);
			else if (m instanceof Group) found.addAll(all((Group) m));
		}
		return found;
	}

	//a finger's tap: the button's own touch area, as the game gets it
	private static void tap( Button b ) throws Exception {
		Assert.assertTrue("the button can be tapped", b.active);
		Field ready = Button.class.getDeclaredField("clickReady");
		ready.setAccessible(true);
		ready.set(b, true);
		PointerArea area = (PointerArea) Arena.field(Button.class, "hotArea").get(b);
		Method click = PointerArea.class.getDeclaredMethod("onClick", PointerEvent.class);
		click.setAccessible(true);
		click.invoke(area, new PointerEvent(0, 0, 0, PointerEvent.Type.UP, PointerEvent.LEFT));
	}

	private static Field sceneClass() throws Exception {
		Field f = Game.class.getDeclaredField("sceneClass");
		f.setAccessible(true);
		return f;
	}

	private static Class<?> requested() throws Exception {
		return (Class<?>) sceneClass().get(null);
	}

	private static void requested( Class<?> c ) throws Exception {
		sceneClass().set(null, c);
	}
}
