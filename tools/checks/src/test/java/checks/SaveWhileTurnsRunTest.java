package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.watabou.utils.Bundle;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * The screen's thread saves (Main menu, leaving the app) while the turns' thread may still be giving or ending an
 * effect. The play bot met it on Jan 1 2027: saving walked the hero's own list of effects as it changed, and failed.
 */
public class SaveWhileTurnsRunTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void newRun() {
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.hero = null;
		Dungeon.level = null;
		Actor.clear();
	}

	public static class Passing extends Buff {
	}

	/** While it is being saved, another effect of its owner begins or ends, as the turns' thread could do just then. */
	public static class Meddler extends Buff {
		static Runnable meanwhile;

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			if (meanwhile != null) meanwhile.run();
		}
	}

	private static void saveWhile(Hero hero, Runnable change) {
		Meddler.meanwhile = change;
		try {
			Bundle saved = new Bundle();
			hero.storeInBundle(saved);
			boolean found = false;
			for (Object o : saved.getCollection("buffs")) if (o instanceof Meddler) found = true;
			Assert.assertTrue("the effect was not saved", found);
		} finally {
			Meddler.meanwhile = null;
		}
	}

	@Test
	public void anEffectThatBeginsOrEndsDoesNotBreakTheSave() {
		Hero hero = new Hero();
		Talent.initClassTalents(hero);
		Assert.assertTrue(new Meddler().attachTo(hero));
		Passing passing = new Passing();
		Assert.assertTrue(passing.attachTo(hero));

		saveWhile(hero, () -> hero.remove(passing));
		Assert.assertNull("the effect did not end", hero.buff(Passing.class));
		Assert.assertTrue(new Passing().attachTo(hero)); //something after the meddler in the list
		saveWhile(hero, () -> hero.add(new Passing()));
	}
}
