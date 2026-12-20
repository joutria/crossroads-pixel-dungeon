package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * Visual markers for the fork's ways into side areas: the hot crack that leads to the
 * Volcanic Rifts and the shadowy portals into the Echoes of the past. They never fade;
 * the actual travel goes through a level transition on the same cell.
 */
public abstract class ForkPortal extends Blob {

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		int cell;
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j * level.width();
				if (!level.insideMap(cell)) continue;
				off[cell] = cur[cell];
				volume += off[cell];
			}
		}
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	public static class Crack extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(FlameParticle.FACTORY, 0.15f);
		}
	}

	//a broken sewer grate into the Flooded Cisterns
	public static class Grate extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.BUBBLE), 0.3f);
		}
	}

	//a sealed cell door into the Quarantine Ward
	public static class Seal extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.TOXIC), 0.4f);
		}
	}

	//a frosted door into the Cold Vaults
	public static class Frost extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle.FACTORY, 0.2f);
		}
	}

	//a dark mirror into the Veil
	public static class Mirror extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(ShadowParticle.CURSE, 0.2f);
		}
	}

	public static class Echo extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(ShadowParticle.UP, 0.1f);
		}
	}
}
