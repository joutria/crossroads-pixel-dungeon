package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Jose, 2026-12-28: "everything you are blocked out should have the explanation or message". Nothing that keeps the
 * player out may stay silent: a locked option or button answers a tap with why it is locked and what opens it
 * (fork/ui/Locks). These checks read the source, so that new code can't lock something without saying why.
 */
public class ExplainedLocksTest extends Check {

	//the tests run in core/src/main/assets
	private static final File ROOT = new File("../../../..");
	private static final String GAME = "com/shatteredpixel/shatteredpixeldungeon";

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	//our own code: the addons and crossroads
	private static List<File> ours(){
		List<File> all = javaFiles(new File(ROOT, "crossroads/java/" + GAME));
		for (File addon : new File(ROOT, "addons").listFiles()) all.addAll(javaFiles(new File(addon, "java/" + GAME)));
		return all;
	}

	private static List<File> everything(){
		List<File> all = javaFiles(new File(ROOT, "core/src/main/java/" + GAME));
		all.addAll(ours());
		return all;
	}

	private static List<File> javaFiles( File dir ){
		List<File> all = new ArrayList<>();
		File[] in = dir.listFiles();
		if (in == null) return all;
		for (File f : in){
			if (f.isDirectory()) all.addAll(javaFiles(f));
			else if (f.getName().endsWith(".java")) all.add(f);
		}
		return all;
	}

	private static String read( File f ) throws IOException {
		return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
	}

	private static int count( Pattern p, String s ){
		int n = 0;
		Matcher m = p.matcher(s);
		while (m.find()) n++;
		return n;
	}

	@Test
	public void sourceIsThere(){
		Assert.assertTrue("source not found in " + ROOT.getAbsolutePath(), everything().size() > 1500 && ours().size() > 500);
	}

	//WndOptions: every window that locks some of its options gives the reason for them
	@Test
	public void lockedOptionsSayWhy() throws IOException {
		Pattern enabled = Pattern.compile("boolean\\s+enabled\\s*\\(\\s*int\\s+\\w+\\s*\\)\\s*\\{");
		Pattern reason = Pattern.compile("String\\s+lockedReason\\s*\\(\\s*int\\s+\\w+\\s*\\)\\s*\\{");
		List<String> silent = new ArrayList<>();
		for (File f : everything()){
			String s = read(f);
			int locks = count(enabled, s), reasons = count(reason, s);
			if (locks > reasons) silent.add(f.getPath() + " (" + locks + " lock, " + reasons + " reasons)");
		}
		Assert.assertTrue("options locked without lockedReason: " + silent, silent.isEmpty());
	}

	//fork code: a button switched off is either locked with its reason (Locks.set, lock) or marked as not a lock
	@Test
	public void forkButtonsSayWhy() throws IOException {
		Pattern off = Pattern.compile("\\.enable\\s*\\((?!\\s*true\\s*\\))");
		List<String> silent = new ArrayList<>();
		for (File f : ours()){
			if (f.getName().equals("Locks.java")) continue;
			String[] lines = read(f).split("\n");
			for (int i = 0; i < lines.length; i++){
				if (off.matcher(lines[i]).find() && !lines[i].contains("//not a lock")){
					silent.add(f.getName() + ":" + (i + 1) + " " + lines[i].trim());
				}
			}
		}
		Assert.assertTrue("buttons switched off without a reason (use Locks.set, or mark \"//not a lock: why\"): " + silent, silent.isEmpty());
	}

	//the old way to lock an NPC's options had no room for a reason
	@Test
	public void npcOptionsSayWhy() throws IOException {
		for (File f : ours()){
			Assert.assertFalse(f.getName() + " locks NPC options without reasons: use lockIf", read(f).contains("onlyIf("));
		}
	}

	//stairs that were reached and don't take the hero anywhere say why
	@Test
	public void stairsSayWhy() throws Exception {
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = 77;
		Dungeon.customSeedText = "";
		Headless.seedRandom(77);
		Dungeon.init();
		Dungeon.depth = 5;
		Dungeon.branch = 0;
		Dungeon.level = Dungeon.newLevel(); //Goo's floor
		LevelTransition up = Dungeon.level.getTransition(LevelTransition.Type.REGULAR_ENTRANCE);
		Dungeon.hero.pos = up.cell();

		Locks.lastShown = null;
		Dungeon.level.locked = true;
		ForkHooks.stairsRefused(up, Dungeon.hero.pos, false);
		Assert.assertEquals(Messages.get(Locks.class, "floor_sealed"), Locks.lastShown);

		Locks.lastShown = null;
		ForkHooks.stairsRefused(up, Dungeon.hero.pos, true);
		Assert.assertEquals(Messages.get(Locks.class, "rooted"), Locks.lastShown);

		//elsewhere on the floor nothing is said: the hero is only on the way
		Locks.lastShown = null;
		Dungeon.level.locked = false;
		ForkHooks.stairsRefused(up, Dungeon.hero.pos, false);
		Assert.assertNull(Locks.lastShown);

		Locks.lastShown = null;
		ForkHooks.impVaultShut(Dungeon.hero);
		Assert.assertEquals(Messages.get(Locks.class, "vault_not_given"), Locks.lastShown);
		Locks.lastShown = null;
		ForkHooks.vaultStairs();
		Assert.assertNotNull(Locks.lastShown);
	}

	//the reasons made from numbers read well, and say nothing when the thing can be had
	@Test
	public void reasons(){
		int had = Dungeon.gold;
		try {
			Dungeon.gold = 10;
			Assert.assertNull(Locks.gold(10));
			String why = Locks.gold(25);
			Assert.assertTrue(why, why.contains("25") && why.contains("10") && !why.contains(Messages.NO_TEXT_FOUND));
			Assert.assertNull(Locks.need(3, 3, "x"));
			Assert.assertTrue(Locks.relics(1, 3).contains("3"));
			Assert.assertNull(Locks.first(null, null));
			Assert.assertEquals("b", Locks.first(null, "b", "c"));
			Assert.assertFalse(Locks.unavailable().contains(Messages.NO_TEXT_FOUND));
		} finally {
			Dungeon.gold = had;
		}
	}
}
