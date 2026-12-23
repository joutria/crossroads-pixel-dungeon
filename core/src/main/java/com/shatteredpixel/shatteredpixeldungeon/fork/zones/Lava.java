package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Ice;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Steam;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/**
 * Lava for the Volcanic Rifts. It sits on the level's water cells (the zone draws its
 * water with a lava texture), burns whatever walks in, destroys items, and never fades.
 * Cold cools it into walkable rock and lets off steam.
 */
public class Lava extends Blob {

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		Blob freezing = level.blobs.get(Freezing.class);
		Blob ice = level.blobs.get(Ice.class);
		int cell;
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j * level.width();
				if (!level.insideMap(cell)) continue;
				off[cell] = cur[cell];
				if (off[cell] <= 0) continue;

				boolean cooled = com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.at(freezing, cell) > 0 || com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.at(ice, cell) > 0;
				if (cooled){
					cool(cell);
					continue;
				}

				volume += off[cell];

				Char ch = Actor.findChar(cell);
				if (ch != null && ch.isAlive() && !ch.flying){
					if (ch.buff(Frost.class) != null || ch.buff(Chill.class) != null){
						//a frozen body cools the lava under it
						cool(cell);
						continue;
					}
					if (!LavaWalk.safe(ch)){
						ch.damage(Random.NormalIntRange(3, 6 + Dungeon.scalingDepth()/2), this);
						if (ch == Dungeon.hero && !ch.isAlive()){
							GLog.n(Messages.get(this, "ondeath"));
							Dungeon.fail(this);
						}
					}
				}
				Heap heap = level.heaps.get(cell);
				if (heap != null && (LavaWalk.brimstoneFound() || !LavaWalk.washAshore(heap, this))){
					heap.burn();
					//anything that doesn't burn sinks
					if (level.heaps.get(cell) != null){
						level.heaps.get(cell).destroy();
					}
				}
			}
		}
	}

	//walls the way as soon as it is there: when the floor is loaded, and when a cell next to it changes
	@Override
	public void seed( Level level, int cell, int amount ) {
		super.seed(level, cell, amount);
		onUpdateCellFlags(level, cell);
	}

	@Override
	public void onBuildFlagMaps( Level level ) {
		if (cur == null) return;
		for (int i = 0; i < cur.length; i++) onUpdateCellFlags(level, i);
	}

	@Override
	public void onUpdateCellFlags( Level level, int cell ) {
		if (cur != null && cur[cell] > 0){
			level.avoid[cell] = true;
			level.passable[cell] = false;
		}
	}

	//lava touched by cold turns into rock you can walk on
	public void cool( int cell ){
		cur[cell] = off[cell] = 0;
		Level level = Dungeon.level;
		Level.set(cell, Terrain.EMPTY_DECO, level);
		GameScene.updateMap(cell);
		CellEmitter.get(cell).burst(Speck.factory(Speck.STEAM), 4);
		Blob.seed(cell, 6, Steam.class, level);
	}

	//turns a cell into lava (the Magma Colossus leaves these behind)
	public static void pour( int cell, Level level ){
		if (level.solid[cell] || level.pit[cell]) return;
		if (level.map[cell] != Terrain.WATER){
			Level.set(cell, Terrain.WATER, level);
			if (level == Dungeon.level) GameScene.updateMap(cell);
		}
		Lava lava = Blob.seed(cell, 1, Lava.class, level);
		if (level == Dungeon.level && lava != null) GameScene.add(lava);
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		emitter.pour(FlameParticle.FACTORY, 0.6f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, LavaWalk.brimstoneFound() ? "desc" : "desc_gentle");
	}
}
