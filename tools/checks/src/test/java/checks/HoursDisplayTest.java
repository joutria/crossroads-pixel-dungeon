package checks;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkUi;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Hours;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.TimeSkills;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * The Time Shifter's hours (Dec 2026): on phones the buff icons are small and SPD draws no number on them, so the
 * blue clock only greyed out as the hours ran down. Now its number stands beside it, and the Slow Time hourglass in
 * the quickslots shows the hours too, as the sand pouch shows the sand.
 */
public class HoursDisplayTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
		//the font the numbers are written in, as PixelScene makes it
		PixelScene.defaultZoom = 5;
		PixelScene.pixelFont = BitmapText.Font.colorMarked(TextureCache.get(Assets.Fonts.PIXELFONT), 0x00000000, BitmapText.Font.LATIN_FULL);
		PixelScene.pixelFont.baseLine = 6;
		PixelScene.pixelFont.tracking = -1;
	}

	private void newRun( HeroClass cls ) throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
		Messages.setup(Languages.ENGLISH);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = cls;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = 1000;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(1000);
		Dungeon.init();
		Dungeon.depth = 1;
		Dungeon.branch = 0;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
	}

	@Before
	public void timeShifter() throws Exception {
		newRun(HeroClass.TIME_SHIFTER);
	}

	private static TimeSkills.SlowTime slowTime(){
		for (int i = 0; i < com.shatteredpixel.shatteredpixeldungeon.QuickSlot.SIZE; i++){
			if (Dungeon.quickslot.getItem(i) instanceof TimeSkills.SlowTime) return (TimeSkills.SlowTime) Dungeon.quickslot.getItem(i);
		}
		Assert.fail("the Time Shifter starts with Slow Time in a quickslot");
		return null;
	}

	@Test
	public void theClockAndTheHourglassSayTheHours(){
		Hours h = Hours.of(Dungeon.hero);
		Assert.assertEquals("12", ForkUi.smallIconText(h));
		Assert.assertEquals("12", slowTime().status());
		Assert.assertTrue(h.spendHours(9));
		Assert.assertEquals("3", ForkUi.smallIconText(h));
		Assert.assertEquals("3", slowTime().status());
		h.gain(2);
		Assert.assertEquals("5", ForkUi.smallIconText(h));
		Assert.assertEquals("5", slowTime().status());
	}

	@Test
	public void otherIconsKeepNoNumber(){
		Assert.assertEquals("", ForkUi.smallIconText(Dungeon.hero.buff(Hunger.class)));
		Assert.assertEquals("", ForkUi.smallIconText(Buff.affect(Dungeon.hero, Bless.class, 10f)));
	}

	@Test
	public void aRestingHourglassCountsItsRestInstead() throws Exception {
		Field rest = Skill.class.getDeclaredField("rest");
		rest.setAccessible(true);
		rest.setInt(slowTime(), 7);
		Assert.assertEquals("7", slowTime().status());
	}

	@Test
	public void otherHeroesHaveNoHours() throws Exception {
		newRun(HeroClass.WARRIOR);
		Assert.assertNull(Dungeon.hero.buff(Hours.class));
		Assert.assertNull(new TimeSkills.SlowTime().status());
		Assert.assertNull("asking must not give him the buff", Dungeon.hero.buff(Hours.class));
	}

	@SuppressWarnings("unchecked")
	private static Map<Buff, Component> buttons( BuffIndicator bar ) throws Exception {
		Field f = BuffIndicator.class.getDeclaredField("buffButtons");
		f.setAccessible(true);
		return (Map<Buff, Component>) f.get(bar);
	}

	private static Object field( Object o, String name ) throws Exception {
		Class<?> c = o.getClass();
		while (c != null){
			try { Field f = c.getDeclaredField(name); f.setAccessible(true); return f.get(o); }
			catch (NoSuchFieldException e){ c = c.getSuperclass(); }
		}
		throw new NoSuchFieldException(name);
	}

	@Test
	public void onPhonesTheNumberStandsBesideTheClock() throws Exception {
		Hours h = Hours.of(Dungeon.hero);
		h.spendHours(5);
		Buff bless = Buff.affect(Dungeon.hero, Bless.class, 10f);
		BuffIndicator bar = new BuffIndicator(Dungeon.hero, false);
		bar.setRect(0, 0, 100, 20);

		Map<Buff, Component> b = buttons(bar);
		Component clock = b.get(h), next = b.get(bless);
		Assert.assertNotNull(clock);
		Assert.assertNotNull(next);
		BitmapText text = (BitmapText) field(clock, "text");
		Image icon = (Image) field(clock, "icon");
		Assert.assertTrue("the hours are shown on the small clock", text.visible);
		Assert.assertEquals("7", text.text());
		Assert.assertTrue("beside the clock, not over it", text.x >= icon.x + icon.width());
		Assert.assertTrue("the next icon leaves room for it", next.left() >= text.x + text.width());
		Assert.assertTrue("as tall as the clock at most", text.height() <= icon.height());
		Assert.assertFalse("the bless icon has no number", ((BitmapText) field(next, "text")).visible);
		bar.destroy();
	}

	@Test
	public void bigIconsKeepTheirOwnNumber() throws Exception {
		Hours h = Hours.of(Dungeon.hero);
		BuffIndicator bar = new BuffIndicator(Dungeon.hero, true);
		bar.setRect(0, 0, 200, 40);
		Component clock = buttons(bar).get(h);
		BitmapText text = (BitmapText) field(clock, "text");
		Image icon = (Image) field(clock, "icon");
		Assert.assertTrue(text.visible);
		Assert.assertEquals("12", text.text());
		Assert.assertTrue("on the big clock's corner, as before", text.x < icon.x + icon.width());
		bar.destroy();
	}
}
