package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

/** Earthen Depths, mid-tier: living magma. Its blows set you alight and it bursts into flame when it dies. */
public class MagmaElemental extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 110;
		defenseSkill = 16;
		acc = 24;
		dmgMin = 11; dmgMax = 19;
		armor = 6;
		EXP = 18;
		maxLvl = 19;
		immunities.add(Burning.class);
		immunities.add(Fire.class);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(2) == 0 && !Dungeon.level.water[enemy.pos]) Buff.affect(enemy, Burning.class).reignite(enemy);
		return damage;
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		if (!Dungeon.level.water[pos]) GameScene.add(Blob.seed(pos, 4, Fire.class));
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("fire_elemental", 12, 14, f(0, 1, 2), 10, f(0, 1, 3), f(4, 5, 6), null, f(7, 8, 9, 10, 11, 12, 13, 12));
		}
	}
}
