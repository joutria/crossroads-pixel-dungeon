package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Lantern;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

/**
 * Braziers in the Veil. An unlit one catches fire when you walk up to it; a lit one lights
 * up the floor around it, so you see further while you are near it, and shadow creatures
 * lose their cover there. Shadows put them out again.
 * Two blobs: Brazier marks the cold ones, Brazier.Lit the burning ones.
 */
public class Brazier extends Blob {

	public static final int LIGHT_RADIUS = 2;

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		int cell;
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j * level.width();
				if (!level.insideMap(cell)) continue;
				off[cell] = cur[cell];
				if (off[cell] <= 0) continue;
				if (Dungeon.hero != null && level.adjacent(cell, Dungeon.hero.pos) || (Dungeon.hero != null && cell == Dungeon.hero.pos)){
					off[cell] = 0;
					light(cell);
					continue;
				}
				volume += off[cell];
			}
		}
	}

	public static void light( int cell ){
		Blob lit = Blob.seed(cell, 1, Lit.class);
		GameScene.add(lit);
		if (Dungeon.level.heroFOV[cell]){
			CellEmitter.get(cell).burst(FlameParticle.FACTORY, 8);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
	}

	//a shadow puts out a lit brazier next to it
	public static boolean douse( int cell ){
		Level level = Dungeon.level;
		Lit lit = (Lit) level.blobs.get(Lit.class);
		if (lit == null || lit.cur == null || lit.cur[cell] <= 0) return false;
		lit.clear(cell);
		GameScene.add(Blob.seed(cell, 1, Brazier.class));
		if (level.heroFOV[cell]) CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 6);
		return true;
	}

	//true if the cell is lit: near a burning brazier or candle, or near a hero carrying a light
	public static boolean isLit( int cell ){
		Level level = Dungeon.level;
		if (level == null || cell < 0) return false;
		Lit lit = (Lit) level.blobs.get(Lit.class);
		if (lit != null && lit.volume > 0 && lit.cur != null){
			for (int i = 0; i < lit.cur.length; i++){
				if (lit.cur[i] > 0 && level.distance(i, cell) <= LIGHT_RADIUS) return true;
			}
		}
		if (com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Seasons.candleLit(level, cell)) return true;
		Char hero = Dungeon.hero;
		if (hero != null && hero.isAlive() && level.distance(hero.pos, cell) <= LIGHT_RADIUS
				&& (hero.buff(Light.class) != null || Lantern.lit(hero))){
			return true;
		}
		return false;
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		emitter.pour(SmokeParticle.FACTORY, 0.6f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	public static class Lit extends Blob {

		@Override
		protected void evolve() {
			Level level = Dungeon.level;
			int cell;
			for (int i = area.left-1; i <= area.right; i++) {
				for (int j = area.top-1; j <= area.bottom; j++) {
					cell = i + j * level.width();
					if (!level.insideMap(cell)) continue;
					off[cell] = cur[cell];
					if (off[cell] <= 0) continue;
					volume += off[cell];
					if (Dungeon.hero != null && level.distance(cell, Dungeon.hero.pos) <= LIGHT_RADIUS){
						Buff.prolong(Dungeon.hero, Light.class, 2f);
					}
				}
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(FlameParticle.FACTORY, 0.1f);
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}
	}
}
