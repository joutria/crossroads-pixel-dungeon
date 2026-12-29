package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Bundle;

/**
 * An enemy with a ranged spell every few turns and a plain melee hit in between.
 * The sprite (a ForkMobSprite with a bolt type) calls back onZapComplete.
 */
public abstract class Caster extends Mob {

	protected int zapRange = 6;
	protected float zapCooldown = 3f;
	protected float zapTimer = 0f;

	protected boolean zapReady(){
		return zapTimer <= 0;
	}

	protected boolean canZap( Char enemy ){
		return enemy != null && zapReady() && !Dungeon.level.adjacent(pos, enemy.pos)
				&& Dungeon.level.distance(pos, enemy.pos) <= zapRange
				&& new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack(enemy) || canZap(enemy);
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (!canZap(enemy)) return super.doAttack(enemy);
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap(enemy.pos);
			return false;
		} else {
			zap();
			return true;
		}
	}

	protected void zap(){
		spend(1f);
		zapTimer = zapCooldown;
		Invisibility.dispel(this);
		if (enemy != null) onZap(enemy);
	}

	//what the spell does when it lands
	protected abstract void onZap( Char enemy );

	public void onZapComplete(){
		zap();
		next();
	}

	@Override
	protected void spend( float time ) {
		zapTimer -= time;
		super.spend(time);
	}

	private static final String ZAP_TIMER = "zap_timer";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ZAP_TIMER, zapTimer);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		zapTimer = bundle.getFloat(ZAP_TIMER);
	}
}
