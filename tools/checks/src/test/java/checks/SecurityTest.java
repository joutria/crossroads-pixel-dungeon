package checks;

import com.shatteredpixel.shatteredpixeldungeon.fork.backup.ForkBackup;
import com.shatteredpixel.shatteredpixeldungeon.fork.report.ErrorReports;
import com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLogSender;
import com.shatteredpixel.shatteredpixeldungeon.fork.update.ApkHash;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.ForkUpdates;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameSettings;

import org.junit.BeforeClass;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Security review (Dec 2026): an update is installed only if it is the file GitHub published, and a backup never
 * carries the player's permission to send anything to another copy of the game.
 */
public class SecurityTest extends Check {

	//SHA-256 of "abc", from the standard
	private static final String ABC = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Test
	public void onlyThePublishedFileIsTaken() throws Exception {
		assertTrue(ApkHash.matches(new ByteArrayInputStream("abc".getBytes("UTF-8")), ABC));
		assertFalse(ApkHash.matches(new ByteArrayInputStream("abd".getBytes("UTF-8")), ABC));
		assertFalse(ApkHash.matches(new ByteArrayInputStream(new byte[0]), ABC));
	}

	private static ForkUpdates.ForkUpdateData release( String digest ) throws Exception {
		String json = "{\"tag_name\":\"build-9\",\"name\":\"Beta v9, build 9\",\"body\":\"x\",\"assets\":["
				+ "{\"name\":\"play.aab\",\"digest\":\"sha256:" + ABC.replace('b', 'c') + "\",\"browser_download_url\":\"https://a/play.aab\"},"
				+ "{\"name\":\"game.apk\"" + digest + ",\"browser_download_url\":\"https://a/game.apk\"}]}";
		return ForkUpdates.parseRelease(Bundle.read(new ByteArrayInputStream(json.getBytes("UTF-8"))), 8);
	}

	@Test
	public void theHashIsTheOneOfTheApk() throws Exception {
		assertEquals(ABC, release(",\"digest\":\"sha256:" + ABC + "\"").sha256);
		assertNull(release("").sha256);
		assertNull(release(",\"digest\":null").sha256);
	}

	//found by the update test on emulators: every run saved before v2.7.15 made the game say that it had an error
	@Test
	public void anOldRunLoadsWithoutReportingAnError() throws Exception {
		Bundle old = Bundle.read(new ByteArrayInputStream("{\"fork_run_log\":{\"floors\":[],\"dev\":false,\"since\":0}}".getBytes("UTF-8")));
		Headless.reported.clear();
		RunLog.restore(old);
		assertTrue(Headless.reported.toString(), Headless.reported.isEmpty());
	}

	//a tag can be moved to other code by whoever controls the action, a commit can't
	@Test
	public void actionsOfOthersArePinnedToACommit() throws Exception {
		int found = 0;
		//tests run in core/src/main/assets
		for (File workflow : new File("../../../../.github/workflows").listFiles()) {
			Matcher uses = Pattern.compile("uses:\\s*(\\S+)").matcher(new String(Files.readAllBytes(workflow.toPath()), "UTF-8"));
			while (uses.find()) {
				String action = uses.group(1);
				if (action.startsWith("actions/") || action.startsWith("gradle/")) continue; //GitHub's and Gradle's own
				found++;
				assertTrue(workflow.getName() + ": " + action, action.matches("[^@]+@[0-9a-f]{40}"));
			}
		}
		assertTrue(found > 0);
	}

	@Test
	public void aBackupDoesNotCarryThePermissionToSend() {
		String[] answers = { RunLogSender.ASKED, RunLogSender.ALLOWED, ErrorReports.ASKED, ErrorReports.ALLOWED };
		for (String key : answers) GameSettings.put(key, true);
		GameSettings.put("security_test", true);
		Bundle backup = new Bundle();
		ForkBackup.store(backup);
		Bundle settings = backup.getBundle("fork_settings");
		//without a phone every setting is kept as text, so it can be in any of the four groups
		assertTrue(settings.toString().contains("\"security_test\""));
		for (String key : answers) assertFalse(key, settings.toString().contains("\"" + key + "\""));

		//a backup made by an older version, or by somebody else, does have them
		Bundle stored = settings.getBundle("booleans");
		stored.put("security_test", true);
		for (String key : answers) stored.put(key, true);
		for (String key : answers) GameSettings.put(key, false);
		GameSettings.put("security_test", false);
		assertTrue(ForkBackup.restore(backup));
		assertTrue(GameSettings.getBoolean("security_test", false));
		for (String key : answers) assertFalse(key, GameSettings.getBoolean(key, false));
	}
}
