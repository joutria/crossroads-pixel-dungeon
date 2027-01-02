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

import java.util.HashMap;
import java.util.List;

/**
 * The light of a floor, worked out by casting rays, and never drawn: {@link LightMap} puts it on the screen.
 *
 * Each cell has {@link #px}x{@link #px} values of red, green and blue ("texels"), where 1 leaves the picture as
 * Shattered draws it, less darkens it and more brightens it (up to 2). The floor starts at its region's ambient light,
 * and each light adds its colour to every texel that a straight ray from the light reaches (Jose, Jan 1 2027: "You may
 * need to implement ray casting tech"):
 *
 * - Walls: the ray walks the grid from the light to the texel, cell by cell (a DDA walk, as in Wolfenstein-style ray
 *   casting), and stops at the first cell that blocks sight. The texel's own cell may block: that is a wall's face
 *   being lit. Where the ray passes exactly between two cells it checks both, so light never slips through a corner.
 *   Which texels a light reaches past the walls is kept until a door opens or a wall falls, so flickering costs nothing here.
 * - Things: creatures, items, tall grass and obstacles are small discs ({@link Occluder}). A texel behind a disc, inside
 *   the cone the disc makes from the light, gets less of that light: so each thing casts its shadow away from each light
 *   that reaches it, as long as the light's reach, onto the floor and up the walls behind it. The cone's edges are soft,
 *   and a shadow thins as it gets farther from what casts it. Other lights still reach that texel, so a shadow from a
 *   torch is lit by the hero's light, as it should be.
 */
public class LightField {

	//texels a cell by default (Low); High uses 4
	public static final int PX = 2;

	public static class Light {
		//where its light is seen from: a torch on a wall shines from the floor in front of it
		public final int from;
		//its centre, in cells: a flame that flickers moves it a little, and the shadows with it
		public float x, y;
		public final float baseX, baseY;
		public final float radius, r, g, b;
		public float power;
		public final float basePower;
		public final boolean flickers;
		//creatures, items, tall grass and obstacles cast shadows away from it (Occluder)
		public boolean shadows;
		//how high above the floor it is, in cells: a thing taller than the light casts its shadow to the end of the
		//light's reach, a shorter one a shadow as long as its height and the light's make it
		public float height = 1f;
		//a soft glow around it on High (Glows); how far above (x, y) the flame is, in cells
		public boolean glow;
		public float glowUp;

		public Light( int from, float x, float y, float radius, int rgb, float power, boolean flickers ){
			this.from = from;
			this.x = baseX = x;
			this.y = baseY = y;
			this.radius = radius;
			this.r = ((rgb >> 16) & 0xFF) / 255f;
			this.g = ((rgb >> 8) & 0xFF) / 255f;
			this.b = (rgb & 0xFF) / 255f;
			this.power = basePower = power;
			this.flickers = flickers;
		}

		public Light casting(){
			shadows = true;
			return this;
		}

		public Light high( float height ){
			this.height = height;
			return this;
		}

		public Light glowing( float up ){
			glow = true;
			glowUp = up;
			return this;
		}

		long key(){
			return (((long) from << 8) | (int) Math.ceil(radius)) * 1_000_003L
					+ Math.round(baseX * 64) * 4099L + Math.round(baseY * 64);
		}

		//how much of it reaches a point, in cells, not counting walls
		public float reach( float px, float py ){
			float dx = px - x, dy = py - y;
			float d2 = (dx * dx + dy * dy) / (radius * radius);
			return d2 >= 1f ? 0f : (1f - d2) * (1f - d2) * power;
		}
	}

	//something that casts a shadow: a disc on the floor, in cells
	public static class Occluder {
		public final float x, y, radius, strength;
		//how tall it is, in cells: a rat's shadow is short, a statue's runs to the wall
		public final float height;

		public Occluder( float x, float y, float radius, float strength ){
			this(x, y, radius, strength, 1f);
		}

