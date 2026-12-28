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
package com.shatteredpixel.shatteredpixeldungeon.fork.lantern;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonItems;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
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

/**
 * Lantern Night's last floor: a store room to get ready in, lit, and above it the den where Nian keeps the year's
 * own animal on its horn. Four red lanterns stand in the den's corners, out until somebody lights them.
 */
public class NianDen extends EchoLevel {

	static final int W = 21, H = 33, DOOR = 23;
	//the den's four red lanterns, and the two that light the store room
	static final int[] CORNERS = { at(3, 3), at(W - 4, 3), at(3, DOOR - 3), at(W - 4, DOOR - 3) };
	static final int[] ROOM = { at(5, DOOR + 3), at(W - 6, DOOR + 3) };

	private boolean started = false, won = false;

	{
		viewDistance = LanternNight.DARK;
		color1 = 0x5a1a14;
		color2 = 0xf0c050;
	}

	static int at( int x, int y ){
		return x + y*W;
	}

	@Override
	public String tilesTex(){
		return "custom/lantern/tiles_den.png";
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_HALLS;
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
		Painter.fill(this, 3, 4, W - 6, DOOR - 8, Terrain.EMPTY_SP);
		//pillars to duck behind when it crouches
		for (int[] p : new int[][]{{6, 8}, {W - 7, 8}, {6, 15}, {W - 7, 15}}) map[at(p[0], p[1])] = Terrain.STATUE;
		//water, to put out a fire
		Painter.fill(this, W/2 - 1, 17, 3, 2, Terrain.WATER);
		for (int c : CORNERS) RedLanterns.put(this, c, false);
		//the store room
		Painter.fill(this, 4, DOOR + 1, W - 8, H - DOOR - 2, Terrain.EMPTY_SP);
		map[at(W/2, DOOR)] = Terrain.DOOR;
		for (int c : ROOM) RedLanterns.put(this, c, true);
		int in = at(W/2, H - 3);
		map[in] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, in, LevelTransition.Type.REGULAR_ENTRANCE,
				Dungeon.depth - 2, LanternNight.BRANCH, LevelTransition.Type.REGULAR_EXIT));
		return true;
	}

	@Override
	public int bossCell(){
		return at(W/2, 7);
	}

	@Override
	protected void createMobs(){
		LanternProps.CagedSpirit year = new LanternProps.CagedSpirit();
		year.animal = LanternNight.year();
		year.held = true;
		year.pos = at(W/2, 2);
		mobs.add(year);
		LanternProps.Hearth hearth = new LanternProps.Hearth();
		hearth.pos = at(W - 6, DOOR + 5);
		mobs.add(hearth);
	}

	@Override
	protected void createItems(){
		Item[] shelf = { new PotionOfHealing().quantity(2), new ScrollOfUpgrade(), new LanternItems.LampOil().quantity(2),
				new SeasonItems.Firecrackers().quantity(4), new LanternItems.RedEnvelope(), new LanternItems.Flour(),
				new LanternItems.Filling().kind(LanternItems.Filling.Kind.SESAME),
				Generator.randomUsingDefaults(Generator.Category.POTION), StreetLevel.sound(Generator.randomMissile(1)) };
		for (int i = 0; i < shelf.length; i++) drop(shelf[i], at(W/2 - 4 + i, DOOR + 6));
	}

	//it comes out when the hero walks into the den
	@Override
	public void occupyCell( Char ch ){
		super.occupyCell(ch);
		if (started || ch != Dungeon.hero || Dungeon.level != this || ch.pos/W >= DOOR) return;
		started = true;
		Nian nian = new Nian();
		nian.pos = bossCell();
		nian.state = nian.HUNTING;
		GameScene.add(nian, 1f);
		nian.notice();
		BossHealthBar.assignBoss(nian);
		playLevelMusic();
	}

	boolean isWon(){
		return won;
	}

	void won(){
		if (won) return;
		won = true;
		boolean first = LanternNight.wins() == 0;
		for (Mob m : mobs.toArray(new Mob[0])){
			if (m instanceof LanternMobs.Cub && m.isAlive()){
				m.destroy();
				if (m.sprite != null) m.sprite.die();
			}
		}
		for (Mob m : mobs.toArray(new Mob[0])){
			if (m instanceof LanternProps.CagedSpirit && ((LanternProps.CagedSpirit) m).held){
				((LanternProps.CagedSpirit) m).open(false);
			}
		}
		LanternNight.won();
		GLog.p(Messages.get(LanternNight.class, LanternNight.night() ? "won_night" : "won", LanternNight.year().title()));
		if (first) GLog.p(Messages.get(LanternNight.class, "night_open"));
		//Lin comes up the stairs to see the year turn
		LanternProps.Lin lin = new LanternProps.Lin();
		lin.pos = at(W/2, DOOR - 1);
		if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(lin.pos) != null) lin.pos = at(W/2 + 1, DOOR - 1);
		GameScene.add(lin);
		playLevelMusic();
		LanternScenes.ending();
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
