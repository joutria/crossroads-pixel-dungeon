package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

/**
 * An enemy that means no harm for now: it walks its own way until somebody hurts it.
 * Tapping it asks what to do instead of attacking right away.
 */
public abstract class Peaceful extends Buff {

	{
		type = buffType.NEUTRAL;
		announced = false;
	}

	@Override
	public boolean attachTo( Char target ) {
		if (!super.attachTo(target)) return false;
		target.alignment = Char.Alignment.NEUTRAL;
		return true;
	}

	@Override
	public boolean act() {
		Mob m = (Mob) target;
		m.alignment = Char.Alignment.NEUTRAL;
		if (m.state == m.HUNTING || m.state == m.FLEEING || m.state == m.INVESTIGATING) m.state = m.WANDERING;
		spend(TICK);
		return true;
	}

	//hurt: it and whoever is with it turn on you
	public abstract void provoke();

	protected void turnHostile(){
		Mob m = (Mob) target;
		detach();
		m.alignment = Char.Alignment.ENEMY;
		if (m.isAlive()){
			m.state = m.HUNTING;
			if (com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero != null) m.aggro(com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero);
		}
	}

	//the window shown when the hero taps it; on the render thread
	protected abstract void talk( Mob self, Hero hero );

	//Char.buff only finds exact classes, and there are several kinds
	public static Peaceful of( Char ch ){
		if (ch.alignment != Char.Alignment.NEUTRAL) return null;
		for (Peaceful p : ch.buffs(Peaceful.class)) return p;
		return null;
	}

	//Char.interact
	public static boolean interact( Char self, Char c ){
		if (!(self instanceof Mob) || !(c instanceof Hero)) return false;
		final Peaceful p = of(self);
		if (p == null) return false;
		final Mob m = (Mob) self;
		final Hero hero = (Hero) c;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				p.talk(m, hero);
			}
		});
		return true;
	}
}
