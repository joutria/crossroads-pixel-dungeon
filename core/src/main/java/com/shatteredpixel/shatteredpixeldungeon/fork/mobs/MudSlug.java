package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Mud;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

/**
 * Mud slug (sewers): slow and soft, but it leaves a trail of mud that slows you,
 * and its slimy hits can cripple. Fire dries the mud and hurts it more.
 * Sprite: Darkest Pixel Dungeon's slug (GPL-3.0, by egoal).
 */
public class MudSlug extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 16;
		defenseSkill = 3;
		baseSpeed = 0.75f;
		EXP = 4;
		maxLvl = 9;
		loot = MysteryMeat.class;
		lootChance = 0.2f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(1, 5);
	}

	@Override
	public int attackSkill( Char target ) {
		return 10;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 2);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0) Buff.prolong(enemy, Cripple.class, 2f);
		return damage;
	}

	@Override
	public void move( int step, boolean travelling ) {
		int from = pos;
		super.move(step, travelling);
		if (!Dungeon.level.water[from] && !Dungeon.level.pit[from]){
			GameScene.add(Blob.seed(from, 25, Mud.class));
		}
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/dpd_slug.png", 16, 12, f(0, 0, 0, 1), 2, f(0, 1, 2), f(3, 4, 5, 6, 7), f(8, 9, 10, 11));
		}

		@Override
		public int blood() {
			return 0xFF825131;
		}
	}
}
