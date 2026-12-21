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
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Toast;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.ForkUpdates;

import java.io.File;

//fork: wires the fork's self-updater into debug (INDEV) builds.
// Downloads the new APK with the system DownloadManager, then opens it in the system installer.
public class ForkUpdateHook {

	private static final String APK_MIME = "application/vnd.android.package-archive";

	private static boolean downloading = false;

	public static void install( final Activity activity ){
		ForkUpdates.currentBuild = BuildConfig.FORK_BUILD;
		ForkUpdates.installer = new ForkUpdates.ApkInstaller() {
			@Override
			public void downloadAndInstall(final String url, final String fileName) {
				activity.runOnUiThread(new Runnable() {
					@Override
					public void run() {
						start(activity, url, fileName);
					}
				});
			}
		};
	}

	private static void toast( final Activity activity, final String key ){
		activity.runOnUiThread(new Runnable() {
			@Override
			public void run() {
				Toast.makeText(activity, Messages.get(ForkUpdateHook.class, key), Toast.LENGTH_LONG).show();
			}
		});
	}

	private static void start( Activity activity, String url, String fileName ){
		if (downloading){
			toast(activity, "already");
			return;
		}

		//Android 8+ asks the user once to allow this app to install other apps
		if (Build.VERSION.SDK_INT >= 26 && !activity.getPackageManager().canRequestPackageInstalls()){
			toast(activity, "permission");
			try {
				activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
						Uri.parse("package:" + activity.getPackageName())));
			} catch (Exception e){
				openInBrowser(activity, url);
			}
			return;
		}

		try {
			File dir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
			if (dir != null) {
				File old = new File(dir, fileName);
				if (old.exists()) old.delete();
			}

			DownloadManager dm = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
			DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
			request.setTitle(Messages.get(ForkUpdateHook.class, "notif_title"));
			request.setMimeType(APK_MIME);
			request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE);
			request.setDestinationInExternalFilesDir(activity, Environment.DIRECTORY_DOWNLOADS, fileName);
			final long id = dm.enqueue(request);

			downloading = true;
			toast(activity, "downloading");
			new Thread(new Runnable() {
				@Override
				public void run() {
					waitAndInstall(activity, dm, id, url);
				}
			}).start();
		} catch (Exception e){
			openInBrowser(activity, url);
		}
	}

	private static void waitAndInstall( Activity activity, DownloadManager dm, long id, String url ){
		try {
			//give up after 10 minutes
			for (int i = 0; i < 1200; i++) {
				Thread.sleep(500);
				int status;
				try (Cursor c = dm.query(new DownloadManager.Query().setFilterById(id))) {
					if (c == null || !c.moveToFirst()) {
						status = DownloadManager.STATUS_FAILED;
					} else {
						status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
					}
				}

				if (status == DownloadManager.STATUS_SUCCESSFUL) {
					Uri apk = dm.getUriForDownloadedFile(id);
					Intent intent = new Intent(Intent.ACTION_VIEW);
					intent.setDataAndType(apk, APK_MIME);
					intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
					activity.startActivity(intent);
					return;
				} else if (status == DownloadManager.STATUS_FAILED) {
					toast(activity, "failed");
					openInBrowser(activity, url);
					return;
				}
			}
			toast(activity, "failed");
		} catch (Exception e) {
			toast(activity, "failed");
			openInBrowser(activity, url);
		} finally {
			downloading = false;
		}
	}

	private static void openInBrowser( Activity activity, String url ){
		try {
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			activity.startActivity(intent);
		} catch (Exception ignored){
		}
	}
}
