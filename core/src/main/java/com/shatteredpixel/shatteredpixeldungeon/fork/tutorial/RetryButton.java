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

package com.shatteredpixel.shatteredpixeldungeon.fork.tutorial;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.FileUtils;

import java.io.IOException;

/**
 * Puts the current room of the tutorial back as it was when the hero came in: the whole game is saved then,
 * next to the run's own save, and loaded again when asked. A room that began before there was this button is made anew. It sits beside the abilities button.
 */
public class RetryButton extends Tag {

	private static final int COLOR = 0x5C6B7A;

	private static RetryButton instance;

	private Image icon;

	private RetryButton(){
		super(COLOR);
		setColor(COLOR); //a tag stays black until then
		instance = this;
		setSize(SIZE, SIZE);
	}

	//GameScene.create
	public static void add( Group scene, Camera camera ){
		if (Tutorial.level() == null) return;
		RetryButton button = new RetryButton();
		button.camera = camera;
		scene.add(button);
	}

	public static boolean shown(){
		return instance != null && Tutorial.in();
	}

	//ForkUi.placeStyleTag: in the row of the tag below top, beside as many tags as there are in it
	public static void place( float left, float top, float width, boolean flipped, int beside ){
		if (!shown()) return;
		float x = flipped ? left + width + (beside - 1)*SIZE : left - beside*SIZE;
		instance.setRect(x, top, SIZE, SIZE);
		instance.flip(flipped);
	}

	@Override
	protected void createChildren(){
		super.createChildren();
		icon = Icons.get(Icons.REPEAT);
		add(icon);
	}

	@Override
	protected synchronized void layout(){
		super.layout();
		if (icon == null) return;
		icon.x = x + (width - icon.width())/2f;
		icon.y = y + (height - icon.height())/2f;
		PixelScene.align(icon);
	}

	@Override
	public synchronized void update(){
		super.update();
		TutorialLevel level = Tutorial.level();
		//only while the hero waits for orders: nothing else is changing then
		if (level != null && level.toKeep() && Dungeon.hero != null && Dungeon.hero.ready) keep(level);
	}

	@Override
	public synchronized void destroy(){
		super.destroy();
		if (instance == this) instance = null;
	}

	@Override
	protected String hoverText(){
		return Messages.get(Tutorial.class, "retry_title");
	}

	@Override
	protected void onClick(){
		if (Dungeon.hero == null || !Dungeon.hero.ready) return;
		GameScene.show(new WndOptions(Icons.get(Icons.REPEAT), Messages.get(Tutorial.class, "retry_title"),
				Messages.get(Tutorial.class, "retry"),
				Messages.get(Tutorial.class, "retry_yes"), Messages.get(Tutorial.class, "retry_no")){
			@Override
			protected void onSelect( int index ){
				if (index == 0) retry();
			}
		});
	}

	// ---- the two saves ----

	//not named like the floors of the run, whose number is read from the name
	private static String copyOfGame( int floor ){
		return GamesInProgress.gameFolder(GamesInProgress.curSlot) + "/retry-game" + floor + ".dat";
	}

	private static String copyOfLevel( int floor ){
		return GamesInProgress.gameFolder(GamesInProgress.curSlot) + "/retry-level" + floor + ".dat";
	}

	private static String level(){
		return GamesInProgress.depthFile(GamesInProgress.curSlot, Dungeon.depth, Dungeon.branch);
	}

	private static void copy( String from, String to ) throws IOException {
		FileUtils.bundleToFile(to, FileUtils.bundleFromFile(from));
	}

	private static void keep( TutorialLevel level ){
		level.keep();
		try {
			Dungeon.saveAll();
			copy(GamesInProgress.gameFile(GamesInProgress.curSlot), copyOfGame(Dungeon.depth));
			copy(level(), copyOfLevel(Dungeon.depth));
		} catch (IOException e){
			ShatteredPixelDungeon.reportException(e);
		}
	}

	static void retry(){
		TutorialLevel level = Tutorial.level();
		if (level == null) return;
		try {
			if (level.isKept() && FileUtils.fileExists(copyOfLevel(Dungeon.depth)) && FileUtils.fileExists(copyOfGame(Dungeon.depth))){
				copy(copyOfLevel(Dungeon.depth), level());
				copy(copyOfGame(Dungeon.depth), GamesInProgress.gameFile(GamesInProgress.curSlot));
			} else {
				//the hero was already in this room before its start could be kept
				level.remake();
				Dungeon.saveAll();
			}
		} catch (IOException e){
			ShatteredPixelDungeon.reportException(e);
			return;
		}
		ActionIndicator.clearAction();
		InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
		Game.switchScene(InterlevelScene.class);
	}

	//Tutorial.leave
	static void forget(){
		for (int floor = 1; floor <= Tutorial.FLOORS; floor++){
			FileUtils.deleteFile(copyOfGame(floor));
			FileUtils.deleteFile(copyOfLevel(floor));
		}
	}
}
