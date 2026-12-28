package checks;

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Season;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.NewRun;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.RushButton;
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
		HeroSelectScene screen = heroScreen();
		RushButton button = null;
		for (Gizmo g : everything(screen)) if (g instanceof RushButton) button = (RushButton) g;
		Assert.assertNotNull("the hero screen has the boss rush button", button);
		tap(button);
		RedButton go = null;
		for (Gizmo g : everything(screen)){
			if (g instanceof RedButton && ((RedButton) g).text().equals(Messages.get(Rush.class, "rush"))) go = (RedButton) g;
		}
		Assert.assertNotNull("the boss rush window", go);
		tap(go);
		Assert.assertTrue(Rush.picked);
		Assert.assertEquals("tapping the boss rush starts the run", InterlevelScene.class, requested());
		Rush.picked = false;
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