		public Occluder( float x, float y, float radius, float strength, float height ){
			this.x = x;
			this.y = y;
			this.radius = radius;
			this.strength = strength;
			this.height = height;
		}
	}

	public final int width, height, px, texW, texH;
	public final float[] r, g, b;

	private final HashMap<Long, int[]> reached = new HashMap<>();
	//only lights that reach this rectangle, in cells, are worked out: the screen and a margin (phone tuning)
	private boolean viewed = false;
	private float vx0, vy0, vx1, vy1;
	private long blockingSum = Long.MIN_VALUE;
	private boolean[] walls;
	private int[] scratch;
	private float[] cone = new float[0];

	public LightField( int width, int height ){
		this(width, height, PX);
	}

	public LightField( int width, int height, int px ){
		this.width = width;
		this.height = height;
		this.px = px;
		texW = width * px;
		texH = height * px;
		r = new float[texW * texH];
		g = new float[texW * texH];
		b = new float[texW * texH];
		walls = new boolean[width * height];
	}

	public void compute( boolean[] blocking, int ambient, float ambientLevel, List<Light> lights ){
		compute(blocking, ambient, ambientLevel, lights, java.util.Collections.<Occluder>emptyList());
	}

	public void compute( boolean[] blocking, int ambient, float ambientLevel, List<Light> lights, List<Occluder> things ){
		walls(blocking);

		float ar = ((ambient >> 16) & 0xFF) / 255f * ambientLevel;
		float ag = ((ambient >> 8) & 0xFF) / 255f * ambientLevel;
		float ab = (ambient & 0xFF) / 255f * ambientLevel;
		java.util.Arrays.fill(r, ar);
		java.util.Arrays.fill(g, ag);
		java.util.Arrays.fill(b, ab);

		//kept from one picture to the next: no garbage 30 times a second
		if (cone.length < things.size() * CONE) cone = new float[things.size() * CONE];
		for (Light l : lights){
			if (l.power <= 0 || l.from < 0 || l.from >= width * height) continue;
			if (!seen(l)) continue;
			int[] texels = reached.get(l.key());
			if (texels == null){
				texels = cast(l);
				reached.put(l.key(), texels);
			}
			int n = l.shadows ? cones(l, things, cone) : 0;
			float r2 = l.radius * l.radius;
			for (int t : texels){
				float tx = (t % texW + 0.5f) / px, ty = (t / texW + 0.5f) / px;
				float dx = tx - l.x, dy = ty - l.y;
				float d2 = (dx * dx + dy * dy) / r2;
				if (d2 >= 1f) continue;
				float f = (1f - d2) * (1f - d2) * l.power;
				for (int i = 0; i < n; i++) f *= shade(cone, i, dx, dy);
				r[t] += l.r * f;
				g[t] += l.g * f;
				b[t] += l.b * f;
			}
		}
	}

	//what stops the rays; what each light reaches is forgotten when it changes
	void walls( boolean[] blocking ){
		long sum = checksum(blocking);
		if (sum != blockingSum){
			reached.clear();
			blockingSum = sum;
			//the edge of the map is closed, so no ray ever walks off it
			System.arraycopy(blocking, 0, walls, 0, walls.length);
			for (int x = 0; x < width; x++) walls[x] = walls[(height - 1) * width + x] = true;
			for (int y = 0; y < height; y++) walls[y * width] = walls[y * width + width - 1] = true;
		}
	}

	/**
	 * Whether light from a height on the map (in cells) falls on the face of a wall in a row. Walls are seen from the front:
	 * the picture of a wall with floor below it is its front, so light from behind it, or from beside it, doesn't reach it.
	 * Any other wall is seen from above, and face is false.
	 */
	static boolean facing( float y, int row, boolean face ){
		return !face || y >= row + 1;
	}

	private boolean face( int x, int y ){
		return walls[y * width + x] && y + 1 < height && !walls[(y + 1) * width + x];
	}

