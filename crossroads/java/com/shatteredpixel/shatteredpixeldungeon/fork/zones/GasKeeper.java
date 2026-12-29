package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GuardSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * The keeper of a floor's gas controls: a guard behind a mask who breathes any gas. Every few turns he
 * opens a valve under your feet: it hisses for a turn, so step away. As tough as the floor he works on.
 * Drops a Potion of Purity.
 */
public class GasKeeper extends Mob {

	private static final int VALVE_EVERY = 6;

	private int depth = Dungeon.scalingDepth();
	//where he stands guard; he comes back here when he loses you
	public int post = -1;
	private int valveTimer = 3;
	//the cell about to give off gas, or -1
	private int valve = -1;
	private int puffs = 0;

	{
		spriteClass = Sprite.class;
		scale();
		HP = HT;
		loot = PotionOfPurity.class;
		lootChance = 1f;
		properties.add(Property.MINIBOSS);
		immunities.add(ToxicGas.class);
		immunities.add(ParalyticGas.class);
		immunities.add(ConfusionGas.class);
		immunities.add(CorrosiveGas.class);
		WANDERING = new Wandering();
		state = SLEEPING;
	}

	private void scale(){
		HT = depth < 10 ? 10 + 5*depth : 20 + 6*depth; //gentler while the hero has little gear
		defenseSkill = 4 + 4*depth/5;
		EXP = 4 + depth/2;
		maxLvl = depth + 6;
	}

	@Override
	public int damageRoll() {
		if (depth < 10) return Random.NormalIntRange(1 + depth/3, 3 + depth);
		return Random.NormalIntRange(1 + depth/2, 5 + depth);
	}

	@Override
	public int attackSkill( Char target ) {
		return 9 + 6*depth/5;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 1 + depth/2);
	}

	@Override
	protected boolean act() {
		if (valve >= 0){
			Class<? extends Blob> gas = puffs++ % 2 == 0 ? ToxicGas.class : ConfusionGas.class;
			GameScene.add(Blob.seed(valve, 120, gas));
			if (Dungeon.level.heroFOV[valve]) Sample.INSTANCE.play(Assets.Sounds.GAS);
			valve = -1;
		} else if (state == HUNTING && enemy != null && enemy.isAlive() && paralysed <= 0
				&& fieldOfView != null && fieldOfView.length == Dungeon.level.length() && fieldOfView[enemy.pos]
				&& --valveTimer <= 0){
			valveTimer = VALVE_EVERY;
			valve = enemy.pos;
			if (Dungeon.level.heroFOV[valve]) CellEmitter.get(valve).burst(Speck.factory(Speck.STEAM), 8);
			if (Dungeon.level.heroFOV[pos]) yell(Messages.get(this, "valve"));
		}
		return super.act();
	}

	@Override
	public void notice() {
		super.notice();
		if (Dungeon.level.heroFOV[pos]) yell(Messages.get(this, "notice"));
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		if (Dungeon.level.heroFOV[pos]) yell(Messages.get(this, "defeated"));
	}

	//he belongs to the floor, like its panel
	@Override
	public boolean reset() {
		return true;
	}

	private class Wandering extends Mob.Wandering {
		@Override
		protected int randomDestination() {
			return post >= 0 ? post : super.randomDestination();
		}
	}

	private static final String DEPTH = "keeper_depth";
	private static final String POST = "post";
	private static final String TIMER = "valve_timer";
	private static final String VALVE = "valve";
	private static final String PUFFS = "puffs";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(DEPTH, depth);
		bundle.put(POST, post);
		bundle.put(TIMER, valveTimer);
		bundle.put(VALVE, valve);
		bundle.put(PUFFS, puffs);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		depth = bundle.getInt(DEPTH);
		scale();
		super.restoreFromBundle(bundle);
		post = bundle.getInt(POST);
		valveTimer = bundle.getInt(TIMER);
		valve = bundle.getInt(VALVE);
		puffs = bundle.getInt(PUFFS);
	}

	//SPD's prison guard with a brass helmet and a gas mask: custom/fork_gas_keeper.png
	public static class Sprite extends GuardSprite {
		public Sprite(){
			super();
			texture("custom/fork_gas_keeper.png");
			play(idle, true);
		}
	}
}
