package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;

/** Spider Nest: a guard of the nest, slower to fall than the workers, with a thick shell. */
public class SpiderGuard extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 34;
		defenseSkill = 10;
		acc = 14;
		dmgMin = 4; dmgMax = 10;
		armor = 6;
		EXP = 6;
		maxLvl = 12;
		baseSpeed = 1.1f;
		immunities.add(Web.class);
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("spider_servant", 16, 16, f(16, 17, 18), 2, f(19, 20, 21, 22), f(16, 23, 24, 25), null, f(16, 26, 27, 28, 29));
		}
	}
}
