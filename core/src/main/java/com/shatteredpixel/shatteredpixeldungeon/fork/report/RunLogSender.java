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

package com.shatteredpixel.shatteredpixeldungeon.fork.report;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;
import com.watabou.utils.GameSettings;

/**
 * Sends the notes of finished runs (RunLog) by themselves, without anything that says who played. The address is a
 * Firebase Realtime Database whose rules only let anyone add new runs, never read or change them, so there is
 * no key to hide in the game (docs/fork/BALANCE.md has the rules). The player is asked once and can change
 * their mind in the run log window. While the address is empty, nothing is asked or sent.
 */
public class RunLogSender {

	//the database's own address, like https://<name>-default-rtdb.firebaseio.com, without a slash at the end
	private static final String DATABASE = "https://crossroads-pixel-dungeon-default-rtdb.firebaseio.com";
	static final int MAX_LENGTH = 40000; //the same limit as in the rules

	private static final String ASKED = "fork_run_log_asked";
	private static final String ALLOWED = "fork_run_log_send";
	private static final int TIMEOUT = 15000;

	private static volatile boolean sending = false;

	public static boolean available(){
		return !DATABASE.isEmpty() && ForkSettings.on(ForkSettings.Feature.RUN_LOG);
	}

	public static boolean allowed(){
		return GameSettings.getBoolean(ALLOWED, false);
	}

	public static void allow( boolean value ){
		GameSettings.put(ASKED, true);
		GameSettings.put(ALLOWED, value);
		if (value) send();
	}

	//TitleScene: asks the first time there is a finished run, then sends what is waiting
	public static void atTitle( Scene title ){
		if (!available()) return;
		if (GameSettings.getBoolean(ASKED, false)){
			send();
		} else if (!RunLog.runs().isEmpty()){
			title.add(new WndOptions(Icons.get(Icons.NEWS), Messages.get(RunLogSender.class, "title"),
					Messages.get(RunLogSender.class, "ask"),
					Messages.get(RunLogSender.class, "yes"), Messages.get(RunLogSender.class, "no")){
				@Override
				protected void onSelect( int index ) {
					allow(index == 0);
				}
			});
		}
	}

	//one at a time, the rest follow when it arrives. With no connection they wait for the next time
	public static synchronized void send(){
		if (sending || !available() || !allowed() || !Game.platform.connectedToUnmeteredNetwork()) return;
		java.util.ArrayList<String> waiting = RunLog.unsent();
		if (waiting.isEmpty()) return;
		final String run = waiting.get(waiting.size() - 1);
		try {
			Net.HttpRequest post = new Net.HttpRequest(Net.HttpMethods.POST);
			post.setUrl(DATABASE + "/runs.json");
			post.setTimeOut(TIMEOUT);
			post.setHeader("Content-Type", "application/json; charset=UTF-8");
			post.setContent(json(run));
			sending = true;
			Gdx.net.sendHttpRequest(post, new Net.HttpResponseListener() {
				@Override
				public void handleHttpResponse( Net.HttpResponse response ) {
					boolean arrived = response.getStatus().getStatusCode() == 200;
					if (arrived) RunLog.markSent(run);
					sending = false;
					if (arrived) send();
				}
				@Override
				public void failed( Throwable t ) {
					sending = false;
				}
				@Override
				public void cancelled() {
					sending = false;
				}
			});
		} catch (Exception e){
			sending = false;
			ShatteredPixelDungeon.reportException(e);
		}
	}

	//Firebase gives every run a key of its own and notes the time it arrived by the server's clock
	static String json( String run ){
		if (run.length() > MAX_LENGTH) run = run.substring(0, MAX_LENGTH);
		StringBuilder sb = new StringBuilder("{\"log\":\"");
		for (int i = 0; i < run.length(); i++){
			char c = run.charAt(i);
			if (c == '"' || c == '\\') sb.append('\\').append(c);
			else if (c < 32 || c > 126) sb.append(String.format(java.util.Locale.ENGLISH, "\\u%04x", (int) c));
			else sb.append(c);
		}
		return sb.append("\",\"at\":{\".sv\":\"timestamp\"}}").toString();
	}
}