	//lights only for this rectangle, in cells (what the screen shows and a margin); the rest of the floor keeps its
	//ambient light until the screen comes to it
	public void view( float x0, float y0, float x1, float y1 ){
		viewed = true;
		vx0 = x0; vy0 = y0; vx1 = x1; vy1 = y1;
	}

	public void viewAll(){
		viewed = false;
	}

	//the rows of texels the rectangle covers, from and to (both in): what the light map sends to the graphics card
	public int rowFrom(){
		return viewed ? Math.max(0, Math.min(texH - 1, (int) Math.floor(vy0) * px)) : 0;
	}

	public int rowTo(){
		return viewed ? Math.max(0, Math.min(texH - 1, ((int) Math.ceil(vy1) + 1) * px - 1)) : texH - 1;
	}

	//whether a light reaches the rectangle being worked out
	boolean seen( Light l ){
		if (!viewed) return true;
		return l.x + l.radius >= vx0 && l.x - l.radius <= vx1 && l.y + l.radius >= vy0 && l.y - l.radius <= vy1;
	}

	// *** rays against the walls ***

	//every texel within the light's reach that a ray from its base position gets to
	private int[] cast( Light l ){
		int dist = (int) Math.ceil(l.radius);
		int cx = l.from % width, cy = l.from / width;
		int x0 = Math.max(0, cx - dist), x1 = Math.min(width - 1, cx + dist);
		int y0 = Math.max(0, cy - dist), y1 = Math.min(height - 1, cy + dist);
		int need = (x1 - x0 + 1) * (y1 - y0 + 1) * px * px;
		if (scratch == null || scratch.length < need) scratch = new int[need];
		int n = 0;
		float r2 = l.radius * l.radius;
		for (int ty = y0 * px; ty < (y1 + 1) * px; ty++){
			float py = (ty + 0.5f) / px;
			for (int tx = x0 * px; tx < (x1 + 1) * px; tx++){
				float qx = (tx + 0.5f) / px;
				float dx = qx - l.baseX, dy = py - l.baseY;
				if (dx * dx + dy * dy >= r2) continue;
				if (!facing(l.baseY, ty / px, face(tx / px, ty / px))) continue;
				if (clear(l.baseX, l.baseY, qx, py)) scratch[n++] = ty * texW + tx;
			}
		}
		return java.util.Arrays.copyOf(scratch, n);
	}

	//whether a ray from (ax, ay) to (bx, by), in cells, gets there: only the cell it ends in may block
	boolean clear( float ax, float ay, float bx, float by ){
		int x = (int) Math.floor(ax), y = (int) Math.floor(ay);
		int ex = (int) Math.floor(bx), ey = (int) Math.floor(by);
		if (x == ex && y == ey) return true;
		float dx = bx - ax, dy = by - ay;
		int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1;
		float tdx = dx == 0 ? Float.MAX_VALUE : Math.abs(1f / dx);
		float tdy = dy == 0 ? Float.MAX_VALUE : Math.abs(1f / dy);
		float tx = dx == 0 ? Float.MAX_VALUE : (sx > 0 ? (x + 1 - ax) : (ax - x)) * tdx;
		float ty = dy == 0 ? Float.MAX_VALUE : (sy > 0 ? (y + 1 - ay) : (ay - y)) * tdy;
		for (int guard = 0; guard < 4 * (width + height); guard++){
			if (Math.abs(tx - ty) < 1e-5f){
				//exactly through a corner: both cells beside it must be open
				if (blocks(x + sx, y, ex, ey) || blocks(x, y + sy, ex, ey)) return false;
				x += sx; y += sy; tx += tdx; ty += tdy;
			} else if (tx < ty){
				x += sx; tx += tdx;
			} else {
				y += sy; ty += tdy;
			}
			if (x == ex && y == ey) return true;
			if (blocks(x, y, ex, ey)) return false;
		}
		return false;
	}

	private boolean blocks( int x, int y, int ex, int ey ){
		if (x == ex && y == ey) return false;
		if (x < 0 || y < 0 || x >= width || y >= height) return true;
		return walls[y * width + x];
	}

