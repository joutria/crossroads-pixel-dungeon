package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.Bundle;

/** Spider Nest: an egg sac. Left alone near you, it hatches a spider every so often. */
public class SpiderEgg extends RegionMob {

	private float hatch = 12f;

	{
		spriteClass = Sprite.class;
		immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web.class);
		HP = HT = 14;
		defenseSkill = 0;
		acc = 1;
		dmgMin = 0; dmgMax = 0;
		EXP = 2;
		maxLvl = 12;
		stationary = true;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);
	}

	@Override
	protected boolean canAttack( com.shatteredpixel.shatteredpixeldungeon.actors.Char enemy ) {
		return false;
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero != null && Dungeon.level.distance(pos, Dungeon.hero.pos) <= 7){
			hatch -= 1f;
			if (hatch <= 0 && count(SpiderServant.class) < 6){
				hatch = 15f;
				summon(SpiderServant.class, pos);
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("hatch", hatch);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		hatch = bundle.getFloat("hatch");
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("spider_egg", 16, 16, f(0, 1, 2, 3), 3, f(0), f(0), null, f(0, 4, 5, 6, 7));
		}
	}
}
