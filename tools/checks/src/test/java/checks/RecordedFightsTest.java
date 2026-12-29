package checks;

import org.junit.Test;

/**
 * The fights of FightTest end as they did when they were recorded: who is left, where and with how much health, after
 * the same seed (see ConsistencyTest). Always in this order and in one test, because each fight leaves something behind
 * (known items, badges) that the next one starts with.
 */
public class RecordedFightsTest extends Check {

	@Test
	public void fightsEndTheSame() throws Exception {
		if (!System.getProperty("checks.runs", "").isEmpty() || !System.getProperty("checks.seed", "").isEmpty()) return; //other fights
		FightTest.start();
		FightTest fights = new FightTest();
		FightTest.played.clear();
		fights.everyEnemyFights();
		fights.everyHeroFightsWithTheirSpecialAttack();
		fights.crowdsFight();
		Recorded.same("fights", FightTest.played, false);
	}
}
