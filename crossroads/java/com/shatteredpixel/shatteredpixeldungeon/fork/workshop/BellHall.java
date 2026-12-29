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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;

/** The workshop's last floor: a store room to get ready in, and above it the hall where Krampus keeps Santa and the bell. */
public class BellHall extends EchoLevel {

	private static final int W = 21, H = 33, DOOR = 23;
	//the two fires, one on each side
	static final int[] FIRES = { 2 + 11*W, W - 3 + 11*W };

	private boolean started = false, won = false;

	private static int at( int x, int y ){
		return x + y*W;
	}

	@Override
	public String tilesTex(){
		return "custom/workshop/tiles_hall.png";
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public void playLevelMusic(){
		Music.INSTANCE.play(started && !won ? Assets.Music.CITY_BOSS : Assets.Music.CITY_TENSE, true);
	}

	@Override
	protected boolean build(){
		setSize(W, H);
		transitions.clear();
		Painter.fill(this, 0, 0, W, H, Terrain.WALL);
		Painter.fill(this, 1, 1, W - 2, DOOR - 1, Terrain.EMPTY);
		Painter.fill(this, 2, 2, W - 4, DOOR - 3, Terrain.EMPTY_SP);
		Painter.fill(this, 4, 4, W - 8, DOOR - 7, Terrain.EMPTY);
		//something to hide from the chain behind
		for (int[] p : new int[][]{{5, 7}, {W - 6, 7}, {5, 15}, {W - 6, 15}}) map[at(p[0], p[1])] = Terrain.STATUE;
		//and somewhere to put yourself out
		Painter.fill(this, W/2 - 1, 16, 3, 2, Terrain.WATER);
		for (int f : FIRES) Stove.put(this, f, true);
		for (int f : FIRES) map[f] = Terrain.CUSTOM_DECO;
		//the store room
		Painter.fill(this, 4, DOOR + 1, W - 8, H - DOOR - 2, Terrain.EMPTY_SP);
		map[at(W/2, DOOR)] = Terrain.DOOR;
		map[at(5, DOOR + 2)] = Terrain.ALCHEMY;
		int well = at(W - 6, DOOR + 2);
		map[well] = Terrain.WELL;
		Blob.seed(well, 1, WaterOfHealth.class, this);
		int in = at(W/2, H - 3);
		map[in] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, in, LevelTransition.Type.REGULAR_ENTRANCE,
				Dungeon.depth - 2, Workshop.BRANCH, LevelTransition.Type.REGULAR_EXIT));
		return true;
	}

	@Override
	public int bossCell(){
		return at(W/2, 7);
	}

	@Override
	protected void createMobs(){
		WorkshopProps.Santa santa = new WorkshopProps.Santa();
		santa.pos = at(W/2, 2);
		mobs.add(santa);
		WorkshopMobs.Bell bell = new WorkshopMobs.Bell();
		bell.pos = at(W/2 + 4, 4);
		mobs.add(bell);
	}

	@Override
	protected void createItems(){
		Item[] shelf = { new PotionOfHealing().quantity(2), new ScrollOfUpgrade(), new Food(),
				Generator.randomUsingDefaults(Generator.Category.POTION), Generator.randomUsingDefaults(Generator.Category.SCROLL),
				Generator.randomUsingDefaults(Generator.Category.STONE), WorkshopLevel.sound(Generator.randomMissile(1)) };
		for (int i = 0; i < shelf.length; i++) drop(shelf[i], at(W/2 - 3 + i, DOOR + 4));
	}

	//he shows up when the hero walks into the hall
	@Override
	public void occupyCell( Char ch ){
		super.occupyCell(ch);
		if (started || ch != Dungeon.hero || Dungeon.level != this || ch.pos/W >= DOOR) return;
		started = true;
		Krampus krampus = new Krampus();
		krampus.pos = bossCell();
		krampus.state = krampus.HUNTING;
		GameScene.add(krampus, 1f);
		krampus.notice();
		BossHealthBar.assignBoss(krampus);
		playLevelMusic();
	}

	void won(){
		if (won) return;
		won = true;
		boolean first = Workshop.wins() == 0;
		for (Mob m : mobs.toArray(new Mob[0])){
			if (m instanceof WorkshopMobs.Bell && m.isAlive()){
				m.destroy();
				if (m.sprite != null) m.sprite.die();
			}
			if (m instanceof WorkshopProps.Santa) ((WorkshopProps.Santa) m).open();
		}
		WorkshopMobs.Bell.toysStop();
		Workshop.won();
		GLog.p(Messages.get(Workshop.class, Workshop.night() ? "won_night" : "won"));
		if (first) GLog.p(Messages.get(Workshop.class, "night_open"));
		playLevelMusic();
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("started", started);
		bundle.put("won", won);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		started = bundle.getBoolean("started");
		won = bundle.getBoolean("won");
	}
}
