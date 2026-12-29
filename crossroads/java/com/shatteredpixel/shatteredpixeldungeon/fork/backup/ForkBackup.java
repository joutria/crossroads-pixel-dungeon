package com.shatteredpixel.shatteredpixeldungeon.fork.backup;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Heirloom;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.FallenEcho;
import com.shatteredpixel.shatteredpixeldungeon.fork.report.ErrorReports;
import com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLogSender;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.GameSettings;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Adds the fork's own progress to SPD's local backup (Settings, Data, Backup & Restore, only on Android), so that a
 * backup made in one copy of the game can be restored in another: the GitHub APK and the Google Play version are two
 * apps with their own saves (docs/fork/SIGNING.md). SPD's backup keeps rankings, badges and the journal; this adds the
 * fork's files kept between runs and the settings, where the fork keeps its switches, the story scenes seen, the heroes
 * who reached the surface and the like. Runs in progress are never in a backup, as in SPD.
 *
 * A backup made by SPD or by an older version of the fork has none of it, and restoring one leaves these alone.
 */
public class ForkBackup {

	//the fork's files that outlive a run
	private static final String[] FILES = { Heirloom.FILE, FallenEcho.FILE, RunLog.FILE };

	private static final String FILES_KEY = "fork_files";
	private static final String SETTINGS_KEY = "fork_settings";
	private static final String BOOLEANS = "booleans", INTS = "ints", LONGS = "longs", STRINGS = "strings";

	//never carried over: they belong to one install, not to the player.
	// Tester and dev menu: a copy installed from Google Play starts without SPD's debug features (ForkSettings.keepTester).
	// The answers to what may be sent (run logs, error reports): each copy asks the player itself before it sends anything.
	private static final Set<String> SKIPPED = new HashSet<>(Arrays.asList(
			"fork_tester", "fork_dev_menu", "fork_run_log_asked", //the last one, from backups older than v2.7.15
			RunLogSender.ASKED, RunLogSender.ALLOWED, ErrorReports.ASKED, ErrorReports.ALLOWED));

	//a backup file can come from anywhere in the phone's storage: only plain setting names, and no huge texts
	private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_.\\-]{1,80}");
	private static final int MAX_TEXT = 20000;
	private static final int MAX_SETTINGS = 5000;

	private static boolean carried( String key ){
		return key != null && NAME.matcher(key).matches() && !SKIPPED.contains(key);
	}

	//WndAndroidLocalBackupRestore, while making a backup
	public static void store( Bundle backup ){
		Bundle files = new Bundle();
		for (String file : FILES){
			try {
				if (FileUtils.fileExists(file)) files.put(file, FileUtils.bundleFromFile(file));
			} catch (Exception e){
				Game.reportException(e); //a broken file is left out, the rest of the backup still goes
			}
		}
		backup.put(FILES_KEY, files);

		Bundle booleans = new Bundle(), ints = new Bundle(), longs = new Bundle(), strings = new Bundle();
		for (Map.Entry<String, ?> e : GameSettings.all().entrySet()){
			String key = e.getKey();
			Object value = e.getValue();
			if (!carried(key)) continue;
			if (value instanceof Boolean)      booleans.put(key, (Boolean) value);
			else if (value instanceof Integer) ints.put(key, (Integer) value);
			else if (value instanceof Long)    longs.put(key, (Long) value);
			else if (value instanceof String && ((String) value).length() <= MAX_TEXT) strings.put(key, (String) value);
		}
		Bundle settings = new Bundle();
		settings.put(BOOLEANS, booleans);
		settings.put(INTS, ints);
		settings.put(LONGS, longs);
		settings.put(STRINGS, strings);
		backup.put(SETTINGS_KEY, settings);
	}

	//WndAndroidLocalBackupRestore, while restoring; false if something could not be restored
	public static boolean restore( Bundle backup ){
		boolean ok = true;

		if (backup.contains(FILES_KEY)){
			Bundle files = backup.getBundle(FILES_KEY);
			for (String file : FILES){
				try {
					if (files.contains(file)) FileUtils.bundleToFile(file, files.getBundle(file));
					else FileUtils.deleteFile(file);
				} catch (Exception e){
					Game.reportException(e);
					ok = false;
				}
			}
		}

		if (backup.contains(SETTINGS_KEY)){
			try {
				Bundle settings = backup.getBundle(SETTINGS_KEY);
				int n = 0;
				Bundle b = settings.getBundle(BOOLEANS);
				for (String key : b.getKeys()) if (carried(key) && n++ < MAX_SETTINGS) GameSettings.put(key, b.getBoolean(key));
				b = settings.getBundle(INTS);
				for (String key : b.getKeys()) if (carried(key) && n++ < MAX_SETTINGS) GameSettings.put(key, b.getInt(key));
				b = settings.getBundle(LONGS);
				for (String key : b.getKeys()) if (carried(key) && n++ < MAX_SETTINGS) GameSettings.put(key, b.getLong(key));
				b = settings.getBundle(STRINGS);
				for (String key : b.getKeys()){
					String value = b.getString(key);
					if (carried(key) && value.length() <= MAX_TEXT && n++ < MAX_SETTINGS) GameSettings.put(key, value);
				}
			} catch (Exception e){
				Game.reportException(e);
				ok = false;
			}
			ForkSettings.forget();
		}

		return ok;
	}
}
