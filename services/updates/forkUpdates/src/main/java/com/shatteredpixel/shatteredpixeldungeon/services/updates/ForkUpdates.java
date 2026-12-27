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
package com.shatteredpixel.shatteredpixeldungeon.services.updates;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.SSLProtocolException;

//fork: checks the fork's GitHub Releases for a newer APK build.
// The Android workflow publishes every master build as a release tagged "build-N" with the APK attached.
// The launcher sets currentBuild (from BuildConfig) and an installer that downloads and opens the APK.
public class ForkUpdates extends UpdateService {

	//GitHub's id of the fork's repository, unlike its name it never changes
	public static final String REPO_ID = "1501985787";

	//build number of the running APK, 0 for local builds
	public static int currentBuild = 0;

	public interface ApkInstaller {
		//starts downloading the build in the background, if it isn't downloading or downloaded already
		// sha256: what the file must hash to, null if GitHub didn't say
		void download( String url, int build, String sha256 );
		//installs the build if it's downloaded, otherwise starts the download
		void installOrDownload( String url, int build, String sha256 );
	}

	//an update that knows the hash GitHub publishes for its APK
	public static class ForkUpdateData extends AvailableUpdateData {
		public String sha256;
	}

	//set by the Android launcher; without it the APK link is opened in the browser instead
	public static ApkInstaller installer = null;

	private static final Pattern tagPattern = Pattern.compile("build-([0-9]+)");
	private static final Pattern digestPattern = Pattern.compile("sha256:([0-9a-f]{64})");
	private static final Pattern descPattern = Pattern.compile("(.*?)(\r\n|\n|\r)---", Pattern.DOTALL);

	@Override
	public boolean supportsUpdatePrompts() {
		return true;
	}

	@Override
	public boolean supportsBetaChannel() {
		return false;
	}

	@Override
	public void checkForUpdate(boolean useMetered, boolean includeBetas, UpdateResultCallback callback) {

		if (!useMetered && !Game.platform.connectedToUnmeteredNetwork()){
			callback.onConnectionFailed();
			return;
		}

		Net.HttpRequest httpGet = new Net.HttpRequest(Net.HttpMethods.GET);
		httpGet.setUrl("https://api.github.com/repositories/" + REPO_ID + "/releases/latest");
		httpGet.setHeader("Accept", "application/vnd.github+json");

		Gdx.net.sendHttpRequest(httpGet, new Net.HttpResponseListener() {
			@Override
			public void handleHttpResponse(Net.HttpResponse httpResponse) {
				try {
					if (httpResponse.getStatus().getStatusCode() != 200){
						//404 = no release published yet, anything else = rate limit etc.
						callback.onNoUpdateFound();
						return;
					}

					Bundle release = Bundle.read( httpResponse.getResultAsStream() );
					ForkUpdateData update = parseRelease(release, currentBuild);
					if (update == null){
						callback.onNoUpdateFound();
					} else {
						//download right away in the background, the player installs it when they want
						if (installer != null) installer.download( update.URL, update.versionCode, update.sha256 );
						callback.onUpdateAvailable(update);
					}
				} catch (Exception e) {
					Game.reportException( e );
					callback.onConnectionFailed();
				}
			}

			@Override
			public void failed(Throwable t) {
				if (t instanceof SSLProtocolException){
					callback.onNoUpdateFound();
				} else {
					callback.onConnectionFailed();
				}
			}

			@Override
			public void cancelled() {
				callback.onConnectionFailed();
			}
		});

	}

	//returns null if the release isn't a newer fork build with an APK attached
	public static ForkUpdateData parseRelease( Bundle release, int currentBuild ){
		Matcher tag = tagPattern.matcher(release.getString("tag_name"));
		if (!tag.matches()) return null;
		int build = Integer.parseInt(tag.group(1));
		if (build <= currentBuild) return null;

		String apkUrl = null, sha256 = null;
		if (release.contains("assets")) {
			for (Bundle asset : release.getBundleArray("assets")) {
				if (asset.getString("name").endsWith(".apk")) {
					apkUrl = asset.getString("browser_download_url");
					Matcher digest = digestPattern.matcher(asset.getString("digest"));
					if (digest.matches()) sha256 = digest.group(1);
					break;
				}
			}
		}
		if (apkUrl == null) return null;

		ForkUpdateData update = new ForkUpdateData();
		update.versionCode = build;
		update.versionName = release.getString("name");
		if (update.versionName.isEmpty()) update.versionName = "build " + build;
		String body = release.getString("body");
		Matcher m = descPattern.matcher(body);
		update.desc = (m.find() ? m.group(1) : body).trim();
		if (update.desc.isEmpty()) update.desc = null;
		update.URL = apkUrl;
		update.sha256 = sha256;
		return update;
	}

	@Override
	public void initializeUpdate(AvailableUpdateData update) {
		if (installer != null){
			installer.installOrDownload( update.URL, update.versionCode,
					update instanceof ForkUpdateData ? ((ForkUpdateData) update).sha256 : null );
		} else {
			Game.platform.openURI( update.URL );
		}
	}

	@Override
	public boolean supportsReviews() {
		return false;
	}

	@Override
	public void initializeReview(ReviewResultCallback callback) {
		callback.onComplete();
	}

	@Override
	public void openReviewURI() {
		//does nothing
	}
}
