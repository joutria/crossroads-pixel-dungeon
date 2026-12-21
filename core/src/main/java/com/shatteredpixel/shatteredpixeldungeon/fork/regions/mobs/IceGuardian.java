package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

/**
 * Boss of the Frozen Ruins. A guardian of living ice. Every few turns it breathes a
 * frost nova around you; at two thirds and one third health it raises ice elementals.
 */
public class IceGuardian extends RegionBoss {

	private int raised = 0;

	{
		spriteClass = Sprite.class;
		HP = HT = 620;
		defenseSkill = 18;
		acc = 32;
		dmgMin = 18; dmgMax = 30;
		armor = 14;
		EXP = 80;
		specialCooldown = 7f;
		baseSpeed = 0.8f;
		properties.add(Property.INORGANIC);
		immunities.add(Chill.class);
		immunities.add(Frost.class);
		immunities.add(Freezing.class);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.affect(enemy, Chill.class, 3f);
		return damage;
	}

	@Override
	protected boolean special( Char enemy ) {
		int thresholds = HP < HT/3 ? 2 : (HP < 2*HT/3 ? 1 : 0);
		if (raised < thresholds){
			raised++;
			summon(IceElemental.class, pos);
			yell(Messages.get(this, "raise"));
		}
		if (Dungeon.level.distance(pos, enemy.pos) > 6) return false;
		yell(Messages.get(this, "nova"));
		for (int i : PathFinder.NEIGHBOURS9){
			int c = enemy.pos + i;
			if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c]){
				GameScene.add(Blob.seed(c, 6, Freezing.class));
			}
		}
		spend(attackDelay());
		return true;
	}

	@Override
	public void storeInBundle( com.watabou.utils.Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("raised", raised);
	}

	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle(bundle);
		raised = bundle.getInt("raised");
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("iceGuardian", 22, 20, f(0, 1, 2, 3), 4, f(15, 16, 17, 18, 19, 20), f(4, 5, 6, 7), null, f(8, 9, 10, 11, 12, 13, 14));
			scale.set(1.25f);
		}
	}
}
