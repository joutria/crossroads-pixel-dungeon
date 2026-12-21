package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

/**
 * Each new region's own look on top of its recoloured tiles: cobwebs in the corners of the
 * Spider Nest, and drifting dust, snow, grave mist or dripping blood in the others.
 * The ambient effects are harmless blobs that only draw particles.
 */
public class RegionDecor {

	//webs last this many turns: in practice for good, unless burnt or cut
	public static final int WEB_TURNS = 100000;

	public static void decorate( Level level, Region r ){
		//patterned floor here and there, which every tile sheet has
		int deco = 6 + Random.Int(6);
		for (int n = 0; n < deco; n++){
			int c = Random.Int(level.length());
			if (level.map[c] == Terrain.EMPTY) level.map[c] = Terrain.EMPTY_DECO;
		}

		switch (r){
			case SPIDERS:
				webCorners(level, 10 + Random.Int(6));
				ambient(level, Dust.class, 4);
				break;
			case EARTH:
				ambient(level, Dust.class, 10);
				break;
			case ICE:
				ambient(level, Snow.class, 10);
				break;
			case NECRO:
				ambient(level, GraveMist.class, 10);
				break;
			case GUTS:
				ambient(level, Blood.class, 10);
				break;
		}
	}

	//webs only in the inner corners of rooms, never where they could block the way
	private static void webCorners( Level level, int count ){
		int w = level.width();
		int placed = 0;
		for (int tries = 0; tries < 2000 && placed < count; tries++){
			int c = Random.Int(level.length());
			if (!cornerCell(level, c, w)) continue;
			Blob.seed(c, WEB_TURNS, Web.class, level);
			placed++;
		}
	}

	private static boolean cornerCell( Level level, int c, int w ){
		if (level.map[c] != Terrain.EMPTY && level.map[c] != Terrain.EMPTY_DECO) return false;
		if (!level.insideMap(c) || onTransition(level, c) || level.heaps.get(c) != null) return false;
		Web web = (Web) level.blobs.get(Web.class);
		for (int i : PathFinder.NEIGHBOURS8){
			int n = c + i;
			int t = level.map[n];
			if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.LOCKED_DOOR
					|| t == Terrain.SECRET_DOOR || t == Terrain.ENTRANCE || t == Terrain.EXIT) return false;
			if (web != null && web.cur[n] > 0) return false;
		}
		//two walls meeting at this cell, and open floor on the other side
		for (int dx = -1; dx <= 1; dx += 2){
			for (int dy = -1; dy <= 1; dy += 2){
				if (wall(level, c + dx) && wall(level, c + dy*w)
						&& open(level, c - dx) && open(level, c - dy*w) && open(level, c - dx - dy*w)){
					return true;
				}
			}
		}
		return false;
	}

	private static boolean wall( Level level, int c ){
		return level.map[c] == Terrain.WALL || level.map[c] == Terrain.WALL_DECO;
	}

	private static boolean open( Level level, int c ){
		return level.passable[c] && !level.solid[c] && level.map[c] != Terrain.DOOR;
	}

	private static boolean onTransition( Level level, int cell ){
		Point p = level.cellToPoint(cell);
		for (LevelTransition t : level.transitions){
			if (t.inside(p)) return true;
		}
		return false;
	}

	private static void ambient( Level level, Class<? extends Blob> type, int count ){
		for (int n = 0; n < count; n++){
			int c = Random.Int(level.length());
			if (level.passable[c] && level.insideMap(c)) Blob.seed(c, 1, type, level);
		}
	}

	//a harmless blob that never fades and only draws particles
	public static abstract class Ambient extends Blob {

		@Override
		protected void evolve() {
			int cell;
			Level l = Dungeon.level;
			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					cell = i + j*l.width();
					off[cell] = cur[cell];
					volume += off[cell];
				}
			}
		}

		@Override
		public String tileDesc() {
			return null;
		}
	}

	public static class Dust extends Ambient {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(EarthParticle.FALLING, 0.9f);
		}
	}

	public static class Snow extends Ambient {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(SnowParticle.FACTORY, 0.3f);
		}
	}

	public static class GraveMist extends Ambient {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(ShadowParticle.UP, 0.4f);
		}
	}

	public static class Blood extends Ambient {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(BloodParticle.FACTORY, 0.6f);
		}
	}
}
