package checks;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.MissionSpot;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.MissionTable;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Task;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The attack button draws whoever the hero aims at. The characters of a personal mission have no spriteClass, as their look changes
 * with the mission: aiming a weapon ability at one broke the button, and the hero's turn waited for the watchdog (v2.8.1, found by
 * the play bot). The button asks those for their own drawing (tools/fork/redirects.txt).
 */
public class AttackButtonTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Test
	public void theAttackButtonCanShowEveryMissionCharacter(){
		new TargetHealthIndicator(); //the game screen makes both
		new AttackIndicator();
		List<String> broken = new ArrayList<>();
		int shown = 0;
		for (HeroClass cls : HeroClass.values()){
			List<Task> tasks = new ArrayList<>();
			if (MissionTable.chapters(cls) != null) tasks.addAll(Arrays.asList(MissionTable.chapters(cls)));
			if (MissionTable.errand(cls) != null) tasks.add(MissionTable.errand(cls));
			for (Task t : tasks){
				shown++;
				try {
					AttackIndicator.target(new MissionSpot(t.id));
				} catch (RuntimeException e){
					broken.add(t.id + ": " + e);
				}
			}
		}
		Assert.assertTrue("no missions found", shown > 20);
		Assert.assertEquals("Mission characters the attack button can't draw", new ArrayList<String>(), broken);
	}
}
