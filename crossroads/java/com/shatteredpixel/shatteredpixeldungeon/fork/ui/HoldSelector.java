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

package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;

//The map's CellSelector with pressing and holding, as right click doesn't exist on a phone: a hold reaches the
//listener's onHold. Used to be written inside CellSelector, which still calls updateHold() where it did.
public class HoldSelector extends CellSelector {

	//the "button" of the click a hold makes, which CellSelector.onClick sends to onHold
	public static final int HOLD = -2;

	private PointerEvent holdEvent;
	private float holdTime;

	public HoldSelector( DungeonTilemap map ){
		super( map );
	}

	@Override
	protected void updateHold(){
		if (curEvent == null || curEvent.type != PointerEvent.Type.DOWN || curEvent.button != PointerEvent.LEFT
				|| draggingOrPinching()){
			holdEvent = null;
			return;
		}
		if (holdEvent != curEvent){
			holdEvent = curEvent;
			holdTime = 0;
		}
		holdTime += Game.elapsed;
		//while aiming, holding does nothing special: what counts is where the finger is lifted
		if (holdTime < Button.longClick || !enabled || Dungeon.hero == null || !Dungeon.hero.ready
				|| GameScene.interfaceBlockingHero() || !GameScene.freeToSelect()) return;

		PointF at = curEvent.current;
		int id = curEvent.id;
		//so that lifting the finger isn't a tap as well
		reset();
		camera.edgeScroll.set(1);
		if (SPDSettings.vibration()) Game.vibrate( 50 );
		onClick( new PointerEvent( (int)at.x, (int)at.y, id, PointerEvent.Type.UP, HOLD ) );
	}
}
