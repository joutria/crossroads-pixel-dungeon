package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.Chronicler;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodProps;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Bard;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Cartographer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.DwarfVault;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.FallenEcho;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Gambler;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Hunter;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Prisoner;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Recruiter;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RelicTrader;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Tamer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WanderingAlchemist;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.CapturedShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletTalk;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneQuestGiver;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * People notice the Amulet in the hero's pack: each has a line, it shows only while it is carried, once per talk.
 * Shattered's own people (ghost, wand maker, troll blacksmith) say it from the hook in Hero.actInteract, once per run,
 * in a window of its own over their usual one; their own talk is left as Shattered wrote it.
 */
public class AmuletTalkTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	private static List<Object> everyone(){
		List<Object> all = new ArrayList<>(Arrays.asList(new SisterAsh(), new Hunter(), new WanderingAlchemist(), new Tamer(),
				new Cartographer(), new RelicTrader(), new Bard(), new Recruiter(), new Gambler(), new Chronicler(),
				new Prisoner(), new FallenEcho(), new CapturedShopkeeper(), new DwarfVault(), new Rival(), new Blacksmith(), new Ghost(), new Wandmaker(),
				new NodProps.RetiredGuard(), new NodProps.GoatLady(), new NodProps.Suspect()));
		for (String zone : new String[]{ "cisterns", "quarantine", "volcanic", "cold", "veil" }){
			ZoneQuestGiver z = new ZoneQuestGiver();
			z.zoneId = zone;
			all.add(z);
		}
		return all;
	}

	private static void carry( boolean amulet ) throws Exception {
		Arena.floor(HeroClass.WARRIOR, 3, 1);
		Amulet a = Dungeon.hero.belongings.getItem(Amulet.class);
		if (amulet && a == null) Assert.assertTrue(new Amulet().collect(Dungeon.hero.belongings.backpack));
		if (!amulet && a != null) a.detachAll(Dungeon.hero.belongings.backpack);
		Assert.assertEquals(amulet, AmuletTalk.carried());
	}

	@Test
	public void everyoneHasALineWhileItIsCarried() throws Exception {
		carry(true);
		Set<String> used = new HashSet<>();
		for (Object who : everyone()){
			String id = AmuletTalk.id(who), line = AmuletTalk.line(who);
			Assert.assertNotNull(who.getClass().getSimpleName() + " has no line", id);
			Assert.assertNotNull(id + " says nothing with the Amulet carried", line);
			Assert.assertFalse(id + " has no text", line.contains(Messages.NO_TEXT_FOUND));
			Assert.assertTrue(id + " is not in AmuletTalk.IDS", Arrays.asList(AmuletTalk.IDS).contains(id));
			used.add(id);
		}
		//nobody in the list without someone to say it
		Assert.assertEquals(new HashSet<>(Arrays.asList(AmuletTalk.IDS)), used);
	}

	@Test
	public void nothingWithoutIt() throws Exception {
		carry(false);
		for (Object who : everyone()){
			Assert.assertNull(AmuletTalk.id(who) + " speaks of an Amulet that isn't there", AmuletTalk.line(who));
			Assert.assertEquals("text", AmuletTalk.after(who, "text"));
		}
	}

	//only the first window of a talk gets the line: a second question in the same talk doesn't repeat it
	static class Probe extends SisterAsh {
		final List<String> shown = new ArrayList<>();
		@Override
		protected void talk() {
			shown.add(opening("first"));
			shown.add(opening("second"));
		}
	}

	@Test
	public void onceAtTheStartOfEachTalk() throws Exception {
		carry(true);
		Arena.show();
		Probe ash = Arena.put(new Probe(), Arena.at(1, 0));
		String line = AmuletTalk.line(ash);
		for (int talk = 0; talk < 2; talk++){
			ash.shown.clear();
			ash.interact(Dungeon.hero);
			Arena.frame();
			Assert.assertEquals(Arrays.asList("first\n\n" + line, "second"), ash.shown);
		}

		Dungeon.hero.belongings.getItem(Amulet.class).detachAll(Dungeon.hero.belongings.backpack);
		ash.shown.clear();
		ash.interact(Dungeon.hero);
		Arena.frame();
		Assert.assertEquals(Arrays.asList("first", "second"), ash.shown);
	}

	private static List<Gizmo> everything( Group g ) throws Exception {
		List<Gizmo> found = new ArrayList<>();
		for (Gizmo m : new ArrayList<>((ArrayList<Gizmo>) Arena.field(Group.class, "members").get(g))){
			if (m == null) continue;
			found.add(m);
			if (m instanceof Group) found.addAll(everything((Group) m));
		}
		return found;
	}

	//the texts of the quest windows open now, in the order they were opened
	private static List<String> windows() throws Exception {
		List<String> texts = new ArrayList<>();
		for (Gizmo g : everything((Group) Arena.field(GameScene.class, "scene").get(null))){
			if (!(g instanceof WndQuest) || !g.exists) continue;
			StringBuilder all = new StringBuilder();
			for (Gizmo t : everything((Group) g)) if (t instanceof RenderedTextBlock) all.append(((RenderedTextBlock) t).text()).append('|');
			texts.add(all.toString());
		}
		return texts;
	}

	private static List<String> talkTo( NPC npc ) throws Exception {
		for (Gizmo g : everything((Group) Arena.field(GameScene.class, "scene").get(null))) if (g instanceof WndQuest) ((WndQuest) g).hide();
		Dungeon.hero.curAction = new HeroAction.Interact(npc);
		Dungeon.hero.act();
		for (int f = 0; f < 4; f++) Arena.frame();
		return windows();
	}

	@Test
	public void shatteredsPeopleSayItOncePerRun() throws Exception {
		for (NPC npc : new NPC[]{ new Wandmaker(), new Ghost() }){
			carry(true);
			Arena.show();
			Arena.put(npc, Arena.at(1, 0));
			String line = AmuletTalk.line(npc);

			List<String> first = talkTo(npc);
			Assert.assertTrue(npc.getClass().getSimpleName() + " opened no window of its own: " + first, first.size() >= 2);
			Assert.assertTrue("the Amulet line is not on top: " + first, first.get(first.size() - 1).contains(line));
			for (int w = 0; w < first.size() - 1; w++)
				Assert.assertFalse("the Amulet line went into Shattered's own window", first.get(w).contains(line));

			List<String> again = talkTo(npc);
			for (String w : again) Assert.assertFalse(npc.getClass().getSimpleName() + " said it twice in a run", w.contains(line));
		}

		//without the Amulet, nothing of ours
		carry(false);
		Arena.show();
		Wandmaker w = Arena.put(new Wandmaker(), Arena.at(1, 0));
		String theirs = Messages.get(AmuletTalk.class, "wandmaker");
		for (String text : talkTo(w)) Assert.assertFalse("the wand maker spoke of an Amulet that isn't there", text.contains(theirs));
	}
}
