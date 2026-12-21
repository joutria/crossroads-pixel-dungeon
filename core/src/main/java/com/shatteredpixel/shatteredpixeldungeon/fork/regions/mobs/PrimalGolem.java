package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/**
 * Boss of the Earthen Deep. Slow and armoured. Every few turns it stomps: everything
 * within two tiles is hit and crippled. Below half health it calls up earth spirits.
 */
public class PrimalGolem extends RegionBoss {

	private boolean calledHelp = false;

	{
		spriteClass = Sprite.class;
		HP = HT = 420;
		defenseSkill = 12;
		acc = 24;
		dmgMin = 12; dmgMax = 24;
		armor = 12;
		EXP = 60;
		specialCooldown = 7f;
		properties.add(Property.INORGANIC);
		properties.add(Property.LARGE);
	}

	@Override
	protected boolean special( Char enemy ) {
		if (HP < HT/2 && !calledHelp){
			calledHelp = true;
			summon(EarthSpirit.class, pos);
			summon(EarthSpirit.class, pos);
		}
		if (Dungeon.level.distance(pos, enemy.pos) > 2) return false;
		yell(Messages.get(this, "stomp"));
		PixelScene.shake(3, 0.5f);
		for (Char ch : Actor.chars()){
			if (ch != this && ch.alignment != alignment && Dungeon.level.distance(pos, ch.pos) <= 2){
				ch.damage(Random.NormalIntRange(8, 16), this);
				if (ch.isAlive()) Buff.prolong(ch, Cripple.class, 4f);
				if (Dungeon.level.heroFOV[ch.pos]) CellEmitter.get(ch.pos).burst(Speck.factory(Speck.ROCK), 4);
				if (ch == Dungeon.hero && !ch.isAlive()){
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "kill"));
				}
			}
		}
		spend(attackDelay());
		return true;
	}

	@Override
	public void storeInBundle( com.watabou.utils.Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("called_help", calledHelp);
	}

	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle(bundle);
		calledHelp = bundle.getBoolean("called_help");
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("golem", 16, 16, f(0, 1), 2, f(2, 3, 4, 5), f(6, 7, 8), null, f(9, 10, 11, 12, 13));
			scale.set(1.5f);
		}
	}
}
