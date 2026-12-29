package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** Necropolis: a dead dwarf that will not stay down. Unless burned, it may get up once more. */
public class Zombie extends RegionMob {

	protected boolean risen = false;

	{
		spriteClass = Sprite.class;
		HP = HT = 90;
		defenseSkill = 16;
		acc = 34;
		dmgMin = 18; dmgMax = 28;
		armor = 8;
		EXP = 13;
		maxLvl = 27;
		baseSpeed = 0.9f;
		properties.add(Property.UNDEAD);
	}

	@Override
	public void die( Object cause ) {
		if (!risen && !(cause instanceof Burning) && buff(Burning.class) == null && Random.Int(2) == 0){
			risen = true;
			HP = HT / 2;
			if (sprite != null){
				sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Zombie.class, "rises"));
				if (Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(ShadowParticle.UP, 8);
			}
			return;
		}
		super.die(cause);
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("risen", risen);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		risen = bundle.getBoolean("risen");
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("zombie", 12, 15, f(0, 0, 1, 0, 1), 2, f(2, 3, 4, 5), f(6, 7), null, f(8, 9, 10));
		}
	}
}
