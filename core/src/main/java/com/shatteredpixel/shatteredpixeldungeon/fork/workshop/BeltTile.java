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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

/** How a belt looks: arrows show which way it goes. */
public class BeltTile extends CustomTilemap {

	{
		texture = "custom/workshop/props.png";
	}

	int way = Belts.EAST;

	@Override
	public Tilemap create(){
		Tilemap v = super.create();
		int[] data = new int[tileW * tileH];
		java.util.Arrays.fill(data, way == Belts.EAST ? 0 : 1);
		v.map(data, tileW);
		return v;
	}

	@Override
	public String name( int tileX, int tileY ){
		return Messages.get(this, "name");
	}

	@Override
	public String desc( int tileX, int tileY ){
		return Messages.get(this, "desc");
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("way", way);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		way = bundle.getInt("way");
	}
}
