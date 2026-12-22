package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.Smart;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.utils.Random;

/**
 * Mad alchemist (prison): throws a flask of gas at you every few turns and keeps away
 * from his own clouds. Fire makes the flasks on his belt burst around him.
 * Sprite: Darkest Pixel Dungeon's witch doctor (GPL-3.0, by egoal).
 */
public class MadAlchemist extends Caster implements Smart {

	{
		spriteClass = Sprite.class;
		HP = HT = 30;
		defenseSkill = 10;
		EXP = 8;
		maxLvl = 15;
		zapRange = 5;
		zapCooldown = 4f;
		loot = Generator.Category.POTION;
		lootChance = 0.3f;
		immunities.add(ToxicGas.class);
	}

	private boolean burst = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(2, 7);
	}

	@Override
	public int attackSkill( Char target ) {
		return 14;
	}

	@Override
	protected boolean canZap( Char enemy ) {
		return super.canZap(enemy)
				&& !com.shatteredpixel.shatteredpixeldungeon.fork.living.FriendlyFire.holdsBack(this, enemy.pos, 1, ToxicGas.class);
	}

	@Override
	protected void onZap( Char enemy ) {
		Class<? extends Blob> gas;
		switch (Random.Int(4)){
			case 0: gas = ConfusionGas.class; break;
			case 1: gas = ParalyticGas.class; break;
			default: gas = ToxicGas.class;
		}
		int amount = gas == ParalyticGas.class ? 120 : 250;
		GameScene.add(Blob.seed(enemy.pos, amount, gas));
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage(dmg, src);
		//fire sets off the flasks he carries, once
		if (isAlive() && !burst && (src instanceof Burning || src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire)){
			burst = true;
			GameScene.add(Blob.seed(pos, 300, ToxicGas.class));
			if (sprite != null && sprite.visible) sprite.showStatus(CharSprite.WARNING, Messages.get(this, "burst"));
		}
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.POISON;
			setup("custom/dpd_witchdoctor.png", 16, 16, f(0, 0, 0, 1), 4, f(2, 3, 4, 5, 6), f(7, 8, 9, 10), f(11, 12, 13, 14, 15));
		}
	}
}
