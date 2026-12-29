package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Leech (sewers): a fat worm that heals by biting. If it bites you while you stand in water
 * it latches on and keeps drinking every turn, until you step out of the water,
 * move away from it, or kill it. Shock hurts it more.
 * Sprite: Darkest Pixel Dungeon's larva (GPL-3.0, by egoal), recoloured.
 */
public class Leech extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 12;
		defenseSkill = 5;
		EXP = 4;
		maxLvl = 9;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(1, 4);
	}

	@Override
	public int attackSkill( Char target ) {
		return 11;
	}

	@Override
	public float speed() {
		//swims fast
		return Dungeon.level != null && Dungeon.level.water[pos] ? super.speed() * 2f : super.speed();
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		drink(damage / 2 + 1);
		if (Dungeon.level.water[enemy.pos] && !enemy.flying && enemy.buff(Latch.class) == null){
			Latch l = Buff.affect(enemy, Latch.class);
			l.leech = id();
			if (enemy == Dungeon.hero) GLog.w(Messages.get(Leech.class, "latched"));
		}
		return damage;
	}

	void drink( int amount ){
		if (HP >= HT || amount <= 0) return;
		HP = Math.min(HT, HP + amount);
		if (sprite != null && sprite.visible){
			sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			sprite.showStatus(CharSprite.POSITIVE, Integer.toString(amount));
		}
	}

	//on the bitten char: loses a little health each turn while the leech stays on
	public static class Latch extends Buff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		public int leech = -1;

		@Override
		public boolean act() {
			Actor a = Actor.findById(leech);
			if (!(a instanceof Leech) || !((Leech) a).isAlive() || !Dungeon.level.water[target.pos]
					|| !Dungeon.level.adjacent(target.pos, ((Leech) a).pos) || target.flying){
				detach();
				return true;
			}
			int dmg = 1 + Dungeon.depth / 3;
			target.damage(dmg, this);
			((Leech) a).drink(dmg);
			if (target == Dungeon.hero && !target.isAlive()){
				Dungeon.fail(a);
				GLog.n(Messages.get(Leech.class, "ondeath"));
			}
			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.BLEEDING;
		}

		@Override
		public String name() {
			return Messages.get(Leech.class, "latch_name");
		}

		@Override
		public String desc() {
			return Messages.get(Leech.class, "latch_desc");
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put("leech", leech);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			leech = bundle.getInt("leech");
		}
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/fork_leech.png", 12, 8, f(4, 4, 4, 4, 4, 5, 5), 5, f(0, 1, 2, 3), f(6, 5, 7), f(8));
		}

		@Override
		public int blood() {
			return 0xFF7A1C1C;
		}
	}
}
