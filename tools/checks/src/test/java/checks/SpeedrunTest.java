package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.speedrun.Speedrun;
import com.shatteredpixel.shatteredpixeldungeon.fork.speedrun.WndSpeedrunTimes;
import com.watabou.utils.Bundle;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;

/**
 * Jose, Dec 29 2026: "The speed run timer as an optional feature you can enable from settings. It starts off and has a
 * separate leaderboard where points doesn't matter but time does."
 */
public class SpeedrunTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	@Before
	public void clean(){
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
		Speedrun.clearBoard();
	}

	@After
	public void off(){
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, false);
		Speedrun.clearBoard();
		Speedrun.reset();
	}

	@Test
	public void startsOff() throws Exception {
		Assert.assertFalse("the timer must start off", ForkSettings.Feature.SPEEDRUN_TIMER.defaultOn);
		Arena.floor(HeroClass.WARRIOR, 1, 50);
		Assert.assertFalse(Speedrun.timed());
		Speedrun.frame(0.1f);
		Assert.assertEquals(0f, Speedrun.seconds(), 0.0001f);
	}

	@Test
	public void countsRealTimeButNotTheBackground() throws Exception {
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, true);
		Arena.floor(HeroClass.WARRIOR, 1, 51);
		Assert.assertTrue(Speedrun.timed());
		for (int i = 0; i < 10; i++) Speedrun.frame(0.1f);
		Assert.assertEquals(1f, Speedrun.seconds(), 0.001f);
		//coming back from the background is one long frame: it isn't play
		Speedrun.frame(30f);
		Assert.assertEquals(1f, Speedrun.seconds(), 0.001f);
	}

	@Test
	public void switchingItOnHalfwayDoesntTimeTheRun() throws Exception {
		Arena.floor(HeroClass.WARRIOR, 1, 52);
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, true);
		Assert.assertFalse("a run started without it got timed", Speedrun.timed());
	}

	@Test
	public void theTimeIsSavedWithTheRun() throws Exception {
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, true);
		Arena.floor(HeroClass.WARRIOR, 1, 53);
		for (int i = 0; i < 25; i++) Speedrun.frame(0.2f);
		Bundle quests = new Bundle();
		ForkHooks.storeQuests(quests);
		ForkHooks.resetQuests();
		Assert.assertEquals(0f, Speedrun.seconds(), 0.0001f);
		ForkHooks.restoreQuests(quests);
		Assert.assertTrue(Speedrun.timed());
		Assert.assertEquals(5f, Speedrun.seconds(), 0.001f);
		//a run saved before the timer existed isn't timed
		ForkHooks.resetQuests();
		ForkHooks.restoreQuests(new Bundle());
		Assert.assertFalse(Speedrun.timed());
	}

	@Test
	public void winsGoOnTheirOwnBoardFastestFirst() throws Exception {
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, true);
		float[] times = {300f, 120f, 600f};
		for (float t : times){
			Arena.open(HeroClass.WARRIOR, 1, 54);
			for (int i = 0; i < Math.round(t / 0.5f); i++) Speedrun.frame(0.5f);
			Speedrun.runFinished(true);
			//the clock stops at the end
			Speedrun.frame(0.5f);
			Assert.assertEquals(t, Speedrun.seconds(), 0.01f);
		}
		ArrayList<Speedrun.Entry> board = Speedrun.board();
		Assert.assertEquals(3, board.size());
		Assert.assertEquals(120f, board.get(0).seconds, 0.01f);
		Assert.assertEquals(300f, board.get(1).seconds, 0.01f);
		Assert.assertEquals(600f, board.get(2).seconds, 0.01f);
		Assert.assertEquals("WARRIOR", board.get(0).hero);
	}

	@Test
	public void lossesAndUntimedRunsStayOff() throws Exception {
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, true);
		Arena.open(HeroClass.WARRIOR, 1, 55);
		Speedrun.frame(0.4f);
		Speedrun.runFinished(false);
		Assert.assertTrue("a loss went on the board", Speedrun.board().isEmpty());
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, false);
		Arena.open(HeroClass.WARRIOR, 1, 56);
		Speedrun.runFinished(true);
		Assert.assertTrue("an untimed win went on the board", Speedrun.board().isEmpty());
	}

	@Test
	public void theBoardKeepsTheFastestTwenty() throws Exception {
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, true);
		for (int i = 0; i < Speedrun.BOARD_SIZE + 5; i++){
			Arena.open(HeroClass.WARRIOR, 1, 57);
			for (int f = 0; f < 100 - i; f++) Speedrun.frame(0.5f);
			Speedrun.runFinished(true);
		}
		ArrayList<Speedrun.Entry> board = Speedrun.board();
		Assert.assertEquals(Speedrun.BOARD_SIZE, board.size());
		for (int i = 1; i < board.size(); i++) Assert.assertTrue(board.get(i - 1).seconds <= board.get(i).seconds);
		Assert.assertEquals((100 - (Speedrun.BOARD_SIZE + 4)) * 0.5f, board.get(0).seconds, 0.01f);
	}

	@Test
	public void clockReadsLikeAClock(){
		Assert.assertEquals("0:05", Speedrun.clock(5.9f));
		Assert.assertEquals("12:03", Speedrun.clock(723f));
		Assert.assertEquals("1:02:03", Speedrun.clock(3723f));
	}

	@Test
	public void theBoardWindowOpens() throws Exception {
		Arena.open(HeroClass.WARRIOR, 1, 58);
		new WndSpeedrunTimes();
		ForkSettings.set(ForkSettings.Feature.SPEEDRUN_TIMER, true);
		Arena.open(HeroClass.WARRIOR, 1, 58);
		Speedrun.frame(0.3f);
		Speedrun.runFinished(true);
		new WndSpeedrunTimes();
	}
}
