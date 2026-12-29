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
		ForkZones.Zone zone = zone();
		int cell;
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j * level.width();
				if (!level.insideMap(cell)) continue;
				off[cell] = cur[cell];
				volume += off[cell];
				if (cur[cell] > 0 && zone != null) ZoneGates.check(level, zone, cell);
			}
		}
	}

	//zone particles only mark the alternate path's own stairs, on its floors; the gate on the
	//normal floor is plain, its tile says enough
	protected static boolean onAltPath(){
		return Dungeon.branch != 0;
	}

	//the zone this blob marks the way into (null for echo portals)
	private ForkZones.Zone zone(){
		for (ForkZones.Zone z : ForkZones.Zone.values()){
			if (z.portal == getClass()) return z;
		}
		return null;
	}

	@Override
	public String tileDesc() {
		ForkZones.Zone z = zone();
		if (z != null && Dungeon.branch != 0){
			return Messages.get(ForkPortal.class, "alt_stairs", Messages.get(ForkZones.class, "name_" + z.id));
		}
		if (z != null && Dungeon.branch == 0 && Dungeon.level != null
				&& !com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC.onTransition(Dungeon.level, com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.get(z.id + "_lock"))){
			return Messages.get(this, "desc_locked");
		}
		return Messages.get(this, "desc");
	}

	public static class Crack extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			if (onAltPath()) emitter.pour(FlameParticle.FACTORY, 0.15f);
		}
	}

	//a broken sewer grate into the Flooded Cisterns
	public static class Grate extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			if (onAltPath()) emitter.pour(Speck.factory(Speck.BUBBLE), 0.6f);
		}
	}

	//a sealed cell door into the Quarantine Ward
	public static class Seal extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			if (onAltPath()) emitter.pour(Speck.factory(Speck.TOXIC), 0.4f);
		}
	}

	//a frosted door into the Cold Vaults
	public static class Frost extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			if (onAltPath()) emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle.FACTORY, 0.2f);
		}
	}

	//a dark mirror into the Veil
	public static class Mirror extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			if (onAltPath()) emitter.pour(ShadowParticle.CURSE, 0.2f);
		}
	}

	//stairs into the temple of riddles
	public static class Temple extends ForkPortal {
		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle.GENERAL, 0.4f);
		}
	}

	//a dark rift into a rival's den: rivals.RiftMarks draws the crack and describes it; the drops show
	//also on a mapped floor, so a scroll of magic mapping points at it
	public static class Rival extends ForkPortal {
		{
			alwaysVisible = true;
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle.FACTORY, 0.1f);
		}

		@Override
		public String tileDesc() {
			return null; //the crack describes itself
		}
	}

	//a mirror into an echo of an old boss: echoes.EchoMirrors draws and describes it
	public static class Echo extends ForkPortal {
		@Override
		public String tileDesc() {
			return null;
		}
	}
}
