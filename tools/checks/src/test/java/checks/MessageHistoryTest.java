package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.journal.MessageHistory;
import com.shatteredpixel.shatteredpixeldungeon.fork.journal.WndMessageHistory;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

/**
 * The message history (Dec 2026): a player won an ability and never knew, because the message that said so had
 * scrolled off the screen. Every message of the run is kept, in its colour and with its floor, through saving,
 * closing the game and continuing; a new run starts empty; saves from before the history load and start one.
 */
public class MessageHistoryTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void newRun() throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
		Messages.setup(Languages.ENGLISH);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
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

	@Test
	public void everyMessageIsKeptInItsColourAndFloor() throws Exception {
		int start = MessageHistory.size();
		int floor1 = ForkRegions.displayDepth();
		GLog.i("plain %s", "one");
		GLog.p("you learned the Megamango cannon");
		GLog.n("it hurts");
		GLog.w("careful");
		GLog.h("a highlight");
		GLog.newLine(); //only spaces lines on screen

		Dungeon.depth = 2;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
		int floor2 = ForkRegions.displayDepth();
		Assert.assertNotEquals(floor1, floor2);
		GLog.i("on the next floor");

		List<MessageHistory.Entry> all = MessageHistory.range(0, MessageHistory.size());
		List<MessageHistory.Entry> mine = all.subList(start, start + 5);
		String[] texts = { "plain one", "you learned the Megamango cannon", "it hurts", "careful", "a highlight" };
		int[] colors = { CharSprite.DEFAULT, CharSprite.POSITIVE, CharSprite.NEGATIVE, CharSprite.WARNING, CharSprite.NEUTRAL };
		for (int i = 0; i < 5; i++){
			Assert.assertEquals(texts[i], mine.get(i).text);
			Assert.assertEquals("colour of " + texts[i], colors[i], mine.get(i).color);
			Assert.assertEquals(floor1, mine.get(i).floor);
		}
		MessageHistory.Entry last = all.get(all.size() - 1);
		Assert.assertEquals("on the next floor", last.text);
		Assert.assertEquals(floor2, last.floor);
	}

	@Test
	public void repeatsAreCountedNotListed(){
		int before = MessageHistory.size();
		for (int i = 0; i < 4; i++) GLog.w("You hear something.");
		GLog.i("You hear something.");
		Assert.assertEquals(before + 2, MessageHistory.size());
		List<MessageHistory.Entry> all = MessageHistory.range(0, MessageHistory.size());
		MessageHistory.Entry four = all.get(all.size() - 2);
		Assert.assertEquals(4, four.times);
		Assert.assertEquals("You hear something. (x4)", WndMessageHistory.line(four));
		Assert.assertEquals("You hear something.", WndMessageHistory.line(all.get(all.size() - 1)));
	}

	@Test
	public void theHistoryOutlivesSavingAndClosingTheGame() throws Exception {
		for (int i = 0; i < 300; i++) GLog.p("message " + i);
		List<MessageHistory.Entry> before = MessageHistory.range(0, MessageHistory.size());

		Mob.holdAllies(Dungeon.level);
		Dungeon.saveAll();
		//closing the app loses everything in memory; another run played meanwhile must not leak in
		MessageHistory.reset();
		GLog.i("a message of another run");
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);

		List<MessageHistory.Entry> after = MessageHistory.range(0, before.size());
		Assert.assertTrue(MessageHistory.size() >= before.size());
		for (int i = 0; i < before.size(); i++){
			Assert.assertEquals(before.get(i).text, after.get(i).text);
			Assert.assertEquals(before.get(i).color, after.get(i).color);
			Assert.assertEquals(before.get(i).floor, after.get(i).floor);
			Assert.assertEquals(before.get(i).turn, after.get(i).turn);
			Assert.assertEquals(before.get(i).times, after.get(i).times);
		}
		for (MessageHistory.Entry e : MessageHistory.range(0, MessageHistory.size())){
			Assert.assertNotEquals("a message of another run", e.text);
		}
	}

	@Test
	public void aSaveFromBeforeTheHistoryLoadsAndStartsOne() throws Exception {
		GLog.i("written before the update");
		Mob.holdAllies(Dungeon.level);
		Dungeon.saveAll();
		//the same save as an older version writes it: no history in it
		String file = GamesInProgress.gameFile(GamesInProgress.curSlot);
		Bundle game = FileUtils.bundleFromFile(file);
		Assert.assertTrue(game.getBundle("quests").remove("fork_messages"));
		FileUtils.bundleToFile(file, game);

		GLog.i("a message of another run");
		Dungeon.loadGame(GamesInProgress.curSlot);
		Dungeon.switchLevel(Dungeon.loadLevel(GamesInProgress.curSlot), Dungeon.hero.pos);
		for (MessageHistory.Entry e : MessageHistory.range(0, MessageHistory.size())){
			Assert.assertNotEquals("a message of another run", e.text);
			Assert.assertNotEquals("written before the update", e.text);
		}
		GLog.p("after the update");
		List<MessageHistory.Entry> all = MessageHistory.range(0, MessageHistory.size());
		Assert.assertEquals("after the update", all.get(all.size() - 1).text);
	}

	@Test
	public void aNewRunStartsEmpty() throws Exception {
		GLog.i("an old run's message");
		newRun();
		for (MessageHistory.Entry e : MessageHistory.range(0, MessageHistory.size())){
			Assert.assertNotEquals("an old run's message", e.text);
		}
	}

	@Test
	public void aLongRunKeepsItsNewestMessages(){
		for (int i = 0; i < MessageHistory.MAX + 500; i++) GLog.i("line " + i);
		Assert.assertEquals(MessageHistory.MAX, MessageHistory.size());
		List<MessageHistory.Entry> all = MessageHistory.range(0, MessageHistory.size());
		Assert.assertEquals("line " + (MessageHistory.MAX + 499), all.get(all.size() - 1).text);
		Assert.assertEquals("line 500", all.get(0).text);
	}

	@Test
	public void thePagesCoverEveryMessageOnce(){
		for (int total : new int[]{ 1, 59, 60, 61, 250, MessageHistory.MAX }){
			int pages = WndMessageHistory.pages(total);
			boolean[] seen = new boolean[total];
			for (int p = 0; p < pages; p++){
				int[] b = WndMessageHistory.bounds(total, p);
				Assert.assertTrue(b[1] - b[0] <= WndMessageHistory.PAGE);
				Assert.assertTrue(b[1] > b[0]);
				for (int i = b[0]; i < b[1]; i++){
					Assert.assertFalse("message " + i + " on two pages of " + total, seen[i]);
					seen[i] = true;
				}
			}
			for (int i = 0; i < total; i++) Assert.assertTrue("message " + i + " on no page of " + total, seen[i]);
			Assert.assertEquals(total, WndMessageHistory.bounds(total, 0)[1]); //the first page shown ends with the newest
		}
	}

	@Test
	public void theWindowsTextsReadInBothLanguages(){
		for (Languages lang : new Languages[]{ Languages.ENGLISH, Languages.SPANISH }){
			Messages.setup(lang);
			for (String s : new String[]{ WndMessageHistory.floorLine(34, 1520), WndMessageHistory.floorLine(0, 0),
					Messages.get(WndMessageHistory.class, "range", 1, 60, 250), Messages.get(WndMessageHistory.class, "button") }){
				Assert.assertFalse(lang + ": " + s, s.contains("!!!") || s.contains("%"));
			}
			Assert.assertTrue(lang + " floor line", WndMessageHistory.floorLine(34, 1520).contains("34"));
		}
		Messages.setup(Languages.ENGLISH);
	}
}
