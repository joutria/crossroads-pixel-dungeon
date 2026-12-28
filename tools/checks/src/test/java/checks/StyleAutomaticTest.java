package checks;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.CombatStyle;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.WndCombatStyle;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.watabou.utils.Bundle;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * "Ready it when recharged" (Jose, Dec 28 2026: "Timeshifter ability doesn't auto activate"). The first tap on a new class's
 * style opens its explanation. Ticking the box there readied the style at once, but the button under it still said
 * "Ready it" and put it away again; a style that is never used never recharges, so it never readied itself again.
 */
public class StyleAutomaticTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
		ForkSettings.set(ForkSettings.Feature.COMBAT_STYLES, true);
	}

	private Hero hero;

	@Before
	public void timeShifter() throws Exception {
		Arena.open(HeroClass.TIME_SHIFTER, 3, 7);
		hero = Arena.hero;
		Assert.assertEquals(CombatStyle.Style.SECOND, CombatStyle.style(hero));
	}

	@Test
	public void tickingTheBoxThenTheButtonLeavesItReady() throws Exception {
		WndCombatStyle wnd = new WndCombatStyle();
		RedButton use = find(wnd, RedButton.class);
		Assert.assertEquals("Ready it", use.text());
		click(find(wnd, CheckBox.class));
		Assert.assertTrue("ticking the box readies it", CombatStyle.armed(hero));
		Assert.assertEquals("the button says what it will do now", "Put it away", use.text());

		//and after each use it readies itself again
		Assert.assertTrue(uses(60) >= 4);
	}

	@Test
	public void itReadiesItselfAfterEveryRecharge() throws Exception {
		CombatStyle.automatic(hero, true);
		Assert.assertTrue(CombatStyle.armed(hero));
		Assert.assertTrue(uses(60) >= 4);
	}

	@Test
	public void aRunSavedPutAwayReadiesItselfAgain() throws Exception {
		//what such a run holds: the box ticked, nothing to recharge, not ready
		Bundle b = new Bundle();
		b.put("automatic", true);
		b.put("armed", false);
		b.put("cooldown", 0);
		CombatStyle.automatic(hero, true);
		hero.buff(CombatStyle.class).restoreFromBundle(b);
		Assert.assertFalse(CombatStyle.armed(hero));
		hero.rest(false);
		Arena.untilHero(null);
		Assert.assertTrue("ready again within a turn", CombatStyle.armed(hero));
	}

	@Test
	public void putAwayByHandItStaysAwayUntilReadiedByHand() throws Exception {
		CombatStyle.automatic(hero, true);
		CombatStyle.toggle(hero);
		Assert.assertFalse(CombatStyle.armed(hero));
		for (int i = 0; i < 5; i++){
			hero.rest(false);
			Arena.untilHero(null);
		}
		Assert.assertFalse("the player put it away", CombatStyle.armed(hero));
		//saved and loaded, it is still put away
		Bundle b = new Bundle();
		hero.buff(CombatStyle.class).storeInBundle(b);
		hero.buff(CombatStyle.class).restoreFromBundle(b);
		hero.rest(false);
		Arena.untilHero(null);
		Assert.assertFalse(CombatStyle.armed(hero));

		CombatStyle.toggle(hero);
		Assert.assertTrue(CombatStyle.armed(hero));
		Assert.assertTrue("readied by hand, the box works again", uses(60) >= 4);
	}

	//times the style was used in so many turns of fighting a rat that never dies
	private int uses( int turns ) throws Exception {
		int uses = 0, before = CombatStyle.cooldown(hero);
		Mob rat = null;
		for (int turn = 0; turn < turns; turn++){
			hero.HP = hero.HT;
			Assert.assertTrue(Arena.untilHero(null));
			if (rat == null || !rat.isAlive()){
				rat = Arena.hunting(new Rat(), Arena.at(1, 0));
				rat.HT = rat.HP = 100_000;
				rat.defenseSkill = 0;
			}
			int now = CombatStyle.cooldown(hero);
			if (now > before) uses++;
			before = now;
			if (now == 0) Assert.assertTrue("recharged but not ready, turn " + turn, CombatStyle.armed(hero));
			if (hero.handle(rat.pos)) hero.next();
			else hero.rest(false);
		}
		return uses;
	}

	//the first one of exactly this class, anywhere in the window (a check box is a red button too)
	private static <T> T find( Group g, Class<T> cls ) throws Exception {
		T found = search(g, cls);
		Assert.assertNotNull("no " + cls.getSimpleName() + " in the window", found);
		return found;
	}

	@SuppressWarnings("unchecked")
	private static <T> T search( Group g, Class<T> cls ) throws Exception {
		for (Gizmo m : new ArrayList<>((ArrayList<Gizmo>) Arena.field(Group.class, "members").get(g))){
			if (m != null && cls.isAssignableFrom(m.getClass()) && (m.getClass() == cls || m.getClass().getSuperclass() == cls)) return cls.cast(m);
			if (m instanceof Group){
				T in = search((Group) m, cls);
				if (in != null) return in;
			}
		}
		return null;
	}

	private static void click( Button b ) throws Exception {
		Method m = Button.class.getDeclaredMethod("onClick");
		m.setAccessible(true);
		m.invoke(b);
	}
}
