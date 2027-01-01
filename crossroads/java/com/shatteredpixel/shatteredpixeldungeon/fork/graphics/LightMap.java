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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.nio.ByteBuffer;
import java.util.ArrayList;

/**
 * Light and shadow on the screen: one small picture over the whole floor, 4 pixels a cell on High and 2 on Low
 * ({@link LightField}, which casts the rays), that the graphics card stretches smoothly and multiplies with what is under
 * it. A value of 128 leaves a pixel as it was, less darkens it, more brightens it up to twice, so flames can light their
 * surroundings past Shattered's own colours.
 *
 * It goes over the floor, the creatures and the walls (they are all lit, and all in each other's shadows), and under
 * flames, sparks, gases and the fog of war, which keep their own glow. The picture is only made again when something
 * changed (a light, a flame's flicker, a creature moving, a door), at most ten times a second on Low and thirty on High. It works with OpenGL
 * ES 2, like all of the game: no shader of its own, only a blending mode.
 */
public class LightMap extends Image {

	//ten pictures a second on Low; on High thirty, so shadows glide after creatures that walk
	private static final float STEP_LOW = 0.1f, STEP_HIGH = 1f / 30f;

	//the light map of the floor on the screen, for the water's glints and the glows
	public static LightMap current;

	private final String key = "fork_LightMap@" + System.identityHashCode(this);
	private final Level level;
	private LightField field;
	private int texW, texH;
	private final ArrayList<LightField.Light> lights = new ArrayList<>();
	private final ArrayList<LightField.Occluder> things = new ArrayList<>();

	private float wait = 0, time = 0;
	private long shown = Long.MIN_VALUE;

	public LightMap( Level level ){
		super();
		this.level = level;
		visible = GraphicsSettings.on();
		make(texelsPerCell());
		current = this;
	}

	static int texelsPerCell(){
		return GraphicsSettings.quality() == GraphicsSettings.Quality.HIGH ? 4 : LightField.PX;
	}

	//the field and its picture, at a number of texels a cell
	private void make( int px ){
		field = new LightField(level.width(), level.height(), px);
		int w2 = 1, h2 = 1;
		while (w2 < field.texW) w2 <<= 1;
		while (h2 < field.texH) h2 <<= 1;
		texW = w2;
		texH = h2;
		TextureCache.remove(key);
		texture(TextureCache.create(key, texW, texH));
		Pixmap p = texture.bitmap;
		p.setBlending(Pixmap.Blending.None);
		p.setColor(0x808080FF); //as Shattered draws it
		p.fill();
		texture.bitmap(p);
		float size = DungeonTilemap.SIZE / (float) px;
		scale.set(size, size);
		shown = Long.MIN_VALUE;
	}

	@Override
	public void update() {
		super.update();
		visible = GraphicsSettings.on() && Dungeon.level == level;
		if (!visible) return;
		watchFrames();
		time += Game.elapsed;
		if ((wait -= Game.elapsed) > 0) return;
		wait = GraphicsSettings.quality() == GraphicsSettings.Quality.HIGH ? STEP_HIGH : STEP_LOW;
		refresh();
	}

	//makes the picture again if something changed; true if it did
	public boolean refresh(){
		if (texelsPerCell() != field.px) make(texelsPerCell());
		boolean high = GraphicsSettings.quality() == GraphicsSettings.Quality.HIGH;
		lights.clear();
		things.clear();
		LightSources.collect(level, Dungeon.hero, lights, true, time);
		LightSources.occluders(level, Dungeon.hero, things, high);
		int ambient = LightSources.ambientColor(level);
		float ambientLevel = LightSources.ambientLevel(level);

		long sig = ambient * 31L + Float.floatToIntBits(ambientLevel);
		for (LightField.Light l : lights){
			sig = sig * 131 + l.from;
			sig = sig * 131 + Math.round(l.power * 64);
			sig = sig * 131 + Math.round(l.x * 16) * 977 + Math.round(l.y * 16);
		}
		for (LightField.Occluder o : things) sig = sig * 131 + Math.round(o.x * 8) * 977 + Math.round(o.y * 8);
		sig = sig * 131 + checksum(level.losBlocking);
		shadowLights = new ArrayList<>(lights);
		if (sig == shown) return false;
		shown = sig;

		field.compute(level.losBlocking, ambient, ambientLevel, lights, things);
		write();
		return true;
	}

	private static long checksum( boolean[] blocking ){
		long h = 7;
		for (int i = 0; i < blocking.length; i++) if (blocking[i]) h = h * 31 + i;
		return h;
	}

	private void write(){
		Pixmap p = texture.bitmap;
		ByteBuffer px = p.getPixels();
		for (int y = 0; y < field.texH; y++){
			int row = y * field.texW;
			px.position(y * texW * 4);
			for (int x = 0; x < field.texW; x++){
				px.put((byte) LightField.toByte(field.r[row + x]));
				px.put((byte) LightField.toByte(field.g[row + x]));
				px.put((byte) LightField.toByte(field.b[row + x]));
				px.put((byte) 0xFF);
			}
		}
		px.position(0);
		texture.bitmap(p);
	}

	//for checks: the value of the picture at a texel, 128 being as Shattered draws it
	public int red( int x, int y ){
		return (texture.bitmap.getPixel(x, y) >>> 24) & 0xFF;
	}

	public LightField field(){
		return field;
	}

	private java.util.List<LightField.Light> shadowLights = new ArrayList<>();

	//the lights as they were last worked out, with their flicker
	public java.util.List<LightField.Light> lights(){
		return shadowLights;
	}

	// *** the game drawing slowly ***

	private float watched = 0, slowFor = 0;

	//five seconds in a row under 28 frames a second: automatic comes one step down (GraphicsSettings.slow)
	private void watchFrames(){
		float e = Game.elapsed;
		if (e <= 0 || e > 0.5f) return; //paused, or back from the background
		watched += e;
		if (watched < 3f) return; //a new floor loads its pictures first
		slowFor = e > 1f / 28f ? slowFor + e : 0;
		if (slowFor > 5f){
			slowFor = 0;
			GraphicsSettings.slow();
		}
	}

	@Override
	public void draw() {
		if (!visible) return;
		//result = picture x light x 2: 128 leaves it, 255 doubles it
		Gdx.gl.glBlendFunc(GL20.GL_DST_COLOR, GL20.GL_SRC_COLOR);
		super.draw();
		Blending.setNormalMode();
	}

	@Override
	public void destroy() {
		super.destroy();
		TextureCache.remove(key);
		if (current == this) current = null;
	}
}
