package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

/** Frozen Ruins: a gust of the blizzard given a will. It blows you back and chills you, but it is frail. */
public class BlizzardSpirit extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 40;
		defenseSkill = 24;
		acc = 28;
		dmgMin = 7; dmgMax = 13;
		EXP = 9;
		maxLvl = 22;
		flying = true;
		zapRange = 4;
		zapCooldown = 4f;
		immunities.add(Chill.class);
		immunities.add(Frost.class);
	}

	@Override
	protected void onZap( Char enemy ) {
		Ballistica trajectory = new Ballistica(pos, enemy.pos, Ballistica.STOP_TARGET);
		trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(Math.min(trajectory.dist + 2, trajectory.path.size() - 1)), Ballistica.MAGIC_BOLT);
		if (enemy.isAlive()) Buff.affect(enemy, Chill.class, 3f);
		if (!com.shatteredpixel.shatteredpixeldungeon.fork.elements.GlyphTerrain.anchored(enemy)) WandOfBlastWave.throwChar(enemy, trajectory, 2, false, true, this);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.FROST;
			sheet("air_elemental", 16, 16, f(0, 1, 2), 10, f(0, 1, 2), f(3, 4, 5, 6, 7), f(3, 4, 5, 6, 7), f(8, 9, 10, 11, 12));
		}
	}
}
