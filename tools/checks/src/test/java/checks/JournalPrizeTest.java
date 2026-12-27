package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodItems;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.PassiveSkill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Reflection;
import com.watabou.utils.Signal;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/**
 * A quest's journal note says what it gives, and once it is done where that went. A challenge's prize has a name of
 * its own (The copying arm gives the Megamango cannon), and an ability never shows up in the pack, so without this
 * line a player who won it can't tell that they did.
 */
public class JournalPrizeTest extends Check {

	//a quest of each kind that QuestLog.PRIZES names, as its key in the journal
	private static final String[][] SAMPLES = {
			{ "ash", "ash1" }, { "hunter", "hunter1" }, { "prisoner", "prisoner" }, { "adventurer", "adventurer" },
			{ "echo", "echo" }, { "echo_", "echo_5" }, { "chronicler", "chronicler" }, { "oath", "oath0" },
			{ "tamer", "tamer" }, { "dwarf_exile", "dwarf_exile" }, { "zone", "cisterns" }, { "volcanic", "volcanic" },
			{ "zq_cisterns", "zq_cisterns" }, { "zq_quarantine", "zq_quarantine" }, { "zq_volcanic", "zq_volcanic" },
			{ "zq_cold", "zq_cold" }, { "zq_veil", "zq_veil" } };

	//the fork's quests that give nothing to point at: people who sell or trade, and the twin altars, whose swap is the quest
	private static final List<String> NO_PRIZE = Arrays.asList(
			"alchemist", "gambler", "cartographer", "bard", "relic_trader", "rival", "forge", "twins",
			//the zones share the "zone" line
			"cisterns", "quarantine", "cold", "veil");

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	private final ArrayList<String> logged = new ArrayList<>();
	private final Signal.Listener<String> listener = text -> { logged.add(text); return false; };

