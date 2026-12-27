/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.android;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.Settings;
import android.widget.Toast;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.update.ApkHash;
import com.shatteredpixel.shatteredpixeldungeon.fork.update.DownloadSpeed;
import com.shatteredpixel.shatteredpixeldungeon.fork.update.ForkUpdateBar;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.ForkUpdates;

import java.io.File;

//fork: wires the fork's self-updater into the fork's APK.
// A new build is downloaded in the background with the system DownloadManager while the player keeps
// playing (ForkUpdateBar draws the progress); the system installer opens only when the player chooses.
// The download id is kept in SharedPreferences so a finished download survives restarting the game.
public class ForkUpdateHook implements ForkUpdates.ApkInstaller, ForkUpdateBar.Download {

	private static final String APK_MIME = "application/vnd.android.package-archive";
	private static final String PREFS = "fork_update";
	private static final String KEY_ID = "download_id";
	private static final String KEY_BUILD = "build";
	private static final String KEY_SHA256 = "sha256";

	private final Activity activity;
	private final DownloadManager dm;
	private final SharedPreferences prefs;

	private volatile long downloadId = -1;
	private volatile int build = 0;
	private volatile String sha256 = null;
	private volatile boolean opening = false;
	private volatile boolean downloading = false;
	private volatile boolean ready = false;
	private volatile float progress = -1;
	private volatile long doneBytes = 0;
	private volatile long totalBytes = 0;
	private volatile String state = "pending";
	private final DownloadSpeed speed = new DownloadSpeed();

	public static void install( Activity activity ){
		ForkUpdates.currentBuild = BuildConfig.FORK_BUILD;
		ForkUpdateHook hook = new ForkUpdateHook(activity);
		ForkUpdates.installer = hook;
		ForkUpdateBar.download = hook;
		hook.restore();
	}

	private ForkUpdateHook( Activity activity ){
		this.activity = activity;
		this.dm = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
		this.prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

	//picks up a download started in an earlier session
	private void restore(){
		long id = prefs.getLong(KEY_ID, -1);
		int savedBuild = prefs.getInt(KEY_BUILD, 0);
		if (id < 0) return;

		if (savedBuild <= ForkUpdates.currentBuild || !prefs.contains(KEY_SHA256)){
			//already installed (or older), free the space. Without a hash it can't be checked: it is downloaded again
			try { dm.remove(id); } catch (Exception ignored){}
			prefs.edit().clear().apply();
			return;
		}

		sha256 = prefs.getString(KEY_SHA256, null);
		if (sha256 != null && sha256.isEmpty()) sha256 = null;

		int status = status(id);
		if (status == DownloadManager.STATUS_SUCCESSFUL){
			downloadId = id;
			build = savedBuild;
			ready = true;
			progress = 1;
			readSize(id);
		} else if (status == DownloadManager.STATUS_FAILED || status < 0){
			try { dm.remove(id); } catch (Exception ignored){}
			prefs.edit().clear().apply();
		} else {
			downloadId = id;
			build = savedBuild;
			downloading = true;
			watch(id);
		}
	}

	@Override
	public synchronized void download( String url, int newBuild, String newSha256 ){
		if (newBuild <= build && (downloading || ready)) return;

		//a newer build replaces an older download
		if (downloadId >= 0){
			try { dm.remove(downloadId); } catch (Exception ignored){}
		}
		ready = false;
		progress = -1;
		doneBytes = totalBytes = 0;
		state = "pending";
		speed.clear();

		try {
			String fileName = "crossroads-pixel-dungeon-b" + newBuild + ".apk";
			File dir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
			if (dir != null) {
				File old = new File(dir, fileName);
				if (old.exists()) old.delete();
			}

			DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
			request.setTitle(Messages.get(ForkUpdateHook.class, "notif_title"));
			request.setMimeType(APK_MIME);
			request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE);
			request.setAllowedOverMetered(!SPDSettings.WiFi());
			request.setDestinationInExternalFilesDir(activity, Environment.DIRECTORY_DOWNLOADS, fileName);
			long id = dm.enqueue(request);

			downloadId = id;
			build = newBuild;
			sha256 = newSha256;
			downloading = true;
			prefs.edit().putLong(KEY_ID, id).putInt(KEY_BUILD, newBuild)
					.putString(KEY_SHA256, newSha256 == null ? "" : newSha256).apply();
			watch(id);
		} catch (Exception e){
			downloading = false;
			downloadId = -1;
		}
	}

	@Override
	public void installOrDownload( String url, int newBuild, String newSha256 ){
		if (ready && build >= newBuild){
			install();
		} else if (downloading && build >= newBuild){
			toast("already");
		} else {
			download(url, newBuild, newSha256);
			toast("downloading");
		}
	}

