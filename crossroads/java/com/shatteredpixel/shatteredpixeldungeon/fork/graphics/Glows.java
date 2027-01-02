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

package com.shatteredpixel.shatteredpixeldungeon.fork.graphics;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * On High, a soft glow around flames, fire, lava and whatever burns, over the light map: the light spilling past the
 * flame, as bloom does in 3D games. Its size and brightness follow the light's, so it flickers with it. Torches that
 * already carry Shattered's halo (the prison's, the fork's own) get none more.
 */
public class Glows extends Group {

	private static final int MAX = 60;

	private final LightMap map;
	private final ArrayList<Halo> pool = new ArrayList<>();
	private final HashSet<Integer> blocks = new HashSet<>();

	//which 3x3 block of the map a cell is in
	public static int block( int x, int y ){
		return (y / 3) * 4096 + x / 3;
	}

	public Glows( LightMap map ){
		this.map = map;
	}

	@Override
	public void update() {
		super.update();
		int used = 0;
		boolean on = GraphicsSettings.quality() == GraphicsSettings.Quality.HIGH && map.visible;
		if (on){
			blocks.clear();
			List<LightField.Light> lights = map.lights();
			for (LightField.Light l : lights){
				if (!l.glow || used >= MAX) continue;
				int cell = (int) l.baseX + ((int) l.baseY) * Dungeon.level.width();
				if (cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.heroFOV[cell]) continue;
				//one glow for each 3x3 block: a field of fire or lava gets a few, not a sheet of them
				if (!blocks.add(block((int) l.baseX, (int) l.baseY))) continue;
				Halo h = used < pool.size() ? pool.get(used) : add(new Halo());
				if (used >= pool.size()) pool.add(h);
				used++;
				h.hardlight(((int) (l.r * 255) << 16) | ((int) (l.g * 255) << 8) | (int) (l.b * 255));
				h.radius(DungeonTilemap.SIZE * (0.55f + 0.12f * l.radius));
				h.alpha(Math.min(0.5f, 0.35f * l.power));
				h.point(l.x * DungeonTilemap.SIZE, (l.y - l.glowUp) * DungeonTilemap.SIZE);
				h.visible = true;
			}
		}
		for (int i = used; i < pool.size(); i++) pool.get(i).visible = false;
	}

	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
	}

	private Halo add( Halo h ){
		super.add(h);
		return h;
	}
}
