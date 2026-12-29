package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KingSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.UndeadSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * The old King of Dwarves: when hurt he walks back to his throne and raises undead dwarves
 * around him. He takes much less damage while any of them still stand.
 */
public class EchoKing extends EchoBoss {

	{
		spriteClass = KingSprite.class;
		HP = HT = 300;
		defenseSkill = 25;
		EXP = 40;
		properties.add(Property.UNDEAD);
	}

	private int summonTimer = 8;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(25, 40);
	}

	@Override
	public int attackSkill( Char target ) {
		return 32;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 14);
	}

	@Override
	protected boolean act() {
		if (enemySeen && --summonTimer <= 0){
			summonTimer = 10 + Random.Int(4);
			summon();
		}
		return super.act();
	}

	private int undeadCount(){
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Undead) n++;
		return n;
	}

	private void summon(){
		if (undeadCount() >= 4) return;
		new Flare(3, 32).color(0x000000, false).show(sprite, 2f);
		yell(Messages.get(this, "arise"));
		for (int i = 0; i < 2; i++){
			int cell = -1;
			for (int n : PathFinder.NEIGHBOURS8){
				int c = pos + n;
				if (Dungeon.level.passable[c] && Actor.findChar(c) == null){
					cell = c;
					break;
				}
			}
			if (cell < 0) return;
			Undead u = new Undead();
			u.pos = cell;
			u.state = u.HUNTING;
			GameScene.add(u, 1f);
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (undeadCount() > 0) dmg = Math.max(1, dmg / 3);
		super.damage(dmg, src);
	}

	@Override
	protected boolean getCloser( int target ) {
		//hurt kings head back to the throne
		if (HP*2 < HT){
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (Dungeon.level.map[i] == Terrain.PEDESTAL && pos != i){
					return super.getCloser(i);
				}
			}
		}
		return super.getCloser(target);
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof Undead) m.die(null);
		}
	}

	private static final String TIMER = "timer";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(TIMER, summonTimer);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		summonTimer = bundle.getInt(TIMER);
	}

	//the King's old undead dwarves
	public static class Undead extends Mob {

		{
			spriteClass = UndeadSprite.class;
			HP = HT = 28;
			defenseSkill = 15;
			EXP = 0;
			maxLvl = -2;
			properties.add(Property.UNDEAD);
			properties.add(Property.INORGANIC);
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(12, 16);
		}

		@Override
		public int attackSkill( Char target ) {
			return 16;
		}

		@Override
		public int attackProc( Char enemy, int damage ) {
			damage = super.attackProc(enemy, damage);
			if (Random.Int(8) == 0) Buff.prolong(enemy, Paralysis.class, 1f);
			return damage;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 5);
		}

		@Override
		public void die( Object cause ) {
			super.die(cause);
			if (sprite != null && sprite.visible) sprite.emitter().burst(Speck.factory(Speck.BONE), 3);
		}
	}
}
