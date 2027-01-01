package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.LightSources;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.SunBeams;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Light as a weapon. Torches on the walls light up whoever is near; a splash or frost puts them out and
 * leaves a patch of shadow to hide in, and fire lights them again. On the upper floors, daylight falls
 * through shafts: the undead are weaker in it. Placed once on every floor, saved ones included.
 */
public class LightSpots {

	public static final int LIGHT = 2, SHADE = 3;
	private static final int SUN_FLOORS = 15;

	private static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.LIGHT_SHADOW);
	}

	public static void place( Level level ){
		String key = Living.floorKey("light");
		if (!on() || Living.get(key) > 0) return;
		Living.set(key, 1);
		int floor = ForkRegions.displayDepth();
		if (floor >= 2) for (int i = 0; i < 3; i++){
			int c = QuestNPC.freeCell(level, level.entrance(), 5);
			if (c >= 0 && plain(level, c)) Blob.seed(onWall(level, c), 1, Torch.class, level);
		}
		if (floor <= SUN_FLOORS) for (int i = 0; i < 2; i++){
			int c = QuestNPC.freeCell(level, level.entrance(), 4);
			if (c < 0) continue;
			for (int n : PathFinder.NEIGHBOURS9) if (level.insideMap(c + n) && plain(level, c + n)){
				Blob.seed(c + n, 1, Sunbeam.class, level);
			}
		}
	}

	/**
	 * Torches hang on walls (Jose, Jan 1 2027: "torches should be torches on the wall, not just glowing spots on the floor"):
	 * the nearest plain cell right under a wall, within 6 steps of where the floor picked, the same every time. Only in a room
	 * with no such wall does a torch stand on its own, and fork/graphics/TorchProps draws it on a pole.
	 */
	public static int onWall( Level level, int c ){
		if (LightSources.onWall(level, c)) return c;
		//walks out from the cell, so a wall on the other side of another wall is never picked
		int w = level.width();
		int[] steps = new int[level.length()];
		java.util.Arrays.fill(steps, -1);
		java.util.ArrayDeque<Integer> open = new java.util.ArrayDeque<>();
		steps[c] = 0;
		open.add(c);
		int best = -1;
		while (!open.isEmpty()){
			int cell = open.poll();
			if (best >= 0 && steps[cell] > steps[best]) break;
			if (cell != c && plain(level, cell) && LightSources.onWall(level, cell) && (best < 0 || cell < best)) best = cell;
			if (steps[cell] >= 6) continue;
			for (int n : PathFinder.NEIGHBOURS4){
				int next = cell + n;
				if (next < 0 || next >= level.length() || steps[next] >= 0) continue;
				if (Math.abs(next % w - cell % w) > 1 || !level.passable[next]) continue;
				steps[next] = steps[cell] + 1;
				open.add(next);
			}
		}
		return best >= 0 ? best : c;
	}

	private static boolean plain( Level level, int c ){
		int t = level.map[c];
		return t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMPTY_SP || t == Terrain.GRASS
				|| t == Terrain.EMBERS;
	}

	//only looks at the few cells around, never at the whole floor
	private static boolean near( Class<? extends Blob> type, int cell, int range ){
		Blob b = Dungeon.level.blobs.get(type);
		if (!ForkBlobs.live(b)) return false;
		int w = Dungeon.level.width();
		for (int y = -range; y <= range; y++) for (int x = -range; x <= range; x++){
			int cx = cell % w + x, c = cell + x + y * w;
			if (cx >= 0 && cx < w && c >= 0 && c < b.cur.length && b.cur[c] > 0) return true;
		}
		return false;
	}

	public static boolean lit( Char ch ){
		return on() && near(Torch.class, ch.pos, LIGHT);
	}

	public static boolean shaded( Char ch ){
		return on() && !lit(ch) && near(ColdTorch.class, ch.pos, SHADE);
	}

	//ForkHooks.stealth
	public static float stealth( Char ch ){
		if (lit(ch)) return -2f;
		return shaded(ch) ? 3f : 0f;
	}

	private static boolean inSun( Char ch ){
		return on() && daylight() && Char.hasProp(ch, Char.Property.UNDEAD) && ForkBlobs.at(Sunbeam.class, ch.pos) > 0;
	}

	static boolean daylight(){
		return !DayNight.isNight();
	}

	public static float damageMulti( Char attacker ){
		return inSun(attacker) ? 0.75f : 1f;
	}

	public static float takenMulti( Char ch, Object src ){
		return inSun(ch) ? 1.25f : 1f;
	}

	//Potion.shatter and freezing: puts out the torches around a cell
	public static void douse( int cell ){
		Blob torch = Dungeon.level.blobs.get(Torch.class);
		if (!on() || !ForkBlobs.live(torch)) return;
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (ForkBlobs.at(torch, c) <= 0) continue;
			torch.clear(c);
			GameScene.add(Blob.seed(c, 1, ColdTorch.class));
			if (Dungeon.level.heroFOV[c]){
				CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 5);
				GLog.i(Messages.get(LightSpots.class, "doused"));
			}
		}
	}

	private static void relight( Blob cold, int cell ){
		cold.clear(cell);
		GameScene.add(Blob.seed(cell, 1, Torch.class));
		if (Dungeon.level.heroFOV[cell]){
			CellEmitter.get(cell).burst(FlameParticle.FACTORY, 6);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
	}

	//things of light and shadow stay where they are
	private static abstract class Still extends Blob {
		@Override
		protected void evolve() {
			int w = Dungeon.level.width();
			for (int y = Math.max(0, area.top - 1); y <= Math.min(Dungeon.level.height() - 1, area.bottom); y++){
				for (int x = Math.max(0, area.left - 1); x <= Math.min(w - 1, area.right); x++){
					int cell = x + y * w;
					off[cell] = cur[cell];
					volume += off[cell];
				}
			}
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}
	}

	//drawn by fork/graphics/TorchProps as a torch on its wall, with its flame
	public static class Torch extends Still {
	}

	public static class ColdTorch extends Still {

		@Override
		public boolean act() {
			super.act();
			Blob fire = Dungeon.level.blobs.get(Fire.class);
			if (volume > 0 && ForkBlobs.live(fire)){
				for (int i = 0; i < cur.length; i++) if (cur[i] > 0 && fire.cur[i] > 0) relight(this, i);
			}
			return true;
		}

		//drawn by fork/graphics/TorchProps as a cold torch on its wall, smoking
	}

	//its slanted shafts are drawn by fork/graphics/SunBeams; here, the dust in them
	public static class Sunbeam extends Still {

		private BlobEmitter beam;

		@Override
		public boolean act() {
			super.act();
			if (beam != null) beam.on = daylight();
			return true;
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			beam = emitter;
			emitter.pour(SunBeams.Dust.FACTORY, 0.9f);
			emitter.on = daylight();
		}

		@Override
		public String tileDesc() {
			return daylight() ? super.tileDesc() : null;
		}
	}
}