	// *** things' shadows ***

	private static final int CONE = 7;

	//for each thing the light reaches: where it is from the light, and how wide its cone is. Returns how many
	private int cones( Light l, List<Occluder> things, float[] cone ){
		int n = 0;
		for (Occluder o : things){
			float dx = o.x - l.x, dy = o.y - l.y;
			float d = (float) Math.sqrt(dx * dx + dy * dy);
			if (d < 0.25f || d > l.radius) continue; //the light itself (the hero's own, a burning creature's), or out of its reach
			if (!clear(l.baseX, l.baseY, o.x, o.y)) continue;   //behind a wall already
			int c = n * CONE;
			cone[c] = dx / d;
			cone[c + 1] = dy / d;
			cone[c + 2] = d;
			cone[c + 3] = Math.min(1.2f, o.radius / d);   //half width of the cone, per cell along it
			cone[c + 4] = o.strength;
			cone[c + 5] = o.radius;
			//how far past the thing its shadow reaches: by similar triangles, height * distance / (light's height - height)
			cone[c + 6] = o.height >= l.height - 0.05f ? Float.MAX_VALUE : o.height * d / (l.height - o.height);
			n++;
		}
		return n;
	}

	//how much of the light gets past one thing to a point (dx, dy) from the light: 1 all of it
	private static float shade( float[] cone, int i, float dx, float dy ){
		int c = i * CONE;
		float ux = cone[c], uy = cone[c + 1], d = cone[c + 2];
		float along = dx * ux + dy * uy;
		float start = d - cone[c + 5] * 0.5f;
		if (along <= start) return 1f;
		float across = Math.abs(dx * uy - dy * ux);
		float half = cone[c + 3] * along;
		//soft edges: full shadow in the middle of the cone, none past 1.25 times its half width
		float edge = across <= half * 0.8f ? 1f : across >= half * 1.25f ? 0f : (half * 1.25f - across) / (half * 0.45f);
		if (edge <= 0f) return 1f;
		//it starts gently at the thing's own edge and thins with distance behind it
		float behind = along - start;
		float grow = Math.min(1f, behind * 3f);
		float thin = 1f / (1f + 0.12f * behind);
		//and ends where the thing's height no longer hides the light, softly over half a cell
		float length = cone[c + 6];
		float past = behind - length;
		float end = past <= 0f ? 1f : past >= 0.5f ? 0f : 1f - past * 2f;
		if (end <= 0f) return 1f;
		return 1f - cone[c + 4] * edge * grow * thin * end;
	}

	private static long checksum( boolean[] blocking ){
		long h = blocking.length;
		for (int i = 0; i < blocking.length; i++) if (blocking[i]) h = h * 31 + i;
		return h;
	}

	//how bright a value is drawn: up to 1 as it is, and above it gently less, so that two torches side by side light a wall
	//warmly instead of burning it white (what tone mapping does for HDR pictures)
	public static float toneMap( float v ){
		if (v <= 1f) return v;
		return 1f + 0.6f * (1f - (float) Math.exp(-(v - 1f) * 1.6f));
	}

	//the same as toByte, without its exponential for the light up to 1 that most of a floor has (phone tuning)
	public static int fastByte( float v ){
		if (v <= 1f) return v <= 0f ? 0 : Math.round(v * 128f);
		return toByte(v);
	}

	//0 to 255 for the texture, where 128 leaves the picture as it is
	public static int toByte( float v ){
		int i = Math.round(toneMap(v) * 128f);
		return i < 0 ? 0 : (i > 255 ? 255 : i);
	}

	//the value in the middle of a cell, for checks
	public float level( int cell ){
		return at(cell % width + 0.5f, cell / width + 0.5f);
	}

	//the value at a point, in cells, for checks
	public float at( float x, float y ){
		int t = ((int) (y * px)) * texW + (int) (x * px);
		return (r[t] + g[t] + b[t]) / 3f;
	}
}
