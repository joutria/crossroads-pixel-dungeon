package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.Smart;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PiranhaSprite;
import com.watabou.utils.Random;

/**
 * Electric eel (Flooded Cisterns): a piranha's cousin that bites from the water, and if you
 * are standing in water when it bites, it shocks the water around you. Cold hurts it more.
 */
public class ElectricEel extends Piranha implements Smart {

	{
		spriteClass = Sprite.class;
		EXP = 4;
		immunities.add(Electricity.class);
	}

	public ElectricEel(){
		super();
		HP = HT = 8 + Dungeon.depth * 4;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(1 + Dungeon.depth/2, 3 + Dungeon.depth * 2);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Dungeon.level.water[enemy.pos] && !enemy.flying && Random.Int(4) == 0){
			GameScene.add(Blob.seed(enemy.pos, 2, Electricity.class));
		}
		return damage;
	}

	//SPD's piranha sprite, recoloured yellow: custom/fork_eel.png
	public static class Sprite extends PiranhaSprite {
		public Sprite(){
			super();
			texture("custom/fork_eel.png");
			play(idle, true);
		}
	}
}
