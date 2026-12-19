package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DM300Sprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * The old DM-300: a slow, heavy machine that repairs itself while standing on the
 * arena's vents, leaks toxic gas as it moves, and stomps to bring rocks down around you.
 */
public class EchoDM300 extends EchoBoss {

	{
		spriteClass = DM300Sprite.class;
		HP = HT = 240;
		defenseSkill = 18;
		EXP = 30;
		properties.add(Property.INORGANIC);
		properties.add(Property.LARGE);
		immunities.add(ToxicGas.class);
		immunities.add(Paralysis.class);
	}

	private int stompTimer = 6;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(15, 25);
	}

	@Override
	public int attackSkill( Char target ) {
		return 28;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 10);
	}

	@Override
	protected boolean act() {
		if (Dungeon.level.map[pos] == Terrain.INACTIVE_TRAP && HP < HT){
			HP = Math.min(HT, HP + 3);
			if (sprite.visible) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
		}
		if (enemy != null && enemySeen && --stompTimer <= 0){
			stompTimer = 6 + Random.Int(3);
			stomp();
		}
		return super.act();
	}

	private void stomp(){
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		PixelScene.shake(3, 0.7f);
		yell(Messages.get(this, "stomp"));
		Char hero = Dungeon.hero;
		for (int i = 0; i < 4; i++){
			int cell = hero.pos + PathFinder.NEIGHBOURS9[Random.Int(9)];
			if (!Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell]) continue;
			CellEmitter.get(cell).start(Speck.factory(Speck.ROCK), 0.07f, 10);
			Char ch = Actor.findChar(cell);
			if (ch != null && ch != this){
				ch.damage(Random.NormalIntRange(6, 14), this);
				if (ch.isAlive() && Random.Int(3) == 0) Buff.prolong(ch, Paralysis.class, 2f);
				if (ch == Dungeon.hero && !ch.isAlive()) Dungeon.fail(this);
			}
		}
	}

	@Override
	public void move( int step, boolean travelling ) {
		super.move(step, travelling);
		if (Random.Int(3) == 0){
			GameScene.add(Blob.seed(pos, 15, ToxicGas.class));
		}
	}

	private static final String STOMP = "stomp";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(STOMP, stompTimer);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		stompTimer = bundle.getInt(STOMP);
	}
}
