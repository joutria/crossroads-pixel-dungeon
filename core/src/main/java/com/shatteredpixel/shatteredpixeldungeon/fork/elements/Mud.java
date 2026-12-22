package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MudSlug;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * Sticky mud, left behind by mud slugs. Anything that walks through it (and doesn't fly)
 * is slowed for a couple of turns. It dries up after a while, and fire dries it at once.
 */
public class Mud extends Blob {

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		Blob fire = level.blobs.get(Fire.class);
		int cell;
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				cell = i + j*level.width();
				if (cur[cell] <= 0){
					off[cell] = 0;
					continue;
				}
				if (ForkBlobs.at(fire, cell) > 0 || level.solid[cell]){
					off[cell] = 0;
					continue;
				}
				off[cell] = cur[cell] - 1;
				volume += off[cell];
				Char ch = Actor.findChar(cell);
				if (ch != null && !ch.flying && !(ch instanceof MudSlug) && !GlyphTerrain.wadesMud(ch)){
					Buff.prolong(ch, Cripple.class, 2f);
				}
			}
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		//a lasting brown puddle so the mud is easy to see on the floor
		//each particle is a draw call: a few large ones per tile instead of forty small ones
		emitter.pour(MudParticle.FACTORY, 0.16f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
