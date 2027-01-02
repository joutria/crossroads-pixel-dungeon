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
import com.watabou.noosa.Camera;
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
 *
 * On phones (PhoneBudget, Jan 1 2027): only the screen's lights are worked out, only the rows that changed go to the
 * graphics card, and a phone slower than the budget gets fewer pictures a second instead of less light.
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
	//phone tuning: what each picture costs on average, in seconds (PhoneBudget), the bytes last sent to the graphics card,
	//and whether the next picture must be sent whole
	private float cost = 0;
	private byte[] sent = new byte[0], fresh = new byte[0];
	private boolean whole = true;
	//cells around the screen that are still worked out, so a light just past its edge is ready when the screen moves
	static final int MARGIN = 3;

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
		sent = new byte[field.texW * field.texH * 4];
		fresh = new byte[sent.length];
		whole = true;
	}

	@Override
	public void update() {
		super.update();
		visible = GraphicsSettings.on() && Dungeon.level == level;
		if (!visible) return;
		watchFrames();
		time += Game.elapsed;
		if ((wait -= Game.elapsed) > 0) return;
		long t0 = System.nanoTime();
		refresh();
		cost = PhoneBudget.average(cost, (System.nanoTime() - t0) / 1e9f);
		//a phone that takes longer than the budget gets fewer pictures a second, not less light
		wait = PhoneBudget.step(GraphicsSettings.quality() == GraphicsSettings.Quality.HIGH ? STEP_HIGH : STEP_LOW, cost);
	}

	//what a picture costs on average here, in seconds
	public float cost(){
		return cost;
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
		sig = sig * 131 + view();
		sig = sig * 131 + checksum(level.losBlocking);
		shadowLights = new ArrayList<>(lights);
		if (sig == shown) return false;
		shown = sig;

		field.compute(level.losBlocking, ambient, ambientLevel, lights, things);
		write();
		return true;
	}

	//only what the screen shows, and MARGIN cells around it, gets its lights (a whole floor is 2 to 4 screens);
	//returns where that is, for the signature
	private long view(){
		Camera c = Camera.main;
		if (c == null || c.scroll == null || c.width <= 0 || c.height <= 0){
			field.viewAll();
			return 0;
		}
		int x0 = (int) Math.floor(c.scroll.x / DungeonTilemap.SIZE) - MARGIN;
		int y0 = (int) Math.floor(c.scroll.y / DungeonTilemap.SIZE) - MARGIN;
		int x1 = (int) Math.ceil((c.scroll.x + c.width) / DungeonTilemap.SIZE) + MARGIN;
		int y1 = (int) Math.ceil((c.scroll.y + c.height) / DungeonTilemap.SIZE) + MARGIN;
		field.view(x0, y0, x1, y1);
		return ((x0 * 4099L + y0) * 4099L + x1) * 4099L + y1;
	}

	private static long checksum( boolean[] blocking ){
		long h = 7;
		for (int i = 0; i < blocking.length; i++) if (blocking[i]) h = h * 31 + i;
		return h;
	}

	//the field as bytes for the texture, a row of field.texW texels after another, red, green, blue and 255
	public static void bytes( LightField field, byte[] out ){
		bytes(field, out, 0, field.texH - 1);
	}

	//only rows from to to (both in)
	static void bytes( LightField field, byte[] out, int from, int to ){
		int n = (to + 1) * field.texW, o = from * field.texW * 4;
		float[] r = field.r, g = field.g, b = field.b;
		for (int t = from * field.texW; t < n; t++){
			out[o++] = (byte) LightField.fastByte(r[t]);
			out[o++] = (byte) LightField.fastByte(g[t]);
			out[o++] = (byte) LightField.fastByte(b[t]);
			out[o++] = (byte) 0xFF;
		}
	}

	//sends the graphics card only the rows that changed since the last picture, into the texture it already has: a
	//flame flickering in a corner is a few rows, not the whole floor again (phone tuning)
	private void write(){
		//only the rows of the screen and its margin: the rest keeps what it had, and is made again when the screen comes
		int from = whole ? 0 : field.rowFrom(), to = whole ? field.texH - 1 : field.rowTo();
		bytes(field, fresh, from, to);
		int row = field.texW * 4, first = -1, last = -1;
		for (int y = from; y <= to; y++){
			int o = y * row;
			boolean same = !whole;
			for (int i = o; same && i < o + row; i++) if (fresh[i] != sent[i]) same = false;
			if (same) continue;
			if (first < 0) first = y;
			last = y;
		}
		rows = first < 0 ? 0 : last - first + 1;
		if (first < 0) return;
		System.arraycopy(fresh, first * row, sent, first * row, (last - first + 1) * row);

		Pixmap p = texture.bitmap;
		ByteBuffer px = p.getPixels();
		for (int y = first; y <= last; y++){
			px.position(y * texW * 4);
			px.put(sent, y * row, row);
		}
		px.position(0);
		if (whole || texture.id == -1){
			whole = false;
			texture.bitmap(p);
			return;
		}
		texture.bind();
		px.position(first * texW * 4);
		Gdx.gl.glTexSubImage2D(GL20.GL_TEXTURE_2D, 0, 0, first, texW, last - first + 1, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, px);
		px.position(0);
	}

	private int rows = 0;

	//for checks: how many rows of the texture the last picture sent
	public int rowsSent(){
		return rows;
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

	//what casts shadows, as it was last worked out
	public java.util.List<LightField.Occluder> things(){
		return things;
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
