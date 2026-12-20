package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;

/**
 * Gas grates in the Quarantine Ward: they hiss for a turn as a warning, then let out a puff
 * of toxic gas (or, every third time, paralytic gas), every few turns.
 */
public class GasVent extends Blob {

	public static final int PERIOD = 9;
	private int timer = 0;
	private int puffs = 0;

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		timer++;
		boolean warn = timer == PERIOD - 1;
		boolean blast = timer >= PERIOD;
		if (blast){
			timer = 0;
			puffs++;
		}
		int cell;
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j * level.width();
				if (!level.insideMap(cell)) continue;
				off[cell] = cur[cell];
				if (off[cell] <= 0) continue;
				volume += off[cell];
				if (warn && level.heroFOV[cell]){
					CellEmitter.get(cell).burst(Speck.factory(Speck.STEAM), 3);
				}
				if (blast){
					Class<? extends Blob> gas = puffs % 3 == 0 ? ParalyticGas.class : ToxicGas.class;
					GameScene.add(Blob.seed(cell, gas == ParalyticGas.class ? 80 : 150, gas));
				}
			}
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		emitter.pour(Speck.factory(Speck.TOXIC), 0.5f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("timer", timer);
		bundle.put("puffs", puffs);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		timer = bundle.getInt("timer");
		puffs = bundle.getInt("puffs");
	}
}
