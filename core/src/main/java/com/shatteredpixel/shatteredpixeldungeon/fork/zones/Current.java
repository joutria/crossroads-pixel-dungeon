package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

/**
 * Currents in the Flooded Cisterns: water that drags anything swimming in it one tile
 * along the current every other turn. The direction is the same for the whole floor.
 */
public class Current extends Blob {

	//one of PathFinder.NEIGHBOURS4, picked by the level
	public int dir = 1;
	private boolean tick = false;

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		tick = !tick;
		int cell;
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j * level.width();
				if (!level.insideMap(cell)) continue;
				off[cell] = level.water[cell] ? cur[cell] : 0;
				volume += off[cell];
			}
		}
		if (!tick) return;
		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (ch.pos < 0 || cur[ch.pos] <= 0 || ch.flying || !ch.isAlive()) continue;
			if (Char.hasProp(ch, Char.Property.IMMOVABLE) || Char.hasProp(ch, Char.Property.LARGE)) continue;
			if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha
					|| ch instanceof EelMother) continue;
			int to = ch.pos + dir;
			if (!level.insideMap(to) || level.solid[to] || Actor.findChar(to) != null) continue;
			WandOfBlastWave.throwChar(ch, new Ballistica(ch.pos, to, Ballistica.MAGIC_BOLT), 1, false, false, this);
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		emitter.pour(Speck.factory(Speck.BUBBLE), 0.5f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("dir", dir);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		dir = bundle.getInt("dir");
	}
}
