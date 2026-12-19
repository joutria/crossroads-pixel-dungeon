package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FistSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LarvaSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.YogSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * The old Yog-Dzewa: an immobile eye that cannot be harmed while its two fists live,
 * the Burning Fist and the Rotting Fist. It keeps spawning larvae while it sees you.
 */
public class EchoYog extends EchoBoss {

	{
		spriteClass = YogSprite.class;
		HP = HT = 350;
		EXP = 50;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.DEMONIC);
		state = PASSIVE;
	}

	private int larvaTimer = 5;

	@Override
	public int defenseSkill( Char enemy ) {
		return 0;
	}

	private boolean fistsAlive(){
		for (Mob m : Dungeon.level.mobs) if (m instanceof Fist) return true;
		return false;
	}

	@Override
	protected boolean act() {
		if (Dungeon.level.heroFOV[pos] && --larvaTimer <= 0){
			larvaTimer = 6 + Random.Int(3);
			int count = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Larva) count++;
			if (count < 5){
				for (int n : PathFinder.NEIGHBOURS8){
					int c = pos + n;
					if (Dungeon.level.passable[c] && Actor.findChar(c) == null){
						Larva l = new Larva();
						l.pos = c;
						l.state = l.HUNTING;
						GameScene.add(l, 1f);
						break;
					}
				}
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (fistsAlive()){
			if (sprite != null) sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.NEUTRAL,
					Messages.get(this, "immune"));
			return;
		}
		super.damage(dmg, src);
	}

	@Override
	public void die( Object cause ) {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof Larva) m.die(null);
		}
		super.die(cause);
	}

	private static final String TIMER = "timer";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(TIMER, larvaTimer);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		larvaTimer = bundle.getInt(TIMER);
	}

	public static abstract class Fist extends Mob {
		{
			HP = HT = 180;
			defenseSkill = 25;
			EXP = 0;
			maxLvl = -2;
			properties.add(Property.MINIBOSS);
			properties.add(Property.DEMONIC);
			state = HUNTING;
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(22, 38);
		}

		@Override
		public int attackSkill( Char target ) {
			return 36;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 12);
		}

		@Override
		public void die( Object cause ) {
			super.die(cause);
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof EchoYog){
					m.yell(Messages.get(EchoYog.class, "fist_lost"));
				}
			}
		}
	}

	//sets things on fire and leaves a trail of flames
	public static class BurningFist extends Fist {
		{
			spriteClass = FistSprite.Burning.class;
			immunities.add(Fire.class);
			immunities.add(Burning.class);
		}

		@Override
		protected boolean act() {
			if (!Dungeon.level.water[pos]) GameScene.add(Blob.seed(pos, 2, Fire.class));
			return super.act();
		}

		@Override
		public int attackProc( Char enemy, int damage ) {
			damage = super.attackProc(enemy, damage);
			if (Random.Int(2) == 0) Buff.affect(enemy, Burning.class).reignite(enemy);
			return damage;
		}
	}

	//regenerates and spreads ooze and toxic gas
	public static class RottingFist extends Fist {
		{
			spriteClass = FistSprite.Rotting.class;
			immunities.add(ToxicGas.class);
		}

		@Override
		protected boolean act() {
			if (HP < HT) HP = Math.min(HT, HP + 2);
			return super.act();
		}

		@Override
		public int attackProc( Char enemy, int damage ) {
			damage = super.attackProc(enemy, damage);
			if (Random.Int(3) == 0) Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
			return damage;
		}

		@Override
		public void damage( int dmg, Object src ) {
			super.damage(dmg, src);
			if (isAlive()) GameScene.add(Blob.seed(pos, 20, ToxicGas.class));
		}
	}

	public static class Larva extends Mob {
		{
			spriteClass = LarvaSprite.class;
			HP = HT = 25;
			defenseSkill = 20;
			EXP = 0;
			maxLvl = -2;
			properties.add(Property.DEMONIC);
			state = HUNTING;
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(15, 20);
		}

		@Override
		public int attackSkill( Char target ) {
			return 30;
		}
	}
}
