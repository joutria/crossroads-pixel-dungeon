package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** Earthen Deep: a great worm that digs through the ground and bursts up next to you. */
public class BurrowWorm extends RegionMob {

	private float dig = 6f;

	{
		spriteClass = Sprite.class;
		HP = HT = 48;
		defenseSkill = 10;
		acc = 20;
		dmgMin = 8; dmgMax = 18;
		armor = 4;
		EXP = 9;
		maxLvl = 17;
	}

	@Override
	protected boolean act() {
		dig -= 1f;
		if (state == HUNTING && enemy != null && dig <= 0
				&& !Dungeon.level.adjacent(pos, enemy.pos) && Dungeon.level.distance(pos, enemy.pos) <= 10){
			int to = -1;
			for (int i : PathFinder.NEIGHBOURS8){
				int c = enemy.pos + i;
				if (Dungeon.level.passable[c] && Actor.findChar(c) == null){
					if (to == -1 || Random.Int(2) == 0) to = c;
				}
			}
			if (to != -1){
				dig = 8f;
				if (Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 6);
				move(to, false);
				if (sprite != null) sprite.place(to);
				if (Dungeon.level.heroFOV[to]) CellEmitter.get(to).burst(Speck.factory(Speck.ROCK), 6);
				spend(TICK);
				return true;
			}
		}
		return super.act();
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("dig", dig);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		dig = bundle.getFloat("dig");
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("worm", 16, 16, f(4, 5, 5, 5, 4, 5, 5, 6, 5, 4, 3, 1, 0, 2, 3), 6, f(5, 6, 7, 8), f(9, 10), null, f(11, 12, 13));
		}
	}
}
