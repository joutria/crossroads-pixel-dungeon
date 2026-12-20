package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.Smart;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Miner mole (caves): when the way around is long, it digs straight through the rock to
 * get at you from an unexpected side. Gas in its tunnels hurts it more.
 */
public class MinerMole extends Mob implements Smart {

	{
		spriteClass = Sprite.class;
		HP = HT = 42;
		defenseSkill = 14;
		EXP = 9;
		maxLvl = 20;
		loot = Generator.Category.STONE;
		lootChance = 0.15f;
	}

	private float digTimer = 0f;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(4, 12);
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	protected void spend( float time ) {
		digTimer -= time;
		super.spend(time);
	}

	@Override
	protected boolean getCloser( int target ) {
		if (state == HUNTING && digTimer <= 0 && enemy != null && target == enemy.pos){
			//is the walking path much longer than the straight line?
			PathFinder.buildDistanceMap(target, Dungeon.level.passable);
			int walk = PathFinder.distance[pos];
			int straight = Dungeon.level.distance(pos, target);
			if (walk > straight * 2 + 2){
				int dig = digCell(target);
				if (dig >= 0){
					digTimer = 3f;
					Level.set(dig, Terrain.EMPTY_DECO);
					GameScene.updateMap(dig);
					CellEmitter.get(dig).burst(Speck.factory(Speck.ROCK), 6);
					Dungeon.level.buildFlagMaps();
					Dungeon.level.cleanWalls();
					GameScene.updateMap();
					Dungeon.observe();
					move(dig);
					return true;
				}
			}
		}
		return super.getCloser(target);
	}

	//the neighbouring wall cell closest to the target that isn't on the edge of the map
	private int digCell( int target ){
		Level l = Dungeon.level;
		int best = -1, bestDist = l.distance(pos, target);
		for (int n : PathFinder.NEIGHBOURS4){
			int c = pos + n;
			int x = c % l.width(), y = c / l.width();
			if (x <= 1 || y <= 1 || x >= l.width() - 2 || y >= l.height() - 2) continue;
			if (l.map[c] != Terrain.WALL && l.map[c] != Terrain.WALL_DECO) continue;
			int d = l.distance(c, target);
			if (d < bestDist){
				best = c;
				bestDist = d;
			}
		}
		return best;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("dig", digTimer);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		digTimer = bundle.getFloat("dig");
	}

	//SPD's rat sprite, recoloured into a dark velvet mole: custom/fork_mole.png
	public static class Sprite extends RatSprite {
		public Sprite(){
			super();
			texture("custom/fork_mole.png");
			play(idle, true);
		}
	}
}
