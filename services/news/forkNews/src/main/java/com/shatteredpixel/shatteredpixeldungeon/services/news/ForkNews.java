/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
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

package com.shatteredpixel.shatteredpixeldungeon.services.news;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.watabou.noosa.Game;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.TimeZone;

//fork: the news are the fork's own GitHub Releases, one article per version
public class ForkNews extends NewsService {

	//by id, so that renaming the repository doesn't matter
	private static final String RELEASES = "https://api.github.com/repositories/1501985787/releases?per_page=15";

	@Override
	public void checkForArticles(boolean useMetered, boolean preferHTTPS, final NewsResultCallback callback) {

		if (!useMetered && !Game.platform.connectedToUnmeteredNetwork()){
			callback.onConnectionFailed();
			return;
		}

		Net.HttpRequest httpGet = new Net.HttpRequest(Net.HttpMethods.GET);
		httpGet.setUrl(RELEASES);
		httpGet.setHeader("Accept", "application/vnd.github+json");

		Gdx.net.sendHttpRequest(httpGet, new Net.HttpResponseListener() {
			@Override
			public void handleHttpResponse(Net.HttpResponse httpResponse) {
				try {
					if (httpResponse.getStatus().getStatusCode() != 200){
						callback.onConnectionFailed();
						return;
					}
					callback.onArticlesFound(parse(httpResponse.getResultAsString()));
				} catch (Exception e) {
					Game.reportException(e);
					callback.onConnectionFailed();
				}
			}

			@Override
			public void failed(Throwable t) {
				callback.onConnectionFailed();
			}

			@Override
			public void cancelled() {
				callback.onConnectionFailed();
			}
		});
	}

	//a release's first line is the title of the change, everything after "---" is build info
	public static ArrayList<NewsArticle> parse( String json ) throws ParseException {
		SimpleDateFormat dates = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ENGLISH);
		dates.setTimeZone(TimeZone.getTimeZone("UTC"));

		ArrayList<NewsArticle> articles = new ArrayList<>();
		for (JsonValue release = new JsonReader().parse(json).child; release != null; release = release.next){
			//builds between versions, which the updater doesn't offer either
			if (release.getBoolean("prerelease", false)) continue;
			String build = release.getString("name", "");
			String body = release.getString("body", "").replace("\r", "");
			int end = body.indexOf("\n---");
			if (end >= 0) body = body.substring(0, end);
			body = body.trim();

			NewsArticle article = new NewsArticle();
			//drops the pull request number, as in "Some change (#12)"
			article.title = body.split("\n")[0].replaceAll("\\s*\\(#[0-9]+\\)$", "").trim();
			if (article.title.isEmpty()) article.title = build;
			//release names have our version since v1.8.1, as in "v1.8.1, build 270", and "Beta" before it since v2.4
			else if (build.matches("(Beta )?v[0-9].*")) article.title = build.split(",")[0].replace("Beta ", "") + ": " + article.title;
			//article text can use _ for highlighting, which plain text never means to
			article.summary = (body.isEmpty() ? "" : body.replace("_", " ") + "\n\n") + build;
			article.date = dates.parse(release.getString("published_at"));
			article.URL = release.getString("html_url");
			article.icon = "ICON: CHANGES";
			articles.add(article);
		}
		return articles;
	}
}