	private int status( long id ){
		try (Cursor c = dm.query(new DownloadManager.Query().setFilterById(id))) {
			if (c == null || !c.moveToFirst()) return -1;
			return c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
		} catch (Exception e){
			return -1;
		}
	}

	//an update downloaded in an earlier session: its size for the update window
	private void readSize( long id ){
		try (Cursor c = dm.query(new DownloadManager.Query().setFilterById(id))) {
			if (c == null || !c.moveToFirst()) return;
			doneBytes = totalBytes = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
		} catch (Exception ignored){
		}
	}

	//a key of WndForkUpdate's texts
	private static String describe( int status, int reason ){
		if (status == DownloadManager.STATUS_RUNNING) return "downloading";
		if (status == DownloadManager.STATUS_PAUSED){
			switch (reason){
				case DownloadManager.PAUSED_QUEUED_FOR_WIFI:     return "wifi";
				case DownloadManager.PAUSED_WAITING_FOR_NETWORK: return "network";
				default:                                         return "retry";
			}
		}
		return "pending";
	}

	private void watch( final long id ){
		new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					while (downloadId == id) {
						Thread.sleep(500);
						int status, reason = 0;
						long done = 0, total = -1;
						try (Cursor c = dm.query(new DownloadManager.Query().setFilterById(id))) {
							if (c == null || !c.moveToFirst()) {
								status = DownloadManager.STATUS_FAILED;
							} else {
								status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
								reason = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
								done = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
								total = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
							}
						}
						if (downloadId != id) return;

						doneBytes = done;
						totalBytes = total;
						state = describe(status, reason);
						speed.sample(done, SystemClock.elapsedRealtime());

						if (status == DownloadManager.STATUS_SUCCESSFUL) {
							progress = 1;
							ready = true;
							downloading = false;
							return;
						} else if (status == DownloadManager.STATUS_FAILED) {
							downloading = false;
							downloadId = -1;
							prefs.edit().clear().apply();
							try { dm.remove(id); } catch (Exception ignored){}
							toast("failed");
							return;
						} else {
							progress = total > 0 ? done / (float) total : -1;
						}
					}
				} catch (InterruptedException ignored) {
				}
			}
		}).start();
	}

	@Override
	public boolean downloading() {
		return downloading;
	}

	@Override
	public float progress() {
		return progress;
	}

	@Override
	public boolean ready() {
		return ready;
	}

	@Override
	public int build() {
		return build;
	}

	@Override
	public long done() {
		return doneBytes;
	}

	@Override
	public long total() {
		return totalBytes;
	}

	@Override
	public long speed() {
		//a paused download has no speed, even if it had one a moment ago
		return state.equals("downloading") ? speed.perSecond() : 0;
	}

	@Override
	public String state() {
		return state;
	}

	@Override
	public void install() {
		activity.runOnUiThread(new Runnable() {
			@Override
			public void run() {
				if (!ready) return;

				//Android 8+ asks the user once to allow this app to install other apps
				if (Build.VERSION.SDK_INT >= 26 && !activity.getPackageManager().canRequestPackageInstalls()) {
					toast("permission");
					try {
						activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
								Uri.parse("package:" + activity.getPackageName())));
					} catch (Exception ignored) {
					}
					return;
				}

				if (opening) return;
				opening = true;
				checkAndOpen(downloadId, sha256);
			}
		});
	}

	//the file is checked right before the system installer opens it, away from the screen's thread: it is a big file
	private void checkAndOpen( final long id, final String hash ){
		new Thread(new Runnable() {
			@Override
			public void run() {
				Uri checked = null;
				try {
					Uri apk = dm.getUriForDownloadedFile(id);
					if (apk != null && ApkHash.matches(activity.getContentResolver().openInputStream(apk), hash)) checked = apk;
				} catch (Exception ignored) {
				}
				final Uri apk = checked;
				activity.runOnUiThread(new Runnable() {
					@Override
					public void run() {
						opening = false;
						if (downloadId != id) return; //a newer build took its place meanwhile
						try {
							if (apk == null) throw new IllegalStateException("download missing or changed");
							Intent intent = new Intent(Intent.ACTION_VIEW);
							intent.setDataAndType(apk, APK_MIME);
							intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
							activity.startActivity(intent);
						} catch (Exception e) {
							//the file was deleted, isn't the published one or can't be opened: start over next check
							ready = false;
							downloadId = -1;
							prefs.edit().clear().apply();
							try { dm.remove(id); } catch (Exception ignored){}
							toast("failed_install");
						}
					}
				});
			}
		}).start();
	}

	private void toast( final String key ){
		activity.runOnUiThread(new Runnable() {
			@Override
			public void run() {
				Toast.makeText(activity, Messages.get(ForkUpdateHook.class, key), Toast.LENGTH_LONG).show();
			}
		});
	}
}
