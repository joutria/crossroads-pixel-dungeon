package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/**
 * Fire vents in the Volcanic Rifts: they smoke for a turn as a warning, then blast fire
 * on themselves and the cells around them, every few turns.
 */
public class Vent extends Blob {

	public static final int PERIOD = 8;
	private int timer = 0;

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		timer++;
		boolean warn = timer == PERIOD - 1;
		boolean blast = timer >= PERIOD;
		if (blast) timer = 0;
		int cell;
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j * level.width();
				if (!level.insideMap(cell)) continue;
				off[cell] = cur[cell];
				if (off[cell] <= 0) continue;
				volume += off[cell];
				if (warn && level.heroFOV[cell]){
					CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 6);
				}
				if (blast){
					for (int n : PathFinder.NEIGHBOURS9){
						int c = cell + n;
						if (level.insideMap(c) && !level.solid[c]){
							GameScene.add(Blob.seed(c, 4, Fire.class));
						}
					}
					if (level.heroFOV[cell]){
						CellEmitter.get(cell).burst(FlameParticle.FACTORY, 10);
						Sample.INSTANCE.play(Assets.Sounds.BURNING);
					}
				}
			}
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		emitter.pour(SmokeParticle.FACTORY, 0.4f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	private static final String TIMER = "timer";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(TIMER, timer);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		timer = bundle.getInt(TIMER);
	}
}
