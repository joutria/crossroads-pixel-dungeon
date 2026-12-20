package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

/**
 * Infected patient (Quarantine Ward): a shambling, bandaged sick man. When it dies it lets
 * out a cloud of toxic gas, so don't finish it off up close. Fire hurts it more.
 * Sprite: Darkest Pixel Dungeon's undead (GPL-3.0, by egoal), recoloured sickly green.
 */
public class InfectedPatient extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 26;
		defenseSkill = 8;
		baseSpeed = 0.8f;
		EXP = 7;
		maxLvl = 14;
		immunities.add(ToxicGas.class);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(2, 8);
	}

	@Override
	public int attackSkill( Char target ) {
		return 13;
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		GameScene.add(Blob.seed(pos, 200, ToxicGas.class));
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/fork_patient.png", 12, 16, f(0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3), 8, f(4, 5, 6, 7, 8, 9), f(14, 15, 16), f(10, 11, 12, 13));
		}

		@Override
		public int blood() {
			return 0xFF6B8E23;
		}
	}
}