	@Before
	public void newRun() throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, true);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.MAGE;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = 1200;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(1200);
		Dungeon.init();
		Dungeon.depth = 1;
		Dungeon.branch = 0;
		Level level = Dungeon.newLevel();
		Dungeon.switchLevel(level, level.entrance());
		GLog.update.add(listener);
	}

	@After
	public void stopListening(){
		GLog.update.remove(listener);
	}

	@Test
	public void everyChallengeNamesItsPrize(){
		ForkQuests.set("nods_picked", 1);
		ArrayList<String> faults = new ArrayList<>();
		for (Nods.Nod n : Nods.Nod.values()){
			ForkQuests.set(n.key(), Nods.WAITING);
			ForkQuests.log(n.key(), 1);
			Item item = Reflection.newInstance(n.item);
			String name = Messages.titleCase(item.name());

			String open = note(n.key()).prize;
			check(faults, n.key() + " while open", open, n == Nods.Nod.BALL ? null : name);
			if (item instanceof Skill && !(n == Nods.Nod.BALL) && open.equals(Messages.get(Nods.class, "prize_item", name))){
				faults.add(n.key() + ": its prize is an ability, but the note calls it an item");
			}

			ForkQuests.set(n.key(), Nods.WON);
			ForkQuests.finish(n.key());
			QuestNote done = note(n.key());
			check(faults, n.key() + " once won", done.prize, n == Nods.Nod.BALL ? null : name);
			if (done.prize.equals(open)) faults.add(n.key() + ": the note doesn't change once it is won: " + open);
			//an ability has to say where it is, since the pack won't show it
			if (item instanceof Skill && n != Nods.Nod.ROPE){
				String where = Messages.get(Nods.class, item instanceof PassiveSkill ? "prize_won_passive" : "prize_won_ability", name);
				if (!done.prize.equals(where)) faults.add(n.key() + ": won, but the note doesn't say it is in the abilities: " + done.prize);
			}
			//these two are handed over or picked up: nothing falls on the floor
			if ((n == Nods.Nod.ARROW || n == Nods.Nod.BOX) && !done.prize.equals(Messages.get(Nods.class, "prize_won_pack", name))){
				faults.add(n.key() + ": won, but the note doesn't say it went to the pack: " + done.prize);
			}
		}
		Assert.assertTrue(String.join("\n", faults), faults.isEmpty());
	}

	//the case that started it: two rivals beaten in their dens, the journal says done, and nothing says what or where
	@Test
	public void theCopyingArmSaysItIsTheCannonAndWhereItIs(){
		ForkQuests.set("nods_picked", 1);
		ForkQuests.set(Nods.Nod.CANNON.key(), Nods.WAITING);
		ForkQuests.log(Nods.Nod.CANNON.key(), 1);
		Nods.win(Nods.Nod.CANNON, Dungeon.hero.pos);

		Assert.assertNotNull("the cannon wasn't learnt", Skills.get(Dungeon.hero, NodItems.Cannon.class));
		QuestNote n = note(Nods.Nod.CANNON.key());
		Assert.assertEquals(QuestNote.State.DONE, n.state);
		String cannon = Messages.titleCase(new NodItems.Cannon().name());
		Assert.assertEquals(Messages.get(Nods.class, "prize_won_ability", cannon), n.prize);
		//and the moment it is won, the log ties the challenge's name to the ability's
		Assert.assertTrue("no line says which challenge was completed: " + logged,
				said(Messages.get(Nods.class, "won_ability", ForkQuests.title(Nods.Nod.CANNON.key()))));
	}

	@Test
	public void everyQuestSaysWhatItGives(){
		ArrayList<String> faults = new ArrayList<>();
		for (String[] s : SAMPLES){
			if (!QuestLog.PRIZES.contains(s[0])) faults.add(s[0] + " is no longer in QuestLog.PRIZES");
			String open = QuestLog.prize(s[1], false), got = QuestLog.prize(s[1], true);
			check(faults, s[1] + " while open", open, null);
			check(faults, s[1] + " once done", got, null);
			if (open.equals(got)) faults.add(s[1] + ": the line doesn't change once it is done");
		}
		for (String p : QuestLog.PRIZES){
			boolean sampled = false;
			for (String[] s : SAMPLES) if (s[0].equals(p)) sampled = true;
			if (!sampled) faults.add(p + " is in QuestLog.PRIZES but this check has no quest for it");
		}
		Assert.assertTrue(String.join("\n", faults), faults.isEmpty());
	}

	//a new quest in the texts has to say what it gives, or be named here as one that gives nothing to point at
	@Test
	public void noNewQuestIsLeftOut() throws Exception {
		Properties texts = new Properties();
		try (Reader in = Files.newBufferedReader(Paths.get("messages/custom/custom.properties"), StandardCharsets.UTF_8)){
			texts.load(in);
		}
		String head = "fork.quests.forkquests.q_";
		ArrayList<String> faults = new ArrayList<>();
		for (String k : texts.stringPropertyNames()){
			if (!k.startsWith(head) || k.endsWith("_desc")) continue;
			String q = k.substring(head.length());
			if (q.startsWith("nod_") || NO_PRIZE.contains(q) || QuestLog.PRIZES.contains(q)) continue;
			faults.add(q);
		}
		Assert.assertTrue("these quests don't say what they give (add a prize_ line to QuestLog, or list them in NO_PRIZE): "
				+ faults, faults.isEmpty());
	}

	//an ability learnt with every quickslot taken gets no button: the log has to say where to find it
	@Test
	public void aFullQuickslotBarSaysWhereTheAbilityWent(){
		String hint = Messages.get(Skills.class, "no_slot");
		Skills.learn(Dungeon.hero, new NodItems.Cannon());
		Assert.assertFalse("a free slot, but the log still says they are full", said(hint));

		for (int i = 0; i < QuickSlotButton.lastVisible; i++) Dungeon.quickslot.setSlot(i, new Food());
		logged.clear();
		Skills.learn(Dungeon.hero, new NodItems.Gfb());
		Assert.assertTrue("every quickslot taken, and the log doesn't say where the ability is: " + logged, said(hint));
	}

	//GLog puts a mark in front of a line, by its kind
	private boolean said( String text ){
		for (String l : logged) if (l.contains(text)) return true;
		return false;
	}

	private QuestNote note( String key ){
		for (QuestNote n : QuestLog.all()) if (n.key.equals(key)) return n;
		Assert.fail("the journal has no note for " + key);
		return null;
	}

	private static void check( List<String> faults, String what, String line, String name ){
		if (line == null || line.isEmpty()) faults.add(what + ": the note says nothing about its reward");
		else if (line.contains(Messages.NO_TEXT_FOUND)) faults.add(what + ": a text is missing: " + line);
		else if (name != null && !line.contains(name)) faults.add(what + ": the line doesn't name " + name + ": " + line);
	}
}
