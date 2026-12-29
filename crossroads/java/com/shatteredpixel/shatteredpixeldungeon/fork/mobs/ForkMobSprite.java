package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

/**
 * A sprite read from one sheet with fixed-size frames, for the fork's enemies whose art
 * comes from Darkest Pixel Dungeon (GPL-3.0, by egoal) or from recoloured SPD sheets.
 * Casters get a bolt of the given MagicMissile type when they zap.
 */
public abstract class ForkMobSprite extends MobSprite {

	protected int boltType = -1;

	//for creatures much taller than a cell: the part of the picture, from the top, that grass and walls never cover
	protected float tallTop = 0;
	private TallTop top;

	@Override
	public void link( Char ch ){
		super.link(ch);
		if (tallTop <= 0) return;
		if (top != null) top.killAndErase();
		GameScene.effect(top = new TallTop(this, tallTop));
	}

	protected void setup( String tex, int w, int h, int[] idleF, int idleFps, int[] runF, int[] attackF, int[] dieF ){
		texture(tex);
		TextureFilm frames = new TextureFilm(texture, w, h);
		idle = new Animation(idleFps, true);
		idle.frames(frames, box(idleF));
		run = new Animation(10, true);
		run.frames(frames, box(runF));
		attack = new Animation(12, false);
		attack.frames(frames, box(attackF));
		zap = attack.clone();
		die = new Animation(10, false);
		die.frames(frames, box(dieF));
		play(idle);
	}

	protected static int[] f( int... frames ){
		return frames;
	}

	private static Object[] box( int[] a ){
		Object[] o = new Object[a.length];
		for (int i = 0; i < a.length; i++) o[i] = a[i];
		return o;
	}

	@Override
	public void zap( int cell ) {
		super.zap(cell);
		if (boltType < 0 || !(ch instanceof Caster)) return;
		final Caster c = (Caster) ch;
		MagicMissile.boltFromChar(parent, boltType, this, cell, new Callback() {
			@Override
			public void call() {
				c.onZapComplete();
			}
		});
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) idle();
		super.onComplete(anim);
	}
}
