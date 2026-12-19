package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GooSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * The old Goo: a blob of ooze that regenerates while standing in water once it is hurt,
 * spreads Ooze with its hits, and every few attacks pumps itself up for a heavy slam.
 */
public class EchoGoo extends EchoBoss {

	{
		spriteClass = GooSprite.class;
		HP = HT = 100;
		defenseSkill = 8;
		EXP = 10;
		properties.add(Property.ACIDIC);
		properties.add(Property.DEMONIC);
		immunities.add(ToxicGas.class);
	}

	private int attacks = 0;
	private boolean pumped = false;

	@Override
	public int damageRoll() {
		int min = 1, max = HP*2 <= HT ? 12 : 8;
		return pumped ? Random.NormalIntRange(min*3, max*3) : Random.NormalIntRange(min, max);
	}

	@Override
	public int attackSkill( Char target ) {
		return pumped ? 30 : 10;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 2);
	}

	@Override
	protected boolean act() {
		if (Dungeon.level.water[pos] && HP < HT && HP*2 <= HT){
			HP++;
			if (sprite.visible) sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(
					com.shatteredpixel.shatteredpixeldungeon.effects.Speck.HEALING), 1);
		}
		return super.act();
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		attacks++;
		if (!pumped && attacks % 4 == 0){
			pumped = true;
			((GooSprite) sprite).pumpUp(1);
			sprite.showStatus(CharSprite.WARNING, Messages.get(this, "pump"));
			spend(attackDelay());
			return true;
		}
		if (pumped && sprite != null && (sprite.visible || enemy.sprite.visible)){
			((GooSprite) sprite).pumpAttack();
			return false;
		}
		return super.doAttack(enemy);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		pumped = false;
		((GooSprite) sprite).pumpUp(0);
		if (Random.Int(3) == 0){
			Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
			enemy.sprite.burst(0x000000, 5);
		}
		return damage;
	}

	@Override
	public void damage( int dmg, Object src ) {
		boolean wasHealthy = HP*2 > HT;
		super.damage(dmg, src);
		if (wasHealthy && HP*2 <= HT && isAlive()){
			((GooSprite) sprite).spray(true);
			yell(Messages.get(this, "enraged"));
		}
	}

	private static final String ATTACKS = "attacks";
	private static final String PUMPED = "pumped";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ATTACKS, attacks);
		bundle.put(PUMPED, pumped);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		attacks = bundle.getInt(ATTACKS);
		pumped = bundle.getBoolean(PUMPED);
	}
}
